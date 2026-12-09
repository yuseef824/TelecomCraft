package dev.telecomcraft;

import net.fabricmc.api.ModInitializer;\nimport net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;\nimport net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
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
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TelecomCraft implements ModInitializer {
    public static final String MOD_ID = "telecomcraft";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Item SMARTPHONE = registerItem("smartphone", new Item.Settings().maxCount(1));
    public static final Item CASH_10 = registerCash("cash_10", 10);
    public static final Item CASH_50 = registerCash("cash_50", 50);
    public static final Item CASH_100 = registerCash("cash_100", 100);
    public static final Item CASH_500 = registerCash("cash_500", 500);

    public static final Block TELECOM_POLE = registerBlock(
            "telecom_pole",
            AbstractBlock.Settings.create().mapColor(MapColor.IRON_GRAY).strength(3.0f).requiresTool()
    );
    public static final Block CELL_TOWER = registerBlock(
            "cell_tower",
            AbstractBlock.Settings.create().mapColor(MapColor.IRON_GRAY).strength(5.0f).requiresTool()
    );

    private static Item registerCash(String name, long value) {\n        Identifier id = Identifier.of(MOD_ID, name);\n        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);\n        return Registry.register(Registries.ITEM, id, new RedeemableCashItem(value, new Item.Settings().registryKey(key)));\n    }\n\n    private static Item registerItem(String name, Item.Settings settings) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, id, new Item(settings.registryKey(key)));
    }

    private static Block registerBlock(String name, Block block) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, id);
        // The block settings must carry their registry key before the Block is constructed.
        // Callers create the Block below with a keyed settings object in the overload.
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
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(SMARTPHONE));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            entries.add(CASH_10);
            entries.add(CASH_50);
            entries.add(CASH_100);
            entries.add(CASH_500);
            entries.add(TELECOM_POLE);
            entries.add(CELL_TOWER);
        });
        ServerLifecycleEvents.SERVER_STARTED.register(WalletManager::load);\n        ServerLifecycleEvents.SERVER_STOPPING.register(server -> WalletManager.save());\n        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {\n            WalletManager.ensureAccount(handler.player.getUuid());\n            WalletManager.sendBalance(handler.player);\n            WalletManager.save();\n        });\n        LOGGER.info("TelecomCraft initialized: registered phone, wallet banknotes, pole and tower.");
    }
}
