package dev.telecomcraft;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TelecomCraft implements ModInitializer {
    public static final String MOD_ID="telecomcraft";
    public static final Logger LOGGER=LoggerFactory.getLogger(MOD_ID);
    public static final Item SMARTPHONE=registerPhone();
    public static final Item CASH_10=registerCash("cash_10",10);
    public static final Item CASH_50=registerCash("cash_50",50);
    public static final Item CASH_100=registerCash("cash_100",100);
    public static final Item CASH_500=registerCash("cash_500",500);
    public static final Block TELECOM_POLE=registerStructureBlock("telecom_pole",5,30,AbstractBlock.Settings.create().mapColor(MapColor.IRON_GRAY).strength(3.0f).noCollision());
    public static final Block CELL_TOWER=registerStructureBlock("cell_tower",10,50,AbstractBlock.Settings.create().mapColor(MapColor.IRON_GRAY).strength(5.0f).noCollision());
    private static Item registerPhone(){Identifier id=Identifier.of(MOD_ID,"smartphone");RegistryKey<Item> key=RegistryKey.of(RegistryKeys.ITEM,id);return Registry.register(Registries.ITEM,id,new SmartphoneItem(new Item.Settings().maxCount(1).registryKey(key)));}
    private static Item registerCash(String name,long value){Identifier id=Identifier.of(MOD_ID,name);RegistryKey<Item> key=RegistryKey.of(RegistryKeys.ITEM,id);return Registry.register(Registries.ITEM,id,new RedeemableCashItem(value,new Item.Settings().registryKey(key)));}
    private static Block registerStructureBlock(String name,int width,int height,AbstractBlock.Settings settings){Identifier id=Identifier.of(MOD_ID,name);RegistryKey<Block> bk=RegistryKey.of(RegistryKeys.BLOCK,id);Block block=new Block(settings.registryKey(bk));Registry.register(Registries.BLOCK,id,block);RegistryKey<Item> ik=RegistryKey.of(RegistryKeys.ITEM,id);Registry.register(Registries.ITEM,id,new TelecomStructureItem(block,new Item.Settings().registryKey(ik),width,height));return block;}
    @Override public void onInitialize(){
        PayloadTypeRegistry.playC2S().register(MessagePayloads.Send.ID,MessagePayloads.Send.CODEC);
        PayloadTypeRegistry.playC2S().register(MessagePayloads.RequestInbox.ID,MessagePayloads.RequestInbox.CODEC);
        PayloadTypeRegistry.playC2S().register(MessagePayloads.AddFriend.ID,MessagePayloads.AddFriend.CODEC);
        PayloadTypeRegistry.playC2S().register(MessagePayloads.FriendAction.ID,MessagePayloads.FriendAction.CODEC);
        PayloadTypeRegistry.playC2S().register(MessagePayloads.RequestContacts.ID,MessagePayloads.RequestContacts.CODEC);
        PayloadTypeRegistry.playS2C().register(MessagePayloads.Sync.ID,MessagePayloads.Sync.CODEC);
        PayloadTypeRegistry.playS2C().register(MessagePayloads.Profile.ID,MessagePayloads.Profile.CODEC);
        PayloadTypeRegistry.playS2C().register(MessagePayloads.FriendRequest.ID,MessagePayloads.FriendRequest.CODEC);
        PayloadTypeRegistry.playS2C().register(MessagePayloads.FriendResult.ID,MessagePayloads.FriendResult.CODEC);
        PayloadTypeRegistry.playS2C().register(MessagePayloads.Contact.ID,MessagePayloads.Contact.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(MessagePayloads.Send.ID,(p,c)->c.server().execute(()->MessageManager.send(c.player(),p.recipient(),p.body())));
        ServerPlayNetworking.registerGlobalReceiver(MessagePayloads.RequestInbox.ID,(p,c)->c.server().execute(()->{MessageManager.sendInbox(c.player());FriendManager.sendPending(c.player());}));
        ServerPlayNetworking.registerGlobalReceiver(MessagePayloads.AddFriend.ID,(p,c)->c.server().execute(()->FriendManager.request(c.player(),p.accountId())));
        ServerPlayNetworking.registerGlobalReceiver(MessagePayloads.FriendAction.ID,(p,c)->c.server().execute(()->FriendManager.action(c.player(),p.accountId(),p.accept())));
        ServerPlayNetworking.registerGlobalReceiver(MessagePayloads.RequestContacts.ID,(p,c)->c.server().execute(()->FriendManager.sendContacts(c.player())));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(e->e.add(SMARTPHONE));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(e->{e.add(CASH_10);e.add(CASH_50);e.add(CASH_100);e.add(CASH_500);e.add(TELECOM_POLE);e.add(CELL_TOWER);});
        ServerLifecycleEvents.SERVER_STARTED.register(s->{WalletManager.load(s);InternetManager.load(s);TelecomNetworkManager.load(s);MessageManager.load(s);FriendManager.load(s);});
        ServerLifecycleEvents.SERVER_STOPPING.register(s->{WalletManager.save();InternetManager.save();TelecomNetworkManager.save();});
        ServerPlayConnectionEvents.JOIN.register((h,sender,server)->{
            WalletManager.ensureAccount(h.player.getUuid());InternetManager.sendStatus(h.player);TelecomNetworkManager.sendStatus(h.player);WalletManager.sendBalance(h.player);WalletManager.save();
            FriendManager.register(h.player);MessageManager.sendInbox(h.player);
        });
        LOGGER.info("TelecomCraft initialized.");
    }
}
