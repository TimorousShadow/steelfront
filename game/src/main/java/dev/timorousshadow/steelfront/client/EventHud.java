package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.EventPacket;
import dev.timorousshadow.steelfront.net.EventPacket.Kind;
import dev.timorousshadow.steelfront.net.EventPacket.Mark;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public final class EventHud {
    private EventHud() {
    }

    private static double far(LocalPlayer p, Mark m) {
        return Math.hypot(m.x() + 0.5 - p.getX(), m.z() + 0.5 - p.getZ());
    }

    public static List<Mark> shown(LocalPlayer p) {
        return EventPacket.live.stream().filter(m -> m.kind() != Kind.RADIATION && !EventBar.has(m) && (m.kind() != Kind.OUTPOST || far(p, m) < 40)).sorted(java.util.Comparator.comparingDouble(m -> m.kind() == Kind.STORM ? -1 : far(p, m))).limit(3).toList();
    }

    public static void draw(GuiGraphics g, LocalPlayer p, float w, float h) {
        float[] b = Layout.ALL.get("events").spot().at(w, h);
        List<Mark> marks = shown(p);
        int since = (int) ((System.currentTimeMillis() - EventPacket.at) / 1000);
        for (int i = 0; i < marks.size(); i++) {
            Mark m = marks.get(i);
            float x = b[0];
            float y = b[1] + i * 27;
            int ink = m.kind() == Kind.OUTPOST ? 0xFF000000 | m.colour() : m.kind() == Kind.STORM ? Theme.RED : Theme.YELLOW;
            Theme.plate(g, x, y, b[2], 25, Layout.glass());
            Draw.diamond(g, x + 10, y + 8.6f, 3, ink);
            Draw.text(g, Face.PIXEL, m.name(), x + 18, y + 5.4f, 6.8f, Layout.colour());
            int left = Math.max(0, m.left() - since);
            if (m.left() > 0) {
                Draw.right(g, Face.PIXEL, left / 60 + ":" + String.format("%02d", left % 60), x + b[2] - 8, y + 5.6f, 6.4f, Theme.MUTED);
            }
            if (m.kind() == Kind.OUTPOST && m.part() > 0) {
                Draw.rect(g, x + 8, y + 17, b[2] - 16, 3, Theme.WELL);
                Draw.rect(g, x + 8, y + 17, (b[2] - 16) * Mth.clamp(m.part(), 0, 1), 3, Theme.RED);
            } else {
                Draw.text(g, Face.TEXT, m.kind() == Kind.STORM || m.kind() == Kind.OUTPOST || m.note().equals(EventPacket.OVER) ? m.note() : (int) far(p, m) + " m, X " + m.x() + " Z " + m.z(), x + 18, y + 15.2f, 6, Theme.MUTED);
            }
        }
    }
}
