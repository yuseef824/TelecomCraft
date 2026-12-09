package dev.telecomcraft;

import net.fabricmc.api.ModInitializer;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.block.Block;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.MapColor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TelecomCraft implements ModInitializer {
    public static final String MOD_ID = "telecomcraft";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Item SMARTPHONE = registerItem("smartphone", new Item(new Item.Settings().maxCount(1)));
    public static final Item CASH_10 = registerItem("cash_10", new Item(new Item.Settings()));
    public static final Item CASH_50 = registerItem("cash_50", new Item(new Item.Settings()));
    public static final Item CASH_100 = registerItem("cash_100", new Item(new Item.Settings()));
    public static final Item CASH_500 = registerItem("cash_500", new Item(new Item.Settings()));

    public static final Block TELECOM_POLE = registerBlock("telecom_pole", new Block(AbstractBlock.Settings.create().mapColor(MapColor.IRON_GRAY).strength(3.0f).requiresTool()));
    public static final Block CELL_TOWER = registerBlock("cell_tower", new Block(AbstractBlock.Settings.create().mapColor(MapColor.IRON_GRAY).strength(5.0f).requiresTool()));

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(MOD_ID, name), item);
    }

    private static Block registerBlock(String name, Block block) {
        Registry.register(Registries.BLOCK, Identifier.of(MOD_ID, name), block);
        Registry.register(Registries.ITEM, Identifier.of(MOD_ID, name), new BlockItem(block, new Item.Settings()));
        return block;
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
