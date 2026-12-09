package dev.telecomcraft;

import net.fabricmc.api.ModInitializer;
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
    public static final Item CASH_10 = registerItem("cash_10", new Item.Settings());
    public static final Item CASH_50 = registerItem("cash_50", new Item.Settings());
    public static final Item CASH_100 = registerItem("cash_100", new Item.Settings());
    public static final Item CASH_500 = registerItem("cash_500", new Item.Settings());

    public static final Block TELECOM_POLE = registerBlock(
            "telecom_pole",
            new Block(AbstractBlock.Settings.create().mapColor(MapColor.IRON_GRAY).strength(3.0f).requiresTool())
    );
    public static final Block CELL_TOWER = registerBlock(
            "cell_tower",
            new Block(AbstractBlock.Settings.create().mapColor(MapColor.IRON_GRAY).strength(5.0f).requiresTool())
    );

    private static Item registerItem(String name, Item.Settings settings) {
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
        LOGGER.info("TelecomCraft initialized: registered phone, banknotes, pole and tower.");
    }
}
