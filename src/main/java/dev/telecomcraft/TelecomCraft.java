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
    public static final String MOD_ID = "telecomcraft";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Item SMARTPHONE = registerPhone();
    public static final Item CASH_10 = registerCash("cash_10", 10);
    public static final Item CASH_50 = registerCash("cash_50", 50);
    public static final Item CASH_100 = registerCash("cash_100", 100);
    public static final Item CASH_500 = registerCash("cash_500", 500);

    public static final Block TELECOM_POLE = registerStructureBlock(
            "telecom_pole", 5, 30,
            AbstractBlock.Settings.create().mapColor(MapColor.IRON_GRAY).strength(3.0f).noCollision()
    );
    public static final Block CELL_TOWER = registerStructureBlock(
            "cell_tower", 10, 50,
            AbstractBlock.Settings.create().mapColor(MapColor.IRON_GRAY).strength(5.0f).noCollision()
    );

    private static Item registerPhone() {
        Identifier id = Identifier.of(MOD_ID, "smartphone");
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, id, new SmartphoneItem(new Item.Settings().maxCount(1).registryKey(key)));
    }

    private static Item registerCash(String name, long value) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, id, new RedeemableCashItem(value, new Item.Settings().registryKey(key)));
    }

    private static Item registerItem(String name, Item.Settings settings) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, id, new Item(settings.registryKey(key)));
    }

    private static Block registerStructureBlock(String name, int width, int height, AbstractBlock.Settings settings) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, id);
        Block block = new Block(settings.registryKey(blockKey));
        Registry.register(Registries.BLOCK, id, block);

        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);
        Registry.register(Registries.ITEM, id,
                new TelecomStructureItem(block, new Item.Settings().registryKey(itemKey), width, height));
        return block;
    }

    private static Block registerBlock(String name, Block block) {
        Identifier id = Identifier.of(MOD_ID, name);
        Registry.register(Registries.BLOCK, id, block);
        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings().registryKey(itemKey)));
        return block;
    }

    private static Block registerBlock(String name, AbstractBlock.Settings settings) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Block> key = RegistryKey.of(RegistryKeys.BLOCK, id);
        Block block = new Block(settings.registryKey(key));
        return registerBlock(name, block);
    }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(MessagePayloads.Send.ID, MessagePayloads.Send.CODEC);
        PayloadTypeRegistry.playC2S().register(MessagePayloads.RequestInbox.ID, MessagePayloads.RequestInbox.CODEC);
        PayloadTypeRegistry.playS2C().register(MessagePayloads.Sync.ID, MessagePayloads.Sync.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(MessagePayloads.Send.ID, (payload, context) -> context.server().execute(() -> MessageManager.send(context.player(), payload.recipient(), payload.body())));
        ServerPlayNetworking.registerGlobalReceiver(MessagePayloads.RequestInbox.ID, (payload, context) -> context.server().execute(() -> MessageManager.sendInbox(context.player())));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(SMARTPHONE));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            entries.add(CASH_10);
            entries.add(CASH_50);
            entries.add(CASH_100);
            entries.add(CASH_500);
            entries.add(TELECOM_POLE);
            entries.add(CELL_TOWER);
        });
        ServerLifecycleEvents.SERVER_STARTED.register(server -> { WalletManager.load(server); InternetManager.load(server); TelecomNetworkManager.load(server); MessageManager.load(server); });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> { WalletManager.save(); InternetManager.save(); TelecomNetworkManager.save(); });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            WalletManager.ensureAccount(handler.player.getUuid());
            InternetManager.sendStatus(handler.player);
            TelecomNetworkManager.sendStatus(handler.player);
            WalletManager.sendBalance(handler.player);
            WalletManager.save();
        });
        LOGGER.info("TelecomCraft initialized: registered phone, wallet banknotes, pole and tower.");
    }
}
