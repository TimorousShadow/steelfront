package dev.timorousshadow.steelfront.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.DevPackets;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.quest.Job;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

public class DevScreen extends DeskScreen {
    private static final String[] KINDS = {"News", "Event", "Warning", "Restart"};
    private static final int[] INKS = {0xFF2F5FA8, 0xFF1E8A4C, 0xFFB07A18, 0xFFE8362A};
    private static int last;
    private String who = "", item = "", vehicle = "", sure = "", sought = null;
    private int kind, asked;
    private List<Item> found = List.of();

    public DevScreen() {
        super("Dev panel", new String[]{"Debug", "Server", "World", "Players", "Items", "Vehicles", "Live ops", "Videos", "Monsters"});
        tab = last;
        typed.put("count", "1");
        typed.put("minutes", "30");
    }

    public static DevScreen demo(int tab) {
        DevScreen screen = new DevScreen();
        screen.tab = tab;
        screen.who = net.minecraft.client.Minecraft.getInstance().getUser().getName();
        screen.item = "steelfront:reactor";
        screen.vehicle = "uh1";
        if (!Specs.VEHICLES.containsKey("uh1")) {
            screen.vehicle = List.copyOf(Specs.VEHICLES.keySet()).get(1);
        }
        return screen;
    }

    @Override
    public void tick() {
        last = tab;
        if (++asked % 40 == 0) {
            ask("devlook", "", "", tab, 0, 0);
        }
    }

    @Override
    protected void page(GuiGraphics g) {
        if (DevPanel.refused) {
            Draw.text(g, Face.TEXT, "Only server operators can use this. In singleplayer, turn cheats on.", x + 20, y + 40, 7.4f, Theme.WHITE);
            return;
        }
        if (tab > 1 && !yes("admin")) {
            Draw.text(g, Face.TEXT, "Only admins can use this page.", x + 20, y + 40, 7.4f, Theme.WHITE);
            return;
        }
        switch (tab) {
            case 0 -> debug(g);
            case 1 -> server(g);
            case 2 -> world(g);
            case 3 -> players(g);
            case 4 -> items(g);
            case 5 -> vehicles(g);
            case 6 -> live(g);
            case 7 -> videos(g);
            default -> monsters(g);
        }
    }

