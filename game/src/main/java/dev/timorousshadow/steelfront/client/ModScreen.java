package dev.timorousshadow.steelfront.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;

public class ModScreen extends DeskScreen {
    private String who = "";
    private String sure = "", band = "", mate = "";
    private int asked;

    public ModScreen() {
        super("Moderation", new String[]{"Overview", "Players", "Reports", "Economy", "Factions", "Log"});
    }

    public static ModScreen about(String name) {
        ModScreen screen = new ModScreen();
        screen.tab = 1;
        screen.who = name;
        return screen;
    }

    public static ModScreen demo(int tab) {
        ModScreen screen = new ModScreen();
        screen.tab = tab;
        screen.who = net.minecraft.client.Minecraft.getInstance().getUser().getName();
        screen.band = "KST";
        screen.mate = "Juniper";
        return screen;
    }

    @Override
    public void tick() {
        if (++asked % 100 == 0) {
            ask("modlook", "", "", 0, 0, 0);
        }
    }

    @Override
    protected void page(GuiGraphics g) {
        switch (tab) {
            case 0 -> overview(g);
            case 1 -> players(g);
            case 2 -> reports(g);
            case 3 -> economy(g);
            case 4 -> factions(g);
            default -> log(g);
        }
    }

    private void tile(GuiGraphics g, String name, String value, int ink, float tx, float ty, float tw) {
        Draw.vertical(g, tx, ty, tw, 34, 0xFF24252E, 0xFF17181D);
        Draw.text(g, Face.TEXT, name, tx + 7, ty + 6, 5.8f, 0xFFB9B8C4);
        Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, value, 10, tw - 12), tx + 7, ty + 17, 10, ink);
    }

    private void overview(GuiGraphics g) {
        double tps = data.get("tps").getAsDouble();
        float w = 122;
        JsonArray on = rows("players");
        String[][] tiles = {{"PLAYERS ONLINE", on.size() + " of " + text("slots")}, {"SERVER SPEED", String.format(Locale.ROOT, "%.1f TPS", tps)}, {"TICK TIME", String.format(Locale.ROOT, "%.1f ms", data.get("ms").getAsDouble())}, {"MEMORY", text("memory") + " MB"},
            {"RUNNING FOR", span(whole("uptime") * 1000)}, {"OPEN REPORTS", String.valueOf(rows("reports").size())}, {"BANNED", String.valueOf(rows("bans").size())}, {"LATE LOANS", text("late")},
            {"VEHICLES", text("vehicles")}, {"MACHINES", text("machines")}, {"ENTITIES", text("entities")}, {"LOADED CHUNKS", text("chunks")}};
        for (int i = 0; i < tiles.length; i++) {
            int ink = i == 1 ? tps > 18 ? Theme.GREEN : tps > 14 ? Theme.YELLOW : Theme.RED : i == 5 && !rows("reports").isEmpty() ? Theme.YELLOW : Theme.WHITE;
            tile(g, tiles[i][0], tiles[i][1], ink, x + 20 + i % 4 * (w + 4), y + 34 + i / 4 * 38, w);
        }
        boolean duty = yes("duty");
        boolean hidden = yes("hidden");
        boolean locked = yes("locked");
        long slow = whole("slow");
        button(g, duty ? "Leave staff mode" : "Staff mode", x + 20, y + 152, 122, 20, duty ? STOP : GO, true, () -> ask("modtool", "", "duty", 0, 0, 0));
        button(g, hidden ? "Show me" : "Hide me", x + 146, y + 152, 122, 20, hidden ? STOP : CALM, true, () -> ask("modtool", "", "vanish", 0, 0, 0));
        button(g, locked ? "Open chat" : "Pause chat", x + 272, y + 152, 122, 20, locked ? STOP : PLAIN, true, () -> ask("modtool", "", "lock", 0, 0, 0));
        button(g, slow > 0 ? "Slow mode " + slow + " s" : "Slow mode off", x + 398, y + 152, 122, 20, slow > 0 ? 0xFFB07A18 : PLAIN, true, () -> ask("modtool", "", "slow", slow == 0 ? 5 : slow == 5 ? 15 : slow == 15 ? 30 : 0, 0, 0));
        Theme.divider(g, "Latest staff actions", "", x + 20, y + 182, 500);
        lines(g, "log", y + 198, 5);
    }

    private void lines(GuiGraphics g, String id, float top, int shown) {
        JsonArray all = rows(id);
        int at = from(id, all.size(), shown);
        if (all.isEmpty()) {
            Draw.text(g, Face.TEXT, "Nothing here yet", x + 22, top + 5, 7, Theme.MUTED);
        }
        for (int i = at; i < Math.min(all.size(), at + shown); i++) {
            String line = all.get(i).getAsString();
            int cut = line.indexOf(' ');
            float ry = top + (i - at) * 17;
            well(g, x + 20, ry, 495, 15);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, line.substring(cut + 1), 7, 410), x + 26, ry + 7.5f - Draw.half(Face.BOLD, 7), 7, Theme.WHITE);
            Draw.right(g, Face.TEXT, span(System.currentTimeMillis() - Long.parseLong(line.substring(0, cut))) + " ago", x + 509, ry + 7.5f - Draw.half(Face.TEXT, 6), 6, Theme.MUTED);
        }
        rail(g, x + 518, top, shown * 17 - 2, at, all.size(), shown);
    }

    private void act(GuiGraphics g, String label, String act, float bx, float by, int colour, boolean enabled, boolean careful) {
        boolean ready = !careful || sure.equals(act + who);
        button(g, ready && careful ? "Sure?" : label, bx, by, 72, 18, colour, enabled, () -> {
            if (!ready) {
                sure = act + who;
                return;
            }
            sure = "";
            long minutes = number("minutes");
            ask("mod", who, act + " " + words("why"), act.equals("mute") && minutes == 0 ? 60 : minutes, 0, 0);
        });
    }

    private void players(GuiGraphics g) {
        Map<String, JsonObject> live = new HashMap<>();
        rows("players").forEach(e -> live.put(e.getAsJsonObject().get("name").getAsString(), e.getAsJsonObject()));
        String find = words("find").toLowerCase(Locale.ROOT);
        List<JsonObject> all = new ArrayList<>();
        rows("people").forEach(e -> {
            if (e.getAsJsonObject().get("name").getAsString().toLowerCase(Locale.ROOT).contains(find)) {
                all.add(e.getAsJsonObject());
            }
        });
        all.sort(java.util.Comparator.comparing((JsonObject e) -> !live.containsKey(e.get("name").getAsString())).thenComparing(e -> -e.get("seen").getAsLong()));
        field(g, "find", "Find a player", "Name", x + 20, y + 30, 160, false, 20);
        int at = from("people", all.size(), 12);
        for (int i = at; i < Math.min(all.size(), at + 12); i++) {
            String name = all.get(i).get("name").getAsString();
            float ry = y + 62 + (i - at) * 18;
            boolean on = name.equals(who);
            Draw.rect(g, x + 20, ry, 155, 16, on ? CALM : over(x + 20, ry, 155, 16) ? 0xFF2C2D36 : 0xFF1B1C22);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, name, 7.4f, 126), x + 26, ry + 8 - Draw.half(Face.BOLD, 7.4f), 7.4f, live.containsKey(name) ? Theme.WHITE : Theme.MUTED);
            Draw.disc(g, x + 166, ry + 8, 2.4f, live.containsKey(name) ? 0xFF1EDC6E : 0xFF565564);
            area(x + 20, ry, 155, 16, () -> {
                who = name;
                click(1);
            });
        }
        rail(g, x + 178, y + 62, 214, at, all.size(), 12);
        JsonObject p = all.stream().filter(e -> e.get("name").getAsString().equals(who)).findFirst().orElse(null);
        float rx = x + 196;
        if (p == null) {
            Draw.text(g, Face.TEXT, "Choose a player on the left", rx, y + 40, 7.4f, Theme.MUTED);
            return;
        }
        JsonObject l = live.get(who);
        Draw.text(g, Face.BOLD, who, rx, y + 34, 13, Theme.WHITE);
        long muted = p.get("muted").getAsLong() - System.currentTimeMillis();
        Draw.text(g, Face.TEXT, l == null ? "Last seen " + span(System.currentTimeMillis() - p.get("seen").getAsLong()) + " ago" : l.get("world").getAsString().replace('_', ' ') + " " + l.get("x").getAsInt() + ", " + l.get("y").getAsInt() + ", " + l.get("z").getAsInt() + ". Ping " + l.get("ping").getAsInt() + " ms", rx, y + 51, 6.6f, 0xFFB9B8C4);
        if (muted > 0) {
            Draw.text(g, Face.BOLD, "Muted for " + span(muted), rx + 226, y + 51, 6.6f, Theme.YELLOW);
        }
        if (l != null) {
            tile(g, "HEALTH", l.get("health").getAsString() + " of 20", Theme.WHITE, rx, y + 64, 78);
            tile(g, "PLAYED", span(l.get("played").getAsLong() * 1000), Theme.WHITE, rx + 81, y + 64, 78);
            tile(g, "RANK", Theme.label(l.get("rank").getAsString().toLowerCase(Locale.ROOT)), Theme.WHITE, rx + 162, y + 64, 78);
            String faction = l.get("faction").getAsString();
            tile(g, "FACTION", faction.isEmpty() ? "None" : faction, Theme.WHITE, rx + 243, y + 64, 78);
        }
        field(g, "why", "Reason or message", "Needed to warn, mute, kick, ban or message", rx, y + 104, 240, false, 100);
        field(g, "minutes", "Minutes, 0 = forever", "0", rx + 246, y + 104, 75, true, 6);
        boolean on = l != null;
        boolean high = whole("level") >= 3;
        boolean frozen = on && l.get("frozen").getAsBoolean();
        act(g, "Warn", "warn", rx, y + 138, 0xFFB07A18, true, false);
        act(g, muted > 0 ? "Unmute" : "Mute", muted > 0 ? "unmute" : "mute", rx + 83, y + 138, 0xFFB07A18, true, false);
        act(g, "Kick", "kick", rx + 166, y + 138, STOP, on, true);
        act(g, "Ban", "ban", rx + 249, y + 138, STOP, high, true);
        act(g, frozen ? "Release" : "Freeze", "freeze", rx, y + 160, CALM, on, false);
        act(g, "Message", "message", rx + 83, y + 160, CALM, on, false);
        act(g, "To spawn", "spawn", rx + 166, y + 160, CALM, on, false);
        button(g, "Go to", rx + 249, y + 160, 72, 18, CALM, on, () -> ask("modgo", who, "", 0, 0, 0));
        boolean me = who.equals(minecraft.player.getGameProfile().getName());
        button(g, "Watch", rx, y + 182, 72, 18, 0xFF6B4FC0, on && !me, () -> {
            ask("modtool", who, "watch", 0, 0, 0);
            onClose();
        });
        button(g, "Inventory", rx + 83, y + 182, 72, 18, PLAIN, on && !me, () -> ask("modtool", who, "bag", 0, 0, 0));
        button(g, "Ender chest", rx + 166, y + 182, 155, 18, PLAIN, on && !me, () -> ask("modtool", who, "ender", 0, 0, 0));
        JsonArray warnings = p.getAsJsonArray("warnings");
        Theme.divider(g, "Warnings", String.valueOf(warnings.size()), rx, y + 208, 321);
        for (int i = 0; i < Math.min(3, warnings.size()); i++) {
            float ry = y + 224 + i * 17;
            well(g, rx, ry, 321, 15);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, warnings.get(warnings.size() - 1 - i).getAsString(), 6.8f, 308), rx + 6, ry + 7.5f - Draw.half(Face.TEXT, 6.8f), 6.8f, Theme.WHITE);
        }
        if (warnings.isEmpty()) {
            Draw.text(g, Face.TEXT, "No warnings", rx + 2, y + 228, 7, Theme.MUTED);
        }
    }

    private void reports(GuiGraphics g) {
        JsonArray all = rows("reports");
        Theme.divider(g, "Player reports", String.valueOf(all.size()), x + 20, y + 34, 500);
        int at = from("reports", all.size(), 7);
        if (all.isEmpty()) {
            Draw.text(g, Face.TEXT, "No open reports", x + 22, y + 58, 7.4f, Theme.MUTED);
        }
        for (int i = at; i < Math.min(all.size(), at + 7); i++) {
            JsonObject r = all.get(i).getAsJsonObject();
            float ry = y + 52 + (i - at) * 31;
            well(g, x + 20, ry, 495, 28);
            float ty = ry + 6;
            List<String> wrapped = Draw.wrap(Face.TEXT, r.get("text").getAsString(), 6.8f, 410);
            for (String line : wrapped.subList(0, Math.min(2, wrapped.size()))) {
                Draw.text(g, Face.TEXT, line, x + 27, ty, 6.8f, Theme.WHITE);
                ty += 9.4f;
            }
            button(g, "Close", x + 451, ry + 6, 58, 16, GO, true, () -> ask("mod", "", "dismiss " + r.get("id").getAsString(), 0, 0, 0));
        }
        rail(g, x + 518, y + 52, 214, at, all.size(), 7);
    }

    private void economy(GuiGraphics g) {
        tile(g, "MONEY IN PLAY", cash(whole("supply")), Theme.WHITE, x + 20, y + 34, 90);
        tile(g, "OPEN DEBT", cash(whole("debt")), Theme.YELLOW, x + 114, y + 34, 90);
        Theme.divider(g, "Richest accounts", "", x + 20, y + 78, 184);
        JsonArray rich = rows("rich");
        for (int i = 0; i < Math.min(11, rich.size()); i++) {
            JsonObject r = rich.get(i).getAsJsonObject();
            float ry = y + 94 + i * 16.6f;
            well(g, x + 20, ry, 184, 15);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, r.get("name").getAsString(), 6.8f, 108), x + 26, ry + 7.5f - Draw.half(Face.BOLD, 6.8f), 6.8f, r.get("faction").getAsBoolean() ? Theme.BLUE : Theme.WHITE);
            Draw.right(g, Face.BOLD, cash(r.get("amount").getAsLong()), x + 199, ry + 7.5f - Draw.half(Face.BOLD, 6.8f), 6.8f, Theme.GREEN);
        }
        Theme.divider(g, "Every transaction", "", x + 218, y + 34, 302);
        ledger(g, "ledger", x + 218, y + 52, 302, 11, false);
    }

    private void order(String text) {
        minecraft.player.connection.sendCommand("fadmin " + band + " " + text);
        ask("modlook", "", "", 0, 0, 0);
    }

    private void twice(GuiGraphics g, String name, String text, float bx, float by, float bw, boolean on) {
        boolean ready = sure.equals(band + text);
        button(g, ready ? "Click again" : name, bx, by, bw, 18, STOP, on, () -> {
            if (ready) {
                sure = "";
                order(text);
            } else {
                sure = band + text;
            }
        });
    }

    private void factions(GuiGraphics g) {
        JsonArray all = rows("factions");
        Theme.divider(g, "Factions", String.valueOf(all.size()), x + 20, y + 34, 155);
        int at = from("factions", all.size(), 13);
        JsonObject f = null;
        for (int i = 0; i < all.size(); i++) {
            JsonObject o = all.get(i).getAsJsonObject();
            String tag = o.get("tag").getAsString();
            f = tag.equals(band) ? o : f;
            if (i < at || i >= at + 13) {
                continue;
            }
            float ry = y + 50 + (i - at) * 18;
            Draw.rect(g, x + 20, ry, 155, 16, tag.equals(band) ? CALM : over(x + 20, ry, 155, 16) ? 0xFF2C2D36 : 0xFF1B1C22);
            Theme.label(g, tag, x + 24, ry + 3, 34, Draw.mix(0xFF000000 | o.get("colour").getAsInt(), 0xFF000000, 0.2f), Theme.WHITE);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, o.get("name").getAsString(), 7.2f, 94), x + 64, ry + 8 - Draw.half(Face.BOLD, 7.2f), 7.2f, Theme.WHITE);
            Draw.disc(g, x + 168, ry + 8, 2.4f, o.get("online").getAsInt() > 0 ? 0xFF1EDC6E : 0xFF565564);
            area(x + 20, ry, 155, 16, () -> {
                band = tag;
                mate = "";
                sure = "";
                click(1);
            });
        }
        rail(g, x + 178, y + 50, 232, at, all.size(), 13);
        float rx = x + 196;
        if (f == null) {
            Draw.text(g, Face.TEXT, all.isEmpty() ? "No factions yet" : "Choose a faction on the left", rx, y + 40, 7.4f, Theme.MUTED);
            return;
        }
        boolean high = whole("level") >= 3;
        boolean free = f.get("boundless").getAsBoolean();
        Draw.text(g, Face.BOLD, f.get("name").getAsString(), rx, y + 34, 13, Theme.WHITE);
        tile(g, "LEADER", f.get("leader").getAsString().isEmpty() ? "None" : f.get("leader").getAsString(), Theme.WHITE, rx, y + 54, 78);
        tile(g, "ONLINE", f.get("online").getAsInt() + " of " + f.get("members").getAsInt(), Theme.WHITE, rx + 81, y + 54, 78);
        tile(g, "LAND", f.get("land").getAsInt() + (free ? ", no limit" : ""), Theme.WHITE, rx + 162, y + 54, 78);
        tile(g, "POWER", Math.round(f.get("power").getAsDouble()) + " of " + Math.round(f.get("limit").getAsDouble()), Theme.WHITE, rx + 243, y + 54, 78);
        JsonArray people = f.getAsJsonArray("people");
        Theme.divider(g, "Members", String.valueOf(people.size()), rx, y + 98, 155);
        boolean known = false;
        for (int i = 0; i < Math.min(5, people.size()); i++) {
            JsonObject m = people.get(i).getAsJsonObject();
            String name = m.get("name").getAsString();
            float ry = y + 114 + i * 17;
            known |= name.equals(mate);
            Draw.rect(g, rx, ry, 155, 15, name.equals(mate) ? CALM : over(rx, ry, 155, 15) ? 0xFF2C2D36 : 0xFF1B1C22);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, name, 7, 92), rx + 6, ry + 7.5f - Draw.half(Face.BOLD, 7), 7, Theme.WHITE);
            Draw.right(g, Face.TEXT, Theme.label(m.get("role").getAsString().toLowerCase(Locale.ROOT)), rx + 149, ry + 7.5f - Draw.half(Face.TEXT, 6.4f), 6.4f, 0xFFB9B8C4);
            area(rx, ry, 155, 15, () -> {
                mate = name;
                click(1);
            });
        }
        field(g, "band", "Player, name, tag or number", "Type here", rx + 166, y + 96, 155, false, 24);
        String typed = words("band");
        boolean some = high && !typed.isEmpty();
        boolean one = some && typed.matches("[A-Za-z0-9_]+");
        button(g, "Add player", rx + 166, y + 128, 75, 18, GO, one, () -> order("add " + typed));
        button(g, "Rename", rx + 246, y + 128, 75, 18, CALM, some, () -> order("rename " + typed));
        button(g, "Set tag", rx + 166, y + 150, 75, 18, CALM, one, () -> {
            order("tag " + typed);
            band = typed.toUpperCase(Locale.ROOT);
        });
        button(g, "Set power", rx + 246, y + 150, 75, 18, CALM, some && typed.matches("[0-9]{1,4}"), () -> order("power " + typed));
        button(g, "Make enemy", rx + 166, y + 172, 75, 18, 0xFFB07A18, one, () -> order("relation " + typed + " enemy"));
        button(g, "Make ally", rx + 246, y + 172, 75, 18, 0xFFB07A18, one, () -> order("relation " + typed + " ally"));
        boolean picked = high && known;
        button(g, "Make leader", rx, y + 206, 75, 18, CALM, picked, () -> order("leader " + mate));
        twice(g, "Remove", "kick " + mate, rx + 80, y + 206, 75, picked);
        button(g, "Officer", rx + 166, y + 206, 75, 18, PLAIN, picked, () -> order("role " + mate + " officer"));
        button(g, "Member", rx + 246, y + 206, 75, 18, PLAIN, picked, () -> order("role " + mate + " member"));
        button(g, "Go there", rx, y + 234, 75, 18, CALM, high, () -> order("home"));
        button(g, "Claim here", rx + 80, y + 234, 75, 18, GO, high, () -> order("claim"));
        button(g, "Unclaim here", rx + 166, y + 234, 75, 18, 0xFFB07A18, high, () -> order("unclaim"));
        button(g, free ? "Limit land" : "No land limit", rx + 246, y + 234, 75, 18, PLAIN, high, () -> order("landlimit " + free));
        twice(g, "Free all land", "unclaimall confirm", rx, y + 262, 155, high);
        twice(g, "Delete faction", "delete confirm", rx + 166, y + 262, 155, high);
    }

    private void log(GuiGraphics g) {
        Theme.divider(g, "Staff log", String.valueOf(rows("log").size()), x + 20, y + 34, 500);
        lines(g, "log", y + 52, 13);
    }
}
