package dev.telecomcraft;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.WorldSavePath;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

public final class MessageManager {
    private static final List<StoredMessage> MESSAGES = new ArrayList<>();
    private static Path file;
    private record StoredMessage(UUID from, UUID to, String senderName, String body, long time) {}
    private MessageManager() {}

    public static synchronized void load(MinecraftServer server) {
        MESSAGES.clear();
        file = server.getSavePath(WorldSavePath.ROOT).resolve("telecomcraft-messages.txt");
        if (!Files.exists(file)) return;
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] p = line.split("\\t", 5);
                if (p.length != 5) continue;
                try {
                    MESSAGES.add(new StoredMessage(UUID.fromString(p[0]), UUID.fromString(p[1]),
                            new String(Base64.getDecoder().decode(p[2]), StandardCharsets.UTF_8),
                            new String(Base64.getDecoder().decode(p[3]), StandardCharsets.UTF_8),
                            Long.parseLong(p[4])));
                } catch (IllegalArgumentException ignored) {}
            }
        } catch (IOException e) { TelecomCraft.LOGGER.error("Could not load phone messages", e); }
    }

    private static synchronized void save() {
        if (file == null) return;
        List<String> lines = new ArrayList<>();
        for (StoredMessage m : MESSAGES) {
            String name = Base64.getEncoder().encodeToString(m.senderName.getBytes(StandardCharsets.UTF_8));
            String body = Base64.getEncoder().encodeToString(m.body.getBytes(StandardCharsets.UTF_8));
            lines.add(m.from + "\t" + m.to + "\t" + name + "\t" + body + "\t" + m.time);
        }
        try { Files.write(file, lines, StandardCharsets.UTF_8); }
        catch (IOException e) { TelecomCraft.LOGGER.error("Could not save phone messages", e); }
    }

    public static void send(ServerPlayerEntity sender, String recipientName, String rawBody) {
        String body = rawBody == null ? "" : rawBody.strip();
        if (recipientName == null || recipientName.isBlank() || body.isBlank()) {
            sync(sender, "System", "Enter a player name and a message.", System.currentTimeMillis()); return;
        }
        if (body.length() > 240) body = body.substring(0, 240);
        body = body.replace('\n', ' ').replace('\r', ' ');
        UUID recipientId = FriendManager.uuidFor(recipientName);
        if (recipientId == null || !FriendManager.areFriends(sender.getUuid(), recipientId)) {
            sync(sender, "System", "Unknown ID or this account is not your friend.", System.currentTimeMillis()); return;
        }
        long now = System.currentTimeMillis();
        synchronized (MessageManager.class) {
            MESSAGES.add(new StoredMessage(sender.getUuid(), recipientId,
                    FriendManager.idFor(sender.getUuid()), body, now));
            if (MESSAGES.size() > 2000) MESSAGES.remove(0);
            save();
        }
        sync(sender, "You -> " + recipientName.strip().toUpperCase(), body, now);
        ServerPlayerEntity recipient = sender.getServer().getPlayerManager().getPlayer(recipientId);
        if (recipient != null) sync(recipient, FriendManager.idFor(sender.getUuid()), body, now);
    }

    public static void sendInbox(ServerPlayerEntity player) {
        List<StoredMessage> copy;
        synchronized (MessageManager.class) { copy = new ArrayList<>(MESSAGES); }
        int sent = 0;
        for (int i = copy.size() - 1; i >= 0 && sent < 30; i--) {
            StoredMessage m = copy.get(i);
            if (m.from.equals(player.getUuid()) || m.to.equals(player.getUuid())) {
                String sender = m.from.equals(player.getUuid()) ? "You -> " + nameOf(player, m.to) : m.senderName;
                sync(player, sender, m.body, m.time);
                sent++;
            }
        }
    }

    private static String nameOf(ServerPlayerEntity viewer, UUID id) {
        ServerPlayerEntity online = viewer.getServer().getPlayerManager().getPlayer(id);
        return online == null ? "player" : online.getGameProfile().getName();
    }

    private static void sync(ServerPlayerEntity player, String sender, String body, long time) {
        ServerPlayNetworking.send(player, new MessagePayloads.Sync(sender, body, Long.toString(time)));
    }
}