    private void tile(GuiGraphics g, String name, String value, int ink, float tx, float ty, float tw) {
        Draw.vertical(g, tx, ty, tw, 30, 0xFF24252E, 0xFF17181D);
        Draw.text(g, Face.TEXT, name, tx + 7, ty + 5, 5.8f, 0xFFB9B8C4);
        Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, value, 9, tw - 12), tx + 7, ty + 15, 9, ink);
    }

    private void careful(GuiGraphics g, String text, float bx, float by, float bw, boolean enabled, Runnable run) {
        boolean ready = sure.equals(text + who);
        button(g, ready ? "Sure?" : text, bx, by, bw, 18, STOP, enabled, () -> {
            if (ready) {
                sure = "";
                run.run();
            } else {
                sure = text + who;
            }
        });
    }

    private void debug(GuiGraphics g) {
        Theme.divider(g, "Show in the world", DevPanel.ON.size() + " on", x + 20, y + 32, 290);
        DevPanel.Layer[] layers = DevPanel.Layer.values();
        for (int i = 0; i < layers.length; i++) {
            DevPanel.Layer layer = layers[i];
            float ry = y + 47 + i * 26.4f;
            boolean on = DevPanel.ON.contains(layer);
            Theme.box(g, x + 20, ry, 290, 24, over(x + 20, ry, 290, 24) ? 0xFF33323F : Theme.BOX);
            Draw.diamond(g, x + 30, ry + 12, 2.4f, on ? Theme.GREEN : Theme.DIM);
            Draw.text(g, Face.PIXEL, layer.title, x + 38, ry + 5.4f, 7, Theme.WHITE);
            Draw.text(g, Face.TEXT, layer.info, x + 38, ry + 14.6f, 6, Theme.MUTED);
            Theme.label(g, on ? "On" : "Off", x + 270, ry + 6, 32, on ? 0xFF1E8A4C : Theme.FRAME, on ? Theme.WHITE : Theme.MUTED);
            area(x + 20, ry, 290, 24, () -> {
                if (!DevPanel.ON.remove(layer)) {
                    DevPanel.ON.add(layer);
                }
                click(1);
            });
        }
        Theme.divider(g, "Around you", "", x + 324, y + 32, 196);
        if (DevPanel.data != null) {
            List<String[]> rows = DevPanel.rows();
            for (int i = 0; i < rows.size(); i++) {
                Draw.text(g, Face.TEXT, rows.get(i)[0], x + 328, y + 50 + i * 12, 6.8f, 0xFFB9B8C4);
                Draw.right(g, Face.BOLD, rows.get(i)[1], x + 516, y + 50 + i * 12, 6.8f, Theme.WHITE);
            }
        }
        Object[][] acts = {{"Heal me", DevPackets.Order.HEAL}, {"Fill machines nearby", DevPackets.Order.CHARGE}, {"Remove shots", DevPackets.Order.CLEAR_SHOTS}};
        for (int i = 0; i < acts.length; i++) {
            DevPackets.Order order = (DevPackets.Order) acts[i][1];
            button(g, (String) acts[i][0], x + 324, y + 170 + i * 24, 196, 20, PLAIN, true, () -> {
                Net.toServer(new DevPackets.Ask(order));
                if (order == DevPackets.Order.CLEAR_SHOTS) {
                    DevPanel.forget();
                }
            });
        }
        button(g, "Moderation panel", x + 324, y + 242, 196, 20, CALM, true, () -> {
            minecraft.setScreen(new ModScreen());
            ask("modlook", "", "", 0, 0, 0);
        });
    }

    private void server(GuiGraphics g) {
        double tps = data.get("tps").getAsDouble();
        float w = 97;
        String[][] tiles = {{"SPEED", String.format(Locale.ROOT, "%.1f TPS", tps)}, {"TICK TIME", String.format(Locale.ROOT, "%.1f ms", data.get("ms").getAsDouble())}, {"MEMORY", text("memory") + " / " + text("limit") + " MB"},
            {"RUNNING FOR", span(whole("uptime") * 1000)}, {"PLAYERS", rows("players").size() + " of " + text("slots")}, {"ENTITIES", text("entities")}, {"VEHICLES", text("vehicles")}, {"DROPPED ITEMS", text("items")},
            {"MACHINES", text("machines")}, {"CHUNKS", text("chunks")}};
        for (int i = 0; i < tiles.length; i++) {
            tile(g, tiles[i][0], tiles[i][1], i > 1 ? Theme.WHITE : tps > 18 ? Theme.GREEN : tps > 14 ? Theme.YELLOW : Theme.RED, x + 20 + i % 5 * (w + 3.75f), y + 32 + i / 5 * 34, w);
        }
        JsonArray ticks = rows("ticks");
        Theme.divider(g, "Last 5 seconds", "Red line: 50 ms", x + 20, y + 106, 320);
        well(g, x + 20, y + 122, 320, 88);
        float top = 60;
        for (int i = 0; i < ticks.size(); i++) {
            top = Math.max(top, ticks.get(i).getAsFloat() * 1.1f);
        }
        float bar = 316f / Math.max(1, ticks.size());
        for (int i = 0; i < ticks.size(); i++) {
            float ms = ticks.get(i).getAsFloat();
            float high = Math.max(0.8f, 84 * ms / top);
            Draw.rect(g, x + 22 + i * bar, y + 208 - high, bar * 0.8f, high, ms > 50 ? Theme.RED : ms > 35 ? Theme.YELLOW : Theme.GREEN);
        }
        Draw.rect(g, x + 22, y + 208 - 84 * 50 / top, 316, 0.8f, 0xB0F03A28);
        Theme.divider(g, "Most common entities", "", x + 354, y + 106, 166);
        JsonArray most = rows("top");
        for (int i = 0; i < most.size(); i++) {
            JsonObject e = most.get(i).getAsJsonObject();
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, e.get("name").getAsString(), 6.8f, 118), x + 358, y + 124 + i * 13, 6.8f, Theme.WHITE);
            Draw.right(g, Face.BOLD, e.get("count").getAsString(), x + 516, y + 124 + i * 13, 6.8f, Theme.YELLOW);
        }
        boolean admin = yes("admin");
        button(g, "Save", x + 20, y + 222, 62, 18, GO, admin, () -> ask("devsave", "", "", 0, 0, 0));
        careful(g, "Clear items", x + 86, y + 222, 82, admin, () -> ask("devsweep", "", "items", 0, 0, 0));
        careful(g, "Clear mobs", x + 172, y + 222, 80, admin, () -> ask("devsweep", "", "monsters", 0, 0, 0));
        careful(g, "Clear wrecks", x + 256, y + 222, 84, admin, () -> ask("devsweep", "", "wrecks", 0, 0, 0));
    }

    private void world(GuiGraphics g) {
        long time = Math.floorMod(whole("time") + 6000, 24000);
        Theme.divider(g, "Time", String.format(Locale.ROOT, "%02d:%02d", time / 1000, time % 1000 * 60 / 1000), x + 20, y + 32, 243);
        Object[][] times = {{"Morning", 1000}, {"Noon", 6000}, {"Sunset", 12000}, {"Night", 14000}};
        for (int i = 0; i < 4; i++) {
            int at = (int) times[i][1];
            button(g, (String) times[i][0], x + 20 + i * 61.5f, y + 50, 58.5f, 20, CALM, true, () -> ask("devtime", "", "", at, 0, 0));
        }
        Theme.divider(g, "Weather", Theme.label(text("weather")), x + 277, y + 32, 243);
        String[] skies = {"Clear", "Rain", "Thunder"};
        for (int i = 0; i < 3; i++) {
            int at = i;
            button(g, skies[i], x + 277 + i * 82, y + 50, 79, 20, CALM, true, () -> ask("devweather", "", "", at, 0, 0));
        }
        Theme.divider(g, "Rules", "", x + 20, y + 82, 500);
        String[][] rules = {{"keepInventory", "Keep items on death"}, {"mobGriefing", "Mobs change blocks"}, {"doMobSpawning", "Mobs appear"}, {"doDaylightCycle", "Time passes"}, {"doWeatherCycle", "Weather changes"}, {"doFireTick", "Fire spreads"}};
        JsonObject now = data.getAsJsonObject("rules");
        for (int i = 0; i < rules.length; i++) {
            String id = rules[i][0];
            float rx = x + 20 + i % 2 * 253;
            float ry = y + 99 + i / 2 * 27;
            boolean on = now.get(id).getAsBoolean();
            Theme.box(g, rx, ry, 247, 24, over(rx, ry, 247, 24) ? 0xFF33323F : Theme.BOX);
            Draw.text(g, Face.PIXEL, rules[i][1], rx + 9, ry + 12 - Draw.half(Face.PIXEL, 7), 7, Theme.WHITE);
            Theme.label(g, on ? "On" : "Off", rx + 207, ry + 6, 32, on ? 0xFF1E8A4C : Theme.FRAME, on ? Theme.WHITE : Theme.MUTED);
            area(rx, ry, 247, 24, () -> {
                click(1);
                ask("devrule", "", id, 0, 0, 0);
            });
        }
        Theme.divider(g, "Clean up", "", x + 20, y + 190, 500);
        careful(g, "Clear all radiation", x + 20, y + 208, 163, true, () -> ask("devclean", "", "", 0, 0, 0));
        careful(g, "End all events", x + 188.5f, y + 208, 163, true, () -> ask("devstop", "", "", 0, 0, 0));
        button(g, "Save world", x + 357, y + 208, 163, 18, GO, true, () -> ask("devsave", "", "", 0, 0, 0));
    }

    private JsonObject people(GuiGraphics g, float lw, int shown, boolean everyone) {
        JsonArray all = rows("players");
        List<JsonObject> list = new ArrayList<>();
        all.forEach(e -> list.add(e.getAsJsonObject()));
        int extra = everyone ? 1 : 0;
        int at = from("who", list.size() + extra, shown);
        for (int i = at; i < Math.min(list.size() + extra, at + shown); i++) {
            String name = i < extra ? "*" : list.get(i - extra).get("name").getAsString();
            float ry = y + 48 + (i - at) * 18;
            Draw.rect(g, x + 20, ry, lw, 16, name.equals(who) ? CALM : over(x + 20, ry, lw, 16) ? 0xFF2C2D36 : 0xFF1B1C22);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, i < extra ? "Everyone online" : name, 7.2f, lw - 12), x + 26, ry + 8 - Draw.half(Face.BOLD, 7.2f), 7.2f, Theme.WHITE);
            area(x + 20, ry, lw, 16, () -> {
                who = name;
                click(1);
            });
        }
        rail(g, x + 23 + lw, y + 48, shown * 18 - 2, at, list.size() + extra, shown);
        return list.stream().filter(e -> e.get("name").getAsString().equals(who)).findFirst().orElse(null);
    }

    private void players(GuiGraphics g) {
        Theme.divider(g, "Online", String.valueOf(rows("players").size()), x + 20, y + 32, 124);
        JsonObject p = people(g, 119, 12, false);
        float rx = x + 160;
        if (p == null) {
            Draw.text(g, Face.TEXT, "Choose a player on the left", rx, y + 40, 7.4f, Theme.MUTED);
            return;
        }
        Draw.text(g, Face.BOLD, who, rx, y + 33, 12, Theme.WHITE);
        Draw.right(g, Face.TEXT, p.get("mode").getAsString() + " mode, " + p.get("ping").getAsString() + " ms", x + 520, y + 37, 6.6f, Theme.MUTED);
        String[][] tiles = {{"MONEY", cash(p.get("money").getAsLong())}, {"PLAYED", span(p.get("played").getAsLong() * 1000)}, {"KILLS", p.get("kills").getAsString()}, {"DEATHS", p.get("deaths").getAsString()}};
        for (int i = 0; i < 4; i++) {
            tile(g, tiles[i][0], tiles[i][1], Theme.WHITE, rx + i * 90.7f, y + 50, 87.7f);
        }
        List<String[]> stats = new ArrayList<>(List.of(new String[]{"health", "Health"}, new String[]{"food", "Food"}, new String[]{"level", "XP level"}, new String[]{"season", "Season points"}));
        for (Job job : Job.values()) {
            stats.add(new String[]{job.name(), job.label + " XP"});
        }
        Theme.divider(g, "Stats", "Write a value, then press Set", rx, y + 88, 360);
        for (int i = 0; i < Math.min(12, stats.size()); i++) {
            String id = stats.get(i)[0];
            float sx = rx + i % 6 * 60.4f;
            float sy = y + 104 + i / 6 * 50;
            if (!typed.containsKey("s:" + who + id)) {
                typed.put("s:" + who + id, p.get(id).getAsString());
            }
            field(g, "s:" + who + id, stats.get(i)[1], "0", sx, sy, 58, true, 7);
            button(g, "Set", sx, sy + 28, 58, 14, PLAIN, true, () -> ask("devstat", who, id, number("s:" + who + id), 0, 0));
        }
        field(g, "money", "Money", "0", rx, y + 208, 70, true, 9);
        button(g, "Give", rx + 73, y + 216.6f, 36, 17, GO, number("money") > 0, () -> ask("devmoney", who, "", number("money"), 0, 0));
        careful(g, "Take", rx + 112, y + 216.6f, 36, number("money") > 0, () -> ask("devmoney", who, "", -number("money"), 0, 0));
        String[] modes = {"survival", "creative", "spectator"};
        for (int i = 0; i < 3; i++) {
            String mode = modes[i];
            button(g, Theme.label(mode), rx + 154 + i * 69.3f, y + 216.6f, 67.3f, 17, p.get("mode").getAsString().equals(mode) ? GO : CALM, true, () -> ask("devmode", who, mode, 0, 0, 0));
        }
        button(g, "Heal and feed", rx, y + 244, 117, 18, GO, true, () -> ask("devheal", who, "", 0, 0, 0));
        button(g, "Go to", rx + 121.5f, y + 244, 117, 18, CALM, true, () -> ask("modgo", who, "", 0, 0, 0));
        careful(g, "Empty inventory", rx + 243, y + 244, 117, true, () -> ask("devclear", who, "", 0, 0, 0));
    }

    private void search() {
        String find = words("find").toLowerCase(Locale.ROOT);
        if (!find.equals(sought)) {
            sought = find;
            scroll.put("items", 0);
            found = ForgeRegistries.ITEMS.getValues().stream().filter(i -> i != Items.AIR && (new ItemStack(i).getHoverName().getString().toLowerCase(Locale.ROOT).contains(find) || ForgeRegistries.ITEMS.getKey(i).toString().contains(find)))
                .sorted(java.util.Comparator.comparing(i -> !ForgeRegistries.ITEMS.getKey(i).getNamespace().equals("steelfront"))).toList();
        }
    }

    private void items(GuiGraphics g) {
        Theme.divider(g, "Give to", "", x + 20, y + 32, 124);
        people(g, 119, 12, true);
        search();
        float rx = x + 160;
        field(g, "find", "Search all items", "Name or id", rx, y + 30, 236, false, 40);
        Draw.right(g, Face.TEXT, found.size() + " items", rx + 236, y + 30, 5.8f, Theme.MUTED);
        int across = 11;
        int down = 9;
        int lines = (found.size() + across - 1) / across;
        int at = from("items", lines, down);
        for (int i = 0; i < across * down && at * across + i < found.size(); i++) {
            Item each = found.get(at * across + i);
            String id = ForgeRegistries.ITEMS.getKey(each).toString();
            float ix = rx + i % across * 21.2f;
            float iy = y + 62 + i / across * 21.2f;
            boolean over = over(ix, iy, 20, 20);
            Draw.rect(g, ix, iy, 20, 20, id.equals(item) ? CALM : over ? 0xFF3A3B47 : 0xFF1B1C22);
            ItemStack stack = new ItemStack(each);
            Draw.item(g, stack, ix + 2, iy + 2, 16);
            if (over) {
                hovered = stack;
            }
            area(ix, iy, 20, 20, () -> {
                item = id;
                click(1);
            });
        }
        rail(g, rx + 236, y + 62, 190, at, lines, down);
        float bx = x + 408;
        Item picked = item.isEmpty() ? null : ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(item));
        well(g, bx, y + 38.6f, 112, 64);
        if (picked != null) {
            ItemStack stack = new ItemStack(picked);
            Draw.item(g, stack, bx + 42, y + 46, 28);
            Draw.centre(g, Face.BOLD, Draw.clip(Face.BOLD, stack.getHoverName().getString(), 6.8f, 104), bx + 56, y + 82, 6.8f, Theme.WHITE);
            Draw.centre(g, Face.TEXT, Draw.clip(Face.TEXT, item, 5.4f, 104), bx + 56, y + 92, 5.4f, Theme.MUTED);
        } else {
            Draw.centre(g, Face.TEXT, "Pick an item", bx + 56, y + 67, 7, Theme.MUTED);
        }
        field(g, "count", "How many", "1", bx, y + 110, 112, true, 4);
        int[] quick = {1, 16, 64, 640};
        for (int i = 0; i < 4; i++) {
            int n = quick[i];
            button(g, String.valueOf(n), bx + i * 28.5f, y + 141, 26.5f, 15, PLAIN, true, () -> typed.put("count", String.valueOf(n)));
        }
        String name = who.equals("*") ? "everyone" : who.isEmpty() ? "nobody yet" : who;
        Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, "To " + name, 6.8f, 112), bx, y + 166, 6.8f, Theme.WHITE);
        if (who.equals("*")) {
            careful(g, "Give to all", bx, y + 178, 112, picked != null, () -> ask("devgive", who, item, number("count"), 0, 0));
        } else {
            button(g, "Give", bx, y + 178, 112, 20, GO, picked != null && !who.isEmpty(), () -> ask("devgive", who, item, number("count"), 0, 0));
        }
    }

    private void vehicles(GuiGraphics g) {
        List<String> all = List.copyOf(Specs.VEHICLES.keySet());
        Theme.divider(g, "Vehicles and aircraft", String.valueOf(all.size()), x + 20, y + 32, 230);
        int at = from("vehicles", all.size(), 12);
        for (int i = at; i < Math.min(all.size(), at + 12); i++) {
            String id = all.get(i);
            float ry = y + 48 + (i - at) * 18.6f;
            Draw.rect(g, x + 20, ry, 225, 16.6f, id.equals(vehicle) ? CALM : over(x + 20, ry, 225, 16.6f) ? 0xFF2C2D36 : 0xFF1B1C22);
            Draw.text(g, Face.BOLD, Specs.VEHICLES.get(id).name, x + 27, ry + 8.3f - Draw.half(Face.BOLD, 7.2f), 7.2f, Theme.WHITE);
            Draw.right(g, Face.TEXT, Specs.VEHICLES.get(id).type, x + 239, ry + 8.3f - Draw.half(Face.TEXT, 6), 6, Theme.MUTED);
            area(x + 20, ry, 225, 16.6f, () -> {
                vehicle = id;
                click(1);
            });
        }
        rail(g, x + 248, y + 48, 221, at, all.size(), 12);
        float rx = x + 264;
        stage(g, rx, y + 32, 256, 178, 0xFF2F5FA8);
        Specs.Vehicle spec = Specs.VEHICLES.get(vehicle);
        if (spec == null) {
            Draw.centre(g, Face.TEXT, "Pick a vehicle", rx + 128, y + 118, 7.4f, Theme.MUTED);
        } else {
            Draw.window(g, rx, y + 32, 256, 178);
            Draw.vehicle(g, spec.mesh, rx + 128, y + 128, 1.35f * Math.min(1, spec.plan * 1.6f), 18, (net.minecraft.Util.getMillis() / 40f) % 360, 0, 0, 1);
            Draw.unwindow(g);
            Draw.text(g, Face.BOLD, spec.name, rx + 10, y + 40, 9, Theme.WHITE);
            Draw.text(g, Face.TEXT, spec.type + ", " + Math.round(spec.mass) + " t, " + spec.seats.size() + (spec.seats.size() == 1 ? " seat" : " seats"), rx + 10, y + 52, 6.4f, 0xFFB9B8C4);
        }
        button(g, "Place in front of me", rx, y + 218, 256, 22, GO, spec != null, () -> ask("devvehicle", "", vehicle, 0, 0, 0));
        Draw.text(g, Face.TEXT, "It appears 9 blocks ahead, on the ground.", rx, y + 248, 6.6f, Theme.MUTED);
    }

    private void sites(GuiGraphics g, String name, String key, float sy, int ink, String undo) {
        JsonArray all = videos().getAsJsonArray(key);
        Theme.divider(g, name, String.valueOf(all.size()), x + 334, sy, 186);
        int at = from(key, all.size(), 5);
        for (int i = at; i < Math.min(all.size(), at + 5); i++) {
            String site = all.get(i).getAsString();
            float ry = sy + 15 + (i - at) * 16;
            well(g, x + 334, ry, 186, 14.5f);
            Draw.diamond(g, x + 341, ry + 7.2f, 2, ink);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, site, 6.4f, 126), x + 348, ry + 7.2f - Draw.half(Face.TEXT, 6.4f), 6.4f, Theme.WHITE);
            button(g, "Remove", x + 478, ry + 1, 41, 12.5f, PLAIN, true, () -> ask("devvideo", undo, site, 0, 0, 0));
        }
        if (all.isEmpty()) {
            Draw.text(g, Face.TEXT, key.equals("sites") ? "None yet, so links don't work" : "Nothing blocked", x + 336, sy + 19, 6.4f, Theme.MUTED);
        }
    }

    private void monsters(GuiGraphics g) {
        if (!data.has("horror")) {
            return;
        }
        JsonObject all = data.getAsJsonObject("horror");
        JsonArray kinds = all.getAsJsonArray("kinds"), people = rows("players");
        Theme.divider(g, "Send to", who.isEmpty() ? "Pick a player" : who, x + 20, y + 32, 150);
        int at = from("prey", people.size(), 10);
        for (int i = at; i < Math.min(people.size(), at + 10); i++) {
            String name = people.get(i).getAsJsonObject().get("name").getAsString();
            button(g, Draw.clip(Face.PIXEL, name, 8, 138), x + 20, y + 47 + (i - at) * 21, 150, 18, name.equals(who) ? CALM : 0xFF33343F, true, () -> who = name);
        }
        Theme.divider(g, "Monsters", kinds.size() + ", never natural", x + 184, y + 32, 336);
        for (int i = 0; i < Math.min(14, kinds.size()); i++) {
            JsonObject k = kinds.get(i).getAsJsonObject();
            String id = k.get("id").getAsString();
            button(g, Draw.clip(Face.PIXEL, k.get("name").getAsString(), 8, 154), x + 184 + i % 2 * 170, y + 47 + i / 2 * 21, 166, 18, PLAIN, !who.isEmpty(), () -> ask("devhorror", who, id, 0, 0, 0));
        }
        if (kinds.isEmpty()) {
            Draw.text(g, Face.TEXT, "The monster mods are not installed on this server.", x + 186, y + 52, 6.8f, Theme.MUTED);
        }
        long left = all.get("left").getAsLong();
        Theme.divider(g, "Night of terror", left > 0 ? span(left) + " left" : "Off", x + 184, y + 200, 336);
        field(g, "terror", "Minutes", "10", x + 184, y + 214, 60, true, 2);
        int wait = (int) Math.min(10_080, number("wait"));
        field(g, "wait", "Starts in, minutes", "0", x + 252, y + 214, 80, true, 5);
        careful(g, left > 0 ? "Stop it" : wait > 0 ? "Plan it" : "Start", x + 340, y + 222.6f, 86, left > 0 || number("terror") > 0 && !kinds.isEmpty(), () -> ask("devhorror", "", "night", left > 0 ? 0 : number("terror"), 0, left > 0 ? 0 : wait));
        button(g, "Remove all " + all.get("live").getAsInt(), x + 434, y + 222.6f, 86, 18, STOP, all.get("live").getAsInt() > 0, () -> ask("devhorror", "", "clear", 0, 0, 0));
        Draw.text(g, Face.TEXT, "One hunts each survival player outside the safe zone. Each vanishes after 5 minutes.", x + 184, y + 250, 6.2f, Theme.MUTED);
    }

    private JsonObject videos() {
        return data.getAsJsonObject("videos");
    }

    private void videos(GuiGraphics g) {
        if (!data.has("videos") || !videos().has("log")) {
            Draw.text(g, Face.TEXT, "The video service is not answering.", x + 20, y + 40, 7.4f, Theme.WHITE);
            return;
        }
        String q = words("seek").toLowerCase(Locale.ROOT);
        List<JsonObject> log = new java.util.ArrayList<>();
        videos().getAsJsonArray("log").forEach(e -> {
            JsonObject o = e.getAsJsonObject();
            if ((o.get("name").getAsString() + " " + o.get("address").getAsString() + " " + o.get("what").getAsString()).toLowerCase(Locale.ROOT).contains(q)) {
                log.add(o);
            }
        });
        Theme.divider(g, "History", "Kept for 30 days", x + 20, y + 32, 300);
        field(g, "seek", "Search", "Player, video or site", x + 20, y + 45, 300, false, 40);
        int at = from("log", log.size(), 11);
        for (int i = at; i < Math.min(log.size(), at + 11); i++) {
            JsonObject o = log.get(i);
            float ry = y + 76 + (i - at) * 19;
            String what = o.get("what").getAsString(), address = o.get("address").getAsString(), screen = o.get("screen").getAsString();
            boolean link = what.equals("added a link");
            well(g, x + 20, ry, 300, 17.5f);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, o.get("name").getAsString(), 6.2f, 64), x + 25, ry + 5.6f, 6.2f, Theme.YELLOW);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, what + " " + address, 6, link ? 128 : 160), x + 92, ry + (screen.isEmpty() ? 5.8f : 2.6f), 6, Theme.WHITE);
            if (!screen.isEmpty()) {
                Draw.text(g, Face.TEXT, "Screen at " + screen, x + 92, ry + 10, 5, Theme.MUTED);
            }
            if (link) {
                button(g, "Block", x + 226, ry + 2, 34, 13.5f, STOP, true, () -> ask("devvideo", "block", address, 0, 0, 0));
            }
            Draw.right(g, Face.TEXT, span(Math.max(1000, System.currentTimeMillis() - o.get("when").getAsLong() * 1000)) + " ago", x + 316, ry + 5.8f, 5.8f, Theme.MUTED);
        }
        if (log.isEmpty()) {
            Draw.text(g, Face.TEXT, "Nothing here yet", x + 22, y + 82, 6.8f, Theme.MUTED);
        }
        field(g, "site", "Site or page", "example.com", x + 334, y + 28, 186, false, 150);
        button(g, "Approve site", x + 334, y + 58, 91, 17, GO, !words("site").isEmpty(), () -> ask("devvideo", "approve", words("site"), 0, 0, 0));
        button(g, "Block", x + 429, y + 58, 91, 17, STOP, !words("site").isEmpty(), () -> ask("devvideo", "block", words("site"), 0, 0, 0));
        sites(g, "Approved for links", "sites", y + 82, Theme.GREEN, "remove");
        sites(g, "Blocked", "blocked", y + 186, Theme.RED, "unblock");
    }

    private void live(GuiGraphics g) {
        Theme.divider(g, "Announcement", "", x + 20, y + 32, 300);
        for (int i = 0; i < 4; i++) {
            int at = i;
            button(g, KINDS[i], x + 20 + i * 76, y + 47, 72, 15, kind == i ? INKS[i] : 0xFF33343F, true, () -> kind = at);
        }
        field(g, "title", "Title", "Weekend event", x + 20, y + 68, 100, false, 40);
        field(g, "message", "Message", "What is happening?", x + 126, y + 68, 194, false, 118);
        int wait = (int) Math.min(10_080, number("wait"));
        String when = wait > 0 ? " in " + wait + " min" : " now";
        button(g, "Send" + when, x + 20, y + 98, 300, 17, INKS[kind], !words("message").isEmpty(), () -> ask("devsay", "", words("title") + (words("title").isEmpty() ? "" : "|") + words("message"), kind, 0, wait));
        Theme.divider(g, "Start an event", "", x + 20, y + 122, 300);
        String[] events = {"Supply drop", "Crash site", "Storm"};
        for (int i = 0; i < 3; i++) {
            int at = i;
            button(g, events[i], x + 20 + i * 76, y + 138, 72, 18, GO, true, () -> ask("devevent", "", "", at, 0, wait));
        }
        button(g, "Near me", x + 248, y + 138, 72, 18, CALM, true, () -> ask("devevent", "", "", 0, 1, 0));
        Theme.divider(g, "Boosts and gifts for everyone", "", x + 20, y + 164, 300);
        JsonObject boosts = data.getAsJsonObject("boosts");
        String[][] both = {{"xp", "Double job XP"}, {"pay", "Double contract pay"}};
        field(g, "minutes", "Minutes", "30", x + 20, y + 180, 48, true, 4);
        for (int i = 0; i < 2; i++) {
            String id = both[i][0];
            boolean on = boosts.has(id) && boosts.get(id).getAsLong() > 0;
            button(g, on ? "Stop, " + span(boosts.get(id).getAsLong()) + " left" : both[i][1], x + 74 + i * 124.5f, y + 188.6f, 121.5f, 17, on ? STOP : 0xFF6B4FC0, on || number("minutes") > 0, () -> ask("devboost", "", id, on ? 0 : number("minutes"), 0, on ? 0 : wait));
        }
        field(g, "gift", "Money each", "0", x + 20, y + 212, 70, true, 7);
        careful(g, "Send money", x + 94, y + 220.6f, 76, number("gift") > 0, () -> ask("devmoney", "*", "", number("gift"), 0, wait));
        Item picked = item.isEmpty() ? null : ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(item));
        careful(g, "Send item", x + 244, y + 220.6f, 76, picked != null, () -> ask("devgive", "*", item, number("count"), 0, wait));
        well(g, x + 174, y + 220.6f, 66, 17);
        if (picked == null) {
            Draw.centre(g, Face.TEXT, "Pick in Items", x + 207, y + 229 - Draw.half(Face.TEXT, 6), 6, Theme.MUTED);
        } else {
            Draw.item(g, new ItemStack(picked), x + 177, y + 222.6f, 13);
            Draw.text(g, Face.BOLD, "x " + Math.max(1, number("count")), x + 194, y + 229 - Draw.half(Face.BOLD, 6.8f), 6.8f, Theme.WHITE);
        }
        field(g, "wait", "Do it later: minutes from now, 0 = now", "0", x + 20, y + 244, 150, true, 5);
        JsonArray running = rows("live");
        Theme.divider(g, "Running", String.valueOf(running.size()), x + 334, y + 32, 186);
        for (int i = 0; i < Math.min(3, running.size()); i++) {
            JsonObject e = running.get(i).getAsJsonObject();
            float ry = y + 48 + i * 19;
            well(g, x + 334, ry, 186, 17);
            Draw.text(g, Face.BOLD, e.get("kind").getAsString(), x + 340, ry + 8.5f - Draw.half(Face.BOLD, 6.6f), 6.6f, Theme.WHITE);
            Draw.right(g, Face.TEXT, "X " + e.get("x").getAsString() + " Z " + e.get("z").getAsString() + ", " + span(e.get("left").getAsLong()), x + 515, ry + 8.5f - Draw.half(Face.TEXT, 6), 6, Theme.MUTED);
        }
        if (running.isEmpty()) {
            Draw.text(g, Face.TEXT, "No events right now", x + 336, y + 53, 6.8f, Theme.MUTED);
        }
        osiris(g, wait);
        JsonArray plans = rows("plans");
        Theme.divider(g, "Planned", String.valueOf(plans.size()), x + 334, y + 150, 186);
        int at = from("plans", plans.size(), 5);
        for (int i = at; i < Math.min(plans.size(), at + 5); i++) {
            JsonObject e = plans.get(i).getAsJsonObject();
            float ry = y + 166 + (i - at) * 19;
            int index = i;
            String what = switch (e.get("act").getAsString()) {
                case "devgod" -> "Osiris, " + e.get("a").getAsString() + " min";
                case "devhorror" -> "Night of terror, " + e.get("a").getAsString() + " min";
                case "devsay" -> "Say: " + e.get("text").getAsString().replace("|", ", ");
                case "devevent" -> events[Math.floorMod(e.get("a").getAsInt(), 3)];
                case "devboost" -> e.get("text").getAsString().equals("xp") ? "Double job XP" : "Double contract pay";
                case "devmoney" -> cash(e.get("a").getAsLong()) + " each";
                default -> e.get("a").getAsString() + " x " + new ItemStack(ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(e.get("text").getAsString()))).getHoverName().getString();
            };
            well(g, x + 334, ry, 186, 17);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, what, 6.4f, 98), x + 340, ry + 8.5f - Draw.half(Face.BOLD, 6.4f), 6.4f, Theme.WHITE);
            Draw.right(g, Face.TEXT, span(e.get("at").getAsLong() - System.currentTimeMillis()), x + 475, ry + 8.5f - Draw.half(Face.TEXT, 6), 6, Theme.MUTED);
            button(g, "Undo", x + 480, ry + 1.5f, 37, 14, STOP, true, () -> ask("devunplan", "", "", index, 0, 0));
        }
        if (plans.isEmpty()) {
            Draw.text(g, Face.TEXT, "Nothing planned", x + 336, y + 171, 6.8f, Theme.MUTED);
        }
    }

    private void osiris(GuiGraphics g, int wait) {
        if (!data.has("god")) {
            return;
        }
        JsonObject god = data.getAsJsonObject("god");
        String stage = god.get("stage").getAsString();
        long left = god.get("left").getAsLong(), slow = god.get("slow").getAsLong();
        boolean on = !stage.equals("NONE"), counting = stage.equals("SIGNAL") && left > 0;
        String now = switch (stage) {
            case "SIGNAL" -> left > 0 ? span(left) : "Waiting";
            case "AWAKENING" -> "Waking";
            case "FIGHT" -> Math.round(god.get("health").getAsFloat() * 100) + "% left";
            case "WON" -> "Beaten";
            case "LOST" -> "He won";
            default -> slow > 0 ? "Slow " + span(slow) : "Off";
        };
        Theme.divider(g, "Osiris", now, x + 334, y + 108, 186);
        field(g, "signal", "Minutes", "10", x + 334, y + 117, 36, true, 2);
        careful(g, wait > 0 ? "Plan" : "Start", x + 374, y + 125.1f, 44, !on, () -> ask("devgod", "", "start", number("signal") > 0 ? number("signal") : 10, 0, wait));
        button(g, "Skip wait", x + 422, y + 125.1f, 58, 18, CALM, counting, () -> ask("devgod", "", "skip", 0, 0, 0));
        careful(g, "Stop", x + 484, y + 125.1f, 36, on || slow > 0, () -> ask("devgod", "", "stop", 0, 0, 0));
    }
}
