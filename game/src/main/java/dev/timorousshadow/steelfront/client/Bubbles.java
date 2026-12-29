package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.faction.FactionEvents.Channel;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

final class Bubbles {
    private static final float WIDE = 124, LINE = 9;
    private static final int LINES = 3, KEEP = 2;
    private static final Map<UUID, ArrayDeque<Say>> SAID = new HashMap<>();

    private record Say(List<FormattedCharSequence> rows, float wide, boolean cut, Channel channel, long at, long stay, String web) {
    }

    private Bubbles() {
    }

    static void clear() {
        SAID.clear();
    }

    static void say(UUID who, Component text, Channel channel) {
        String web = dev.timorousshadow.steelfront.net.Emotes.web(text.getString());
        web = WebGif.shows(web) ? web : null;
        if (web != null) {
            ArrayDeque<Say> all = SAID.computeIfAbsent(who, k -> new ArrayDeque<>());
            all.addFirst(new Say(List.of(), 60, false, channel, Util.getMillis(), 7000, web));
            while (all.size() > KEEP) {
                all.removeLast();
            }
            return;
        }
        List<FormattedCharSequence> rows = ChatText.wrap(text, WIDE, 0);
        if (rows.isEmpty() || text.getString().isBlank()) {
            return;
        }
        boolean cut = rows.size() > LINES;
        rows = List.copyOf(rows.subList(0, Math.min(LINES, rows.size())));
        float wide = 0;
        for (int i = 0; i < rows.size(); i++) {
            wide = Math.max(wide, ChatText.width(rows.get(i), 0) + (cut && i == rows.size() - 1 ? 8 : 0));
        }
        ArrayDeque<Say> all = SAID.computeIfAbsent(who, k -> new ArrayDeque<>());
        all.addFirst(new Say(rows, Math.max(12, wide), cut, channel, Util.getMillis(), Mth.clamp(3500 + text.getString().length() * 60, 4000, 10000), null));
        while (all.size() > KEEP) {
            all.removeLast();
        }
    }

    private static int tint(Channel channel) {
        return switch (channel) {
            case GLOBAL -> 0xFF2A2B35;
            case LOCAL -> 0xFF5C4A16;
            case FACTION -> 0xFF1E5A38;
            case ALLY -> 0xFF254A73;
        };
    }

    static void draw(GuiGraphics g, UUID who, float base, float alpha) {
        float foot = base - 6;
        boolean newest = true;
        Channel writes = Typing.channel(who);
        if (writes != null) {
            int edge = Draw.fade(Draw.mix(tint(writes), 0xFFFFFFFF, 0.3f), alpha);
            int fill = Draw.fade(tint(writes), alpha);
            Draw.round(g, -12.7f, foot - 12.7f, 25.4f, 13.4f, 4.7f, edge);
            Draw.convex(g, edge, 4.8f, foot, 0, foot + 5.6f, -4.8f, foot);
            Draw.round(g, -12, foot - 12, 24, 12, 4, fill);
            Draw.convex(g, fill, 4, foot - 0.6f, 0, foot + 4.4f, -4, foot - 0.6f);
            for (int i = 0; i < 3; i++) {
                float lift = Typing.dot(i);
                Draw.round(g, -7.1f + i * 5.6f, foot - 7.5f - lift * 2, 3, 3, 1.5f, Draw.fade(Draw.mix(0xFF9A99A6, 0xFFFFFFFF, lift), alpha));
            }
            foot -= 14.5f;
            newest = false;
        }
        ArrayDeque<Say> all = SAID.get(who);
        if (all == null) {
            return;
        }
        long now = Util.getMillis();
        all.removeIf(s -> now - s.at > s.stay);
        if (all.isEmpty()) {
            SAID.remove(who);
            return;
        }
        for (Iterator<Say> it = all.iterator(); it.hasNext(); newest = false) {
            Say s = it.next();
            float in = Mth.clamp((now - s.at) / 160f, 0, 1);
            float out = Mth.clamp((s.stay - (now - s.at)) / 400f, 0, 1);
            float grow = 1 - (1 - in) * (1 - in) * 0.35f;
            float see = alpha * in * out * (newest ? 1 : 0.7f);
            float w = (s.web == null ? s.wide : WebGif.wide(s.web, 36)) + 14;
            float h = (s.web == null ? s.rows.size() * LINE : 36) + 7;
            if (see > 0.05f) {
                g.flush();
                g.pose().pushPose();
                g.pose().translate(0, foot, 0);
                g.pose().scale(grow, grow, 1);
                int edge = Draw.fade(Draw.mix(tint(s.channel), 0xFFFFFFFF, 0.3f), see);
                int fill = Draw.fade(tint(s.channel), see);
                Draw.round(g, -w / 2 - 0.7f, -h - 0.7f, w + 1.4f, h + 1.4f, 4.7f, edge);
                if (newest) {
                    Draw.convex(g, edge, 4.8f, 0, 0, 5.6f, -4.8f, 0);
                }
                Draw.round(g, -w / 2, -h, w, h, 4, fill);
                if (newest) {
                    Draw.convex(g, fill, 4, -0.6f, 0, 4.4f, -4, -0.6f);
                }
                if (s.web != null) {
                    WebGif.draw(g, s.web, -w / 2 + 7, -h + 3.5f, w - 14, 36, 0, 1, see);
                }
                for (int i = 0; i < s.rows.size(); i++) {
                    float rw = ChatText.width(s.rows.get(i), 0);
                    boolean more = s.cut && i == s.rows.size() - 1;
                    float x = -(rw + (more ? 8 : 0)) / 2;
                    float y = -h + 3.5f + i * LINE + LINE / 2;
                    ChatText.draw(g, s.rows.get(i), x, y - Draw.half(Draw.Face.TEXT, ChatText.SIZE), 0, 0xFFFFFF, see);
                    if (more) {
                        for (int d = 0; d < 3; d++) {
                            Draw.rect(g, x + rw + 1.5f + d * 2.2f, y + 1.6f, 1.1f, 1.1f, Draw.fade(0xFFFFFFFF, see));
                        }
                    }
                }
                g.flush();
                g.pose().popPose();
            }
            foot -= h + 2.5f;
        }
    }
}
