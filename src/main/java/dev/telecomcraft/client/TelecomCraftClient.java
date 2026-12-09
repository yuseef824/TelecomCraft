package dev.telecomcraft.client;

import dev.telecomcraft.TelecomCraft;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class TelecomCraftClient implements ClientModInitializer {
    private static KeyBinding openPhoneKey;

    @Override
    public void onInitializeClient() {
        openPhoneKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.telecomcraft.open_phone",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openPhoneKey.wasPressed()) {
                if (client.player == null || client.currentScreen != null) continue;
                boolean ownsPhone = client.player.getInventory().contains(new ItemStack(TelecomCraft.SMARTPHONE));
                if (ownsPhone) {
                    client.setScreen(new PhoneScreen());
                } else {
                    client.player.sendMessage(net.minecraft.text.Text.literal("You need a TelecomCraft smartphone in your inventory."), true);
                }
            }
        });
    }
}
