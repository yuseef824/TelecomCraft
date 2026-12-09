package dev.telecomcraft.client;

import dev.telecomcraft.TelecomCraft;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;

public class TelecomCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (!player.getStackInHand(hand).isOf(TelecomCraft.SMARTPHONE)) {
                return ActionResult.PASS;
            }
            if (world.isClient) {
                MinecraftClient.getInstance().setScreen(new PhoneScreen());
            }
            return ActionResult.SUCCESS;
        });
        ClientPlayNetworking.registerGlobalReceiver(dev.telecomcraft.MessagePayloads.Sync.ID, (payload, context) -> context.client().execute(() -> PhoneMessages.add(payload.sender(), payload.body(), payload.timestamp())));
        ClientTickEvents.END_CLIENT_TICK.register(PhoneMedia::tick);
    }
}
