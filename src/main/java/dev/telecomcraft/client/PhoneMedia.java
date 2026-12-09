package dev.telecomcraft.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.text.Text;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

public final class PhoneMedia {
    private static int captureDelay = 0;
    private static String lastSaved = "";
    private static final Identifier LATEST_TEXTURE = Identifier.of("telecomcraft", "phone_gallery_latest");
    private static String loadedPhoto = "";
    private static int textureWidth = 0;
    private static int textureHeight = 0;

    private PhoneMedia() {}

    public static void requestPhoto() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;
        captureDelay = 2; // let the phone close and the world render before capture
        client.setScreen(null);
    }

    public static void tick(MinecraftClient client) {
        if (captureDelay <= 0) return;
        captureDelay--;
        if (captureDelay != 0 || client.world == null) return;

        NativeImage image = ScreenshotRecorder.takeScreenshot(client.getFramebuffer());
        try {
            Path folder = getPhotoFolder(client);
            Files.createDirectories(folder);
            String name = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS")) + ".png";
            image.writeTo(folder.resolve(name));
            lastSaved = name;
            client.player.sendMessage(Text.literal("Photo saved: " + name), false);
        } catch (IOException exception) {
            client.player.sendMessage(Text.literal("Could not save photo: " + exception.getMessage()), false);
        } finally {
            image.close();
        }
    }

    public static List<String> getPhotos(MinecraftClient client) {
        Path folder = getPhotoFolder(client);
        if (!Files.isDirectory(folder)) return List.of();
        try (var files = Files.list(folder)) {
            return files.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase().endsWith(".png"))
                    .map(path -> path.getFileName().toString())
                    .sorted(Comparator.reverseOrder())
                    .limit(6)
                    .toList();
        } catch (IOException exception) {
            return List.of();
        }
    }

    public static Identifier getLatestTexture(MinecraftClient client) {
        List<String> photos = getPhotos(client);
        if (photos.isEmpty()) return null;
        String newest = photos.get(0);
        if (newest.equals(loadedPhoto)) return LATEST_TEXTURE;

        Path file = getPhotoFolder(client).resolve(newest);
        try (var input = Files.newInputStream(file)) {
            NativeImage preview = NativeImage.read(input);
            textureWidth = preview.getWidth();
            textureHeight = preview.getHeight();
            client.getTextureManager().destroyTexture(LATEST_TEXTURE);
            client.getTextureManager().registerTexture(LATEST_TEXTURE, new NativeImageBackedTexture(preview));
            loadedPhoto = newest;
            return LATEST_TEXTURE;
        } catch (IOException exception) {
            return null;
        }
    }

    public static int getTextureWidth() { return textureWidth; }
    public static int getTextureHeight() { return textureHeight; }

    public static String getLastSaved() {
        return lastSaved;
    }

    private static Path getPhotoFolder(MinecraftClient client) {
        return client.runDirectory.toPath().resolve("telecomcraft").resolve("photos");
    }
}
