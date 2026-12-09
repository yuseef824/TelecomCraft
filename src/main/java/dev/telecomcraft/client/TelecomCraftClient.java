package dev.telecomcraft.client;

import dev.telecomcraft.TelecomCraft;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;

public class TelecomCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient && player.getStackInHand(hand).isOf(TelecomCraft.SMARTPHONE)) {
                MinecraftClient.getInstance().setScreen(new PhoneScreen());
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
}
