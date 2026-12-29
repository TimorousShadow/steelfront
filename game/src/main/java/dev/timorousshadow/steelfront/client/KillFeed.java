package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.FeedPacket;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.UUIDUtil;
import net.minecraft.util.Mth;

public class KillFeed {
    static final int WIDE = 260, TALL = 110;
    private static final int LIFE = 9000, ROWS = 5;
    private static final float ROW = 22;
    private static final List<Line> LINES = new ArrayList<>();

    private static class Line {
        FeedPacket packet;
        long born, seen;
        int count = 1;
    }

    private KillFeed() {
    }

    public static void receive(FeedPacket packet) {
        long now = Util.getMillis();
        for (Line line : LINES) {
            FeedPacket p = line.packet;
            if (packet.to() != FeedPacket.PLAYER && now - line.seen < 5000 && p.killer().equals(packet.killer()) && p.how().equals(packet.how()) && p.victim().equals(packet.victim())) {
                line.packet = packet;
                line.seen = now;
                line.count++;
                return;
            }
        }
        Line line = new Line();
        line.packet = packet;
        line.born = line.seen = now;
        LINES.add(line);
        while (LINES.size() > ROWS) {
            LINES.remove(0);
        }
    }

    static void clear() {
        LINES.clear();
    }

    static float base(float h) {
        var player = Minecraft.getInstance().player;
        return h - (Layout.riding() ? 218 : player != null && (GunKeys.holding() || player.getMainHandItem().getItem() instanceof dev.timorousshadow.steelfront.item.GunItem) ? 78 : 8);
    }

    static float tall() {
        return LINES.size() * ROW + (LINES.isEmpty() ? 0 : 5);
    }

    static boolean any() {
        LINES.removeIf(l -> Util.getMillis() - l.seen > LIFE);
        return !LINES.isEmpty();
    }

    static void draw(GuiGraphics g, float right, float bottom) {
        long now = Util.getMillis();
        for (int i = 0; i < LINES.size(); i++) {
            Line line = LINES.get(LINES.size() - 1 - i);
            float in = Mth.clamp((now - line.born) / 160f, 0, 1);
            float alpha = Math.min(in, Mth.clamp((LIFE - now + line.seen) / 600f, 0, 1));
            if (alpha > 0.03f) {
                row(g, line, right + (1 - in) * 14, bottom - (i + 1) * ROW, alpha);
            }
        }
    }

    private static void row(GuiGraphics g, Line line, float right, float y, float alpha) {
        FeedPacket p = line.packet;
        String me = Minecraft.getInstance().getUser().getName();
        boolean won = p.from() == FeedPacket.PLAYER && p.killer().equals(me);
        boolean lost = p.to() == FeedPacket.PLAYER && p.victim().equals(me);
        String killer = fit(p.killer(), 62);
        String how = fit(p.how(), 84);
        String victim = fit(p.victim(), 62) + (line.count > 1 ? " x" + line.count : "");
        String range = p.range() >= 3 ? p.range() + " m" : "";
        boolean icon = !p.tool().isEmpty();
        PlayerInfo one = p.from() == FeedPacket.PLAYER ? info(p.killer()) : null;
        PlayerInfo two = p.to() == FeedPacket.PLAYER ? info(p.victim()) : null;
        float middle = Math.max(icon ? 14 : 0, Math.max(Draw.width(Face.TEXT, how, icon ? 5 : 6), p.head() ? 38 : 0));
        float w = 10 + (killer.isEmpty() ? 0 : (p.from() == FeedPacket.PLAYER ? 13 : 0) + Draw.width(Face.TEXT, killer, 7) + 7) + middle + 7
            + (p.to() == FeedPacket.PLAYER ? 13 : 0) + Draw.width(Face.TEXT, victim, 7) + (range.isEmpty() ? 0 : Draw.width(Face.TEXT, range, 6) + 6);
        float high = ROW - 1.5f;
        float x = right - w;
        float text = y + high / 2 - 3.5f;
        Draw.rect(g, x, y, w, high, Draw.fade(won ? 0xE0641612 : lost ? 0xE03A1214 : 0xD0101115, alpha));
        x += 5;
        if (!killer.isEmpty()) {
            if (p.from() == FeedPacket.PLAYER) {
                face(g, one, p.killer(), x, y + high / 2 - 5, alpha);
                x += 13;
            }
            Draw.text(g, Face.TEXT, killer, x, text, 7, Draw.fade(ink(p.from(), won), alpha));
            x += Draw.width(Face.TEXT, killer, 7) + 7;
        }
        float mid = x + middle / 2;
        if (icon) {
            float shift = p.head() ? 12 : 0;
            if (alpha > 0.5f) {
                Draw.item(g, p.tool(), mid - 6.5f - shift, y + 0.4f, 13);
            }
            if (p.head()) {
                head(g, mid - 3, y + 3.2f, alpha);
            }
            Draw.centre(g, Face.TEXT, how, mid, y + 13.4f, 5, Draw.fade(0xFF9B9AA6, alpha));
        } else {
            Draw.centre(g, Face.TEXT, how, mid, text + 0.5f, 6, Draw.fade(0xFFB9B8C4, alpha));
        }
        x += middle + 7;
        if (p.to() == FeedPacket.PLAYER) {
            face(g, two, p.victim(), x, y + high / 2 - 5, alpha);
            x += 13;
        }
        Draw.text(g, Face.TEXT, victim, x, text, 7, Draw.fade(ink(p.to(), lost), alpha));
        x += Draw.width(Face.TEXT, victim, 7) + 6;
        Draw.text(g, Face.TEXT, range, x, text + 0.5f, 6, Draw.fade(0xFF8D8C9A, alpha));
    }

    private static PlayerInfo info(String name) {
        var link = Minecraft.getInstance().getConnection();
        return link == null ? null : link.getPlayerInfo(name);
    }

    private static void face(GuiGraphics g, PlayerInfo info, String name, float x, float y, float alpha) {
        if (alpha < 0.5f) {
            return;
        }
        g.flush();
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(10 / 8f, 10 / 8f, 1);
        PlayerFaceRenderer.draw(g, info == null ? DefaultPlayerSkin.getDefaultSkin(UUIDUtil.createOfflinePlayerUUID(name)) : info.getSkinLocation(), 0, 0, 8);
        g.pose().popPose();
    }

    private static void head(GuiGraphics g, float x, float y, float alpha) {
        Draw.rect(g, x, y, 22, 7.5f, Draw.fade(Theme.RED, alpha));
        Draw.text(g, Face.PIXEL, "Head", x + 11 - Draw.width(Face.PIXEL, "Head", 5) / 2, y + 1.2f, 5, Draw.fade(Theme.WHITE, alpha));
    }

    private static int ink(int kind, boolean me) {
        return me ? 0xFFFFC94A : kind == FeedPacket.PLAYER ? Theme.WHITE : 0xFFE0A08A;
    }

    private static String fit(String text, float most) {
        if (Draw.width(Face.TEXT, text, 7) <= most) {
            return text;
        }
        while (text.length() > 1 && Draw.width(Face.TEXT, text + "...", 7) > most) {
            text = text.substring(0, text.length() - 1);
        }
        return text.strip() + "...";
    }
}
