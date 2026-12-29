package dev.timorousshadow.steelfront.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.util.Mth;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.LoggerFactory;

public class Settings {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Settings current;

    public int quality = 2;
    public String seen;
    public long crash;
    public transient boolean fresh;
    public java.util.Map<String, Integer> before;
    public float size = 1, panels = 0.95f;
    public boolean footHud = true, callouts = true, bubbles = true, gifs = true, items = true, pocketSpeaker = false, gunKeys, shaderKeys;
    public int pocketVolume = 60, video = 2;
    public java.util.List<Integer> pocketTone = new java.util.ArrayList<>();
    public java.util.List<String> kept = new java.util.ArrayList<>();
    public java.util.Set<String> liked = new java.util.LinkedHashSet<>();
    public java.util.Map<String, Layout.Item> layout = new java.util.HashMap<>();

    private static Path path() {
        return FMLPaths.CONFIGDIR.get().resolve("steelfront-display.json");
    }

    public static Settings get() {
        if (current == null) {
            current = new Settings();
            current.fresh = !Files.exists(path());
            if (!current.fresh) {
                try {
                    Settings read = GSON.fromJson(Files.readString(path()), Settings.class);
                    current = read == null ? current : read;
                } catch (IOException | com.google.gson.JsonParseException e) {
                    LoggerFactory.getLogger("steelfront").warn("Could not read display settings, using defaults", e);
                }
            }
            if (current.layout == null) {
                current.layout = new java.util.HashMap<>();
            }
            if (current.kept == null) {
                current.kept = new java.util.ArrayList<>();
            }
            if (current.liked == null) {
                current.liked = new java.util.LinkedHashSet<>();
            }
            if (current.pocketTone == null || current.pocketTone.contains(null)) {
                current.pocketTone = new java.util.ArrayList<>();
            }
            current.video = Mth.clamp(current.video, 0, 3);
            current.pocketVolume = Mth.clamp(current.pocketVolume, 0, 100);
            current.layout.values().removeIf(java.util.Objects::isNull);
            current.quality = Mth.clamp(current.quality, 0, 2);
            current.size = Mth.clamp(current.size, 0.7f, 1.3f);
            current.panels = Mth.clamp(current.panels, 0.3f, 1);
        }
        return current;
    }

    public static void reset() {
        Quality.choose(Quality.HIGH);
        current = new Settings();
        save();
    }

    public static void save() {
        try {
            Files.writeString(path(), GSON.toJson(get()));
        } catch (IOException e) {
            LoggerFactory.getLogger("steelfront").warn("Could not save display settings", e);
        }
    }
}
