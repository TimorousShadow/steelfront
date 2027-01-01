package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public final class Layout {
    public enum When {
        ALWAYS, FOOT, VEHICLE
    }

    public interface Spot {
        float[] at(float w, float h);
    }

    public record Element(String id, String name, String detail, When when, boolean standard, boolean plain, Spot spot) {
    }

    public static class Item {
        public Boolean shown;
        public int ax = -1, ay = -1;
        public float ox, oy, size = 1, glass = -1;
        public int colour;
        public boolean label = true;
    }

    public static final Map<String, Element> ALL = new LinkedHashMap<>();
    public static final Set<String> DRAWN = new HashSet<>();
    public static final int[] COLOURS = {Theme.WHITE, Theme.RED, 0xFFFF9A3C, Theme.YELLOW, Theme.GREEN, Theme.BLUE, 0xFFB58CFF};
    public static When editing;
    private static Item current;

    static {
        add("map", "Map", "Terrain and faction land", When.FOOT, true, false, (w, h) -> new float[]{6, 6, 108, 135});
        add("hotbar", "Hotbar", "Your nine slots and offhand", When.FOOT, true, false, (w, h) -> new float[]{w / 2 - 107, h - 29, 214, 28});
        add("vitals", "Health and food", "Hearts, armour, food, water and level", When.FOOT, true, false, (w, h) -> new float[]{w / 2 - 106, h - 62, 212, 34});
        add("weapon", "Weapon", "Rounds, spare ammo and fire mode", When.FOOT, true, false, (w, h) -> new float[]{w - 158, h - 72, 150, 64});
        add("armour", "Armour", "What you wear and its wear", When.FOOT, true, false, (w, h) -> new float[]{w / 2 - 240, h - 26, 98, 24});
        add("conditions", "Injuries", "Bleeding, broken leg, painkiller", When.FOOT, true, false, (w, h) -> new float[]{w / 2 - 106, h - 85, 150, 11});
        add("body", "Temperature", "How cold or hot you are", When.FOOT, true, false, (w, h) -> new float[]{w / 2 - 107, h - 52, 214, 9});
        add("look", "Looking at", "Name, tool and live state of what you look at", When.FOOT, true, false, (w, h) -> new float[]{w / 2 - 75, 8 + (strip() ? 23 : 0) + (moved("alert") ? 0 : Alert.used), 150, 42});
        add("quest", "Tutorial", "Your current step", When.FOOT, true, false, (w, h) -> new float[]{w - 146, 165, 138, 67});
        add("events", "Events", "Drops, crashes, storms and outposts", When.FOOT, true, false, (w, h) -> new float[]{w - 146, QuestScreen.active() ? 236 : 165, 138, 79});
        add("notice", "Announcements", "Messages from the staff", When.ALWAYS, true, false, (w, h) -> new float[]{w / 2 - Notice.WIDE / 2, Math.max(moved("alert") ? 64 : Math.max(64, 14 + (strip() ? 23 : 0) + Alert.used + dev.timorousshadow.steelfront.client.god.GodHud.tall), h * 0.2f), Notice.WIDE, Notice.HIGH});
        add("card", "Target card", "The vehicle you look at", When.FOOT, true, false, (w, h) -> new float[]{w - 166, 69, 158, 92});
        add("heading", "Compass", "A compass strip on foot", When.FOOT, false, false, (w, h) -> new float[]{w / 2 - 114, 7, 228, 20});
        add("compass", "Vehicle compass", "With the hull direction", When.VEHICLE, true, false, (w, h) -> new float[]{w / 2 - 114, 5, 228, 35});
        add("engine", "Engine panel", "Speed, fuel and warning lamps", When.VEHICLE, true, false, (w, h) -> new float[]{8, h - 92, 204, 84});
        add("flight", "Flight panel", "Height, throttle and horizon", When.VEHICLE, true, false, (w, h) -> new float[]{8, h - 128, 204, 30});
        add("shells", "Ammunition", "Shells and loading bar", When.VEHICLE, true, false, (w, h) -> new float[]{Math.max(220, w / 2 - 95), h - 62, 190, 55});
        add("crew", "Vehicle view", "Damage plan and crew seats", When.VEHICLE, true, false, (w, h) -> new float[]{w - 172, h - 108, 164, 100});
        add("hints", "Key hints", "Which keys do what", When.VEHICLE, true, false, (w, h) -> new float[]{w - 128, h - 213, 120, 98});
        add("alert", "Top banner", "Strikes and events happening now", When.ALWAYS, true, false, (w, h) -> new float[]{w / 2 - 116, strip() ? riding() ? 43 : 31 : 8, 232, 53});
        add("strike", "Strike details", "When your land is the target", When.ALWAYS, true, false, (w, h) -> riding() ? new float[]{6, 6, 114, 124} : new float[]{w - 122, 163, 114, 124});
        add("feed", "Kill feed", "Who killed whom, and with what", When.ALWAYS, true, false, (w, h) -> new float[]{w - 8 - KillFeed.WIDE, KillFeed.base(h) - KillFeed.TALL, KillFeed.WIDE, KillFeed.TALL});
        add("playing", "Now playing", "Songs you can hear, loudest on top", When.ALWAYS, true, false, NowPlaying::spot);
        add("hits", "Hit report", "What your shot did", When.ALWAYS, true, false, (w, h) -> new float[]{w / 2 - 103, Math.max(strip() ? riding() ? 100 : 88 : 66, 8 + (strip() ? 23 : 0) + Alert.used + dev.timorousshadow.steelfront.client.god.GodHud.tall), 206, 66});
        add("radiation", "Radiation", "Geiger counter and dose", When.ALWAYS, true, false, (w, h) -> new float[]{w - 142, 8, 134, 58});
        add("effects", "Effects", "Active effects and time left", When.ALWAYS, true, false, (w, h) -> new float[]{8, 147, 98, 48});
        add("keys", "Keystrokes", "Movement keys and mouse buttons", When.ALWAYS, false, true, (w, h) -> new float[]{w - 200, h - 184, 66, 70});
        String[][] chips = {{"fps", "FPS", "Frames per second"}, {"ping", "Ping", "Delay to the server"}, {"position", "Position", "Your coordinates"}, {"facing", "Facing", "Direction you look"},
            {"speed", "Speed", "Metres per second"}, {"biome", "Biome", "Where you are"}, {"light", "Light", "Light level at your feet"}, {"time", "Game time", "Time of day in the world"},
            {"day", "Day", "Days since the world began"}, {"clock", "Clock", "Time on your computer"}, {"session", "Session", "Time since you joined"}, {"online", "Online", "Players on the server"},
            {"clicks", "Clicks", "Left and right per second"}, {"memory", "Memory", "Memory the game uses"}, {"durability", "Durability", "Uses left on the held item"}, {"target", "Target", "Block you look at"}};
        for (int i = 0; i < chips.length; i++) {
            int at = i;
            add(chips[i][0], chips[i][1], chips[i][2], When.ALWAYS, false, true, (w, h) -> {
                int above = 0;
                for (int j = 0; j < at; j++) {
                    above += on(chips[j][0]) && !moved(chips[j][0]) ? 1 : 0;
                }
                return new float[]{121, 6 + above * 13.5f, 82, 12};
            });
        }
    }

    private Layout() {
    }

    private static void add(String id, String name, String detail, When when, boolean standard, boolean plain, Spot spot) {
        ALL.put(id, new Element(id, name, detail, when, standard, plain, spot));
    }

    private static boolean strip() {
        String id = riding() ? "compass" : "heading";
        return on(id) && !moved(id);
    }

    public static boolean riding() {
        return editing != null ? editing == When.VEHICLE : VehicleControl.riding() != null;
    }

    public static Item item(String id) {
        return Settings.get().layout.computeIfAbsent(id, i -> new Item());
    }

    public static boolean on(String id) {
        Item i = Settings.get().layout.get(id);
        return i == null || i.shown == null ? ALL.get(id).standard : i.shown;
    }

    public static boolean moved(String id) {
        Item i = Settings.get().layout.get(id);
        return i != null && i.ax >= 0;
    }

    public static boolean active(Element e) {
        return editing == null || e.when == When.ALWAYS || e.when == editing;
    }

    public static float[] box(String id, float w, float h) {
        Element e = ALL.get(id);
        Item i = item(id);
        float[] b = e.spot.at(w, h);
        float wide = b[2] * i.size;
        float high = b[3] * i.size;
        int ax = i.ax;
        int ay = i.ay;
        float ox = i.ox;
        float oy = i.oy;
        if (ax < 0) {
            ax = third(b[0] + b[2] / 2, w);
            ay = third(b[1] + b[3] / 2, h);
            ox = b[0] + b[2] * ax / 2 - w * ax / 2;
            oy = b[1] + b[3] * ay / 2 - h * ay / 2;
        }
        float x = Mth.clamp(w * ax / 2 + ox - wide * ax / 2, 0, Math.max(0, w - wide));
        float y = Mth.clamp(h * ay / 2 + oy - high * ay / 2, 0, Math.max(0, h - high));
        return new float[]{x, y, wide, high};
    }

    private static int third(float at, float all) {
        return at < all / 3 ? 0 : at > all * 2 / 3 ? 2 : 1;
    }

    public static void move(String id, float x, float y, float w, float h) {
        Item i = item(id);
        float[] b = box(id, w, h);
        x = Mth.clamp(x, 0, Math.max(0, w - b[2]));
        y = Mth.clamp(y, 0, Math.max(0, h - b[3]));
        i.ax = third(x + b[2] / 2, w);
        i.ay = third(y + b[3] / 2, h);
        i.ox = x + b[2] * i.ax / 2 - w * i.ax / 2;
        i.oy = y + b[3] * i.ay / 2 - h * i.ay / 2;
    }

    public static float glass() {
        return current != null && current.glass >= 0 ? current.glass : Settings.get().panels;
    }

    public static int colour() {
        return current == null || current.colour == 0 ? Theme.WHITE : current.colour;
    }

    public static boolean label() {
        return current == null || current.label;
    }

    public static void draw(GuiGraphics g, String id, float w, float h, Runnable paint) {
        if (!on(id) || !active(ALL.get(id))) {
            return;
        }
        DRAWN.add(id);
        Item before = current;
        current = item(id);
        float[] from = ALL.get(id).spot.at(w, h);
        float[] to = box(id, w, h);
        float s = current.size;
        float scale = Draw.scale;
        g.flush();
        g.pose().pushPose();
        g.pose().translate(to[0] - from[0] * s, to[1] - from[1] * s, 0);
        g.pose().scale(s, s, 1);
        Draw.scale = scale * s;
        paint.run();
        g.flush();
        g.pose().popPose();
        Draw.scale = scale;
        current = before;
    }

    public static void preset(int which) {
        Set<String> small = Set.of("hotbar", "vitals", "weapon", "conditions", "engine", "flight", "shells", "alert", "notice", "strike", "radiation", "feed");
        Set<String> more = Set.of("fps", "ping", "position", "facing", "biome", "time", "online", "durability", "keys", "heading");
        for (Element e : ALL.values()) {
            item(e.id).shown = which == 0 ? small.contains(e.id) : which == 1 ? e.standard : e.standard || more.contains(e.id);
        }
    }

    public static List<Element> list() {
        return List.copyOf(ALL.values());
    }
}
