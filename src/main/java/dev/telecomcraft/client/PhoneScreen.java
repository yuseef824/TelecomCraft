package dev.telecomcraft.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class PhoneScreen extends Screen {
    private static final int W = 270;
    private static final int H = 390;
    private static final String[] APPS = {
            "kc", "internet", "messages", "contacts", "camera", "gallery", "settings"
    };
    private static final String[] ICONS = {"KC", "Wi", "MSG", "CT", "CAM", "IMG", "SET"};
    private static final int[] COLORS = {
            0xFFC9A45C, 0xFF35A78A, 0xFF5579C6, 0xFFB06A9B,
            0xFFD17C50, 0xFF6E9DAD, 0xFF78818F
    };
    private String selectedApp;

    public PhoneScreen() {
        super(Text.translatable("screen.telecomcraft.phone"));
    }

    private int left() { return this.width / 2 - W / 2; }
    private int top() { return this.height / 2 - H / 2; }
    private int right() { return left() + W; }
    private int bottom() { return top() + H; }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x99050910);
        // Phone body and metallic rim
        ctx.fill(left() - 3, top() - 3, right() + 3, bottom() + 3, 0xFFB8B9BC);
        ctx.fill(left(), top(), right(), bottom(), 0xFF090B10);
        ctx.fill(left() + 5, top() + 5, right() - 5, bottom() - 5, 0xFF151A22);
        // Speaker and camera
        ctx.fill(width / 2 - 22, top() + 10, width / 2 + 13, top() + 13, 0xFF59616B);
        ctx.fill(width / 2 + 19, top() + 9, width / 2 + 24, top() + 14, 0xFF263B52);
        // Status bar
        ctx.drawText(textRenderer, Text.literal("09:41"), left() + 17, top() + 22, 0xFFE7E9ED, false);
        ctx.drawText(textRenderer, Text.literal("● 4G  ▮▮▮"), right() - 75, top() + 22, 0xFFE7E9ED, false);
        ctx.drawText(textRenderer, Text.literal("TELECOM"), left() + 17, top() + 43, 0xFFE7E9ED, true);
        ctx.drawText(textRenderer, Text.literal("NETWORK"), right() - 70, top() + 43, 0xFFB9A06A, false);
        ctx.fill(left() + 15, top() + 61, right() - 15, top() + 62, 0xFF343B46);

        if (selectedApp == null) renderHome(ctx, mouseX, mouseY);
        else renderApp(ctx);

        // Home gesture bar
        ctx.fill(width / 2 - 19, bottom() - 15, width / 2 + 19, bottom() - 12, 0xFF777F89);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderHome(DrawContext ctx, int mouseX, int mouseY) {
        ctx.drawText(textRenderer, Text.literal("Good evening"), left() + 18, top() + 76, 0xFFF5F1E9, true);
        ctx.drawText(textRenderer, Text.literal("Your connected life."), left() + 18, top() + 91, 0xFF929BA8, false);

        for (int i = 0; i < APPS.length; i++) {
            int col = i % 3;
            int row = i / 3;
            int x = left() + 16 + col * 78;
            int y = top() + 119 + row * 77;
            boolean hover = mouseX >= x && mouseX < x + 68 && mouseY >= y && mouseY < y + 67;
            ctx.fill(x, y, x + 68, y + 67, hover ? 0xFF303945 : 0xFF222A35);
            ctx.fill(x + 18, y + 7, x + 50, y + 39, COLORS[i]);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(ICONS[i]),
                    x + 34, y + 19, 0xFFFFFFFF);
            ctx.drawCenteredTextWithShadow(textRenderer,
                    Text.translatable("app.telecomcraft." + APPS[i]),
                    x + 34, y + 47, 0xFFE3E6EA);
        }
        ctx.drawText(textRenderer, Text.literal("Tap an app to open"), left() + 18,
                bottom() - 34, 0xFF858E9A, false);
    }

    private void renderApp(DrawContext ctx) {
        ctx.drawText(textRenderer, Text.translatable("app.telecomcraft." + selectedApp),
                left() + 18, top() + 78, 0xFFF4F0E8, true);
        ctx.fill(left() + 15, top() + 101, right() - 15, bottom() - 62, 0xFF202833);

        if (selectedApp.equals("kc")) {
            renderKcCard(ctx);
        } else {
            int color = selectedApp.equals("internet") ? 0xFF4AC5A1 : 0xFFC7A45F;
            ctx.fill(left() + 29, top() + 125, right() - 29, top() + 127, color);
            ctx.drawCenteredTextWithShadow(textRenderer,
                    Text.translatable("app.telecomcraft." + selectedApp + ".status"),
                    width / 2, top() + 166, 0xFFE5E8ED);
            ctx.drawCenteredTextWithShadow(textRenderer,
                    Text.literal("TELECOMCRAFT"),
                    width / 2, top() + 192, 0xFF929BA8);
        }

        int bx = left() + 80;
        int by = bottom() - 51;
        ctx.fill(bx, by, bx + 110, by + 27, 0xFFB89A60);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("BACK"),
                width / 2, by + 9, 0xFF10141A);
    }

    private void renderKcCard(DrawContext ctx) {
        int x = left() + 28;
        int y = top() + 126;
        int w = W - 56;
        int h = 104;
        ctx.fill(x + 2, y + 3, x + w + 2, y + h + 3, 0xFF0A0D12);
        ctx.fill(x, y, x + w, y + h, 0xFF252A31);
        ctx.fill(x, y, x + w, y + 3, 0xFFD6B66E);
        ctx.fill(x + 12, y + 15, x + 34, y + 31, 0xFFD6B66E);
        ctx.fill(x + 15, y + 19, x + 31, y + 27, 0xFF8D7448);
        ctx.drawText(textRenderer, Text.literal("KC"), x + w - 42, y + 13, 0xFFE5C783, true);
        ctx.drawText(textRenderer, Text.literal("BANK CARD"), x + 12, y + 42, 0xFFF0E8D6, true);
        ctx.drawText(textRenderer, Text.literal("••••  ••••  ••••  2048"), x + 12, y + 61, 0xFFC8CDD4, false);
        ctx.drawText(textRenderer, Text.literal("TELECOM WALLET"), x + 12, y + 83, 0xFFB9A06A, false);
        ctx.drawCenteredTextWithShadow(textRenderer,
                Text.literal("KC digital wallet"),
                width / 2, y + h + 18, 0xFFE3E6EA);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return super.mouseClicked(mouseX, mouseY, button);
        if (selectedApp != null) {
            int bx = left() + 80;
            int by = bottom() - 51;
            if (mouseX >= bx && mouseX <= bx + 110 && mouseY >= by && mouseY <= by + 27) {
                selectedApp = null;
                return true;
            }
            return true;
        }
        for (int i = 0; i < APPS.length; i++) {
            int x = left() + 16 + (i % 3) * 78;
            int y = top() + 119 + (i / 3) * 77;
            if (mouseX >= x && mouseX < x + 68 && mouseY >= y && mouseY < y + 67) {
                selectedApp = APPS[i];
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
