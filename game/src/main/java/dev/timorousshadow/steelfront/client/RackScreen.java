package dev.timorousshadow.steelfront.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.TechPackets;
import dev.timorousshadow.steelfront.net.TechPackets.Break;
import dev.timorousshadow.steelfront.robot.Trade;
import dev.timorousshadow.steelfront.tech.Module;
import dev.timorousshadow.steelfront.world.Blueprint;
import java.util.List;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class RackScreen extends PaperScreen {
    private static final String[] PAGES = {"Overview", "Machines", "Robots", "Orders", "Faction", "Upgrades", "Log"};
    private static final int[] VIEW = {0, 1, 2, 4, 5, 6, 3};
    private static final String[][] AUTO = {{"Save power", "Pauses production under 15% battery, until 40%"}, {"Guard reactors", "Shuts a reactor down at 900 \u00B0C"}, {"Lock out drives", "Throws out unknown drives after 10 minutes"}};
    private static final String[] KINDS = {"All", "Machines", "Power", "Access", "Security"};
    private static final int[] COLOURS = {0xFF4257E8, 0xFFB9851E, 0xFF1E8A4C, 0xFFC23A32};
    private static final int GREY = 0xFF5B5A67, GREEN = 0xFF1E8A4C, PINK = 0xFFFF9C92, LINES = 9, ROWS = 11;
    private final BlockPos rack;
    private CompoundTag data;
    private JsonArray robots = new JsonArray();
    private int page, kind, scroll, age;
    private boolean typing;
    private String draft = "";

    public RackScreen(BlockPos rack) {
        super(Component.literal("Server"), 470, 300);
        this.rack = rack;
        ask(Break.LOOK);
    }

    public void page(int which) {
        page = which;
        scroll = 0;
        typing = false;
        ask(Break.LOOK);
    }

    private void ask(Break act) {
        ask(act, Util.NIL_UUID);
    }

    private void ask(Break act, UUID target) {
        Net.toServer(new TechPackets.Hack(rack, act, target, page));
    }

    public void take(TechPackets.Trace packet) {
        if (packet.at().equals(rack) && packet.tag().getInt("Page") == page) {
            data = packet.tag();
            robots = data.getString("Robots").isEmpty() ? new JsonArray() : JsonParser.parseString(data.getString("Robots")).getAsJsonObject().getAsJsonArray("robots");
            scroll = Mth.clamp(scroll, 0, most());
        }
    }

    private boolean fresh() {
        return data != null && data.getInt("Page") == page;
    }

    private List<CompoundTag> log() {
        return data.getList("Log", Tag.TAG_COMPOUND).stream().map(t -> (CompoundTag) t).filter(t -> kind == 0 || t.getInt("Kind") == kind - 1).toList();
    }

    private List<CompoundTag> machines() {
        return data.getList("List", Tag.TAG_COMPOUND).stream().map(t -> (CompoundTag) t).toList();
    }

    private int most() {
        return !fresh() || page == 0 || page == 4 || page == 6 ? 0 : page == 5 ? Math.max(0, data.getList("People", Tag.TAG_COMPOUND).size() - 8) : Math.max(0, page == 3 ? log().size() - ROWS : page == 1 ? machines().size() - LINES : robots.size() - LINES + 1);
    }

    @Override
    public void tick() {
        if (minecraft.player.distanceToSqr(rack.getCenter()) > 64) {
            onClose();
        } else if (++age % 20 == 0) {
            ask(Break.LOOK);
        }
    }

    static void lines(GuiGraphics g, List<CompoundTag> list, int from, int rows, float x, float y, float w) {
        var clock = java.time.format.DateTimeFormatter.ofPattern("dd/MM HH:mm:ss").withZone(java.time.ZoneId.systemDefault());
        for (int i = 0; i < Math.min(rows, list.size() - from); i++) {
            CompoundTag t = list.get(from + i);
            float ry = y + i * 14;
            int kind = Math.floorMod(t.getInt("Kind"), COLOURS.length);
            if (i % 2 == 0) {
                Draw.rect(g, x, ry, w, 14, 0x12FFFFFF);
            }
            Draw.text(g, Face.TEXT, clock.format(java.time.Instant.ofEpochMilli(t.getLong("When"))), x + 7, ry + 7 - Draw.half(Face.TEXT, 6.4f), 6.4f, Theme.MUTED);
            Draw.diamond(g, x + 82, ry + 7, 2.4f, COLOURS[kind]);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, t.getString("Text"), 6.8f, w - 100), x + 91, ry + 7 - Draw.half(Face.TEXT, 6.8f), 6.8f, kind == 3 ? PINK : Theme.WHITE);
        }
    }

    private void solid(GuiGraphics g, String text, float bx, float by, float w, float h, int colour, boolean on) {
        Theme.solid(g, text, bx, by, w, h, colour, on, over(bx, by, w, h), false);
    }

    private void middle(GuiGraphics g, String text) {
        Draw.centre(g, Face.TEXT, text, x + sheetW / 2, y + 160, 7.4f, Theme.MUTED);
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Theme.title(g, "Server", x + 18, y + 13, 18, Theme.RED);
        for (int i = 0; i < PAGES.length; i++) {
            solid(g, PAGES[i], x + 18 + i * 62.2f, y + 40, 60.8f, 18, page == VIEW[i] ? Theme.RED : GREY, true);
        }
        if (!fresh()) {
            middle(g, "Connecting...");
            return;
        }
        boolean attack = data.getBoolean("Attack"), drive = data.getBoolean("Drive");
        int jam = Math.max(data.getInt("Jam"), data.getInt("Asleep"));
        Theme.tag(g, attack ? "Intruder" : jam > 0 ? "Breached" : drive ? "Unknown drive" : "Secure", x + 28 + Draw.width(Face.TITLE, "Server", 18), y + 18, attack || jam > 0 || drive ? Theme.RED : GREEN, Theme.WHITE);
        switch (page) {
            case 0 -> overview(g);
            case 1 -> production(g);
            case 2 -> crew(g);
            case 4 -> orders(g);
            case 5 -> people(g);
            case 6 -> upgrades(g);
            default -> journal(g);
        }
        int racks = data.getInt("Racks");
        String state = data.getInt("Running") + " of " + data.getInt("Machines") + " machines running. " + racks + (racks == 1 ? " server." : " servers.");
        String told = jam > 0 ? "Breached for " + jam + " more seconds." : drive ? "Someone plugged a drive into your network. Pull it out." : state;
        Draw.text(g, Face.TEXT, told, x + 18, y + 272 - Draw.half(Face.TEXT, 6.8f), 6.8f, jam > 0 || drive ? PINK : Theme.MUTED);
        if (drive && !attack && jam == 0) {
            solid(g, "Pull out drive", x + 334, y + 262, 118, 20, Theme.RED, true);
        } else {
            solid(g, attack ? "Cut connection" : "Purge intruder", x + 334, y + 262, 118, 20, Theme.RED, attack || jam > 0);
        }
    }

    private void overview(GuiGraphics g) {
        int racks = Math.min(4, data.getInt("Racks")), charge = data.getInt("Charge"), cores = data.getInt("Cores"), lines = data.getInt("Lines"), off = data.getInt("Off");
        boolean land = data.getBoolean("Land");
        Theme.header(g, "Your base", land ? data.getBoolean("Saving") ? "Saving power" : "Server level " + data.getInt("Level") : "Not on faction land", x + 18, y + 66, 434);
        String[][] facts = {
            {"Machines", data.getInt("Running") + " of " + data.getInt("Machines") + " running"}, {"Robots", land ? String.valueOf(data.getInt("Bots")) : "None"}, {"Batteries", charge < 0 ? "None" : charge + "%"},
            {"Power made", data.getLong("Made") + " FE/t"}, {"Power used", data.getLong("Used") + " FE/t"}, {"Hottest core", cores == 0 ? "No reactor" : data.getInt("Heat") + " \u00B0C"}};
        for (int i = 0; i < facts.length; i++) {
            fact(g, facts[i][0], facts[i][1], x + 18 + i % 3 * 146, y + 83 + i / 3 * 34, 142, 30);
        }
        Theme.header(g, "What your servers do", racks + " of 4", x + 18, y + 156, 434);
        String[][] work = {{"Link", "Machines and robots need at least one server"}, {"Speed", racks == 0 ? "No bonus" : "Machines run " + racks * 5 + "% faster, more with upgrades"}, {"Firewall", "Level " + racks + ". Each server makes a break-in harder"}};
        for (int i = 0; i < work.length; i++) {
            float ry = y + 173 + i * 17;
            Draw.diamond(g, x + 25, ry + 7, 3, racks > 0 ? GREEN : Theme.RED);
            Draw.text(g, Face.PIXEL, work[i][0], x + 35, ry + 7 - Draw.half(Face.PIXEL, 7), 7, Theme.WHITE);
            Draw.text(g, Face.TEXT, work[i][1], x + 96, ry + 7 - Draw.half(Face.TEXT, 7), 7, Theme.MUTED);
        }
        solid(g, "Stop all production", x + 18, y + 232, 215, 20, GREY, land && lines > off);
        solid(g, "Start all production", x + 237, y + 232, 215, 20, GREEN, land && off > 0);
    }

    private void production(GuiGraphics g) {
        List<CompoundTag> list = machines();
        Theme.header(g, "Machines on your land", span(list.size(), LINES), x + 18, y + 66, 434);
        if (list.isEmpty()) {
            middle(g, "No machines nearby are loaded.");
        }
        for (int i = 0; i < Math.min(LINES, list.size() - scroll); i++) {
            CompoundTag t = list.get(scroll + i);
            BlockPos at = BlockPos.of(t.getLong("At"));
            String id = t.getString("Id");
            MachineEntity.Status status = MachineEntity.Status.values()[Mth.clamp(t.getInt("Status"), 0, MachineEntity.Status.values().length - 1)];
            float ry = y + 82 + i * 19.5f;
            Theme.box(g, x + 18, ry, 434, 18, Theme.BOX);
            if (Industry.BLOCK.containsKey(id)) {
                ItemStack icon = new ItemStack(Industry.BLOCK.get(id).get());
                Draw.item(g, icon, x + 21, ry + 1, 16);
                Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, icon.getHoverName().getString(), 6.6f, 128), x + 43, ry + 9 - Draw.half(Face.PIXEL, 6.6f), 6.6f, Theme.WHITE);
            }
            Draw.text(g, Face.TEXT, at.getX() + ", " + at.getY() + ", " + at.getZ(), x + 178, ry + 9 - Draw.half(Face.TEXT, 6.6f), 6.6f, Theme.MUTED);
            boolean off = t.getBoolean("Off");
            Draw.diamond(g, x + 264, ry + 9, 2.6f, off ? Theme.DIM : MachineScreen.colour(status));
            Draw.text(g, Face.TEXT, off ? "Switched off" : MachineScreen.state(status), x + 272, ry + 9 - Draw.half(Face.TEXT, 6.6f), 6.6f, Theme.WHITE);
            if (t.getBoolean("Switch")) {
                solid(g, off ? "Switch on" : "Switch off", x + 378, ry + 2, 70, 14, off ? GREEN : GREY, true);
            }
        }
    }

    private void crew(GuiGraphics g) {
        Theme.header(g, "Your robots", span(robots.size(), LINES - 1), x + 18, y + 66, 434);
        solid(g, "All wait", x + 18, y + 82, 215, 16, GREY, !robots.isEmpty());
        solid(g, "All work", x + 237, y + 82, 215, 16, GREEN, !robots.isEmpty());
        if (robots.isEmpty()) {
            middle(g, "Your faction has no robots yet.");
        }
        for (int i = 0; i < Math.min(LINES - 1, robots.size() - scroll); i++) {
            JsonObject r = robots.get(scroll + i).getAsJsonObject();
            int job = r.get("trade").getAsInt();
            Trade trade = job < 0 || job >= Trade.values().length ? null : Trade.values()[job];
            float ry = y + 102 + i * 19.5f;
            Theme.box(g, x + 18, ry, 434, 18, Theme.BOX);
            Draw.diamond(g, x + 28, ry + 9, 3, 0xFF000000 | (trade == null ? 0x777777 : trade.colour));
            Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, r.get("name").getAsString(), 6.6f, 92), x + 37, ry + 9 - Draw.half(Face.PIXEL, 6.6f), 6.6f, Theme.WHITE);
            Draw.text(g, Face.TEXT, trade == null ? "No job" : trade.title + " " + r.get("level").getAsInt(), x + 134, ry + 9 - Draw.half(Face.TEXT, 6.6f), 6.6f, Theme.MUTED);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, r.get("status").getAsString(), 6.6f, 158), x + 214, ry + 9 - Draw.half(Face.TEXT, 6.6f), 6.6f, Theme.WHITE);
            solid(g, "Wait / work", x + 378, ry + 2, 70, 14, GREY, true);
        }
    }

    private static ItemStack stack(String item) {
        return new ItemStack(Blueprint.resolve(item));
    }

    private void words(GuiGraphics g, String text, float tx, float cy, float size, int colour) {
        Draw.text(g, Face.TEXT, text, tx, cy - Draw.half(Face.TEXT, size), size, colour);
    }

    private void name(GuiGraphics g, String text, float tx, float cy, float w) {
        Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, text, 6.6f, w), tx, cy - Draw.half(Face.PIXEL, 6.6f), 6.6f, Theme.WHITE);
    }

    private void orders(GuiGraphics g) {
        var list = data.getList("Orders", Tag.TAG_COMPOUND);
        long next = data.getLong("Next");
        Theme.header(g, "Today's orders", "New ones in " + next / 60 + " h " + next % 60 + " min", x + 18, y + 66, 434);
        if (list.isEmpty()) {
            words(g, "Build a machine that makes items, and orders appear here.", x + 18, y + 104, 7, Theme.MUTED);
        }
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            ItemStack icon = stack(t.getString("Item"));
            int need = Math.max(1, t.getInt("Need")), done = t.getInt("Done");
            float cx = x + 18 + i * 146;
            Theme.box(g, cx, y + 82, 142, 54, Theme.BOX);
            Draw.item(g, icon, cx + 6, y + 87, 20);
            name(g, icon.getHoverName().getString(), cx + 32, y + 93, 104);
            words(g, done >= need ? "Paid " + QuestScreen.money(data.getLong("Pay")) : "Pays " + QuestScreen.money(data.getLong("Pay")) + " to the treasury", cx + 32, y + 104, 6, done >= need ? 0xFF4FC07F : Theme.MUTED);
            Draw.rect(g, cx + 6, y + 117, 86, 8, Theme.WELL);
            Draw.rect(g, cx + 6, y + 117, 86f * done / need, 8, done >= need ? GREEN : Theme.RED);
            words(g, done + " / " + need, cx + 97, y + 121, 6.4f, Theme.WHITE);
        }
        Theme.header(g, "Made in 7 days", "Items", x + 18, y + 144, 214);
        int[] week = data.getIntArray("Week");
        int top = Math.max(1, java.util.Arrays.stream(week).max().orElse(1));
        Draw.rect(g, x + 18, y + 160, 214, 94, Theme.WELL);
        var days = java.time.LocalDate.now(java.time.ZoneOffset.UTC);
        for (int i = 0; i < week.length; i++) {
            int ago = week.length - 1 - i;
            float cx = x + 33.3f + i * 30.5f, high = 62f * week[ago] / top;
            Draw.rect(g, cx - 9, y + 240 - Math.max(1, high), 18, Math.max(1, high), ago == 0 ? Theme.RED : GREY);
            Draw.centre(g, Face.TEXT, days.minusDays(ago).getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH), cx, y + 244, 6, Theme.MUTED);
            if (week[ago] > 0) {
                Draw.centre(g, Face.TEXT, week[ago] >= 10000 ? week[ago] / 1000 + "k" : String.valueOf(week[ago]), cx, y + 232 - high, 6, Theme.WHITE);
            }
        }
        Theme.header(g, "Most made today", "", x + 238, y + 144, 214);
        var most = data.getList("Top", Tag.TAG_COMPOUND);
        for (int i = 0; i < most.size(); i++) {
            ItemStack icon = stack(most.getCompound(i).getString("Item"));
            float ry = y + 160 + i * 19;
            Theme.box(g, x + 238, ry, 214, 18, Theme.BOX);
            Draw.item(g, icon, x + 242, ry + 1, 16);
            name(g, icon.getHoverName().getString(), x + 264, ry + 9, 130);
            String count = String.valueOf(most.getCompound(i).getInt("Count"));
            words(g, count, x + 444 - Draw.width(Face.TEXT, count, 6.8f), ry + 9, 6.8f, Theme.WHITE);
        }
        if (most.isEmpty()) {
            words(g, "Nothing made yet today.", x + 238, y + 172, 7, Theme.MUTED);
        }
    }

    private void people(GuiGraphics g) {
        boolean boss = data.getBoolean("Officer");
        String notice = data.getString("Notice");
        Theme.header(g, "Notice", typing ? "Enter to post" : notice.isEmpty() ? boss ? "Click to write" : "" : "By " + data.getString("By"), x + 18, y + 66, 434);
        float w = typing ? 352 : 434;
        Theme.box(g, x + 18, y + 82, w, 18, typing ? 0xFF3A3947 : Theme.BOX);
        String shown = typing ? draft + (age / 6 % 2 == 0 ? "_" : "") : notice.isEmpty() ? "No notice. Members see it here and when they join." : notice;
        while (typing && shown.length() > 1 && Draw.width(Face.TEXT, shown, 7) > w - 14) {
            shown = shown.substring(1);
        }
        words(g, Draw.clip(Face.TEXT, shown, 7, w - 12), x + 25, y + 91, 7, typing || !notice.isEmpty() ? Theme.WHITE : Theme.MUTED);
        if (typing) {
            solid(g, "Post", x + 374, y + 82, 78, 18, GREEN, true);
        }
        var people = data.getList("People", Tag.TAG_COMPOUND);
        long on = people.stream().filter(t -> ((CompoundTag) t).getBoolean("On")).count();
        Theme.header(g, "Members", on + " of " + people.size() + " online", x + 18, y + 106, 214);
        for (int i = 0; i < Math.min(8, people.size() - scroll); i++) {
            CompoundTag t = people.getCompound(scroll + i);
            float ry = y + 122 + i * 16.6f;
            Theme.box(g, x + 18, ry, 214, 15.6f, Theme.BOX);
            Draw.diamond(g, x + 27, ry + 7.8f, 2.8f, t.getBoolean("On") ? 0xFF4FC07F : Theme.DIM);
            name(g, t.getString("Name"), x + 36, ry + 7.8f, 120);
            String role = t.getString("Role").charAt(0) + t.getString("Role").substring(1).toLowerCase(java.util.Locale.ROOT);
            words(g, role, x + 226 - Draw.width(Face.TEXT, role, 6.6f), ry + 7.8f, 6.6f, Theme.MUTED);
        }
        Theme.header(g, "Strangers on your land", "10 minutes", x + 238, y + 106, 214);
        var seen = data.getList("Seen", Tag.TAG_COMPOUND);
        if (!data.getBoolean("Tracer") || seen.isEmpty()) {
            words(g, data.getBoolean("Tracer") ? "Nobody has been here." : "Fit a radio module under Upgrades to see them.", x + 238, y + 133, 6.8f, Theme.MUTED);
        }
        for (int i = 0; data.getBoolean("Tracer") && i < Math.min(6, seen.size()); i++) {
            CompoundTag t = seen.getCompound(i);
            float ry = y + 122 + i * 16.6f;
            int ago = t.getInt("Ago");
            Theme.box(g, x + 238, ry, 214, 15.6f, Theme.BOX);
            Draw.diamond(g, x + 247, ry + 7.8f, 2.8f, ago < 10 ? Theme.RED : 0xFFB9851E);
            name(g, t.getString("Name"), x + 256, ry + 7.8f, 88);
            words(g, t.getInt("X") + ", " + t.getInt("Z"), x + 350, ry + 7.8f, 6.6f, Theme.WHITE);
            String when = ago < 10 ? "Now" : ago < 60 ? ago + " s" : ago / 60 + " min";
            words(g, when, x + 446 - Draw.width(Face.TEXT, when, 6.6f), ry + 7.8f, 6.6f, Theme.MUTED);
        }
        fact(g, "Treasury", QuestScreen.money(data.getLong("Cash")), x + 238, y + 225, 214, 29);
    }

    private boolean fits(int i, int[] have, int used) {
        return have[i] < Module.MOST && used < data.getInt("Level") && minecraft.player.getInventory().countItem(Blueprint.resolve(Module.values()[i].item)) > 0;
    }

    private void upgrades(GuiGraphics g) {
        int level = data.getInt("Level"), xp = data.getInt("Xp");
        int[] have = data.getIntArray("Modules");
        int used = java.util.Arrays.stream(have).sum();
        boolean full = level >= Module.LEVELS, boss = data.getBoolean("Officer");
        Theme.header(g, "Server level " + level, used + " of " + level + " slots used", x + 18, y + 62, 434);
        float part = full ? 1 : (float) (xp - Module.need(level)) / (Module.need(level + 1) - Module.need(level));
        Draw.rect(g, x + 18, y + 79, 434, 6, Theme.WELL);
        Draw.rect(g, x + 18, y + 79, 434 * Mth.clamp(part, 0, 1), 6, Theme.RED);
        words(g, full ? "Highest level reached" : "Machines earn XP when they finish items. " + (Module.need(level + 1) - xp) + " XP to the next slot", x + 18, y + 92, 6.4f, Theme.MUTED);
        for (int i = 0; i < Module.values().length; i++) {
            Module m = Module.values()[i];
            float ry = y + 99 + i * 20;
            Theme.box(g, x + 18, ry, 434, 18, Theme.BOX);
            Draw.item(g, stack(m.item), x + 22, ry + 1, 16);
            name(g, m.label, x + 44, ry + 9, 92);
            words(g, m.text, x + 140, ry + 9, 6.6f, Theme.MUTED);
            for (int j = 0; j < Module.MOST; j++) {
                Draw.diamond(g, x + 358 + j * 10, ry + 9, 3.4f, j < have[i] ? 0xFF4FC07F : Theme.DIM);
            }
            solid(g, "-", x + 392, ry + 2, 28, 14, GREY, have[i] > 0 && boss);
            solid(g, "+", x + 422, ry + 2, 28, 14, GREEN, fits(i, have, used));
        }
        Theme.header(g, "Automation", boss ? "" : "Officers only", x + 18, y + 202, 434);
        for (int i = 0; i < AUTO.length; i++) {
            float ry = y + 219 + i * 14;
            boolean on = (data.getInt("Auto") >> i & 1) == 1;
            name(g, AUTO[i][0], x + 24, ry + 6, 110);
            words(g, AUTO[i][1], x + 140, ry + 6, 6.6f, Theme.MUTED);
            solid(g, on ? "On" : "Off", x + 392, ry, 58, 12, on ? GREEN : GREY, boss);
        }
    }

    private void post() {
        Net.toServer(new TechPackets.Hack(rack, Break.NOTICE, Util.NIL_UUID, page, draft.trim()));
        typing = false;
        draft = "";
        click(0.9f);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (typing && c >= ' ' && c != '\u00A7' && draft.length() < 120) {
            draft += c;
            return true;
        }
        return super.charTyped(c, mods);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (typing) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                typing = false;
                draft = "";
            } else if (key == GLFW.GLFW_KEY_BACKSPACE && !draft.isEmpty()) {
                draft = draft.substring(0, draft.length() - 1);
            } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                post();
            }
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    private void journal(GuiGraphics g) {
        for (int i = 0; i < KINDS.length; i++) {
            solid(g, KINDS[i], x + 18 + i * 87, y + 62, 86, 14, kind == i ? 0xFF3A3947 : GREY, true);
        }
        List<CompoundTag> list = log();
        Theme.header(g, "Live log", span(list.size(), ROWS), x + 18, y + 82, 434);
        Draw.rect(g, x + 18, y + 98, 434, 157, Theme.WELL);
        lines(g, list, scroll, ROWS, x + 18, y + 99, 434);
        if (list.isEmpty()) {
            middle(g, "Nothing recorded yet.");
        }
    }

    private String span(int size, int rows) {
        return size == 0 ? "Empty" : scroll + 1 + " to " + Math.min(size, scroll + rows) + " of " + size;
    }

    private boolean hit(float bx, float by, float w, float h, boolean on, Break act, UUID target) {
        if (!on || !over(bx, by, w, h)) {
            return false;
        }
        ask(act, target);
        click(0.9f);
        return true;
    }

    @Override
    protected boolean press(int button) {
        for (int i = 0; i < PAGES.length; i++) {
            if (over(x + 18 + i * 62.2f, y + 40, 60.8f, 18)) {
                page(VIEW[i]);
                click(1.1f);
                return true;
            }
        }
        if (!fresh()) {
            return false;
        }
        boolean attack = data.getBoolean("Attack"), jam = data.getInt("Jam") > 0 || data.getInt("Asleep") > 0;
        if (hit(x + 334, y + 262, 118, 20, attack || jam || data.getBoolean("Drive"), attack || jam ? Break.PURGE : Break.EJECT, Util.NIL_UUID)) {
            return true;
        }
        if (page == 0) {
            int lines = data.getInt("Lines"), off = data.getInt("Off");
            return hit(x + 18, y + 232, 215, 20, lines > off, Break.LINES_OFF, Util.NIL_UUID) || hit(x + 237, y + 232, 215, 20, off > 0, Break.LINES_ON, Util.NIL_UUID);
        }
        if (page == 1) {
            List<CompoundTag> list = machines();
            for (int i = 0; i < Math.min(LINES, list.size() - scroll); i++) {
                CompoundTag t = list.get(scroll + i);
                if (hit(x + 378, y + 84 + i * 19.5f, 70, 14, t.getBoolean("Switch"), Break.SWITCH, new UUID(0, t.getLong("At")))) {
                    return true;
                }
            }
        } else if (page == 4) {
            return false;
        } else if (page == 5) {
            boolean boss = data.getBoolean("Officer");
            if (boss && over(x + 18, y + 82, typing ? 352 : 434, 18)) {
                typing = true;
                draft = draft.isEmpty() ? data.getString("Notice") : draft;
                click(1.1f);
                return true;
            }
            if (typing && over(x + 374, y + 82, 78, 18)) {
                post();
                return true;
            }
            typing = false;
        } else if (page == 6) {
            int[] have = data.getIntArray("Modules");
            int used = java.util.Arrays.stream(have).sum();
            for (int i = 0; i < Module.values().length; i++) {
                float ry = y + 99 + i * 20;
                if (hit(x + 392, ry + 2, 28, 14, have[i] > 0 && data.getBoolean("Officer"), Break.UNFIT, new UUID(0, i)) || hit(x + 422, ry + 2, 28, 14, fits(i, have, used), Break.FIT, new UUID(0, i))) {
                    return true;
                }
            }
            for (int i = 0; i < AUTO.length; i++) {
                if (hit(x + 392, y + 219 + i * 14, 58, 12, data.getBoolean("Officer"), Break.TOGGLE, new UUID(0, i))) {
                    return true;
                }
            }
        } else if (page == 2) {
            if (hit(x + 18, y + 82, 215, 16, !robots.isEmpty(), Break.ROBOTS_WAIT, Util.NIL_UUID) || hit(x + 237, y + 82, 215, 16, !robots.isEmpty(), Break.ROBOTS_WORK, Util.NIL_UUID)) {
                return true;
            }
            for (int i = 0; i < Math.min(LINES - 1, robots.size() - scroll); i++) {
                if (hit(x + 378, y + 104 + i * 19.5f, 70, 14, true, Break.ROBOT, UUID.fromString(robots.get(scroll + i).getAsJsonObject().get("id").getAsString()))) {
                    return true;
                }
            }
        } else {
            for (int i = 0; i < KINDS.length; i++) {
                if (over(x + 18 + i * 87, y + 62, 86, 14)) {
                    kind = i;
                    scroll = 0;
                    click(1.1f);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double by) {
        scroll = Mth.clamp(scroll - (int) Math.signum(by) * (page == 3 ? 3 : 1), 0, most());
        return true;
    }
}
