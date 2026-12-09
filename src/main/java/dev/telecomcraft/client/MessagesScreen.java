package dev.telecomcraft.client;

import dev.telecomcraft.MessagePayloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class MessagesScreen extends Screen {
    private TextFieldWidget recipient;
    private TextFieldWidget message;
    private String status = "Send to an online player.";
    public MessagesScreen() { super(Text.literal("Phone Messages")); }

    @Override
    protected void init() {
        int left = width / 2 - 142;
        int top = height / 2 - 205;
        recipient = new TextFieldWidget(textRenderer, left + 16, top + 248, 252, 20, Text.literal("Player"));
        recipient.setMaxLength(16);
        recipient.setPlaceholder(Text.literal("Recipient username"));
        message = new TextFieldWidget(textRenderer, left + 16, top + 280, 252, 20, Text.literal("Message"));
        message.setMaxLength(240);
        message.setPlaceholder(Text.literal("Write a message..."));
        addDrawableChild(recipient);
        addDrawableChild(message);
        if (client != null && client.getNetworkHandler() != null) {
            PhoneMessages.clear();
            ClientPlayNetworking.send(new MessagePayloads.RequestInbox("load"));
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xB9000000);
        int x = width / 2 - 150, y = height / 2 - 215;
        ctx.fill(x - 4, y - 4, x + 304, y + 434, 0xFF9A9DA2);
        ctx.fill(x, y, x + 300, y + 430, 0xFF151B20);
        ctx.fill(x + 7, y + 7, x + 293, y + 423, 0xFF242C32);
        ctx.drawText(textRenderer, Text.literal("‹  MESSAGES"), x + 17, y + 22, 0xFFE0C17D, true);
        ctx.drawText(textRenderer, Text.literal("RECENT MESSAGES"), x + 16, y + 52, 0xFFB9C4BE, false);
        ctx.fill(x + 14, y + 72, x + 286, y + 230, 0xFF171E22);
        var entries = PhoneMessages.latest(7);
        int lineY = y + 82;
        for (var entry : entries) {
            String sender = entry.sender().length() > 23 ? entry.sender().substring(0, 23) : entry.sender();
            String body = entry.body().length() > 34 ? entry.body().substring(0, 34) + "…" : entry.body();
            ctx.drawText(textRenderer, Text.literal(sender), x + 22, lineY, 0xFFE0C17D, false);
            ctx.drawText(textRenderer, Text.literal(body), x + 22, lineY + 11, 0xFFE6E8E2, false);
            lineY += 31;
        }
        if (entries.isEmpty()) ctx.drawText(textRenderer, Text.literal("No messages yet."), x + 22, y + 93, 0xFFB8C0BA, false);
        ctx.drawText(textRenderer, Text.literal("TO PLAYER"), x + 16, y + 238, 0xFFB9C4BE, false);
        ctx.drawText(textRenderer, Text.literal("MESSAGE"), x + 16, y + 270, 0xFFB9C4BE, false);
        ctx.drawText(textRenderer, Text.literal(status), x + 16, y + 309, 0xFFB9C4BE, false);
        ctx.fill(x + 80, y + 346, x + 220, y + 376, 0xFFD0AE68);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("SEND"), x + 150, y + 356, 0xFF202522);
        ctx.fill(width / 2 - 22, y + 405, width / 2 + 22, y + 408, 0xFFB6B9B7);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = width / 2 - 150, y = height / 2 - 215;
        if (button == 0 && mouseX >= x + 80 && mouseX <= x + 220 && mouseY >= y + 346 && mouseY <= y + 376) {
            if (client == null || client.getNetworkHandler() == null) {
                status = "Join a multiplayer server first.";
            } else if (recipient.getText().isBlank() || message.getText().isBlank()) {
                status = "Enter a recipient and message.";
            } else {
                ClientPlayNetworking.send(new MessagePayloads.Send(recipient.getText().strip(), message.getText().strip()));
                message.setText("");
                status = "Sending...";
            }
            return true;
        }
        if (button == 0 && mouseX >= x - 3 && mouseX <= x + 92 && mouseY >= y + 12 && mouseY <= y + 44) {
            MinecraftClient.getInstance().setScreen(new PhoneScreen());
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean shouldPause() { return false; }
}