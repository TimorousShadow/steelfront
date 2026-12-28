package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Fit;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Ranks;
import dev.timorousshadow.steelfront.net.CardPacket;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

public final class Roster {
    private static final float WIDE = 214, ROW = 15, GAP = 8;
    private static final int TALL = 17;

    private record Entry(PlayerInfo player, CardPacket.Card card, int count) {
    }

    private Roster() {
    }

    private static CardPacket.Card card(PlayerInfo p) {
        CardPacket.Card card = CardPacket.KNOWN.get(p.getProfile().getId());
        return card == null ? new CardPacket.Card(p.getProfile().getId(), Ranks.Rank.PLAYER, "", "", 0xC9C8D2, List.of(), Faction.Relation.NEUTRAL) : card;
    }

    private static int order(CardPacket.Card c) {
        return c.faction().isEmpty() ? 3 : c.relation() == Faction.Relation.OWN ? 0 : c.relation() == Faction.Relation.ALLY ? 1 : 2;
    }

    private static List<Entry> entries(List<PlayerInfo> all) {
        Map<String, List<PlayerInfo>> groups = all.stream().collect(Collectors.groupingBy(p -> card(p).faction()));
        List<Entry> out = new ArrayList<>();
        groups.values().stream().sorted(Comparator.comparingInt((List<PlayerInfo> l) -> order(card(l.get(0)))).thenComparing(l -> -l.size()).thenComparing(l -> card(l.get(0)).faction())).forEach(l -> {
            out.add(new Entry(null, card(l.get(0)), l.size()));
            l.stream().sorted(Comparator.comparingInt((PlayerInfo p) -> -card(p).rank().ordinal()).thenComparing(p -> p.getProfile().getName(), String.CASE_INSENSITIVE_ORDER)).forEach(p -> out.add(new Entry(p, card(p), 0)));
        });
        return out;
    }

    private static void head(GuiGraphics g, Entry e, float x, float y) {
        CardPacket.Card c = e.card;
        boolean none = c.faction().isEmpty();
        int colour = 0xFF000000 | (none ? 0x8E8E9A : c.colour());
        Draw.sideways(g, x, y + 1.5f, WIDE, ROW - 3, Draw.fade(colour, 0.34f), Draw.fade(colour, 0.04f));
        Draw.diamond(g, x + 8, y + ROW / 2, 2.8f, colour);
        String name = Draw.clip(Face.PIXEL, none ? "No faction" : c.faction(), 7, WIDE - 92);
        float at = x + 16 + Draw.text(g, Face.PIXEL, name, x + 16, y + ROW / 2 - Draw.half(Face.PIXEL, 7), 7, Theme.WHITE) + 7;
        String side = none ? "" : switch (c.relation()) {
            case OWN -> "Your faction";
            case ALLY -> "Ally";
            case ENEMY -> "Enemy";
            default -> "";
        };
        Draw.text(g, Face.TEXT, side, at, y + ROW / 2 - Draw.half(Face.TEXT, 6), 6, c.relation() == Faction.Relation.ENEMY ? Theme.RED : c.relation() == Faction.Relation.ALLY ? Theme.BLUE : Theme.GREEN);
        Draw.right(g, Face.PIXEL, String.valueOf(e.count), x + WIDE - 6, y + ROW / 2 - Draw.half(Face.PIXEL, 6.6f), 6.6f, 0xFFC9C8D2);
    }

