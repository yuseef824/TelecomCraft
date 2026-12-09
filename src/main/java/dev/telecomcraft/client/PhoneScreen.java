package dev.telecomcraft.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class PhoneScreen extends Screen {
    private static final int W = 300;
    private static final int H = 430;
    private static final String[] APPS = {
            "kc", "internet", "messages", "contacts", "camera", "gallery", "settings"
    };
    private static final String[] ICONS = {"KC", "4G", "SMS", "☎", "●", "▧", "⚙"};
    private static final int[] COLORS = {
            0xFFD6B56F, 0xFF328B75, 0xFFB96C58, 0xFF657FA8,
            0xFFB96B50, 0xFF8B789F, 0xFF78827B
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
        ctx.fill(0, 0, width, height, 0xB9000000);
        int l = left(), t = top(), r = right(), b = bottom();
        // Metallic phone frame, dark glass and earpiece.
        ctx.fill(l - 4, t - 4, r + 4, b + 4, 0xFF9A9DA2);
        ctx.fill(l - 2, t - 2, r + 2, b + 2, 0xFF272B30);
        ctx.fill(l, t, r, b, 0xFF11151A);
        ctx.fill(l + 5, t + 5, r - 5, b - 5, 0xFF20262C);
        ctx.fill(width / 2 - 25, t + 9, width / 2 + 13, t + 13, 0xFF626A70);
        ctx.fill(width / 2 + 20, t + 8, width / 2 + 25, t + 14, 0xFF394D51);

        // Status bar.
        ctx.drawText(textRenderer, Text.literal("09:41"), l + 17, t + 19, 0xFFF4F0E7, true);
        ctx.drawText(textRenderer, Text.literal("● 4G  ▮▮▮"), r - 77, t + 19, 0xFFD8DCD8, false);
        ctx.fill(l + 14, t + 39, r - 14, t + 40, 0xFF41494D);

        if (selectedApp == null) renderHome(ctx, mouseX, mouseY);
        else renderApp(ctx);

        // Bottom gesture line.
        ctx.fill(width / 2 - 22, b - 15, width / 2 + 22, b - 12, 0xFFB6B9B7);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderHome(DrawContext ctx, int mouseX, int mouseY) {
        int l = left(), t = top(), r = right();
        ctx.drawText(textRenderer, Text.literal("Good evening"), l + 19, t + 55, 0xFFF2EBDD, true);
        ctx.drawText(textRenderer, Text.literal("TELECOMCRAFT  •  MOBILE"), l + 19, t + 72, 0xFFB9A77F, false);

        // Service overview card.
        int cx = l + 16, cy = t + 96, cw = W - 32;
        ctx.fill(cx + 2, cy + 3, cx + cw + 2, cy + 70 + 3, 0xFF101317);
        ctx.fill(cx, cy, cx + cw, cy + 70, 0xFF343C3B);
        ctx.fill(cx, cy, cx + 4, cy + 70, 0xFFD0AE68);
        ctx.drawText(textRenderer, Text.literal("YOUR CONNECTION"), cx + 15, cy + 12, 0xFFC8C9BE, false);
        ctx.drawText(textRenderer, Text.literal("Mobile network"), cx + 15, cy + 31, 0xFFF2EBDD, true);
        ctx.fill(cx + cw - 48, cy + 25, cx + cw - 16, cy + 45, 0xFF286C58);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("4G"), cx + cw - 32, cy + 31, 0xFFF5F0E4);

        ctx.drawText(textRenderer, Text.literal("APPLICATIONS"), l + 19, t + 180, 0xFFC5B58E, true);
        for (int i = 0; i < APPS.length; i++) {
            int col = i % 3;
            int row = i / 3;
            int x = l + 16 + col * 91;
            int y = t + 201 + row * 76;
            boolean hover = mouseX >= x && mouseX < x + 78 && mouseY >= y && mouseY < y + 68;
            ctx.fill(x, y, x + 78, y + 68, hover ? 0xFF424A4A : 0xFF303739);
            ctx.fill(x + 22, y + 6, x + 56, y + 40, COLORS[i]);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(ICONS[i]),
                    x + 39, y + 17, 0xFF171B1B);
            ctx.drawCenteredTextWithShadow(textRenderer,
                    Text.translatable("app.telecomcraft." + APPS[i]),
                    x + 39, y + 48, 0xFFE9E5D9);
        }
        ctx.drawText(textRenderer, Text.literal("Tap an icon to open"), l + 19,
                bottom() - 35, 0xFF929A96, false);
    }

    private void renderApp(DrawContext ctx) {
        int l = left(), t = top(), r = right();
        ctx.drawText(textRenderer, Text.literal("‹"), l + 17, t + 51, 0xFFD7B875, true);
        ctx.drawText(textRenderer, Text.translatable("app.telecomcraft." + selectedApp),
                l + 43, t + 55, 0xFFF1EBDD, true);
        ctx.fill(l + 15, t + 83, r - 15, bottom() - 62, 0xFF303839);

        switch (selectedApp) {
            case "kc" -> renderKcCard(ctx);
            case "internet" -> renderInfoCard(ctx, "NETWORK STATUS", "Check your tower and subscription", 0xFF3B806B);
            case "messages" -> renderInfoCard(ctx, "YOUR MESSAGES", "No conversations yet", 0xFF9A6658);
            case "contacts" -> renderInfoCard(ctx, "CONTACTS", "Your saved contacts will appear here", 0xFF657FA8);
            case "camera" -> renderCamera(ctx);
            case "gallery" -> renderGallery(ctx);
            case "settings" -> renderInfoCard(ctx, "PHONE SETTINGS", "TelecomCraft mobile device", 0xFF777F76);
            default -> renderInfoCard(ctx, "TELECOMCRAFT", "Mobile services", 0xFF777F76);
        }

        int bx = l + 87, by = bottom() - 52;
        ctx.fill(bx + 1, by + 2, bx + 111, by + 29, 0xFF15191B);
        ctx.fill(bx, by, bx + 110, by + 27, 0xFFD0AE68);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("HOME"),
                width / 2, by + 9, 0xFF242522);
    }

    private void renderCamera(DrawContext ctx) {
        int x = left() + 29, y = top() + 115, w = W - 58;
        ctx.fill(x, y, x + w, y + 120, 0xFF252D2E);
        ctx.fill(x, y, x + w, y + 3, 0xFF9A7152);
        ctx.drawText(textRenderer, Text.literal("WORLD CAMERA"), x + 15, y + 17, 0xFFE3C987, true);
        ctx.drawText(textRenderer, Text.literal("Take a screenshot of your current view."), x + 15, y + 43, 0xFFE0E3DA, false);
        ctx.drawText(textRenderer, Text.literal("Saved in telecomcraft/photos"), x + 15, y + 62, 0xFFB8C0BA, false);
        int bx = width / 2 - 78, by = bottom() - 105;
        ctx.fill(bx + 2, by + 3, bx + 158, by + 33, 0xFF15191B);
        ctx.fill(bx, by, bx + 156, by + 30, 0xFFB98B55);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("TAKE PHOTO"), width / 2, by + 10, 0xFF171B1B);
    }

    private void renderGallery(DrawContext ctx) {
        int x = left() + 29, y = top() + 105, w = W - 58;
        ctx.fill(x, y, x + w, y + 205, 0xFF252D2E);
        ctx.fill(x, y, x + w, y + 3, 0xFF847294);
        var photos = PhoneMedia.getPhotos(MinecraftClient.getInstance());
        ctx.drawText(textRenderer, Text.literal("SAVED PHOTOS"), x + 14, y + 15, 0xFFE3C987, true);
        ctx.drawText(textRenderer, Text.literal(photos.size() + " recent photo(s)"), x + 14, y + 34, 0xFFB8C0BA, false);
        Identifier preview = PhoneMedia.getLatestTexture(MinecraftClient.getInstance());
        if (preview != null) {
            int pw = w - 28, ph = 105;
            ctx.fill(x + 14, y + 53, x + 14 + pw, y + 53 + ph, 0xFF111619);
            ctx.drawTexture(RenderLayer::getGuiTextured, preview, x + 14, y + 53,
                    0, 0, pw, ph, PhoneMedia.getTextureWidth(), PhoneMedia.getTextureHeight());
            if (!photos.isEmpty()) {
                ctx.drawText(textRenderer, Text.literal(photos.get(0)), x + 14, y + 166, 0xFFE0E3DA, false);
            }
        } else {
            ctx.drawText(textRenderer, Text.literal("No photos yet."), x + 14, y + 75, 0xFFE0E3DA, false);
            ctx.drawText(textRenderer, Text.literal("Open Camera and press TAKE PHOTO."), x + 14, y + 94, 0xFFB8C0BA, false);
        }
    }

    private void renderKcCard(DrawContext ctx) {
        int x = left() + 28, y = top() + 111, w = W - 56, h = 126;
        ctx.fill(x + 3, y + 4, x + w + 3, y + h + 4, 0xFF171A1B);
        ctx.fill(x, y, x + w, y + h, 0xFF242C2B);
        ctx.fill(x, y, x + w, y + 4, 0xFFD9BC7A);
        ctx.fill(x, y + h - 4, x + w, y + h, 0xFF8C744B);
        ctx.drawText(textRenderer, Text.literal("KC"), x + 15, y + 14, 0xFFE4C987, true);
        ctx.drawText(textRenderer, Text.literal("BANKING  •  DEBIT"), x + 48, y + 17, 0xFFC5C9C0, false);
        // Chip and contactless mark.
        ctx.fill(x + 16, y + 45, x + 43, y + 65, 0xFFD7C18B);
        ctx.fill(x + 28, y + 45, x + 30, y + 65, 0xFF9A875E);
        ctx.fill(x + 16, y + 54, x + 43, y + 56, 0xFF9A875E);
        ctx.drawText(textRenderer, Text.literal(")))"), x + w - 48, y + 48, 0xFFD9BC7A, true);
        ctx.drawText(textRenderer, Text.literal("••••  ••••  ••••  2048"), x + 15, y + 79, 0xFFF0EEE5, true);
        ctx.drawText(textRenderer, Text.literal("CARD HOLDER"), x + 15, y + 103, 0xFFB7BDB4, false);
        ctx.drawText(textRenderer, Text.literal("TELECOMCRAFT USER"), x + 95, y + 103, 0xFFE6E0CF, false);

        ctx.drawText(textRenderer, Text.literal("KC DIGITAL WALLET"), left() + 32, y + h + 23, 0xFFE4C987, true);
        ctx.drawText(textRenderer, Text.literal("Your in-game bank card"), left() + 32, y + h + 40, 0xFFB8C0BA, false);
    }

    private void renderInfoCard(DrawContext ctx, String heading, String description, int accent) {
        int x = left() + 29, y = top() + 125, w = W - 58;
        ctx.fill(x, y, x + w, y + 116, 0xFF252D2E);
        ctx.fill(x, y, x + w, y + 3, accent);
        ctx.drawText(textRenderer, Text.literal(heading), x + 15, y + 19, 0xFFE3C987, true);
        ctx.fill(x + 15, y + 43, x + w - 15, y + 44, 0xFF495252);
        ctx.drawText(textRenderer, Text.literal(description), x + 15, y + 60, 0xFFE0E3DA, false);
        ctx.drawText(textRenderer, Text.literal("TELECOMCRAFT"), x + 15, y + 91, 0xFF9DA7A0, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return super.mouseClicked(mouseX, mouseY, button);
        if (selectedApp != null) {
            int bx = left() + 87, by = bottom() - 52;
            if (mouseX >= bx && mouseX <= bx + 110 && mouseY >= by && mouseY <= by + 27) {
                selectedApp = null;
                return true;
            }
            if ("camera".equals(selectedApp)) {
                int cx = width / 2 - 78, cy = bottom() - 105;
                if (mouseX >= cx && mouseX <= cx + 156 && mouseY >= cy && mouseY <= cy + 30) {
                    PhoneMedia.requestPhoto();
                    return true;
                }
            }
            return true;
        }
        for (int i = 0; i < APPS.length; i++) {
            int x = left() + 16 + (i % 3) * 91;
            int y = top() + 201 + (i / 3) * 76;
            if (mouseX >= x && mouseX < x + 78 && mouseY >= y && mouseY < y + 68) {
                if ("messages".equals(APPS[i])) MinecraftClient.getInstance().setScreen(new MessagesScreen());
                else if ("contacts".equals(APPS[i])) MinecraftClient.getInstance().setScreen(new ContactsScreen());
                else selectedApp = APPS[i];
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
