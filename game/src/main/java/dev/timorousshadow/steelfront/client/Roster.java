package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Fit;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.CardPacket;
import dev.timorousshadow.steelfront.faction.Ranks;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

public final class Roster {
    private static final float WIDE = 150, HIGH = 14;

    private Roster() {
    }

    private static Ranks.Rank rank(PlayerInfo p) {
        CardPacket.Card card = CardPacket.KNOWN.get(p.getProfile().getId());
        return card == null ? Ranks.Rank.PLAYER : card.rank();
    }

    public static void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        List<PlayerInfo> all = mc.player.connection.getOnlinePlayers().stream().sorted(Comparator.comparing((PlayerInfo p) -> -rank(p).ordinal()).thenComparing(p -> p.getProfile().getName(), String.CASE_INSENSITIVE_ORDER)).limit(60).toList();
        float k = Fit.base();
        float w = g.guiWidth() / k;
        int rows = Math.min(15, all.size());
        int columns = Math.max(1, (all.size() + 14) / 15);
        float inner = Math.max(210, columns * (WIDE + 5) - 5);
        Component foot = mc.gui.getTabList().footer;
        float high = 34 + rows * (HIGH + 2) + (foot == null ? 0 : 13);
        float x = w / 2 - inner / 2;
        float y = 22;
        float before = Draw.scale;
        g.flush();
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        g.pose().translate(0, 0, 300);
        Draw.scale = k;
        Theme.sheet(g, x - 11, y - 9, inner + 22, high + 16);
        Theme.title(g, "Steelfront", x, y + 2, 15, Theme.RED);
        Draw.right(g, Face.PIXEL, all.size() + " online", x + inner, y + 7, 7.4f, Theme.WHITE);
        for (int i = 0; i < all.size(); i++) {
            PlayerInfo p = all.get(i);
            CardPacket.Card card = CardPacket.KNOWN.get(p.getProfile().getId());
            float px = x + i / 15 * (WIDE + 5);
            float py = y + 28 + i % 15 * (HIGH + 2);
            float wide = columns == 1 ? inner : WIDE;
            Theme.box(g, px, py, wide, HIGH, Theme.BOX);
            g.flush();
            PlayerFaceRenderer.draw(g, p.getSkinLocation(), Math.round(px + 3), Math.round(py + 3), 8);
            Ranks.Rank rank = rank(p);
            float at = px + 14;
            at += Theme.tag(g, rank.name(), at, py + 2, rank.fill | 0xFF000000, Theme.WHITE) + 4;
            String side = card == null || card.faction().isEmpty() ? "" : card.faction();
            float room = px + wide - 26 - at;
            String name = Draw.clip(Face.TEXT, p.getProfile().getName(), 7, room);
            at += Draw.text(g, Face.TEXT, name, at, py + 4, 7, Theme.WHITE) * 0 + Draw.width(Face.TEXT, name, 7) + 5;
            if (!side.isEmpty() && px + wide - 28 - at > 14) {
                Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, side, 6, px + wide - 28 - at), at, py + 4.8f, 6, card.colour() | 0xFF000000);
            }
            int ping = p.getLatency();
            Draw.right(g, Face.PIXEL, ping + " ms", px + wide - 4, py + 4.6f, 5.6f, ping < 120 ? Theme.GREEN : ping < 260 ? Theme.YELLOW : Theme.RED);
        }
        if (foot != null) {
            Draw.centre(g, Face.TEXT, Draw.clip(Face.TEXT, foot.getString().replace('\n', ' '), 6.2f, inner), w / 2, y + high - 8, 6.2f, Theme.MUTED);
        }
        g.flush();
        g.pose().popPose();
        Draw.scale = before;
    }
}
