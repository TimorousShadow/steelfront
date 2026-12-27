package dev.timorousshadow.steelfront.client;

import com.google.gson.reflect.TypeToken;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.world.Blueprint;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class UpdateScreen extends PaperScreen {
    public static class Note {
        public String icon, title, text;
    }

    public static class Release {
        public String version, date, title;
        public List<Note> notes;
    }

    public static final List<Release> ALL = Specs.read("updates.json", new TypeToken<List<Release>>() {}.getType());
    private static final int WIDE = 352, HIGH = 218;
    private int at;
    private float scroll, goal, total;

    public UpdateScreen() {
        super(Component.literal("Updates"), 480, 310);
    }

    public static void greet(Minecraft mc) {
        Settings s = Settings.get();
        if (mc.screen != null || mc.getCurrentServer() == null || mc.player == null || mc.player.tickCount < 60 || Steelfront.RELEASE.equals(s.seen)) {
            return;
        }
        boolean show = !s.fresh && !QuestScreen.active();
        s.seen = Steelfront.RELEASE;
        s.fresh = false;
        Settings.save();
        if (show) {
            mc.setScreen(new UpdateScreen());
        }
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        goal = Mth.clamp(goal, 0, Math.max(0, total - HIGH));
        scroll += (goal - scroll) * Math.min(1, partial * 0.5f);
        Release r = ALL.get(at);
        Theme.title(g, "What's new", x + 18, y + 13, 18, Theme.RED);
        for (int i = 0; i < Math.min(8, ALL.size()); i++) {
            Theme.solid(g, ALL.get(i).version, x + 18, y + 42 + i * 24, 78, 20, i == at ? Theme.RED : 0xFF5B5A67, true, over(x + 18, y + 42 + i * 24, 78, 20), false);
        }
        float left = x + 108;
        Draw.text(g, Face.PIXEL, r.title, left, y + 42, 9, Theme.WHITE);
        Draw.right(g, Face.TEXT, r.date, left + WIDE, y + 43, 6.8f, Theme.MUTED);
        Draw.window(g, left, y + 56, WIDE, HIGH);
        float py = y + 56 - scroll;
        for (Note n : r.notes) {
            List<String> lines = Draw.wrap(Face.TEXT, n.text, 6.8f, WIDE - 56);
            float high = Math.max(34, 22 + lines.size() * 9.6f);
            if (py + high > y + 56 && py < y + 56 + HIGH) {
                Theme.box(g, left, py, WIDE - 7, high, Theme.BOX);
                Theme.box(g, left + 6, py + 5, 24, 24, Theme.WELL);
                Draw.item(g, new ItemStack(Blueprint.resolve(n.icon)), left + 10, py + 9, 16);
                Draw.text(g, Face.PIXEL, n.title, left + 38, py + 6, 7.6f, Theme.WHITE);
                for (int i = 0; i < lines.size(); i++) {
                    Draw.text(g, Face.TEXT, lines.get(i), left + 38, py + 18 + i * 9.6f, 6.8f, 0xFFB9B8C4);
                }
            }
            py += high + 4;
        }
        total = py + scroll - y - 60;
        Draw.unwindow(g);
        if (total > HIGH) {
            float bar = Math.max(18, HIGH * HIGH / total);
            Draw.rect(g, left + WIDE - 3, y + 56, 3, HIGH, Theme.WELL);
            Draw.rect(g, left + WIDE - 3, y + 56 + (HIGH - bar) * scroll / (total - HIGH), 3, bar, 0xFF6B6A78);
        }
        Draw.text(g, Face.TEXT, "Type /updates to read this again.", x + 18, y + 288 - Draw.half(Face.TEXT, 6.6f), 6.6f, Theme.MUTED);
        Theme.solid(g, "Play", left + WIDE - 110, y + 279, 110, 19, Theme.RED, true, over(left + WIDE - 110, y + 279, 110, 19), false);
    }

    @Override
    protected boolean press(int button) {
        for (int i = 0; i < Math.min(8, ALL.size()); i++) {
            if (over(x + 18, y + 42 + i * 24, 78, 20)) {
                at = i;
                goal = scroll = 0;
                click(1);
                return true;
            }
        }
        if (over(x + 350, y + 279, 110, 19)) {
            click(1);
            onClose();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double by) {
        goal -= (float) by * 28;
        return true;
    }
}
