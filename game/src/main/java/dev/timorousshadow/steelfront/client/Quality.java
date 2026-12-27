package dev.timorousshadow.steelfront.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.ParticleStatus;

public final class Quality {
    public static final int LOW = 0, MEDIUM = 1, HIGH = 2;
    public static final String[] NAMES = {"Low", "Medium", "High"};

    private Quality() {
    }

    public static int now() {
        return Settings.get().quality;
    }

    public static float pixel() {
        return now() == LOW ? 2.4f : now() == MEDIUM ? 1.1f : 0.6f;
    }

    public static int puffs() {
        return now() == LOW ? 400 : now() == MEDIUM ? 1500 : 6000;
    }

    public static int far(int blocks) {
        return now() == LOW ? blocks / 2 : blocks;
    }

    public static void choose(int quality) {
        Settings s = Settings.get();
        if (quality == s.quality) {
            return;
        }
        Options o = Minecraft.getInstance().options;
        if (quality == LOW) {
            s.before = new HashMap<>(Map.of("render", o.renderDistance().get(), "graphics", o.graphicsMode().get().getId(), "clouds", o.cloudStatus().get().getId(), "particles", o.particles().get().getId(),
                "shadows", o.entityShadows().get() ? 1 : 0, "entities", (int) Math.round(o.entityDistanceScaling().get() * 100), "blend", o.biomeBlendRadius().get(), "smooth", o.ambientOcclusion().get() ? 1 : 0, "shaders", shaders(false) ? 1 : 0));
            apply(o, Map.of("render", Math.min(6, o.renderDistance().get()), "graphics", 0, "clouds", 0, "particles", 1, "shadows", 0, "entities", 50, "blend", 0, "smooth", 0));
        } else if (s.quality == LOW && s.before != null) {
            apply(o, s.before);
            if (s.before.getOrDefault("shaders", 0) == 1) {
                shaders(true);
            }
            s.before = null;
        }
        s.quality = quality;
        Settings.save();
    }

    private static void apply(Options o, Map<String, Integer> v) {
        o.renderDistance().set(v.get("render"));
        o.graphicsMode().set(GraphicsStatus.byId(v.get("graphics")));
        o.cloudStatus().set(java.util.Arrays.stream(CloudStatus.values()).filter(c -> c.getId() == v.get("clouds")).findFirst().orElse(CloudStatus.FANCY));
        o.particles().set(ParticleStatus.byId(v.get("particles")));
        o.entityShadows().set(v.get("shadows") == 1);
        o.entityDistanceScaling().set(v.get("entities") / 100.0);
        o.biomeBlendRadius().set(v.get("blend"));
        o.ambientOcclusion().set(v.get("smooth") == 1);
        o.save();
        if (Minecraft.getInstance().level != null) {
            Minecraft.getInstance().levelRenderer.allChanged();
        }
    }

    private static boolean shaders(boolean on) {
        try {
            Class<?> type = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object config = type.getMethod("getConfig").invoke(type.getMethod("getInstance").invoke(null));
            Class<?> face = Class.forName("net.irisshaders.iris.api.v0.IrisApiConfig");
            boolean was = (boolean) face.getMethod("areShadersEnabled").invoke(config);
            if (was != on) {
                face.getMethod("setShadersEnabledAndApply", boolean.class).invoke(config, on);
            }
            return was;
        } catch (ReflectiveOperationException | LinkageError e) {
            return false;
        }
    }
}
