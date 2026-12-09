package dev.telecomcraft;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public final class MessagePayloads {
    private MessagePayloads() {}
    public record Send(String recipient, String body) implements CustomPayload {
        public static final Id<Send> ID=new Id<>(Identifier.of(TelecomCraft.MOD_ID,"send_message"));
        public static final PacketCodec<RegistryByteBuf,Send> CODEC=PacketCodec.tuple(PacketCodecs.STRING,Send::recipient,PacketCodecs.STRING,Send::body,Send::new);
        public Id<? extends CustomPayload> getId(){return ID;}
    }
    public record RequestInbox(String request) implements CustomPayload {
        public static final Id<RequestInbox> ID=new Id<>(Identifier.of(TelecomCraft.MOD_ID,"request_inbox"));
        public static final PacketCodec<RegistryByteBuf,RequestInbox> CODEC=PacketCodec.tuple(PacketCodecs.STRING,RequestInbox::request,RequestInbox::new);
        public Id<? extends CustomPayload> getId(){return ID;}
    }
    public record Sync(String sender,String body,String timestamp) implements CustomPayload {
        public static final Id<Sync> ID=new Id<>(Identifier.of(TelecomCraft.MOD_ID,"sync_message"));
        public static final PacketCodec<RegistryByteBuf,Sync> CODEC=PacketCodec.tuple(PacketCodecs.STRING,Sync::sender,PacketCodecs.STRING,Sync::body,PacketCodecs.STRING,Sync::timestamp,Sync::new);
        public Id<? extends CustomPayload> getId(){return ID;}
    }
    public record AddFriend(String accountId) implements CustomPayload {
        public static final Id<AddFriend> ID=new Id<>(Identifier.of(TelecomCraft.MOD_ID,"add_friend"));
        public static final PacketCodec<RegistryByteBuf,AddFriend> CODEC=PacketCodec.tuple(PacketCodecs.STRING,AddFriend::accountId,AddFriend::new);
        public Id<? extends CustomPayload> getId(){return ID;}
    }
    public record FriendAction(String accountId,boolean accept) implements CustomPayload {
        public static final Id<FriendAction> ID=new Id<>(Identifier.of(TelecomCraft.MOD_ID,"friend_action"));
        public static final PacketCodec<RegistryByteBuf,FriendAction> CODEC=PacketCodec.tuple(PacketCodecs.STRING,FriendAction::accountId,PacketCodecs.VAR_INT, v->v.accept()?1:0, (id,accepted)->new FriendAction(id,accepted!=0));
        public Id<? extends CustomPayload> getId(){return ID;}
    }
    public record RequestContacts(String request) implements CustomPayload {
        public static final Id<RequestContacts> ID=new Id<>(Identifier.of(TelecomCraft.MOD_ID,"request_contacts"));
        public static final PacketCodec<RegistryByteBuf,RequestContacts> CODEC=PacketCodec.tuple(PacketCodecs.STRING,RequestContacts::request,RequestContacts::new);
        public Id<? extends CustomPayload> getId(){return ID;}
    }
    public record Profile(String accountId) implements CustomPayload {
        public static final Id<Profile> ID=new Id<>(Identifier.of(TelecomCraft.MOD_ID,"profile"));
        public static final PacketCodec<RegistryByteBuf,Profile> CODEC=PacketCodec.tuple(PacketCodecs.STRING,Profile::accountId,Profile::new);
        public Id<? extends CustomPayload> getId(){return ID;}
    }
    public record FriendRequest(String accountId) implements CustomPayload {
        public static final Id<FriendRequest> ID=new Id<>(Identifier.of(TelecomCraft.MOD_ID,"friend_request"));
        public static final PacketCodec<RegistryByteBuf,FriendRequest> CODEC=PacketCodec.tuple(PacketCodecs.STRING,FriendRequest::accountId,FriendRequest::new);
        public Id<? extends CustomPayload> getId(){return ID;}
    }
    public record FriendResult(String accountId,String result) implements CustomPayload {
        public static final Id<FriendResult> ID=new Id<>(Identifier.of(TelecomCraft.MOD_ID,"friend_result"));
        public static final PacketCodec<RegistryByteBuf,FriendResult> CODEC=PacketCodec.tuple(PacketCodecs.STRING,FriendResult::accountId,PacketCodecs.STRING,FriendResult::result,FriendResult::new);
        public Id<? extends CustomPayload> getId(){return ID;}
    }
    public record Contact(String accountId) implements CustomPayload {
        public static final Id<Contact> ID=new Id<>(Identifier.of(TelecomCraft.MOD_ID,"contact"));
        public static final PacketCodec<RegistryByteBuf,Contact> CODEC=PacketCodec.tuple(PacketCodecs.STRING,Contact::accountId,Contact::new);
        public Id<? extends CustomPayload> getId(){return ID;}
    }
}
