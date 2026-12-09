package dev.telecomcraft.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class PhoneScreen extends Screen {
    public PhoneScreen() { super(Text.translatable("screen.telecomcraft.phone")); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        int left = this.width / 2 - 92;
        int top = this.height / 2 - 150;
        int right = this.width / 2 + 92;
        int bottom = this.height / 2 + 150;
        context.fill(left, top, right, bottom, 0xFF111827);
        context.fill(left + 5, top + 5, right - 5, bottom - 5, 0xFF263449);
        context.fill(left + 65, top + 12, right - 65, top + 16, 0xFF9CA3AF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("TELECOM"), this.width / 2, top + 34, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.telecomcraft.balance"), this.width / 2, top + 70, 0xFF7DD3FC);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("$ 0"), this.width / 2, top + 91, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.telecomcraft.internet"), this.width / 2, top + 132, 0xFF7DD3FC);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.telecomcraft.no_subscription"), this.width / 2, top + 154, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.telecomcraft.close"), this.width / 2, bottom - 22, 0xFF9CA3AF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
}
