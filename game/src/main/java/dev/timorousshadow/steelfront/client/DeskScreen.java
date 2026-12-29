package dev.timorousshadow.steelfront.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.DeskPackets;
import dev.timorousshadow.steelfront.net.Net;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public abstract class DeskScreen extends PaperScreen {
    protected static final int GO = 0xFF1E8A4C, STOP = 0xFFE8362A, CALM = 0xFF2F5FA8, PLAIN = 0xFF4A4957;

    private record Area(float x, float y, float w, float h, Runnable run) {
    }

    private record Slot(String id, float x, float y, float w, boolean number, int most) {
    }

    private final List<Area> areas = new ArrayList<>();
    private final List<Slot> slots = new ArrayList<>();
    protected final Map<String, String> typed = new HashMap<>();
    protected final Map<String, Integer> scroll = new HashMap<>();
    protected final String[] tabs;
    protected JsonObject data = new JsonObject();
    protected long got = Util.getMillis();
    protected int tab;
    private String focus = "", said = "", list = "";
    private boolean good;
    private long saidAt;
    protected ItemStack hovered = ItemStack.EMPTY;

    protected DeskScreen(String title, String[] tabs) {
        super(Component.literal(title), 540, 300);
        this.tabs = tabs;
    }

    public static void take(DeskPackets.View v) {
        Minecraft mc = Minecraft.getInstance();
        if (v.kind().equals("npc")) {
            if (mc.level.getEntity(Integer.parseInt(v.json())) instanceof dev.timorousshadow.steelfront.world.NpcEntity npc) {
                mc.setScreen(new NpcScreen(npc));
            }
            return;
        }
        if (v.kind().equals("fleet")) {
            Locator.take(v.json());
            return;
        }
        if (v.kind().equals("robot")) {
            RobotScreen.take(v);
            return;
        }
        if (v.kind().equals("faction")) {
            mc.setScreen(new FactionScreen());
            return;
        }
        Class<? extends DeskScreen> kind = switch (v.kind()) {
            case "mod" -> ModScreen.class;
            case "dev" -> DevScreen.class;
            default -> MoneyScreen.class;
        };
        if (!v.open().isEmpty() && !kind.isInstance(mc.screen)) {
            mc.setScreen(kind == ModScreen.class ? new ModScreen() : kind == DevScreen.class ? new DevScreen() : new MoneyScreen(v.open()));
        }
        if (kind.isInstance(mc.screen)) {
            DeskScreen screen = (DeskScreen) mc.screen;
            screen.data = JsonParser.parseString(v.json()).getAsJsonObject();
            screen.got = Util.getMillis();
            if (!v.said().isEmpty()) {
                screen.say(v.said(), v.good());
            }
        }
    }

    protected void say(String text, boolean good) {
        said = text;
        this.good = good;
        saidAt = Util.getMillis();
        click(good ? 1.2f : 0.6f);
    }

    public static void ask(String act, String who, String text, long a, long b, int c) {
        Net.toServer(new DeskPackets.Order(act, who, text, a, b, c));
    }

    @Override
    protected float shutY() {
        return tabs.length == 0 ? 12 : 7.6f;
    }

    protected abstract void page(GuiGraphics g);

    @Override
    protected void draw(GuiGraphics g, float partial) {
        areas.clear();
        slots.clear();
        list = "";
        hovered = ItemStack.EMPTY;
        float wide = Math.min(92, (sheetW - 40) / tabs.length);
        for (int i = 0; i < tabs.length; i++) {
            float tx = x + 4 + i * wide;
            boolean on = i == tab;
            if (on) {
                Draw.vertical(g, tx, y + 3.2f, wide - 2, 17.8f, 0xFFF4483A, 0xFFDC2A20);
                Draw.rect(g, tx, y + 18.4f, wide - 2, 2.6f, 0xFFB0201A);
            }
            Draw.centre(g, Face.TITLE, tabs[i], tx + (wide - 2) / 2, y + 7.4f, 9, on || over(tx, y + 3.2f, wide - 2, 17.8f) ? Theme.WHITE : 0xFFD6D5DE);
            int at = i;
            area(tx, y + 3.2f, wide - 2, 17.8f, () -> {
                tab = at;
                focus = "";
                click(1);
            });
        }
        Draw.rect(g, x + 4, y + 21, sheetW - 8, 1, Theme.EDGE);
        if (data.size() == 0) {
            Draw.centre(g, Face.TEXT, "Loading", x + sheetW / 2, y + sheetH / 2, 8, Theme.MUTED);
        } else {
            page(g);
        }
        float age = (Util.getMillis() - saidAt) / 1000f;
        if (!said.isEmpty() && age < 5) {
            float tw = Draw.width(Face.BOLD, said, 7.6f) + 20;
            float alpha = Mth.clamp((5 - age) * 3, 0, 1);
            Draw.lift(g, 280, () -> {
                Theme.notched(g, x + sheetW / 2 - tw / 2, y + sheetH - 6, tw, 18, 3, Draw.fade(good ? GO : STOP, alpha));
                Draw.centre(g, Face.BOLD, said, x + sheetW / 2, y + sheetH + 3 - Draw.half(Face.BOLD, 7.6f), 7.6f, Draw.fade(Theme.WHITE, alpha));
            });
        }
    }

    protected void area(float ax, float ay, float aw, float ah, Runnable run) {
        areas.add(new Area(ax, ay, aw, ah, run));
    }

    protected void button(GuiGraphics g, String text, float bx, float by, float bw, float bh, int colour, boolean enabled, Runnable run) {
        Theme.solid(g, text, bx, by, bw, bh, colour, enabled, over(bx, by, bw, bh), false);
        if (enabled) {
            area(bx, by, bw, bh, () -> {
                click(1);
                run.run();
            });
        }
    }

    protected static void well(GuiGraphics g, float x, float y, float w, float h) {
        Draw.vertical(g, x, y, w, h, 0xFF1A1B20, 0xFF131417);
    }

    protected void field(GuiGraphics g, String id, String name, String hint, float fx, float fy, float fw, boolean number, int most) {
        Draw.text(g, Face.TEXT, name, fx, fy, 5.8f, 0xFFB9B8C4);
        well(g, fx, fy + 8.6f, fw, 17);
        boolean on = focus.equals(id);
        Draw.frame(g, fx, fy + 8.6f, fw, 17, 0.8f, on ? Theme.BLUE : over(fx, fy + 8.6f, fw, 17) ? 0xFF565564 : Theme.EDGE);
        String value = typed.getOrDefault(id, "");
        String shown = value;
        while (Draw.width(Face.BOLD, shown, 7.6f) > fw - 14) {
            shown = shown.substring(1);
        }
        float ty = fy + 17.1f - Draw.half(Face.BOLD, 7.6f);
        Draw.text(g, Face.BOLD, value.isEmpty() && !on ? hint : shown, fx + 5, ty, 7.6f, value.isEmpty() && !on ? Theme.DIM : Theme.WHITE);
        if (on && Util.getMillis() / 500 % 2 == 0) {
            Draw.rect(g, fx + 5.6f + Draw.width(Face.BOLD, shown, 7.6f), fy + 12.4f, 0.8f, 9.6f, Theme.WHITE);
        }
        slots.add(new Slot(id, fx, fy + 8.6f, fw, number, most));
    }

    protected long number(String id) {
        try {
            return Long.parseLong(typed.getOrDefault(id, "0"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    protected String words(String id) {
        return typed.getOrDefault(id, "").strip();
    }

    protected int from(String id, int size, int shown) {
        list = id;
        int at = Mth.clamp(scroll.getOrDefault(id, 0), 0, Math.max(0, size - shown));
        scroll.put(id, at);
        return at;
    }

    protected void rail(GuiGraphics g, float rx, float ry, float rh, int at, int size, int shown) {
        if (size > shown) {
            Draw.rect(g, rx, ry, 2, rh, 0xFF16171B);
            float part = Math.max(12, rh * shown / size);
            Draw.rect(g, rx, ry + (rh - part) * at / (size - shown), 2, part, 0xFF6A6978);
        }
    }

    protected JsonArray rows(String id) {
        return data.has(id) ? data.getAsJsonArray(id) : new JsonArray();
    }

    protected long whole(String id) {
        return data.has(id) ? data.get(id).getAsLong() : 0;
    }

    protected String text(String id) {
        return data.has(id) ? data.get(id).getAsString() : "";
    }

    protected boolean yes(String id) {
        return data.has(id) && data.get(id).getAsBoolean();
    }

    protected static String cash(long n) {
        return (n < 0 ? "-$" : "$") + String.format(java.util.Locale.ROOT, "%,d", Math.abs(n));
    }

    protected static String span(long ms) {
        long s = Math.max(0, ms / 1000);
        return s < 60 ? s + " s" : s < 3600 ? s / 60 + " min" : s < 172_800 ? s / 3600 + " h" : s / 86_400 + " days";
    }

    protected void ledger(GuiGraphics g, String id, float lx, float ly, float lw, int shown, boolean signed) {
        JsonArray all = rows(id);
        int at = from(id, all.size(), shown);
        if (all.isEmpty()) {
            Draw.text(g, Face.TEXT, "Nothing here yet", lx + 2, ly + 6, 7, Theme.MUTED);
        }
        for (int i = at; i < Math.min(all.size(), at + shown); i++) {
            JsonObject e = all.get(i).getAsJsonObject();
            float ry = ly + (i - at) * 20;
            well(g, lx, ry, lw - 5, 18);
            long amount = e.get("amount").getAsLong();
            String money = signed && amount > 0 ? "+" + cash(amount) : cash(amount);
            float mw = Draw.width(Face.BOLD, money, 7.4f);
            Draw.right(g, Face.BOLD, money, lx + lw - 11, ry + 9 - Draw.half(Face.BOLD, 7.4f), 7.4f, !signed ? Theme.WHITE : amount > 0 ? Theme.GREEN : 0xFFFF7A6C);
            String who = signed ? amount > 0 ? "from " + e.get("from").getAsString() : "to " + e.get("to").getAsString() : e.get("from").getAsString() + " to " + e.get("to").getAsString();
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, e.get("kind").getAsString() + " " + who, 6.8f, lw - mw - 26), lx + 5, ry + 3.4f, 6.8f, Theme.WHITE);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, span(System.currentTimeMillis() - e.get("time").getAsLong()) + " ago, " + e.get("note").getAsString(), 5.6f, lw - mw - 26), lx + 5, ry + 11.4f, 5.6f, Theme.MUTED);
        }
        rail(g, lx + lw - 2.4f, ly, shown * 20 - 2, at, all.size(), shown);
    }

    @Override
    protected void tips(GuiGraphics g, int mouseX, int mouseY) {
        if (!hovered.isEmpty()) {
            g.renderTooltip(font, hovered, mouseX, mouseY);
        }
    }

    @Override
    protected boolean press(int button) {
        for (Slot s : slots) {
            if (over(s.x, s.y, s.w, 17)) {
                focus = s.id;
                click(1);
                return true;
            }
        }
        focus = "";
        for (int i = areas.size() - 1; i >= 0; i--) {
            Area a = areas.get(i);
            if (over(a.x, a.y, a.w, a.h)) {
                a.run.run();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (!list.isEmpty()) {
            scroll.merge(list, delta > 0 ? -1 : 1, Integer::sum);
            return true;
        }
        return false;
    }

    @Override
    public boolean charTyped(char c, int modifiers) {
        for (Slot s : slots) {
            if (s.id.equals(focus)) {
                String old = typed.getOrDefault(focus, "");
                if (old.length() < s.most && (s.number ? c >= '0' && c <= '9' : c >= ' ' && c != 127 && c != 167)) {
                    typed.put(focus, old + c);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (!focus.isEmpty() && key != GLFW.GLFW_KEY_ESCAPE) {
            String old = typed.getOrDefault(focus, "");
            if (key == GLFW.GLFW_KEY_BACKSPACE && !old.isEmpty()) {
                typed.put(focus, hasControlDown() ? "" : old.substring(0, old.length() - 1));
            } else if (isPaste(key)) {
                minecraft.keyboardHandler.getClipboard().chars().limit(100).forEach(c -> charTyped((char) c, 0));
            } else if (key == GLFW.GLFW_KEY_TAB && !slots.isEmpty()) {
                int at = 0;
                while (at < slots.size() && !slots.get(at).id.equals(focus)) {
                    at++;
                }
                focus = slots.get((at + 1) % slots.size()).id;
            } else if (key == GLFW.GLFW_KEY_ENTER) {
                focus = "";
            }
            return true;
        }
        if (minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }
}
