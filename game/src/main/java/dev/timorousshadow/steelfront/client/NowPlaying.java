package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.music.Speakers;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class NowPlaying {
    static final int WIDE = 164, HIGH = 42, MOST = 4;
    private static final Map<BlockPos, Long> SEEN = new HashMap<>();
    private static List<Row> rows = List.of();
    private static long looked;

    private record Row(BlockPos pos, Jukebox.View view, float loud) {
    }

    private NowPlaying() {
    }

    private static float loud(Jukebox.View v, Vec3 ears) {
        if (v.pocket()) {
            return v.deck.volume() / 100f;
        }
        return Speakers.mix(ears, new Vec3(0, 0, 1), Jukebox.places(v), v.carried() ? Speakers.CARRIED : Speakers.RANGE).volume() * v.deck.volume() / 100f * (Pocket.on() ? 0.2f : 1);
    }

    static boolean any() {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            rows = List.of();
            return false;
        }
        long now = Util.getMillis();
        if (now - looked > 250) {
            looked = now;
            rows = Jukebox.DECKS.entrySet().stream().filter(e -> !e.getValue().deck.song().isEmpty() && !e.getValue().deck.paused() && e.getValue().elapsed() <= e.getValue().deck.length())
                .map(e -> new Row(e.getKey(), e.getValue(), loud(e.getValue(), player.getEyePosition()))).filter(r -> r.loud > 0.01f).sorted(Comparator.comparingDouble(r -> -r.loud)).limit(MOST).toList();
            SEEN.keySet().retainAll(rows.stream().map(Row::pos).toList());
        }
        return !rows.isEmpty();
    }

    static float[] spot(float w, float h) {
        int n = Math.max(1, rows.size());
        return new float[]{w - 8 - WIDE, KillFeed.base(h) - KillFeed.tall() - n * (HIGH + 4), WIDE, n * (HIGH + 4)};
    }

    private static String time(float s) {
        return (int) s / 60 + ":" + String.format(java.util.Locale.ROOT, "%02d", (int) s % 60);
    }

    static void draw(GuiGraphics g, float w, float h) {
        float[] b = spot(w, h);
        long now = Util.getMillis();
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            var d = r.view.deck;
            float in = Mth.clamp((now - SEEN.computeIfAbsent(r.pos, k -> now)) / 350f, 0, 1), ease = 1 - (1 - in) * (1 - in);
            float x = b[0] + (1 - ease) * (WIDE + 12), y = b[1] + i * (HIGH + 4);
            int colour = i == 0 ? Theme.RED : 0xFF6C6B7A;
            float at = Mth.clamp(r.view.elapsed(), 0, d.length()), side = 34;
            Alert.strip(g, x + side, y + 2, WIDE - side, 21, 0xB0101115);
            Draw.rect(g, x, y + 2, side, side, 0xFFF4F3F8);
            Draw.rect(g, x + 1, y + 3, side - 2, side - 2, 0xFF19181D);
            Cover.draw(g, d.song(), d.cover(), x + 2, y + 4, side - 4);
            String clock = time(at) + " / " + time(d.length());
            float tx = x + side + 5, room = WIDE - side - 5;
            Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, d.title(), 7.2f, room), tx, y + 4.6f, 7.2f, Theme.WHITE);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, d.artist(), 6.2f, room), tx, y + 14.4f, 6.2f, 0xFFD6D5DE);
            Theme.stripes(g, x + side, y + 25, WIDE - side, 11, Mth.clamp(at / Math.max(1, d.length()), 0, 1), colour, now % 2000 / 200f);
            Draw.centre(g, Face.PIXEL, clock, x + side + (WIDE - side) / 2f, y + 30.5f - Draw.half(Face.PIXEL, 6), 6, Theme.WHITE);
        }
    }
}
