package dev.timorousshadow.steelfront.client;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import dev.timorousshadow.steelfront.client.Layout.Element;
import dev.timorousshadow.steelfront.client.Layout.When;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Fit;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class LayoutScreen extends Screen {
    private static final Gson GSON = new Gson();
    private static final int COLUMNS = 3;
    private static final float ROW = 18.7f, CARD = 188;
    private static final String[] PRESETS = {"Minimal", "Standard", "Full"};
    private final Screen parent;
    private final Deque<String> past = new ArrayDeque<>();
    private When tab;
    private String chosen;
    private boolean list, dragging;
    private float k = 1, w, h, mx, my, gx, gy, lineX = -1, lineY = -1;

    public LayoutScreen(Screen parent) {
        super(Component.literal("HUD editor"));
        this.parent = parent;
        tab = VehicleControl.riding() != null ? When.VEHICLE : When.FOOT;
    }

    @Override
    protected void init() {
        Layout.editing = tab;
    }

    @Override
    public void removed() {
        Layout.editing = null;
        Settings.save();
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void place(double x, double y) {
        k = Fit.base(width, height) * Settings.get().size;
        w = width / k;
        h = height / k;
        mx = (float) x / k;
        my = (float) y / k;
    }

    private void keep() {
        past.push(GSON.toJson(Settings.get().layout));
        if (past.size() > 60) {
            past.removeLast();
        }
    }

    private void undo() {
        if (!past.isEmpty()) {
            Settings.get().layout = GSON.fromJson(past.pop(), new TypeToken<HashMap<String, Layout.Item>>() {
            }.getType());
        }
    }

    private boolean over(float x, float y, float w, float h) {
        return Theme.over(mx, my, x, y, w, h);
    }

    private List<Element> visible() {
        return Layout.ALL.values().stream().filter(e -> Layout.active(e) && Layout.on(e.id())).toList();
    }

    private String under() {
        String best = null;
        float least = Float.MAX_VALUE;
        for (Element e : visible()) {
            float[] b = Layout.box(e.id(), w, h);
            if (over(b[0], b[1], b[2], b[3]) && b[2] * b[3] < least) {
                least = b[2] * b[3];
                best = e.id();
            }
        }
        return best;
    }

    private float barX() {
        return w / 2 - 191;
    }

    private float barY() {
        return h / 2 - 11;
    }

    private float[] pane() {
        float[] b = Layout.box(chosen, w, h);
        float high = Layout.ALL.get(chosen).plain() ? 104 : 70;
        float x = b[0] + b[2] + 8 + 124 < w ? b[0] + b[2] + 8 : b[0] - 132 > 4 ? b[0] - 132 : Mth.clamp(b[0] + b[2] / 2 - 62, 4, w - 128);
        boolean beside = x >= b[0] + b[2] || x + 124 <= b[0];
        float y = beside ? b[1] : b[1] + b[3] + 8 + high < h ? b[1] + b[3] + 8 : b[1] - high - 8;
        y = Mth.clamp(y, 4, h - high - 4);
        if (x < barX() + 390 && x + 124 > barX() - 8 && y < barY() + 30 && y + high > barY() - 8) {
            y = b[1] + b[3] / 2 < h / 2 ? barY() - high - 10 : barY() + 34;
        }
        return new float[]{x, y, 124, high};
    }

    private void step(GuiGraphics g, String name, String value, float x, float y) {
        Draw.text(g, Face.PIXEL, name, x + 8, y + 6.5f - Draw.half(Face.PIXEL, 6.4f), 6.4f, Theme.WHITE);
        Theme.button(g, "-", x + 54, y, 14, 13, true, over(x + 54, y, 14, 13));
        Draw.centre(g, Face.PIXEL, value, x + 85, y + 6.5f - Draw.half(Face.PIXEL, 6.4f), 6.4f, Theme.WHITE);
        Theme.button(g, "+", x + 102, y, 14, 13, true, over(x + 102, y, 14, 13));
    }

    private void pane(GuiGraphics g) {
        float[] p = pane();
        Element e = Layout.ALL.get(chosen);
        Layout.Item i = Layout.item(chosen);
        float x = p[0];
        float y = p[1];
        Theme.plate(g, x, y, p[2], p[3], 1);
        Theme.title(g, Draw.clip(Face.TITLE, e.name(), 8, 108), x + 8, y + 7, 8, Theme.RED);
        step(g, "Size", Math.round(i.size * 100) + "%", x, y + 19);
        step(g, "Panel", Math.round((i.glass < 0 ? Settings.get().panels : i.glass) * 100) + "%", x, y + 34);
        float at = y + 50;
        if (e.plain()) {
            for (int c = 0; c < Layout.COLOURS.length; c++) {
                boolean on = i.colour == Layout.COLOURS[c] || i.colour == 0 && c == 0;
                float cx = x + 8 + c * 15.7f;
                Draw.rect(g, cx, at, 13, 11, on ? Theme.WHITE : 0xFF101115);
                Draw.rect(g, cx + 1.4f, at + 1.4f, 10.2f, 8.2f, Layout.COLOURS[c]);
            }
            at += 16;
            Draw.text(g, Face.PIXEL, "Label", x + 8, at + 6.5f - Draw.half(Face.PIXEL, 6.4f), 6.4f, Theme.WHITE);
            Theme.solid(g, i.label ? "On" : "Off", x + 84, at, 32, 13, i.label ? 0xFF1E8A4C : Theme.FRAME, true, over(x + 84, at, 32, 13), false);
            at += 18;
        }
        Theme.solid(g, "Reset", x + 8, at, 51, 14, Theme.FRAME, true, over(x + 8, at, 51, 14), false);
        Theme.solid(g, "Hide", x + 65, at, 51, 14, 0xFF7A1D17, true, over(x + 65, at, 51, 14), false);
    }

    private float listX() {
        return w / 2 - (COLUMNS * (CARD + 5) - 5) / 2;
    }

    private float listY() {
        return h / 2 - 148;
    }

    private float[] card(int i) {
        return new float[]{listX() + i % COLUMNS * (CARD + 5), listY() + 32 + i / COLUMNS * ROW, CARD, ROW - 2};
    }

    private void list(GuiGraphics g) {
        float x = listX();
        float y = listY();
        float wide = COLUMNS * (CARD + 5) - 5;
        Theme.sheet(g, x - 16, y - 14, wide + 32, 324);
        Theme.title(g, "Elements", x, y + 3, 17, Theme.RED);
        Draw.right(g, Face.PIXEL, Layout.ALL.keySet().stream().filter(Layout::on).count() + " of " + Layout.ALL.size() + " shown", x + wide, y + 10, 7, Theme.MUTED);
        List<Element> all = Layout.list();
        for (int i = 0; i < all.size(); i++) {
            Element e = all.get(i);
            float[] c = card(i);
            boolean on = Layout.on(e.id());
            Theme.box(g, c[0], c[1], c[2], c[3], over(c[0], c[1], c[2], c[3]) ? 0xFF3A3947 : Theme.BOX);
            Draw.text(g, Face.PIXEL, e.name(), c[0] + 7, c[1] + 2.8f, 6.4f, on ? Theme.WHITE : Theme.MUTED);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, e.detail(), 5.2f, 138), c[0] + 7, c[1] + 9.8f, 5.2f, Theme.MUTED);
            Theme.label(g, on ? "On" : "Off", c[0] + c[2] - 33, c[1] + 2.2f, 28, on ? 0xFF1E8A4C : Theme.FRAME, on ? Theme.WHITE : Theme.MUTED);
        }
        float by = y + 279;
        for (int i = 0; i < 3; i++) {
            Theme.solid(g, PRESETS[i], x + i * 82, by, 78, 18, Theme.FRAME, true, over(x + i * 82, by, 78, 18), false);
        }
        Theme.solid(g, "Done", x + wide - 100, by, 100, 18, Theme.RED, true, over(x + wide - 100, by, 100, 18), false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        place(mouseX, mouseY);
        float before = Draw.scale;
        g.flush();
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        g.pose().translate(0, 0, 400);
        Draw.scale = k;
        Draw.rect(g, 0, 0, w, h, list ? 0xA80A0A0D : 0x500A0A0D);
        if (list) {
            list(g);
        } else {
            Draw.rect(g, w / 2 - 0.3f, 0, 0.6f, h, 0x28FFFFFF);
            Draw.rect(g, 0, h / 2 - 0.3f, w, 0.6f, 0x28FFFFFF);
            String hot = dragging ? chosen : under();
            for (Element e : visible()) {
                float[] b = Layout.box(e.id(), w, h);
                boolean on = e.id().equals(chosen);
                boolean live = Layout.DRAWN.contains(e.id());
                if (!live) {
                    Draw.rect(g, b[0], b[1], b[2], b[3], 0xB01E1D23);
                    float size = Math.min(7, 7 * (b[2] - 8) / Math.max(1, Draw.width(Face.PIXEL, e.name(), 7)));
                    Draw.centre(g, Face.PIXEL, e.name(), b[0] + b[2] / 2, b[1] + b[3] / 2 - Draw.half(Face.PIXEL, size), size, Theme.WHITE);
                }
                Draw.frame(g, b[0], b[1], b[2], b[3], on ? 1.2f : 0.6f, on ? Theme.RED : e.id().equals(hot) ? Theme.WHITE : 0x70FFFFFF);
            }
            if (dragging && lineX >= 0) {
                Draw.rect(g, lineX - 0.4f, 0, 0.8f, h, Theme.RED);
            }
            if (dragging && lineY >= 0) {
                Draw.rect(g, 0, lineY - 0.4f, w, 0.8f, Theme.RED);
            }
            if (!dragging) {
                bar(g);
                if (chosen != null) {
                    pane(g);
                }
            }
        }
        g.flush();
        g.pose().popPose();
        Draw.scale = before;
        Layout.DRAWN.clear();
    }

    private void bar(GuiGraphics g) {
        float x = barX();
        float y = barY();
        Theme.plate(g, x - 6, y - 6, 394, 34, 1);
        boolean foot = tab == When.FOOT;
        Theme.solid(g, "On foot", x, y, 62, 22, foot ? Theme.RED : Theme.FRAME, true, over(x, y, 62, 22), false);
        Theme.solid(g, "In vehicle", x + 65, y, 72, 22, foot ? Theme.FRAME : Theme.RED, true, over(x + 65, y, 72, 22), false);
        Theme.solid(g, "Elements", x + 149, y, 72, 22, Theme.FRAME, true, over(x + 149, y, 72, 22), false);
        Theme.solid(g, "Undo", x + 224, y, 44, 22, Theme.FRAME, !past.isEmpty(), over(x + 224, y, 44, 22), false);
        Theme.solid(g, "Reset", x + 271, y, 48, 22, Theme.FRAME, true, over(x + 271, y, 48, 22), false);
        Theme.solid(g, "Done", x + 331, y, 51, 22, 0xFF1E8A4C, true, over(x + 331, y, 51, 22), false);
        String help = "Drag to move, scroll to resize, right click to hide";
        Draw.shaded(g, Face.PIXEL, help, w / 2 - Draw.width(Face.PIXEL, help, 6.2f) / 2, y + 33, 6.2f, Theme.WHITE);
    }

    private boolean click() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        return true;
    }

    private void size(String id, float by) {
        float[] b = Layout.box(id, w, h);
        Layout.Item i = Layout.item(id);
        i.size = Mth.clamp(Math.round((i.size + by) * 20) / 20f, 0.5f, 2);
        if (i.ax >= 0) {
            float[] n = Layout.box(id, w, h);
            Layout.move(id, b[0] + (b[2] - n[2]) / 2, b[1] + (b[3] - n[3]) / 2, w, h);
        }
    }

    private boolean paneClick() {
        float[] p = pane();
        if (!over(p[0], p[1], p[2], p[3])) {
            return false;
        }
        float x = p[0];
        float y = p[1];
        Layout.Item i = Layout.item(chosen);
        boolean plain = Layout.ALL.get(chosen).plain();
        for (int row = 0; row < 2; row++) {
            int s = over(x + 54, y + 19 + row * 15, 14, 13) ? -1 : over(x + 102, y + 19 + row * 15, 14, 13) ? 1 : 0;
            if (s != 0) {
                keep();
                if (row == 0) {
                    size(chosen, s * 0.05f);
                } else {
                    i.glass = Mth.clamp(Math.round(((i.glass < 0 ? Settings.get().panels : i.glass) + s * 0.1f) * 20) / 20f, 0, 1);
                }
                return click();
            }
        }
        float at = y + 50;
        if (plain) {
            for (int c = 0; c < Layout.COLOURS.length; c++) {
                if (over(x + 8 + c * 15.7f, at, 13, 11)) {
                    keep();
                    i.colour = Layout.COLOURS[c];
                    return click();
                }
            }
            at += 16;
            if (over(x + 84, at, 32, 13)) {
                keep();
                i.label = !i.label;
                return click();
            }
            at += 18;
        }
        if (over(x + 8, at, 51, 14)) {
            keep();
            Settings.get().layout.put(chosen, new Layout.Item());
            Layout.item(chosen).shown = true;
            return click();
        }
        if (over(x + 65, at, 51, 14)) {
            keep();
            i.shown = false;
            chosen = null;
            return click();
        }
        return true;
    }

    private boolean listClick() {
        List<Element> all = Layout.list();
        for (int i = 0; i < all.size(); i++) {
            float[] c = card(i);
            if (over(c[0], c[1], c[2], c[3])) {
                keep();
                Element e = all.get(i);
                Layout.item(e.id()).shown = !Layout.on(e.id());
                chosen = null;
                return click();
            }
        }
        float x = listX();
        float by = listY() + 279;
        for (int i = 0; i < 3; i++) {
            if (over(x + i * 82, by, 78, 18)) {
                keep();
                Layout.preset(i);
                return click();
            }
        }
        if (over(x + COLUMNS * (CARD + 5) - 105, by, 100, 18)) {
            list = false;
            return click();
        }
        return true;
    }

    private boolean barClick() {
        float x = barX();
        float y = barY();
        if (!over(x - 6, y - 6, 394, 34)) {
            return false;
        }
        if (over(x, y, 137, 22)) {
            tab = over(x, y, 63, 22) ? When.FOOT : When.VEHICLE;
            Layout.editing = tab;
            chosen = null;
        } else if (over(x + 149, y, 72, 22)) {
            list = true;
        } else if (over(x + 224, y, 44, 22)) {
            undo();
        } else if (over(x + 271, y, 48, 22)) {
            keep();
            Settings.get().layout.clear();
            chosen = null;
        } else if (over(x + 331, y, 51, 22)) {
            onClose();
        } else {
            return true;
        }
        return click();
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        place(x, y);
        if (list) {
            return listClick();
        }
        if (chosen != null && paneClick() || barClick()) {
            return true;
        }
        chosen = under();
        if (chosen == null) {
            return true;
        }
        keep();
        if (button == 1) {
            Layout.item(chosen).shown = false;
            chosen = null;
            return click();
        }
        float[] b = Layout.box(chosen, w, h);
        gx = mx - b[0];
        gy = my - b[1];
        dragging = true;
        return true;
    }

    private float snap(float at, float size, float[] marks, boolean across) {
        float best = 3.5f;
        float result = at;
        float line = -1;
        for (float m : marks) {
            for (int part = 0; part < 3; part++) {
                float d = m - (at + size * part / 2);
                if (Math.abs(d) < best) {
                    best = Math.abs(d);
                    result = at + d;
                    line = m;
                }
            }
        }
        if (across) {
            lineX = line;
        } else {
            lineY = line;
        }
        return result;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        place(x, y);
        if (!dragging || chosen == null) {
            return false;
        }
        List<Float> xs = new ArrayList<>(List.of(8f, w / 2, w - 8));
        List<Float> ys = new ArrayList<>(List.of(8f, h / 2, h - 8));
        for (Element e : visible()) {
            if (!e.id().equals(chosen)) {
                float[] b = Layout.box(e.id(), w, h);
                xs.addAll(List.of(b[0], b[0] + b[2]));
                ys.addAll(List.of(b[1], b[1] + b[3]));
            }
        }
        float[] b = Layout.box(chosen, w, h);
        float nx = mx - gx;
        float ny = my - gy;
        lineX = lineY = -1;
        if (!hasShiftDown()) {
            nx = snap(nx, b[2], array(xs), true);
            ny = snap(ny, b[3], array(ys), false);
        }
        Layout.move(chosen, nx, ny, w, h);
        return true;
    }

    private static float[] array(List<Float> from) {
        float[] out = new float[from.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = from.get(i);
        }
        return out;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        dragging = false;
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double by) {
        place(x, y);
        String id = chosen != null ? chosen : under();
        if (list || id == null) {
            return false;
        }
        keep();
        size(id, by > 0 ? 0.05f : -0.05f);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_ESCAPE && list) {
            list = false;
            return true;
        }
        if (key == GLFW.GLFW_KEY_Z && hasControlDown()) {
            undo();
            return true;
        }
        if (chosen != null && !list) {
            if (key == GLFW.GLFW_KEY_DELETE) {
                keep();
                Layout.item(chosen).shown = false;
                chosen = null;
                return true;
            }
            int x = key == GLFW.GLFW_KEY_RIGHT ? 1 : key == GLFW.GLFW_KEY_LEFT ? -1 : 0;
            int y = key == GLFW.GLFW_KEY_DOWN ? 1 : key == GLFW.GLFW_KEY_UP ? -1 : 0;
            if (x != 0 || y != 0) {
                keep();
                float[] b = Layout.box(chosen, w, h);
                int by = hasShiftDown() ? 10 : 1;
                Layout.move(chosen, b[0] + x * by, b[1] + y * by, w, h);
                return true;
            }
        }
        return super.keyPressed(key, scan, modifiers);
    }
}
