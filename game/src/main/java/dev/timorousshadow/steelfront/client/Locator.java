package dev.timorousshadow.steelfront.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.timorousshadow.steelfront.net.DeskPackets;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.robot.Trade;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public final class Locator {
    static List<Bot> bots = List.of();
    static String followed = "";
    static boolean faction, answered;
    static int lost;
    private static long asked;

    record Bot(String id, String name, int trade, int level, int x, int y, int z, String world, int power, String status, long ago) {
        boolean here() {
            Minecraft mc = Minecraft.getInstance();
            return mc.level != null && mc.level.dimension().location().toString().equals(world);
        }

        int colour() {
            return 0xFF000000 | (trade < 0 ? 0x8A8F99 : Trade.values()[trade].colour);
        }

        String job() {
            return trade < 0 ? "No job" : Trade.values()[trade].title;
        }

        String seen() {
            return ago < 10 ? status : "Last seen " + (ago < 120 ? ago + " s" : ago < 7200 ? ago / 60 + " min" : ago < 172800 ? ago / 3600 + " h" : ago / 86400 + " days") + " ago";
        }

        int far() {
            LocalPlayer p = Minecraft.getInstance().player;
            return (int) Math.hypot(x + 0.5 - p.getX(), z + 0.5 - p.getZ());
        }
    }

    private Locator() {
    }

    public static void take(String json) {
        JsonObject o = JsonParser.parseString(json).getAsJsonObject();
        List<Bot> all = new ArrayList<>();
        for (JsonElement e : o.getAsJsonArray("robots")) {
            JsonObject r = e.getAsJsonObject();
            int trade = r.get("trade").getAsInt();
            all.add(new Bot(r.get("id").getAsString(), r.get("name").getAsString(), trade < Trade.values().length ? trade : -1, r.get("level").getAsInt(), r.get("x").getAsInt(), r.get("y").getAsInt(), r.get("z").getAsInt(), r.get("world").getAsString(), r.get("power").getAsInt(), r.get("status").getAsString(), r.get("ago").getAsLong()));
        }
        all.sort(Comparator.comparing((Bot b) -> !b.here()).thenComparing(Bot::name).thenComparing(Bot::id));
        bots = all;
        faction = o.get("faction").getAsBoolean();
        lost = o.get("lost").getAsInt();
        answered = true;
        if (bot(followed) == null) {
            followed = "";
        }
    }

    public static void follow(String id) {
        followed = id;
    }

    static Bot bot(String id) {
        return bots.stream().filter(b -> b.id.equals(id)).findFirst().orElse(null);
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            bots = List.of();
            followed = "";
            answered = false;
            return;
        }
        if ((mc.screen instanceof MapScreen || !followed.isEmpty()) && Util.getMillis() - asked > 2000) {
            asked = Util.getMillis();
            Net.toServer(new DeskPackets.Order("robot_fleet", "", "", 0, 0, 0));
        }
    }

    static void draw(GuiGraphics g, LocalPlayer player, float partial, float w, float h) {
        Bot b = bot(followed);
        if (b != null && b.here()) {
            Trail.marker(g, player, partial, new Vec3(b.x + 0.5, b.y + 2.4, b.z + 0.5), b.name, b.colour(), w, h);
        }
    }
}
