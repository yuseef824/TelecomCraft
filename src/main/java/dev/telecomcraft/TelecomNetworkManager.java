package dev.telecomcraft;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.WorldSavePath;
import net.minecraft.text.Text;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class TelecomNetworkManager {
    public static final int TOWER_CAPACITY = 3;
    public static final double COVERAGE_RADIUS = 128.0;
    private static final Map<Integer, Tower> TOWERS = new ConcurrentHashMap<>();
    private static final Map<Integer, Factory> FACTORIES = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> PLAYER_TOWERS = new ConcurrentHashMap<>();
    private static Path dataFile;
    private static int nextTowerId = 1;
    private static int nextFactoryId = 1;

    private TelecomNetworkManager() {}

    private static final class Tower {
        int id, x, y, z, factoryId;
        String dimension;
        final Set<UUID> subscribers = new HashSet<>();
        Tower(int id, int x, int y, int z, String dimension) {
            this.id=id; this.x=x; this.y=y; this.z=z; this.dimension=dimension; this.factoryId=0;
        }
    }
    private static final class Factory {
        int id, x, y, z;
        String dimension;
        boolean enabled;
        Factory(int id,int x,int y,int z,String dimension,boolean enabled) {
            this.id=id; this.x=x; this.y=y; this.z=z; this.dimension=dimension; this.enabled=enabled;
        }
    }

    public static synchronized void load(MinecraftServer server) {
        TOWERS.clear(); FACTORIES.clear(); PLAYER_TOWERS.clear();
        nextTowerId=1; nextFactoryId=1;
        dataFile=server.getSavePath(WorldSavePath.ROOT).resolve("telecomcraft-network.properties");
        if (!Files.exists(dataFile)) return;
        Properties p=new Properties();
        try(InputStream in=Files.newInputStream(dataFile)) {
            p.load(in);
            for(String key:p.stringPropertyNames()) {
                try {
                    String[] v=p.getProperty(key).split("\\|",-1);
                    if(key.startsWith("tower." ) && v.length==7) {
                        Tower t=new Tower(Integer.parseInt(v[0]),Integer.parseInt(v[1]),Integer.parseInt(v[2]),Integer.parseInt(v[3]),v[4]);
                        t.factoryId=Integer.parseInt(v[5]);
                        if(!v[6].isBlank()) for(String s:v[6].split(",")) t.subscribers.add(UUID.fromString(s));
                        TOWERS.put(t.id,t); nextTowerId=Math.max(nextTowerId,t.id+1);
                        for(UUID id:t.subscribers) PLAYER_TOWERS.put(id,t.id);
                    } else if(key.startsWith("factory.") && v.length==6) {
                        Factory f=new Factory(Integer.parseInt(v[0]),Integer.parseInt(v[1]),Integer.parseInt(v[2]),Integer.parseInt(v[3]),v[4],Boolean.parseBoolean(v[5]));
                        FACTORIES.put(f.id,f); nextFactoryId=Math.max(nextFactoryId,f.id+1);
                    }
                } catch(Exception ex) { TelecomCraft.LOGGER.warn("Skipping invalid network entry {}",key); }
            }
        } catch(IOException ex) { TelecomCraft.LOGGER.error("Could not load TelecomCraft network",ex); }
    }

    public static synchronized void save() {
        if(dataFile==null) return;
        Properties p=new Properties();
        for(Tower t:TOWERS.values()) {
            String members=String.join(",",t.subscribers.stream().map(UUID::toString).toList());
            p.setProperty("tower."+t.id,t.id+"|"+t.x+"|"+t.y+"|"+t.z+"|"+t.dimension+"|"+t.factoryId+"|"+members);
        }
        for(Factory f:FACTORIES.values())
            p.setProperty("factory."+f.id,f.id+"|"+f.x+"|"+f.y+"|"+f.z+"|"+f.dimension+"|"+f.enabled);
        try { Files.createDirectories(dataFile.getParent()); try(OutputStream out=Files.newOutputStream(dataFile)){p.store(out,"TelecomCraft network infrastructure");} }
        catch(IOException ex){TelecomCraft.LOGGER.error("Could not save TelecomCraft network",ex);}
    }

    public static synchronized int createTower(ServerPlayerEntity player) {
        var pos=player.getBlockPos();
        int id=nextTowerId++;
        TOWERS.put(id,new Tower(id,pos.getX(),pos.getY(),pos.getZ(),player.getWorld().getRegistryKey().getValue().toString()));
        save(); return id;
    }
    public static synchronized int createFactory(ServerPlayerEntity player) {
        var pos=player.getBlockPos();
        int id=nextFactoryId++;
        FACTORIES.put(id,new Factory(id,pos.getX(),pos.getY(),pos.getZ(),player.getWorld().getRegistryKey().getValue().toString(),true));
        save(); return id;
    }
    public static synchronized boolean connectNearest(int towerId) {
        Tower tower=TOWERS.get(towerId); if(tower==null) return false;
        Factory nearest=FACTORIES.values().stream()
                .filter(f->f.dimension.equals(tower.dimension))
                .filter(f->distance(tower.x,tower.y,tower.z,f.x,f.y,f.z)<=256*256)
                .min(Comparator.comparingDouble(f->distance(tower.x,tower.y,tower.z,f.x,f.y,f.z))).orElse(null);
        if(nearest==null) return false;
        tower.factoryId=nearest.id; save(); return true;
    }
    public static synchronized boolean setFactoryEnabled(int id,boolean enabled) {
        Factory f=FACTORIES.get(id); if(f==null)return false; f.enabled=enabled; save(); return true;
    }
    public static synchronized boolean addSubscriber(int towerId,UUID playerId) {
        Tower t=TOWERS.get(towerId); if(t==null || t.subscribers.size()>=TOWER_CAPACITY)return false;
        Integer old=PLAYER_TOWERS.get(playerId);
        if(old!=null) { Tower previous=TOWERS.get(old); if(previous!=null) previous.subscribers.remove(playerId); }
        t.subscribers.add(playerId); PLAYER_TOWERS.put(playerId,towerId); save(); return true;
    }
    public static synchronized boolean removeSubscriber(UUID playerId) {
        Integer id=PLAYER_TOWERS.remove(playerId); if(id==null)return false;
        Tower t=TOWERS.get(id); if(t!=null)t.subscribers.remove(playerId); save(); return true;
    }
    private static double distance(double x1,double y1,double z1,double x2,double y2,double z2) {
        double dx=x1-x2,dy=y1-y2,dz=z1-z2; return dx*dx+dy*dy+dz*dz;
    }
    public static boolean hasNetwork(ServerPlayerEntity player) {
        if(!InternetManager.hasActiveSubscription(player.getUuid()))return false;
        Integer id=PLAYER_TOWERS.get(player.getUuid()); if(id==null)return false;
        Tower t=TOWERS.get(id); if(t==null)return false;
        if(!t.dimension.equals(player.getWorld().getRegistryKey().getValue().toString()))return false;
        var p=player.getBlockPos();
        if(distance(p.getX(),p.getY(),p.getZ(),t.x,t.y,t.z)>COVERAGE_RADIUS*COVERAGE_RADIUS)return false;
        Factory f=FACTORIES.get(t.factoryId);
        return f!=null && f.enabled && f.dimension.equals(t.dimension);
    }
    public static void sendStatus(ServerPlayerEntity player) {
        Integer id=PLAYER_TOWERS.get(player.getUuid());
        if(id==null){player.sendMessage(Text.literal("Network: you are not assigned to a tower."),false);return;}
        Tower t=TOWERS.get(id);
        boolean inRange=t!=null && t.dimension.equals(player.getWorld().getRegistryKey().getValue().toString())
                && distance(player.getX(),player.getY(),player.getZ(),t.x,t.y,t.z)<=COVERAGE_RADIUS*COVERAGE_RADIUS;
        Factory f=t==null?null:FACTORIES.get(t.factoryId);
        boolean connected=f!=null && f.enabled;
        player.sendMessage(Text.literal("Network: "+(hasNetwork(player)?"CONNECTED":"NO SERVICE")
                +" | Tower #"+id+" | Coverage "+(inRange?"IN RANGE":"OUT OF RANGE")
                +" | Factory "+(connected?"ONLINE":"OFFLINE/UNLINKED")),false);
    }
    public static synchronized String summary() {
        return "Telecom network: "+TOWERS.size()+" tower(s), "+FACTORIES.size()+" factory/factories.";
    }
}
