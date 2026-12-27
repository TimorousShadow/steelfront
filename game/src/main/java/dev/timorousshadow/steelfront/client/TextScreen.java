package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.TechPackets;
import dev.timorousshadow.steelfront.tech.ScreenEntity;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class TextScreen extends PaperScreen {
    private final BlockPos at;
    private final String[] text;
    private int colour, field;

    public TextScreen(ScreenEntity screen) {
        super(Component.literal("Info screen"), 300, 206);
        at = screen.getBlockPos();
        text = screen.text.clone();
        colour = screen.colour;
    }

    private float row(int i) {
        return y + 44 + i * 25;
    }

    private float swatch(int i) {
        return x + 18 + i * 25;
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Theme.title(g, "Info screen", x + 18, y + 14, 18, Theme.RED);
        for (int i = 0; i < ScreenEntity.LINES; i++) {
            Theme.box(g, x + 18, row(i), 264, 20, field == i ? Theme.WHITE : over(x + 18, row(i), 264, 20) ? Theme.EDGE : Theme.FRAME);
            Theme.box(g, x + 18.8f, row(i) + 0.8f, 262.4f, 18.4f, Theme.WELL);
            String shown = text[i] + (field == i && Util.getMillis() % 1000 < 500 ? "_" : "");
            boolean hint = text[i].isEmpty() && field != i;
            Draw.text(g, Face.TEXT, hint ? i == 0 ? "Title" : "Line " + (i + 1) : shown, x + 26, row(i) + 10 - Draw.half(Face.TEXT, 7.4f), 7.4f, hint ? Theme.DIM : Theme.WHITE);
        }
        for (int i = 0; i < ScreenEntity.COLOURS.length; i++) {
            Theme.box(g, swatch(i), y + 160, 21, 21, colour == i ? Theme.WHITE : Theme.FRAME);
            Theme.box(g, swatch(i) + 1.4f, y + 161.4f, 18.2f, 18.2f, ScreenEntity.COLOURS[i]);
        }
        Theme.solid(g, "Save", x + 192, y + 159, 90, 24, Theme.RED, true, over(x + 192, y + 159, 90, 24), false);
    }

    @Override
    protected boolean press(int button) {
        for (int i = 0; i < ScreenEntity.LINES; i++) {
            if (over(x + 18, row(i), 264, 20)) {
                field = i;
                return true;
            }
        }
        for (int i = 0; i < ScreenEntity.COLOURS.length; i++) {
            if (over(swatch(i), y + 160, 21, 21)) {
                colour = i;
                click(1.1f);
                return true;
            }
        }
        if (over(x + 192, y + 159, 90, 24)) {
            save();
            return true;
        }
        return false;
    }

    private void save() {
        Net.toServer(new TechPackets.Write(at, List.of(text), colour));
        click(1);
        onClose();
    }

    @Override
    public boolean charTyped(char c, int mods) {
        String next = ScreenEntity.tidy(text[field] + c);
        if (!next.equals(text[field])) {
            text[field] = next;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_BACKSPACE) {
            text[field] = text[field].isEmpty() ? "" : text[field].substring(0, text[field].length() - 1);
            return true;
        }
        if (key == GLFW.GLFW_KEY_TAB || key == GLFW.GLFW_KEY_DOWN) {
            field = (field + 1) % ScreenEntity.LINES;
            return true;
        }
        if (key == GLFW.GLFW_KEY_UP) {
            field = Math.floorMod(field - 1, ScreenEntity.LINES);
            return true;
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            save();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
