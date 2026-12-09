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

public final class InternetManager {
    private static final ConcurrentHashMap<UUID, Subscription> SUBSCRIPTIONS = new ConcurrentHashMap<>();
    private static Path dataFile;

    private InternetManager() {}

    private static final class Subscription {
        private long expiresAt;
        private boolean enabled;

        private Subscription(long expiresAt, boolean enabled) {
            this.expiresAt = expiresAt;
            this.enabled = enabled;
        }
    }

    public static synchronized void load(MinecraftServer server) {
        SUBSCRIPTIONS.clear();
        dataFile = server.getSavePath(WorldSavePath.ROOT).resolve("telecomcraft-internet.properties");
        if (!Files.exists(dataFile)) return;
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(dataFile)) {
            properties.load(input);
            for (String key : properties.stringPropertyNames()) {
                try {
                    UUID id = UUID.fromString(key);
                    String[] values = properties.getProperty(key).split(",", -1);
                    if (values.length != 2) continue;
                    long expiresAt = Long.parseLong(values[0]);
                    boolean enabled = Boolean.parseBoolean(values[1]);
                    SUBSCRIPTIONS.put(id, new Subscription(expiresAt, enabled));
                } catch (IllegalArgumentException ignored) {
                    TelecomCraft.LOGGER.warn("Ignoring invalid TelecomCraft subscription entry: {}", key);
                }
            }
        } catch (IOException exception) {
            TelecomCraft.LOGGER.error("Could not load TelecomCraft subscriptions", exception);
        }
    }

    public static synchronized void save() {
        if (dataFile == null) return;
        Properties properties = new Properties();
        SUBSCRIPTIONS.forEach((id, subscription) ->
                properties.setProperty(id.toString(), subscription.expiresAt + "," + subscription.enabled));
        try {
            Files.createDirectories(dataFile.getParent());
            try (OutputStream output = Files.newOutputStream(dataFile)) {
                properties.store(output, "TelecomCraft internet subscriptions");
            }
        } catch (IOException exception) {
            TelecomCraft.LOGGER.error("Could not save TelecomCraft subscriptions", exception);
        }
    }

    public static synchronized boolean grant(UUID playerId, int days) {
        if (days < 1 || days > 3650) return false;
        long now = System.currentTimeMillis();
        Subscription current = SUBSCRIPTIONS.get(playerId);
        long base = current != null && current.expiresAt > now ? current.expiresAt : now;
        long duration = days * 24L * 60L * 60L * 1000L;
        if (Long.MAX_VALUE - base < duration) return false;
        SUBSCRIPTIONS.put(playerId, new Subscription(base + duration, true));
        save();
        return true;
    }

    public static synchronized boolean setEnabled(UUID playerId, boolean enabled) {
        Subscription subscription = SUBSCRIPTIONS.get(playerId);
        if (subscription == null || subscription.expiresAt <= System.currentTimeMillis()) return false;
        subscription.enabled = enabled;
        save();
        return true;
    }

    public static boolean hasActiveSubscription(UUID playerId) {
        Subscription subscription = SUBSCRIPTIONS.get(playerId);
        return subscription != null && subscription.enabled && subscription.expiresAt > System.currentTimeMillis();
    }

    public static void sendStatus(ServerPlayerEntity player) {
        Subscription subscription = SUBSCRIPTIONS.get(player.getUuid());
        if (subscription == null || subscription.expiresAt <= System.currentTimeMillis()) {
            player.sendMessage(net.minecraft.text.Text.literal("Internet: no active subscription."), false);
            return;
        }
        long remaining = subscription.expiresAt - System.currentTimeMillis();
        long days = Math.max(1, (remaining + 86_399_999L) / 86_400_000L);
        player.sendMessage(net.minecraft.text.Text.literal(
                "Internet: " + (subscription.enabled ? "ON" : "OFF") + " | about " + days + " day(s) remaining."), false);
    }
}
