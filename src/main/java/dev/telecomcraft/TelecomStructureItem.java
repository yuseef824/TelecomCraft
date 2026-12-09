package dev.telecomcraft;

import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Places a complete telecom structure from one inventory item.
 * The structure is a hollow perimeter lattice, not a single oversized block.
 */
public final class TelecomStructureItem extends BlockItem {
    private final Block structureBlock;
    private final int width;
    private final int height;

    public TelecomStructureItem(Block block, Settings settings, int width, int height) {
        super(block, settings);
        this.structureBlock = block;
        this.width = width;
        this.height = height;
    }

    @Override
    public ActionResult place(ItemPlacementContext context) {
        World world = context.getWorld();
        BlockPos origin = context.getBlockPos();
        int min = 0; // build forward from the placed corner block

        // Refuse placement if any part of the footprint is obstructed.
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < width; z++) {
                if (!isPerimeter(x, z)) continue;
                for (int y = 0; y < height; y++) {
                    BlockPos pos = origin.add(min + x, y, min + z);
                    if (!world.getBlockState(pos).isReplaceable()) {
                        return ActionResult.FAIL;
                    }
                }
            }
        }

        ActionResult result = super.place(context);
        if (!result.isAccepted() || world.isClient) return result;

        // One item creates the full hollow lattice structure.
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < width; z++) {
                if (!isPerimeter(x, z)) continue;
                for (int y = 0; y < height; y++) {
                    BlockPos pos = origin.add(min + x, y, min + z);
                    if (pos.equals(origin)) continue; // already placed by BlockItem
                    world.setBlockState(pos, structureBlock.getDefaultState(), Block.NOTIFY_ALL);
                }
            }
        }
        return result;
    }

    private boolean isPerimeter(int x, int z) {
        return x == 0 || z == 0 || x == width - 1 || z == width - 1;
    }
}
