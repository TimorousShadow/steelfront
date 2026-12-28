package dev.timorousshadow.steelfront.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.economy.Bourse;
import dev.timorousshadow.steelfront.net.DeskPackets;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.robot.RobotEntity;
import dev.timorousshadow.steelfront.robot.Trade;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class RobotScreen extends PaperScreen {
    private static final int BLUE = 0xFF2F5FA8, GREY = 0xFF4A4957, GREEN = 0xFF1FA463;
    private static final int[] SUMS = {100, 1000, 5000, 25_000};
    private JsonObject d;
    private int tab;
    private String said;
    private boolean good;
    private long saidAt;
    private long asked = Util.getMillis();
    private long sure;
    private String typing;
    private final List<Spot> spots = new ArrayList<>();

    private record Spot(float x, float y, float w, float h, Runnable run) {
    }

    public RobotScreen(JsonObject d) {
        super(Component.literal("Robot"), 520, 292);
        this.d = d;
        tab = d.get("trade").getAsInt() < 0 ? 2 : 0;
    }

    public static void take(DeskPackets.View v) {
        Minecraft mc = Minecraft.getInstance();
        if (v.open().isEmpty()) {
            if (mc.screen instanceof RobotScreen) {
                mc.setScreen(null);
            }
            return;
        }
        JsonObject o = JsonParser.parseString(v.json()).getAsJsonObject();
        RobotScreen screen = mc.screen instanceof RobotScreen s ? s : new RobotScreen(o);
        if (screen.d.get("trade").getAsInt() < 0 && o.get("trade").getAsInt() >= 0) {
            screen.tab = 0;
        }
        screen.d = o;
        if (!v.said().isEmpty()) {
            screen.said = v.said();
            screen.good = v.good();
            screen.saidAt = Util.getMillis();
        }
        if (mc.screen != screen) {
            mc.setScreen(screen);
        }
    }

    public void open(int tab) {
        this.tab = tab;
    }

    private int num(String key) {
        return d.get(key).getAsInt();
    }

    private Trade trade() {
        return num("trade") < 0 ? null : Trade.values()[num("trade")];
    }

    private void send(String act, String text, long a, int c) {
        Net.toServer(new DeskPackets.Order(act, "", text, a, num("id"), c));
    }

    private void spot(float x, float y, float w, float h, Runnable run) {
        spots.add(new Spot(x, y, w, h, run));
    }

    private void push(GuiGraphics g, String text, float x, float y, float w, int colour, boolean on, Runnable run) {
        Theme.solid(g, text, x, y, w, 20, colour, on, on && over(x, y, w, 20), false);
        if (on) {
            spot(x, y, w, 20, run);
        }
    }

    @Override
    public void tick() {
        if (Util.getMillis() - asked > 1000 && minecraft.player != null) {
            asked = Util.getMillis();
            send("robot_look", "", 0, 0);
        }
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        spots.clear();
        Trade t = trade();
        int ink = 0xFF000000 | (t == null ? 0x8A8F99 : t.colour);
        stage(g, x + 14, y + 14, 132, 176, ink);
        if (minecraft.level != null && minecraft.level.getEntity(num("id")) instanceof RobotEntity r) {
            Draw.window(g, x + 14, y + 14, 132, 176);
            g.flush();
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, Math.round(x + 80), Math.round(y + 172), 72, x + 80 - mx, y + 60 - my, r);
            g.flush();
            Draw.unwindow(g);
        }
        meter(g, "Battery", num("power"), num("most"), num("power") < num("most") / 5 ? Theme.RED : 0xFFF2C53D, y + 200);
        meter(g, "Health", num("health"), num("full"), GREEN, y + 222);
        int need = Trade.need(num("level"));
        boolean top = num("level") >= Trade.TOP;
        meter(g, "Level " + num("level"), top ? 1 : num("xp"), top ? 1 : need, BLUE, y + 244);
        Draw.text(g, Face.TEXT, "Faction: " + d.get("owner").getAsString(), x + 14, y + 270, 6.4f, Theme.MUTED);
        float tx = x + 162;
        String name = typing != null ? typing + (Util.getMillis() / 400 % 2 == 0 ? "_" : " ") : d.get("name").getAsString();
        Draw.text(g, Face.BOLD, name, tx, y + 16, 12, Theme.WHITE);
        if (t != null) {
            Theme.tag(g, t.title, tx + Draw.width(Face.BOLD, name, 12) + 8, y + 17, Draw.mix(ink, 0xFF000000, 0.35f), Theme.WHITE);
        }
        if (!d.get("manages").getAsBoolean()) {
            Theme.tag(g, "View only", x + sheetW - 86, y + 17, 0xFF3A3D49, Theme.WHITE);
        }
        String line = said != null && Util.getMillis() - saidAt < 4000 ? said : d.get("status").getAsString();
        Draw.text(g, Face.TEXT, line, tx, y + 34, 7.4f, said != null && Util.getMillis() - saidAt < 4000 ? good ? 0xFF6FE39A : 0xFFFF8A7A : 0xFFB9B8C4);
        String[] tabs = t == Trade.FINANCIER ? new String[]{"Orders", "Skills", "Job", "Stock exchange"} : new String[]{"Orders", "Skills", "Job"};
        for (int i = 0; i < tabs.length; i++) {
            int at = i;
            float bx = tx + i * 66;
            float bw = i == 3 ? 104 : 62;
            Theme.solid(g, tabs[i], bx, y + 48, bw, 18, tab == i ? Theme.RED : GREY, true, over(bx, y + 48, bw, 18), false);
            spot(bx, y + 48, bw, 18, () -> tab = at);
        }
        if (num("points") > 0 && t != null) {
            Draw.right(g, Face.PIXEL, num("points") + (num("points") == 1 ? " skill point" : " skill points"), x + sheetW - 16, y + 35, 6.6f, 0xFFF2C53D);
        }
        switch (tab) {
            case 1 -> skills(g, tx, y + 76, t);
            case 2 -> jobs(g, tx, y + 76, t);
            case 3 -> bourse(g, tx, y + 76);
            default -> orders(g, tx, y + 76, t);
        }
    }

    private void meter(GuiGraphics g, String name, float now, float most, int colour, float y) {
        Draw.text(g, Face.PIXEL, name, x + 14, y, 6.4f, Theme.WHITE);
        Draw.right(g, Face.TEXT, name.startsWith("Level") ? num("level") >= Trade.TOP ? "Top level" : Math.round(now) + " / " + Math.round(most) : Math.round(now * 100 / Math.max(1, most)) + "%", x + 146, y - 0.5f, 6.4f, Theme.MUTED);
        Draw.rect(g, x + 14, y + 9, 132, 5, Theme.WELL);
        Draw.rect(g, x + 14.6f, y + 9.6f, 130.8f * Math.max(0, Math.min(1, now / Math.max(1, most))), 3.8f, colour);
    }

    private void orders(GuiGraphics g, float tx, float ty, Trade t) {
        boolean may = d.get("manages").getAsBoolean();
        Theme.header(g, "What it does now", "", tx, ty, 342);
        String[] modes = {"Work", "Follow me", "Wait here"};
        for (int i = 0; i < 3; i++) {
            int at = i;
            push(g, modes[i], tx + i * 116, ty + 14, 110, num("mode") == i ? GREEN : GREY, may && t != null, () -> send("robot_mode", "", 0, at));
        }
        if (t == Trade.FINANCIER) {
            Theme.header(g, "Its area", "", tx, ty + 46, 342);
            Draw.centre(g, Face.BOLD, "It trades from anywhere", tx + 171, ty + 66, 8, Theme.WHITE);
        } else {
            Theme.header(g, t == Trade.MINER ? "Its post" : "Its area", d.get("home").getAsString(), tx, ty + 46, 342);
            push(g, "Smaller", tx, ty + 60, 62, GREY, may && num("radius") > 4, () -> send("robot_size", "", 0, 0));
            Draw.centre(g, Face.BOLD, t == Trade.MINER ? "Chests: " + num("reach") + " blocks" : num("reach") + " blocks around", tx + 119, ty + 66, 8, Theme.WHITE);
            push(g, "Bigger", tx + 176, ty + 60, 62, GREY, may && num("radius") < 24, () -> send("robot_size", "", 0, 1));
            push(g, "Set it here", tx + 244, ty + 60, 98, BLUE, may, () -> send("robot_home", "", 0, 0));
        }
        Theme.header(g, "More", "", tx, ty + 92, 342);
        push(g, "Open its bag", tx, ty + 106, 110, BLUE, may, () -> send("robot_bag", "", 0, 0));
        push(g, typing == null ? "Rename" : "Save name", tx + 116, ty + 106, 110, BLUE, may, this::name);
        boolean asking = Util.getMillis() - sure < 4000;
        push(g, asking ? "Press again" : "Pack it up", tx + 232, ty + 106, 110, asking ? Theme.RED : GREY, may, () -> {
            if (Util.getMillis() - sure < 4000) {
                send("robot_pack", "", 0, 0);
            } else {
                sure = Util.getMillis();
            }
        });
        if (t == Trade.PROTECTOR) {
            boolean land = d.get("land").getAsBoolean();
            push(g, land ? "Guarding: all your land" : "Guarding: its area", tx, ty + 132, 342, land ? GREEN : GREY, may, () -> send("robot_land", "", 0, 0));
        }
        float ly = ty + 164;
        for (String part : Draw.wrap(Face.TEXT, "It charges by itself at a battery bank or solar array within 48 blocks. You can also use a battery pack on it.", 7, 342)) {
            Draw.text(g, Face.TEXT, part, tx, ly, 7, 0xFFB9B8C4);
            ly += 10;
        }
    }

    private void name() {
        if (typing == null) {
            typing = "";
        } else {
            if (!typing.isBlank()) {
                send("robot_name", typing, 0, 0);
            }
            typing = null;
        }
    }

    private void skills(GuiGraphics g, float tx, float ty, Trade t) {
        if (t == null) {
            Draw.text(g, Face.TEXT, "Choose a job first.", tx, ty + 8, 7.6f, Theme.MUTED);
            return;
        }
        String[] rows = {"Body", "Work", t.title};
        int over = -1;
        for (int row = 0; row < 3; row++) {
            float ry = ty + row * 48;
            Draw.text(g, Face.PIXEL, rows[row], tx, ry, 6.6f, row == 2 ? 0xFF000000 | t.colour : Theme.WHITE);
            for (int i = 0; i < 4; i++) {
                int node = row * 4 + i;
                float nx = tx + i * 87;
                float ny = ry + 10;
                boolean known = (num("skills") >> node & 1) == 1;
                boolean open = Trade.before(node) < 0 || (num("skills") >> Trade.before(node) & 1) == 1;
                boolean can = !known && open && num("points") >= Trade.COST[node] && d.get("manages").getAsBoolean();
                if (i > 0) {
                    Draw.rect(g, nx - 6, ny + 13, 6, 2, open ? GREEN : 0xFF3A3D49);
                }
                boolean hover = over(nx, ny, 81, 28);
                over = hover ? node : over;
                Draw.rect(g, nx, ny, 81, 28, known ? GREEN : can ? hover ? 0xFFF2C53D : 0xFFB58F1E : 0xFF3A3D49);
                Draw.rect(g, nx + 1, ny + 1, 79, 26, known ? 0xFF14392A : hover ? 0xFF2B2A34 : 0xFF1B1B21);
                String label = t.node(node);
                float size = Math.min(6.6f, 6.6f * 73 / Math.max(1, Draw.width(Face.BOLD, label, 6.6f)));
                Draw.centre(g, Face.BOLD, label, nx + 40.5f, ny + 6.5f, size, known || open ? Theme.WHITE : 0xFF77767F);
                Draw.centre(g, Face.TEXT, known ? "Learned" : Trade.COST[node] + (Trade.COST[node] == 1 ? " point" : " points"), nx + 40.5f, ny + 17, 5.8f, known ? 0xFF6FE39A : can ? 0xFFF2C53D : 0xFF8D8C9A);
                if (!known && d.get("manages").getAsBoolean()) {
                    spot(nx, ny, 81, 28, () -> send("robot_learn", "", 0, node));
                }
            }
        }
        Theme.box(g, tx, ty + 152, 342, 26, Theme.BOX);
        String text = over < 0 ? "It earns a skill point with every level. Move over a skill to see what it does." : t.node(over) + ": " + t.about(over) + (Trade.before(over) >= 0 && (num("skills") >> Trade.before(over) & 1) == 0 ? ". Needs " + t.node(Trade.before(over)) + " first" : "");
        Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, text, 7, 326), tx + 8, ty + 161.5f, 7, 0xFFE4E2EA);
    }

    private void jobs(GuiGraphics g, float tx, float ty, Trade t) {
        boolean asking = Util.getMillis() - sure < 4000;
        Trade hovered = null;
        for (Trade each : Trade.values()) {
            int i = each.ordinal();
            float bx = tx + i % 4 * 87;
            float by = ty + i / 4 * 30;
            boolean hover = over(bx, by, 81, 24);
            hovered = hover ? each : hovered;
            Draw.rect(g, bx, by, 81, 24, each == t ? GREEN : hover ? 0xFF6A6978 : 0xFF3A3D49);
            Draw.rect(g, bx + 1, by + 1, 79, 22, each == t ? 0xFF14392A : hover ? 0xFF2B2A34 : 0xFF1B1B21);
            Draw.diamond(g, bx + 10, by + 12, 3.4f, 0xFF000000 | each.colour);
            Draw.text(g, Face.BOLD, each.title, bx + 18, by + 8.6f, 7, Theme.WHITE);
            if (each != t && d.get("manages").getAsBoolean()) {
                spot(bx, by, 81, 24, () -> {
                    if (t == null || Util.getMillis() - sure < 4000) {
                        sure = 0;
                        send("robot_job", "", 0, i);
                    } else {
                        sure = Util.getMillis();
                    }
                });
            }
        }
        Theme.box(g, tx, ty + 126, 342, 40, Theme.BOX);
        Trade shown = hovered != null ? hovered : t;
        Draw.text(g, Face.BOLD, shown == null ? "Choose a job" : shown.title, tx + 8, ty + 133, 7.4f, Theme.WHITE);
        Draw.text(g, Face.TEXT, asking ? "This resets its level and skills. Press again to change its job." : shown == null ? "Move over a job to read what it does." : shown.info, tx + 8, ty + 148, 7, asking ? 0xFFFF8A7A : 0xFFB9B8C4);
    }

    private void bourse(GuiGraphics g, float tx, float ty) {
        if (!d.has("fund")) {
            tab = 0;
            return;
        }
        JsonObject f = d.getAsJsonObject("fund");
        boolean may = d.get("manages").getAsBoolean();
        long put = f.get("put").getAsLong();
        long worth = f.get("worth").getAsLong();
        JsonArray firms = f.getAsJsonArray("firms");
        for (int i = 0; i < firms.size(); i++) {
            JsonArray row = firms.get(i).getAsJsonArray();
            float bx = tx + i % 3 * 116;
            float by = ty + i / 3 * 46;
            Theme.box(g, bx, by, 110, 42, Theme.BOX);
            float now = row.get(row.size() - 1).getAsFloat();
            float first = row.get(0).getAsFloat();
            int ink = now >= first ? 0xFF4FD488 : 0xFFFF7A6A;
            Draw.text(g, Face.BOLD, Bourse.FIRMS[i], bx + 6, by + 5, 6.2f, Theme.WHITE);
            Draw.text(g, Face.TEXT, String.format("%.1f", now), bx + 6, by + 15, 6.4f, 0xFFB9B8C4);
            Draw.right(g, Face.TEXT, String.format("%+.1f%%", (now / first - 1) * 100), bx + 104, by + 15, 6.4f, ink);
            float low = Float.MAX_VALUE;
            float high = -Float.MAX_VALUE;
            for (int j = 0; j < row.size(); j++) {
                low = Math.min(low, row.get(j).getAsFloat());
                high = Math.max(high, row.get(j).getAsFloat());
            }
            float span = Math.max(1, high - low);
            for (int j = 0; j < row.size(); j++) {
                float tall = 1.5f + 11 * (row.get(j).getAsFloat() - low) / span;
                Draw.rect(g, bx + 6 + j * 2, by + 38 - tall, 1.5f, tall, ink);
            }
        }
        float by = ty + 98;
        long change = worth - put;
        fact(g, "Invested", "$" + String.format("%,d", put), tx, by, 81, 26);
        fact(g, "Worth now", "$" + String.format("%,d", worth), tx + 87, by, 81, 26);
        fact(g, "Result", (change < 0 ? "-$" : "+$") + String.format("%,d", Math.abs(change)), tx + 174, by, 81, 26);
        fact(g, "Limit", "$" + String.format("%,d", f.get("limit").getAsLong()), tx + 261, by, 81, 26);
        for (int i = 0; i < SUMS.length; i++) {
            int sum = SUMS[i];
            push(g, "+$" + String.format("%,d", sum), tx + i * 58, by + 32, 54, BLUE, may && f.get("balance").getAsLong() >= sum, () -> send("robot_invest", "", sum, 0));
        }
        push(g, "Sell everything", tx + 236, by + 32, 106, GREY, may && worth > 0, () -> send("robot_sell", "", 0, 0));
        String[] risks = {"Low risk", "Medium risk", "High risk"};
        for (int i = 0; i < 3; i++) {
            int at = i;
            push(g, risks[i], tx + i * 78, by + 57, 74, f.get("risk").getAsInt() == i ? GREEN : GREY, may, () -> send("robot_risk", "", 0, at));
        }
        Draw.text(g, Face.TEXT, "Money from: " + Draw.clip(Face.TEXT, f.get("from").getAsString(), 6, 60), tx + 238, by + 60, 6, Theme.MUTED);
        Draw.text(g, Face.TEXT, "Up to $2,000 profit a day", tx + 238, by + 69, 6, Theme.MUTED);
    }

    @Override
    protected boolean press(int button) {
        for (Spot s : List.copyOf(spots)) {
            if (over(s.x, s.y, s.w, s.h)) {
                click(1);
                s.run.run();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (typing == null) {
            return super.charTyped(c, mods);
        }
        if (typing.length() < 20 && c >= 32) {
            typing += c;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (typing != null) {
            if (key == GLFW.GLFW_KEY_BACKSPACE && !typing.isEmpty()) {
                typing = typing.substring(0, typing.length() - 1);
            } else if (key == GLFW.GLFW_KEY_ENTER) {
                name();
            } else if (key == GLFW.GLFW_KEY_ESCAPE) {
                typing = null;
            }
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
