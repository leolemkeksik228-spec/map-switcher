package com.example.mapswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public class MapSwapClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("mapswap");
    private static final Identifier TEXTURE_ID = Identifier.of("mapswap", "custom_map");

    /** The picture to draw on maps, or null to show the real map. */
    private static Identifier activeTexture;
    /** Position in the image list. -1 means the real map. */
    private static int index = -1;

    public static Identifier getActiveTexture() {
        return activeTexture;
    }

    @Override
    public void onInitializeClient() {
        Path folder = FabricLoader.getInstance().getConfigDir().resolve("mapswap");
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            LOGGER.error("Could not create {}", folder, e);
        }

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("mapswap", "main"));
        KeyBinding swapKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mapswap.next", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (swapKey.wasPressed()) {
                next(client, folder);
            }
        });
    }

    /** Cycles: real map, first image, second image, ..., real map. */
    private static void next(MinecraftClient client, Path folder) {
        List<Path> images;
        try (Stream<Path> files = Files.list(folder)) {
            images = files
                    .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png"))
                    .sorted()
                    .toList();
        } catch (IOException e) {
            LOGGER.error("Could not read {}", folder, e);
            show(client, "Map Swap: could not read the image folder");
            return;
        }

        if (images.isEmpty()) {
            reset();
            show(client, "Map Swap: put PNG files in config/mapswap");
            return;
        }

        index++;
        if (index >= images.size()) {
            reset();
            show(client, "Map Swap: original map");
            return;
        }

        Path file = images.get(index);
        String name = file.getFileName().toString();
        try (InputStream in = Files.newInputStream(file)) {
            NativeImage image = NativeImage.read(in);
            client.getTextureManager().registerTexture(TEXTURE_ID,
                    new NativeImageBackedTexture(() -> "mapswap custom map", image));
            activeTexture = TEXTURE_ID;
            show(client, "Map Swap: " + name);
        } catch (IOException e) {
            LOGGER.error("Could not load {}", file, e);
            activeTexture = null;
            show(client, "Map Swap: could not load " + name);
        }
    }

    private static void reset() {
        index = -1;
        activeTexture = null;
    }

    private static void show(MinecraftClient client, String message) {
        if (client.player != null) {
            client.player.sendMessage(Text.literal(message), true);
        }
    }
}
