package dev.telecomcraft.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class PhoneScreen extends Screen {
    private static final int PHONE_WIDTH = 184;
    private static final int PHONE_HEIGHT = 300;
    private static final String[] APPS = {
            "balance", "internet", "messages", "contacts", "camera", "gallery"
    };
    private String selectedApp = null;

    public PhoneScreen() {
        super(Text.translatable("screen.telecomcraft.phone"));
    }

    private int left() { return this.width / 2 - PHONE_WIDTH / 2; }
    private int top() { return this.height / 2 - PHONE_HEIGHT / 2; }
    private int right() { return left() + PHONE_WIDTH; }
    private int bottom() { return top() + PHONE_HEIGHT; }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.fill(left(), top(), right(), bottom(), 0xFF101827);
        context.fill(left() + 5, top() + 5, right() - 5, bottom() - 5, 0xFF263449);
        context.fill(this.width / 2 - 22, top() + 12, this.width / 2 + 22, top() + 16, 0xFF9CA3AF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("TELECOM"), this.width / 2, top() + 29, 0xFFFFFFFF);

        if (selectedApp == null) {
            renderHome(context, mouseX, mouseY);
        } else {
            renderApp(context);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    private void renderHome(DrawContext context, int mouseX, int mouseY) {
        context.drawCenteredTextWithShadow(textRenderer,
                Text.translatable("screen.telecomcraft.home"), this.width / 2, top() + 51, 0xFF7DD3FC);
        for (int i = 0; i < APPS.length; i++) {
            int col = i % 2;
            int row = i / 2;
            int x1 = left() + 15 + col * 79;
            int y1 = top() + 78 + row * 57;
            int x2 = x1 + 68;
            int y2 = y1 + 45;
            boolean hovered = mouseX >= x1 && mouseX < x2 && mouseY >= y1 && mouseY < y2;
            context.fill(x1, y1, x2, y2, hovered ? 0xFF2563A5 : 0xFF334155);
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.translatable("app.telecomcraft." + APPS[i]), (x1 + x2) / 2, y1 + 17, 0xFFFFFFFF);
        }
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.telecomcraft.close"),
                this.width / 2, bottom() - 22, 0xFFCBD5E1);
    }

    private void renderApp(DrawContext context) {
        context.drawCenteredTextWithShadow(textRenderer,
                Text.translatable("app.telecomcraft." + selectedApp), this.width / 2, top() + 66, 0xFF7DD3FC);
        context.fill(left() + 15, top() + 91, right() - 15, bottom() - 58, 0xFF1E293B);
        Text status = selectedApp.equals("balance")
                ? Text.literal("Use /tc balance to refresh your wallet")
                : Text.translatable("app.telecomcraft." + selectedApp + ".status");
        context.drawCenteredTextWithShadow(textRenderer, status,
                this.width / 2, top() + 139, 0xFFFFFFFF);
        int bx1 = left() + 48;
        int by1 = bottom() - 48;
        int bx2 = right() - 48;
        int by2 = bottom() - 25;
        context.fill(bx1, by1, bx2, by2, 0xFF2563A5);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.telecomcraft.back"),
                this.width / 2, by1 + 7, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return super.mouseClicked(mouseX, mouseY, button);
        if (selectedApp != null) {
            if (mouseX >= left() + 48 && mouseX <= right() - 48
                    && mouseY >= bottom() - 48 && mouseY <= bottom() - 25) {
                selectedApp = null;
                return true;
            }
            return true;
        }
        for (int i = 0; i < APPS.length; i++) {
            int col = i % 2;
            int row = i / 2;
            int x1 = left() + 15 + col * 79;
            int y1 = top() + 78 + row * 57;
            if (mouseX >= x1 && mouseX < x1 + 68 && mouseY >= y1 && mouseY < y1 + 45) {
                selectedApp = APPS[i];
                if (this.client != null && this.client.player != null) {
                    if (selectedApp.equals("balance")) {
                        this.client.player.networkHandler.sendChatCommand("tc balance");
                    } else if (selectedApp.equals("internet")) {
                        this.client.player.networkHandler.sendChatCommand("tc internet status");
                        this.client.player.networkHandler.sendChatCommand("tc network status");
                    }
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
