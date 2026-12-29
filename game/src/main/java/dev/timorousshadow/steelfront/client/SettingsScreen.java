package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class SettingsScreen extends PaperScreen {
    private record Toggle(String name, String detail, Function<Settings, Boolean> get, Consumer<Settings> flip) {
    }

    private static final String[] VIDEO = {"Off", "Low", "Medium", "High"};
    private static final List<Toggle> TOGGLES = List.of(
        new Toggle("Steelfront hotbar and health", "Off brings back Minecraft's own", s -> s.footHud, s -> s.footHud = !s.footHud),
        new Toggle("Damage labels", "Shown on vehicles you look at", s -> s.callouts, s -> s.callouts = !s.callouts),
        new Toggle("Chat bubbles", "Messages above players near you", s -> s.bubbles, s -> s.bubbles = !s.bubbles),
        new Toggle("Pictures from links", "GIFs, pictures and videos in the chat", s -> s.gifs, s -> s.gifs = !s.gifs));

    public SettingsScreen() {
        super(Component.literal("Display"), 330, 343);
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Settings s = Settings.get();
        Theme.title(g, "Display", x + 18, y + 14, 20, Theme.RED);
        stepper(g, "HUD size", Math.round(s.size * 100) + "%", x + 18);
        stepper(g, "Panel opacity", Math.round(s.panels * 100) + "%", x + 168);
        Theme.box(g, x + 18, y + 85, 294, 34, Theme.BOX);
        Draw.text(g, Face.PIXEL, "Graphics", x + 25, y + 90, 7, Theme.WHITE);
        Draw.text(g, Face.TEXT, "Low is for slow computers. It also", x + 25, y + 100.5f, 6, Theme.MUTED);
        Draw.text(g, Face.TEXT, "lowers Minecraft's video settings.", x + 25, y + 108, 6, Theme.MUTED);
        for (int i = 0; i < 3; i++) {
            float bx = x + 140 + i * 56;
            boolean on = s.quality == i;
            Theme.solid(g, Quality.NAMES[i], bx, y + 93, 52, 18, on ? 0xFF1E8A4C : 0xFF5B5A67, true, over(bx, y + 93, 52, 18), false);
        }
        for (int i = 0; i < TOGGLES.size(); i++) {
            Toggle t = TOGGLES.get(i);
            float ry = y + 124 + i * 29;
            boolean on = t.get.apply(s);
            Theme.box(g, x + 18, ry, 294, 26, over(x + 18, ry, 294, 26) ? 0xFF33323F : Theme.BOX);
            Draw.diamond(g, x + 28, ry + 9, 2.4f, on ? Theme.GREEN : Theme.DIM);
            Draw.text(g, Face.PIXEL, t.name, x + 35, ry + 6.6f, 7.4f, Theme.WHITE);
            Draw.text(g, Face.TEXT, t.detail, x + 35, ry + 16, 6.2f, Theme.MUTED);
            Theme.label(g, on ? "On" : "Off", x + 272, ry + 7, 32, on ? 0xFF1E8A4C : Theme.FRAME, on ? Theme.WHITE : Theme.MUTED);
        }
        Theme.box(g, x + 18, y + 240, 294, 30, Theme.BOX);
        Draw.text(g, Face.PIXEL, "Big screens", x + 25, y + 246, 7.4f, Theme.WHITE);
        Draw.text(g, Face.TEXT, "Off never loads videos", x + 25, y + 257, 6.2f, Theme.MUTED);
        for (int i = 0; i < 4; i++) {
            float bx = x + 122 + i * 47;
            Theme.solid(g, VIDEO[i], bx, y + 246, 44, 18, s.video == i ? 0xFF1E8A4C : 0xFF5B5A67, true, over(bx, y + 246, 44, 18), false);
        }
        Theme.solid(g, "HUD editor", x + 18, y + 275, 144, 22, Theme.RED, true, over(x + 18, y + 275, 144, 22), false);
        Theme.solid(g, "Keybinds", x + 168, y + 275, 144, 22, 0xFF5B5A67, true, over(x + 168, y + 275, 144, 22), false);
        Theme.button(g, "Reset", x + 18, y + 307, 90, 20, true, over(x + 18, y + 307, 90, 20));
        Theme.solid(g, "Done", x + 212, y + 307, 100, 20, 0xFF5B5A67, true, over(x + 212, y + 307, 100, 20), false);
    }

    private void stepper(GuiGraphics g, String name, String value, float sx) {
        Theme.box(g, sx, y + 46, 144, 34, Theme.BOX);
        Draw.text(g, Face.PIXEL, name, sx + 7, y + 51, 7, Theme.WHITE);
        Theme.button(g, "-", sx + 6, y + 61, 16, 15, true, over(sx + 6, y + 61, 16, 15));
        Draw.centre(g, Face.TITLE, value, sx + 72, y + 63, 11, Theme.WHITE);
        Theme.button(g, "+", sx + 122, y + 61, 16, 15, true, over(sx + 122, y + 61, 16, 15));
    }

    @Override
    protected boolean press(int button) {
        Settings s = Settings.get();
        for (int i = 0; i < 4; i++) {
            if (over(x + 122 + i * 47, y + 246, 44, 18)) {
                s.video = i;
                Settings.save();
                click(1);
                return true;
            }
        }
        for (int i = 0; i < 2; i++) {
            float sx = x + 18 + i * 150;
            int step = over(sx + 6, y + 61, 16, 15) ? -1 : over(sx + 122, y + 61, 16, 15) ? 1 : 0;
            if (step != 0) {
                if (i == 0) {
                    s.size = Mth.clamp(Math.round(s.size * 20 + step) / 20f, 0.7f, 1.3f);
                } else {
                    s.panels = Mth.clamp(Math.round(s.panels * 20 + step) / 20f, 0.3f, 1);
                }
                return done();
            }
        }
        for (int i = 0; i < 3; i++) {
            if (over(x + 140 + i * 56, y + 93, 52, 18)) {
                Quality.choose(i);
                return done();
            }
        }
        for (int i = 0; i < TOGGLES.size(); i++) {
            if (over(x + 18, y + 124 + i * 29, 294, 26)) {
                TOGGLES.get(i).flip.accept(s);
                return done();
            }
        }
        if (over(x + 18, y + 275, 294, 22)) {
            click(1);
            minecraft.setScreen(over(x + 18, y + 275, 147, 22) ? new LayoutScreen(this) : new KeysScreen(this));
            return true;
        }
        if (over(x + 18, y + 307, 90, 20)) {
            Settings.reset();
            click(1);
            return true;
        }
        if (over(x + 212, y + 307, 100, 20)) {
            click(1);
            onClose();
            return true;
        }
        return false;
    }

    private boolean done() {
        Settings.save();
        click(1);
        return true;
    }
}
