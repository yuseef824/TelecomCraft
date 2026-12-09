package dev.telecomcraft.client;

import dev.telecomcraft.TelecomCraft;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class TelecomCraftClient implements ClientModInitializer {
    private static KeyBinding openPhone;

    @Override
    public void onInitializeClient() {
        openPhone = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.telecomcraft.open_phone", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P,
                "category.telecomcraft"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openPhone.wasPressed()) {
                if (client.player != null && client.currentScreen == null
                        && client.player.getMainHandStack().isOf(TelecomCraft.SMARTPHONE)) {
                    client.setScreen(new PhoneScreen());
                }
            }
        });
    }
}
