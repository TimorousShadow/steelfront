package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.timorousshadow.steelfront.Steelfront;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

final class Paint {
    private static final Map<String, RenderType> DONE = new HashMap<>();

    private Paint() {
    }

    static void clear() {
        DONE.keySet().forEach(k -> Minecraft.getInstance().getTextureManager().release(place(k)));
        DONE.clear();
    }

    private static ResourceLocation place(String key) {
        return Steelfront.id("paint/" + key);
    }

    static RenderType layer(MeshModel mesh, String id, int rgb) {
        if (rgb < 0) {
            return mesh.layer;
        }
        String key = id + "_" + Integer.toHexString(rgb);
        RenderType known = DONE.get(key);
        if (known != null) {
            return known;
        }
        if (DONE.size() >= 96) {
            return mesh.layer;
        }
        RenderType made = mesh.layer;
        try {
            NativeImage image = source(Steelfront.id("textures/mesh/" + id + ".png"));
            if (image != null) {
                recolour(image, rgb);
                Minecraft.getInstance().getTextureManager().register(place(key), new DynamicTexture(image));
                made = RenderType.entityCutoutNoCull(place(key));
            }
        } catch (IOException e) {
            made = mesh.layer;
        }
        DONE.put(key, made);
        return made;
    }

    private static NativeImage source(ResourceLocation from) throws IOException {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getTextureManager().getTexture(from, null) instanceof DynamicTexture kept && kept.getPixels() != null) {
            NativeImage copy = new NativeImage(kept.getPixels().getWidth(), kept.getPixels().getHeight(), false);
            copy.copyFrom(kept.getPixels());
            return copy;
        }
        var file = mc.getResourceManager().getResource(from);
        if (file.isEmpty()) {
            return null;
        }
        try (InputStream in = file.get().open()) {
            return NativeImage.read(in);
        }
    }

    private static boolean dark(int pattern, int x, int y) {
        return switch (pattern) {
            case 1 -> Math.floorMod(x + y, 16) < 6;
            case 2 -> Math.sin(x * 0.31 + Math.sin(y * 0.23) * 2.1) + Math.sin(y * 0.37 + Math.sin(x * 0.17) * 1.8) > 0.35;
            case 3 -> (x / 6 + y / 6) % 2 == 0;
            case 4 -> Math.floorMod(y, 20) < 5;
            default -> false;
        };
    }

    private static float light(int c) {
        return ((c & 255) + (c >> 8 & 255) + (c >> 16 & 255)) / 3f;
    }

    private static void recolour(NativeImage image, int rgb) {
        Map<Integer, Integer> count = new HashMap<>();
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int c = image.getPixelRGBA(x, y);
                if (c >>> 24 > 127) {
                    count.merge(c & 0xFFFFFF, 1, Integer::sum);
                }
            }
        }
        int base = count.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(0);
        float mean = Math.max(1, light(base));
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int c = image.getPixelRGBA(x, y);
                float at = light(c);
                if (c >>> 24 < 128 || at < mean * 0.6f) {
                    continue;
                }
                float off = 0;
                for (int s = 0; s < 24; s += 8) {
                    off = Math.max(off, Math.abs((c >> s & 255) / at - (base >> s & 255) / mean));
                }
                if (off < 0.09f) {
                    float shade = (dark(rgb >> 24 & 7, x, y) ? 0.5f : 0.82f) * at / mean;
                    int r = Math.min(255, Math.round((12 + (rgb >> 16 & 255) * 0.95f) * shade));
                    int g = Math.min(255, Math.round((12 + (rgb >> 8 & 255) * 0.95f) * shade));
                    int b = Math.min(255, Math.round((12 + (rgb & 255) * 0.95f) * shade));
                    image.setPixelRGBA(x, y, c & 0xFF000000 | b << 16 | g << 8 | r);
                }
            }
        }
    }
}
