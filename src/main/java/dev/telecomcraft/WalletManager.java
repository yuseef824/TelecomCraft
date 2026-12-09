package dev.telecomcraft;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.WorldSavePath;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class WalletManager {
    private static final ConcurrentHashMap<UUID, Long> BALANCES = new ConcurrentHashMap<>();
    private static Path dataFile;

    private WalletManager() {}

    public static synchronized void load(MinecraftServer server) {
        BALANCES.clear();
        dataFile = server.getSavePath(WorldSavePath.ROOT).resolve("telecomcraft-wallet.properties");
        if (!Files.exists(dataFile)) return;
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(dataFile)) {
            properties.load(input);
            for (String key : properties.stringPropertyNames()) {
                try {
                    long value = Long.parseLong(properties.getProperty(key));
                    if (value >= 0) BALANCES.put(UUID.fromString(key), value);
                } catch (IllegalArgumentException ignored) {
                    TelecomCraft.LOGGER.warn("Ignoring invalid TelecomCraft wallet entry: {}", key);
                }
            }
        } catch (IOException exception) {
            TelecomCraft.LOGGER.error("Could not load TelecomCraft wallet data", exception);
        }
    }

    public static synchronized void save() {
        if (dataFile == null) return;
        Properties properties = new Properties();
        BALANCES.forEach((uuid, balance) -> properties.setProperty(uuid.toString(), Long.toString(balance)));
        try {
            Files.createDirectories(dataFile.getParent());
            try (OutputStream output = Files.newOutputStream(dataFile)) {
                properties.store(output, "TelecomCraft player wallets");
            }
        } catch (IOException exception) {
            TelecomCraft.LOGGER.error("Could not save TelecomCraft wallet data", exception);
        }
    }

    public static long getBalance(UUID playerId) {
        return BALANCES.getOrDefault(playerId, 500L);
    }

    public static synchronized void ensureAccount(UUID playerId) {
        BALANCES.putIfAbsent(playerId, 500L);
    }

    public static synchronized boolean deposit(UUID playerId, long amount) {
        if (amount <= 0) return false;
        long current = getBalance(playerId);
        if (Long.MAX_VALUE - current < amount) return false;
        BALANCES.put(playerId, current + amount);
        save();
        return true;
    }

    public static synchronized boolean withdraw(UUID playerId, long amount) {
        if (amount <= 0) return false;
        long current = getBalance(playerId);
        if (current < amount) return false;
        BALANCES.put(playerId, current - amount);
        save();
        return true;
    }

    public static synchronized boolean transfer(UUID from, UUID to, long amount) {
        if (from.equals(to) || amount <= 0 || getBalance(from) < amount) return false;
        long recipient = getBalance(to);
        if (Long.MAX_VALUE - recipient < amount) return false;
        BALANCES.put(from, getBalance(from) - amount);
        BALANCES.put(to, recipient + amount);
        save();
        return true;
    }

    public static void sendBalance(ServerPlayerEntity player) {
        player.sendMessage(net.minecraft.text.Text.literal("TelecomCraft wallet: $" + getBalance(player.getUuid())), false);
    }
}