    private static void row(GuiGraphics g, Entry e, float x, float y, boolean me) {
        CardPacket.Card c = e.card;
        float mid = y + (ROW - 1) / 2;
        Theme.box(g, x, y, WIDE, ROW - 1, me ? 0xFF3D3C4B : Theme.BOX);
        g.flush();
        g.pose().pushPose();
        g.pose().translate(x + 4, mid - 4, 0);
        PlayerFaceRenderer.draw(g, e.player.getSkinLocation(), 0, 0, 8);
        g.pose().popPose();
        float at = x + 17;
        if (c.rank() != Ranks.Rank.PLAYER) {
            float rw = Draw.width(Face.PIXEL, c.rank().title(), 5.4f) + 6;
            Draw.rect(g, at, mid - 3.8f, rw, 7.6f, 0xFF000000 | c.rank().fill);
            Draw.centre(g, Face.PIXEL, c.rank().title(), at + rw / 2, mid - Draw.half(Face.PIXEL, 5.4f), 5.4f, c.rank() == Ranks.Rank.VIP ? 0xFF17150F : Theme.WHITE);
            at += rw + 4;
        }
        float end = x + WIDE - 18;
        String points = c.points() > 0 ? c.points() + " pts" : "";
        float pw = Draw.width(Face.TEXT, points, 6);
        Draw.right(g, Face.TEXT, points, end, mid - Draw.half(Face.TEXT, 6), 6, Theme.YELLOW);
        float room = end - pw - 6 - at - (c.away() ? 24 : 0);
        String name = Draw.clip(Face.TEXT, e.player.getProfile().getName(), 7, room);
        at += Draw.text(g, me ? Face.BOLD : Face.TEXT, name, at, mid - Draw.half(Face.TEXT, 7), 7, c.away() ? Theme.MUTED : Theme.WHITE) + 5;
        if (c.away()) {
            Draw.rect(g, at, mid - 3.8f, 18, 7.6f, 0xFF5B5A67);
            Draw.centre(g, Face.PIXEL, "AFK", at + 9, mid - Draw.half(Face.PIXEL, 5.4f), 5.4f, Theme.WHITE);
        }
        int ping = e.player.getLatency();
        int bars = ping < 80 ? 4 : ping < 150 ? 3 : ping < 280 ? 2 : 1;
        for (int i = 0; i < 4; i++) {
            float bh = 2 + i * 1.8f;
            Draw.rect(g, x + WIDE - 13 + i * 2.4f, mid + 3.7f - bh, 1.7f, bh, i < bars ? bars > 2 ? Theme.GREEN : bars == 2 ? Theme.YELLOW : Theme.RED : 0xFF43424F);
        }
    }

    public static void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        List<PlayerInfo> all = List.copyOf(mc.player.connection.getOnlinePlayers());
        List<Entry> entries = entries(all);
        float k = Fit.base();
        float w = g.guiWidth() / k;
        int most = Math.max(1, Math.min(3, (int) ((w - 40 + GAP) / (WIDE + GAP))));
        int columns = Math.min(most, Math.max(1, (entries.size() + TALL - 1) / TALL));
        int shown = Math.min(entries.size(), columns * TALL);
        int rows = Math.min(TALL, (shown + columns - 1) / columns);
        float inner = columns * (WIDE + GAP) - GAP;
        Component foot = mc.gui.getTabList().footer;
        float high = 34 + rows * ROW + (foot == null ? 0 : 14) + (shown < entries.size() ? 11 : 0);
        float x = w / 2 - inner / 2;
        float y = 20;
        float before = Draw.scale;
        g.flush();
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        g.pose().translate(0, 0, 300);
        Draw.scale = k;
        Theme.sheet(g, x - 12, y - 9, inner + 24, high + 18);
        Theme.title(g, "Steelfront", x, y + 1, 14, Theme.RED);
        long away = all.stream().filter(p -> card(p).away()).count();
        String count = all.size() + " online" + (away > 0 ? ", " + away + " away" : "");
        Draw.right(g, Face.PIXEL, count, x + inner, y + 3, 7.2f, Theme.WHITE);
        PlayerInfo mine = mc.player.connection.getPlayerInfo(mc.player.getUUID());
        Draw.right(g, Face.TEXT, "Your ping " + (mine == null ? 0 : mine.getLatency()) + " ms", x + inner, y + 14, 6, Theme.MUTED);
        for (int i = 0; i < shown; i++) {
            Entry e = entries.get(i);
            float px = x + i / rows * (WIDE + GAP);
            float py = y + 28 + i % rows * ROW;
            if (e.player == null) {
                head(g, e, px, py);
            } else {
                row(g, e, px, py, e.player.getProfile().getId().equals(mc.player.getUUID()));
            }
        }
        float low = y + 32 + rows * ROW;
        if (shown < entries.size()) {
            long left = entries.subList(shown, entries.size()).stream().filter(e -> e.player != null).count();
            Draw.centre(g, Face.TEXT, "And " + left + " more", w / 2, low, 6.4f, 0xFFC9C8D2);
            low += 11;
        }
        if (foot != null) {
            Draw.centre(g, Face.TEXT, Draw.clip(Face.TEXT, foot.getString().replace('\n', ' '), 6.2f, inner), w / 2, low + 2, 6.2f, Theme.MUTED);
        }
        g.flush();
        g.pose().popPose();
        Draw.scale = before;
    }
}
