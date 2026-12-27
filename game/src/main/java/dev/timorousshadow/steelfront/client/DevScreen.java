package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.DevPackets;
import dev.timorousshadow.steelfront.net.Net;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class DevScreen extends PaperScreen {
    private record Act(String name, DevPackets.Order order) {
    }

    private static final List<Act> ACTS = List.of(new Act("Heal me", DevPackets.Order.HEAL), new Act("Fill machines nearby", DevPackets.Order.CHARGE), new Act("Clear radiation", DevPackets.Order.CLEAR_RADIATION),
        new Act("Remove shots", DevPackets.Order.CLEAR_SHOTS), new Act("Next morning", DevPackets.Order.DAY));

    public DevScreen() {
        super(Component.literal("Dev panel"), 440, 292);
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Theme.title(g, "Dev panel", x + 18, y + 14, 20, Theme.RED);
        if (DevPanel.refused) {
            Draw.text(g, Face.TEXT, "Only server operators can use this. In singleplayer, turn cheats on.", x + 18, y + 48, 7.4f, Theme.WHITE);
            return;
        }
        Theme.header(g, "Show in the world", DevPanel.ON.size() + " on", x + 18, y + 44, 226);
        DevPanel.Layer[] layers = DevPanel.Layer.values();
        for (int i = 0; i < layers.length; i++) {
            float ry = y + 60 + i * 23.6f;
            boolean on = DevPanel.ON.contains(layers[i]);
            Theme.box(g, x + 18, ry, 226, 21.6f, over(x + 18, ry, 226, 21.6f) ? 0xFF33323F : Theme.BOX);
            Draw.diamond(g, x + 27, ry + 7.4f, 2.4f, on ? Theme.GREEN : Theme.DIM);
            Draw.text(g, Face.PIXEL, layers[i].title, x + 34, ry + 4.6f, 7, Theme.WHITE);
            Draw.text(g, Face.TEXT, layers[i].info, x + 34, ry + 13.2f, 5.8f, Theme.MUTED);
            Theme.label(g, on ? "On" : "Off", x + 206, ry + 5, 32, on ? 0xFF1E8A4C : Theme.FRAME, on ? Theme.WHITE : Theme.MUTED);
        }
        Theme.header(g, "Now", "", x + 256, y + 44, 166);
        if (DevPanel.data != null) {
            List<String[]> rows = DevPanel.rows();
            for (int i = 0; i < rows.size(); i++) {
                float ry = y + 61 + i * 11;
                Draw.text(g, Face.PIXEL, rows.get(i)[0], x + 260, ry, 6.4f, 0xFFB9B8C4);
                Draw.right(g, Face.PIXEL, rows.get(i)[1], x + 418, ry, 6.4f, Theme.WHITE);
            }
        }
        Theme.header(g, "Do", "", x + 256, y + 166, 166);
        for (int i = 0; i < ACTS.size(); i++) {
            float ry = y + 181 + i * 18.6f;
            Theme.button(g, ACTS.get(i).name, x + 256, ry, 166, 16, true, over(x + 256, ry, 166, 16));
        }
    }

    @Override
    protected boolean press(int button) {
        if (DevPanel.refused) {
            return false;
        }
        DevPanel.Layer[] layers = DevPanel.Layer.values();
        for (int i = 0; i < layers.length; i++) {
            if (over(x + 18, y + 60 + i * 23.6f, 226, 21.6f)) {
                if (!DevPanel.ON.remove(layers[i])) {
                    DevPanel.ON.add(layers[i]);
                }
                click(1);
                return true;
            }
        }
        for (int i = 0; i < ACTS.size(); i++) {
            if (over(x + 256, y + 181 + i * 18.6f, 166, 16)) {
                Net.toServer(new DevPackets.Ask(ACTS.get(i).order));
                if (ACTS.get(i).order == DevPackets.Order.CLEAR_SHOTS) {
                    DevPanel.forget();
                }
                click(1);
                return true;
            }
        }
        return false;
    }
}
