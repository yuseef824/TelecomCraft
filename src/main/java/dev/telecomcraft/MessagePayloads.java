package dev.telecomcraft;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Identifier;

public final class MessagePayloads {
    private MessagePayloads() {}
    public record Send(String recipient, String body) implements CustomPayload {
        public static final Id<Send> ID = new Id<>(Identifier.of(TelecomCraft.MOD_ID, "send_message"));
        public static final PacketCodec<RegistryByteBuf, Send> CODEC = PacketCodec.tuple(
                PacketCodecs.STRING, Send::recipient, PacketCodecs.STRING, Send::body, Send::new);
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }
    public record RequestInbox(String request) implements CustomPayload {
        public static final Id<RequestInbox> ID = new Id<>(Identifier.of(TelecomCraft.MOD_ID, "request_inbox"));
        public static final PacketCodec<RegistryByteBuf, RequestInbox> CODEC =
                PacketCodec.tuple(PacketCodecs.STRING, RequestInbox::request, RequestInbox::new);
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }
    public record Sync(String sender, String body, String timestamp) implements CustomPayload {
        public static final Id<Sync> ID = new Id<>(Identifier.of(TelecomCraft.MOD_ID, "sync_message"));
        public static final PacketCodec<RegistryByteBuf, Sync> CODEC = PacketCodec.tuple(
                PacketCodecs.STRING, Sync::sender, PacketCodecs.STRING, Sync::body,
                PacketCodecs.STRING, Sync::timestamp, Sync::new);
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }
}
