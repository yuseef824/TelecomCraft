package dev.telecomcraft;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.WorldSavePath;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class FriendManager {
    private static final Map<String, UUID> ACCOUNTS = new HashMap<>();
    private static final Set<String> FRIENDS = new HashSet<>();
    private static final Set<String> REQUESTS = new HashSet<>();
    private static Path file;
    private FriendManager() {}
    private static String pair(UUID a, UUID b) {
        String x=a.toString(), y=b.toString();
        return x.compareTo(y)<0 ? x+"|"+y : y+"|"+x;
    }
    public static String idFor(UUID uuid) {
        long n=uuid.getMostSignificantBits() ^ Long.rotateLeft(uuid.getLeastSignificantBits(), 17);
        String s=Long.toUnsignedString(n,36).toUpperCase(Locale.ROOT);
        if(s.length()>8) s=s.substring(s.length()-8);
        return "TC-"+("00000000"+s).substring(Math.max(0,s.length()));
    }
    public static synchronized void load(MinecraftServer server) {
        ACCOUNTS.clear(); FRIENDS.clear(); REQUESTS.clear();
        file=server.getSavePath(WorldSavePath.ROOT).resolve("telecomcraft-accounts.txt");
        if(!Files.exists(file)) return;
        try {
            for(String line:Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] p=line.split("\\t");
                try {
                    if(p.length==3 && p[0].equals("A")) ACCOUNTS.put(p[1],UUID.fromString(p[2]));
                    else if(p.length==3 && p[0].equals("F")) FRIENDS.add(pair(UUID.fromString(p[1]),UUID.fromString(p[2])));
                    else if(p.length==3 && p[0].equals("R")) REQUESTS.add(p[1]+"|"+p[2]);
                } catch(IllegalArgumentException ignored) {}
            }
        } catch(IOException e) { TelecomCraft.LOGGER.error("Could not load TelecomCraft accounts",e); }
    }
    private static synchronized void save() {
        if(file==null) return;
        List<String> lines=new ArrayList<>();
        String tab=String.valueOf((char)9);
        ACCOUNTS.forEach((id,uuid)->lines.add("A"+tab+id+tab+uuid));
        FRIENDS.forEach(p->{int cut=p.indexOf(124); lines.add("F"+tab+p.substring(0,cut)+tab+p.substring(cut+1));});
        REQUESTS.forEach(p->{int cut=p.indexOf(124); lines.add("R"+tab+p.substring(0,cut)+tab+p.substring(cut+1));});
        try { Files.write(file,lines,StandardCharsets.UTF_8); }
        catch(IOException e) { TelecomCraft.LOGGER.error("Could not save TelecomCraft accounts",e); }
    }
    public static void register(ServerPlayerEntity player) {
        String id=idFor(player.getUuid());
        synchronized(FriendManager.class) { ACCOUNTS.put(id,player.getUuid()); save(); }
        ServerPlayNetworking.send(player,new MessagePayloads.Profile(id));
        sendPending(player);
    }
    public static synchronized UUID uuidFor(String id) { return ACCOUNTS.get(id==null?"":id.trim().toUpperCase(Locale.ROOT)); }
    public static synchronized boolean areFriends(UUID a,UUID b) { return FRIENDS.contains(pair(a,b)); }
    public static void request(ServerPlayerEntity from,String targetId) {
        String id=targetId==null?"":targetId.trim().toUpperCase(Locale.ROOT);
        UUID target;
        synchronized(FriendManager.class) { target=ACCOUNTS.get(id); }
        if(target==null || target.equals(from.getUuid())) { notice(from,"ID not found."); return; }
        synchronized(FriendManager.class) {
            if(FRIENDS.contains(pair(from.getUuid(),target))) { notice(from,"Already in contacts."); return; }
            REQUESTS.add(from.getUuid()+"|"+target); save();
        }
        ServerPlayerEntity online=from.getServer().getPlayerManager().getPlayer(target);
        if(online!=null) ServerPlayNetworking.send(online,new MessagePayloads.FriendRequest(idFor(from.getUuid())));
        notice(from,"Friend request sent to "+id+".");
    }
    public static void action(ServerPlayerEntity player,String requesterId,boolean accept) {
        UUID requester=uuidFor(requesterId);
        if(requester==null) { notice(player,"Account not found."); return; }
        String key=requester+"|"+player.getUuid();
        synchronized(FriendManager.class) {
            if(!REQUESTS.remove(key)) { notice(player,"Request no longer exists."); return; }
            if(accept) FRIENDS.add(pair(requester,player.getUuid()));
            save();
        }
        notice(player,accept?"Friend added to contacts.":"Request rejected.");
        ServerPlayerEntity other=player.getServer().getPlayerManager().getPlayer(requester);
        if(other!=null) {
            ServerPlayNetworking.send(other,new MessagePayloads.FriendResult(idFor(player.getUuid()),accept?"ACCEPTED":"REJECTED"));
            if(accept) ServerPlayNetworking.send(other,new MessagePayloads.Contact(idFor(player.getUuid())));
        }
        if(accept) ServerPlayNetworking.send(player,new MessagePayloads.Contact(requesterId));
    }
    public static void sendContacts(ServerPlayerEntity player) {
        synchronized(FriendManager.class) {
            for(String p:FRIENDS) {
                String[] v=p.split("\\|");
                UUID a=UUID.fromString(v[0]), b=UUID.fromString(v[1]);
                if(a.equals(player.getUuid())) ServerPlayNetworking.send(player,new MessagePayloads.Contact(idFor(b)));
                else if(b.equals(player.getUuid())) ServerPlayNetworking.send(player,new MessagePayloads.Contact(idFor(a)));
            }
        }
    }
    public static void sendPending(ServerPlayerEntity player) {
        List<String> pending=new ArrayList<>();
        synchronized(FriendManager.class) {
            for(String p:REQUESTS) {
                String[] v=p.split("\\|");
                if(v[1].equals(player.getUuid().toString())) pending.add(v[0]);
            }
        }
        for(String id:pending) {
            UUID from=UUID.fromString(id);
            ServerPlayNetworking.send(player,new MessagePayloads.FriendRequest(idFor(from)));
        }
    }
    private static void notice(ServerPlayerEntity p,String msg) {
        ServerPlayNetworking.send(p,new MessagePayloads.Sync("TelecomCraft",msg,Long.toString(System.currentTimeMillis())));
    }
}
