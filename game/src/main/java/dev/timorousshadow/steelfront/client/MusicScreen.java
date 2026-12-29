package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.music.Equalizer;
import dev.timorousshadow.steelfront.net.MusicPackets;
import dev.timorousshadow.steelfront.net.MusicPackets.Act;
import dev.timorousshadow.steelfront.net.MusicPackets.Song;
import dev.timorousshadow.steelfront.net.Net;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.IntConsumer;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class MusicScreen extends PaperScreen {
    private enum View { HOME, LIST, QUEUE, TONE }

    private record Zone(float x, float y, float w, float h, IntConsumer act) {
    }

    private static final int GREY = 0xFF5B5A67, SOFT = 0xFFC9C8D2, PANE = 0xFF17171C, LINE = 0xFF33323C;
    private static final float SIDE = 108, BAR = 48, ROW = 22;
    private static final int SEEK = 100, LOUD = 101;
    private final BlockPos pos;
    private final boolean pocket;
    private final List<Zone> zones = new ArrayList<>();
    private float[] clip;
    private View view = View.HOME;
    private String filter = "all", search = "", sure = "";
    private long since;
    private float scroll, most;
    private int drag = -1, level;
    private MusicPackets.Deck d;
    private boolean may, playing;

    public MusicScreen(BlockPos pos) {
        super(Component.literal("Music"), 560, 312);
        this.pos = pos;
        pocket = pos.equals(MusicPackets.POCKET);
        if (pocket && !Jukebox.DECKS.containsKey(pos)) {
            Pocket.push(0);
        }
    }

    public void show(String name) {
        view = View.valueOf(name);
        scroll = 0;
    }

    private static String time(float s) {
        return (int) s / 60 + ":" + String.format(Locale.ROOT, "%02d", (int) s % 60);
    }

    private boolean zone(float zx, float zy, float zw, float zh, IntConsumer act) {
        if (clip != null) {
            float right = Math.min(zx + zw, clip[0] + clip[2]), low = Math.min(zy + zh, clip[1] + clip[3]);
            zx = Math.max(zx, clip[0]);
            zy = Math.max(zy, clip[1]);
            zw = right - zx;
            zh = low - zy;
            if (zw <= 0 || zh <= 0) {
                return false;
            }
        }
        zones.add(new Zone(zx, zy, zw, zh, act));
        return drag < 0 && over(zx, zy, zw, zh);
    }

    private void send(Act act, String id, int value) {
        if (pocket) {
            Pocket.order(act, id, value);
        } else {
            Net.toServer(new MusicPackets.Order(pos, act, id, value));
        }
    }

    private void batch(List<Song> all, boolean mixed) {
        List<Song> list = new ArrayList<>(all);
        if (mixed) {
            Collections.shuffle(list);
        }
        if (pocket) {
            Pocket.batch(list);
        } else if (!list.isEmpty()) {
            Net.toServer(new MusicPackets.Batch(pos, list.stream().limit(51).map(Song::id).toList()));
        }
    }

    private void go(View to, String what) {
        view = to;
        filter = what;
        search = "";
        scroll = 0;
    }

    private List<Song> found() {
        String word = search.toLowerCase(Locale.ROOT);
        Set<String> liked = Settings.get().liked;
        return Jukebox.songs.stream().filter(s -> switch (filter) {
            case "all" -> true;
            case "liked" -> liked.contains(s.id());
            case "mine" -> s.mine();
            default -> s.style().equals(filter.substring(1));
        }).filter(s -> word.isEmpty() || (s.title() + " " + s.artist() + " " + s.style() + " " + s.name()).toLowerCase(Locale.ROOT).contains(word)).toList();
    }

    private static Song song(String id) {
        return Jukebox.songs.stream().filter(s -> s.id().equals(id)).findFirst().orElse(null);
    }

    private static void like(String id) {
        Set<String> liked = Settings.get().liked;
        if (!liked.remove(id)) {
            liked.add(id);
        }
        Settings.save();
    }

    private static void text(GuiGraphics g, Face face, String text, float x, float middle, float size, int colour) {
        Draw.text(g, face, text, x, middle - Draw.half(face, size), size, colour);
    }

    private static void arrow(GuiGraphics g, float x, float y, float r, boolean left, int colour) {
        float s = left ? -1 : 1;
        Draw.convex(g, colour, x - s * r * 0.7f, y - r, x + s * r, y, x - s * r * 0.7f, y + r);
    }

    private static void step(GuiGraphics g, float x, float y, float r, boolean left, int colour) {
        arrow(g, x - (left ? -1 : 1) * r * 0.25f, y, r, left, colour);
        Draw.rect(g, x + (left ? -r * 1.15f : r * 0.85f), y - r, r * 0.35f, r * 2, colour);
    }

    private static void go(GuiGraphics g, float x, float y, float r, boolean pause, boolean hot, boolean ready) {
        Draw.diamond(g, x, y, r * (hot ? 1.08f : 1), ready ? hot ? 0xFFFF5A48 : Theme.RED : LINE);
        int ink = ready ? Theme.WHITE : Theme.DIM;
        if (pause) {
            Draw.rect(g, x - r * 0.28f, y - r * 0.3f, r * 0.2f, r * 0.6f, ink);
            Draw.rect(g, x + r * 0.08f, y - r * 0.3f, r * 0.2f, r * 0.6f, ink);
        } else {
            arrow(g, x + r * 0.05f, y, r * 0.34f, false, ink);
        }
    }

    private static void heart(GuiGraphics g, float x, float y, float r, boolean on, boolean hot) {
        int c = on ? Theme.RED : hot ? Theme.WHITE : Theme.DIM;
        Draw.disc(g, x - r * 0.46f, y - r * 0.3f, r * 0.54f, c);
        Draw.disc(g, x + r * 0.46f, y - r * 0.3f, r * 0.54f, c);
        Draw.convex(g, c, x - r * 0.95f, y - r * 0.06f, x, y - r * 0.4f, x + r * 0.95f, y - r * 0.06f, x, y + r * 0.95f);
    }

    private boolean pill(GuiGraphics g, String name, float px, float py, float pw, float ph, boolean on, boolean ready, IntConsumer act) {
        boolean hot = ready && zone(px, py, pw, ph, act);
        Draw.round(g, px, py, pw, ph, ph / 2, on ? Theme.RED : hot ? 0xFF45444F : 0xFF2C2B36);
        Draw.centre(g, Face.BOLD, name, px + pw / 2, py + ph / 2 - Draw.half(Face.BOLD, 6.4f), 6.4f, !ready ? Theme.DIM : on || hot ? Theme.WHITE : SOFT);
        return hot;
    }

    private void slider(GuiGraphics g, float sx, float sy, float sw, float part, boolean hot) {
        Draw.round(g, sx, sy - 1.5f, sw, 3, 1.5f, LINE);
        if (part > 0.01f) {
            Draw.round(g, sx, sy - 1.5f, Math.max(3, sw * part), 3, 1.5f, hot ? 0xFFFF5A48 : Theme.RED);
        }
        if (hot) {
            Draw.diamond(g, sx + sw * part, sy, 4.4f, Theme.WHITE);
        }
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        zones.clear();
        clip = null;
        var v = Jukebox.DECKS.get(pos);
        d = v == null ? null : v.deck;
        may = d != null && d.may();
        playing = d != null && !d.song().isEmpty();
        side(g);
        Theme.box(g, x + SIDE + 14, y + 10, sheetW - SIDE - 24, sheetH - BAR - 24, PANE);
        switch (view) {
            case HOME -> home(g);
            case LIST -> list(g);
            case QUEUE -> queue(g);
            case TONE -> tone(g);
        }
        clip = null;
        bar(g, v);
    }

    private void link(GuiGraphics g, String name, float ly, boolean on, int count, Runnable act) {
        boolean hot = zone(x + 12, ly, SIDE - 4, 15, b -> act.run());
        if (on || hot) {
            Theme.box(g, x + 12, ly, SIDE - 4, 15, on ? 0xFF33323E : 0xFF26252E);
        }
        Draw.diamond(g, x + 20, ly + 7.5f, 2.6f, on ? Theme.RED : GREY);
        text(g, on ? Face.BOLD : Face.TEXT, Draw.clip(Face.BOLD, name, 7, 66), x + 27, ly + 7.5f, 7, on || hot ? Theme.WHITE : SOFT);
        if (count >= 0) {
            Draw.right(g, Face.TEXT, count + "", x + SIDE + 2, ly + 7.5f - Draw.half(Face.TEXT, 6), 6, Theme.MUTED);
        }
    }

    private void side(GuiGraphics g) {
        Draw.text(g, Face.TITLE, "Steelwave", x + 14, y + 13, 14, Theme.WHITE);
        Draw.text(g, Face.TEXT, pocket ? "Pocket player" : "Jukebox", x + 14, y + 32, 6.4f, Theme.MUTED);
        List<Song> all = Jukebox.songs;
        float ly = y + 46;
        link(g, "Home", ly, view == View.HOME, -1, () -> go(View.HOME, "all"));
        link(g, "All songs", ly += 16, view == View.LIST && filter.equals("all"), all.size(), () -> go(View.LIST, "all"));
        link(g, "Favourites", ly += 16, view == View.LIST && filter.equals("liked"), (int) all.stream().filter(s -> Settings.get().liked.contains(s.id())).count(), () -> go(View.LIST, "liked"));
        link(g, "Added by me", ly += 16, view == View.LIST && filter.equals("mine"), (int) all.stream().filter(Song::mine).count(), () -> go(View.LIST, "mine"));
        link(g, "Queue", ly += 16, view == View.QUEUE, d == null ? 0 : d.queue().size(), () -> go(View.QUEUE, "all"));
        link(g, "Equalizer", ly += 16, view == View.TONE, -1, () -> go(View.TONE, "all"));
        List<String> styles = all.stream().map(Song::style).filter(s -> !s.isEmpty()).distinct().sorted(java.util.Comparator.comparingLong(s -> -all.stream().filter(o -> o.style().equals(s)).count())).limit(pocket ? 4 : 3).toList();
        ly += 20;
        if (!styles.isEmpty()) {
            Draw.text(g, Face.BOLD, "Styles", x + 14, ly, 6.4f, Theme.MUTED);
            ly += 10;
            for (String s : styles) {
                link(g, s, ly, view == View.LIST && filter.equals("#" + s), -1, () -> go(View.LIST, "#" + s));
                ly += 16;
            }
        }
        float low = y + sheetH - BAR - 30;
        if (!pocket) {
            pill(g, "Turn the screen", x + 12, low - 18, SIDE - 4, 14, false, may, b -> send(Act.TURN, "", 0));
        }
        pill(g, "Add songs", x + 12, low, SIDE - 4, 14, false, true, b -> {
            minecraft.player.connection.sendCommand("music upload");
            onClose();
        });
    }

    private void field(GuiGraphics g) {
        float fx = x + sheetW - 178;
        Draw.round(g, fx, y + 17, 134, 15, 7.5f, 0xFF26252E);
        boolean blink = Util.getMillis() / 500 % 2 == 0;
        text(g, Face.TEXT, search.isEmpty() ? "Type to search" : search + (blink ? "_" : ""), fx + 9, y + 24.5f, 6.8f, search.isEmpty() ? Theme.MUTED : Theme.WHITE);
        if (!search.isEmpty()) {
            zone(fx + 116, y + 17, 18, 15, b -> search = "");
            text(g, Face.BOLD, "x", fx + 121, y + 24, 7, SOFT);
        }
    }

    private void window(GuiGraphics g, float wy, float wh, float total) {
        float wx = x + SIDE + 18;
        most = Math.max(0, total - wh);
        scroll = Mth.clamp(scroll, 0, most);
        clip = new float[]{wx, wy, sheetW - SIDE - 36, wh};
        if (most > 0) {
            float bar = Math.max(14, wh * wh / total);
            Draw.round(g, x + sheetW - 15, wy + (wh - bar) * scroll / most, 2.4f, bar, 1.2f, GREY);
        }
        Draw.window(g, wx, wy, clip[2], wh);
    }

    private void home(GuiGraphics g) {
        float left = x + SIDE + 24;
        Draw.text(g, Face.TITLE, "Home", left, y + 17, 16, Theme.WHITE);
        field(g);
        if (Jukebox.songs.isEmpty()) {
            Draw.centre(g, Face.TEXT, "No songs yet. Press Add songs to upload the first one", x + SIDE + 14 + (sheetW - SIDE - 24) / 2, y + 136, 7.4f, Theme.MUTED);
            return;
        }
        List<Song> liked = Jukebox.songs.stream().filter(s -> Settings.get().liked.contains(s.id())).limit(5).toList();
        List<Song> all = new ArrayList<>(Jukebox.songs);
        Collections.reverse(all);
        float top = liked.isEmpty() ? 0 : 120;
        window(g, y + 39, sheetH - BAR - 55, top + 14 + (all.size() + 4) / 5 * 104);
        float at = y + 40 - scroll;
        if (!liked.isEmpty()) {
            Draw.text(g, Face.BOLD, "Your favourites", left, at, 8.4f, Theme.WHITE);
            cards(g, liked, left, at + 13);
        }
        Draw.text(g, Face.BOLD, "All songs", left, at + top, 8.4f, Theme.WHITE);
        cards(g, all, left, at + top + 13);
        Draw.unwindow(g);
    }

    private void cards(GuiGraphics g, List<Song> list, float left, float top) {
        for (int i = 0; i < list.size(); i++) {
            float cx = left + i % 5 * 82.5f, cy = top + i / 5 * 104;
            if (cy + 100 < clip[1] || cy > clip[1] + clip[3]) {
                continue;
            }
            Song s = list.get(i);
            boolean on = playing && d.song().equals(s.id());
            boolean hot = zone(cx, cy, 76, 98, b -> {
                if (b == 1) {
                    send(Act.ADD, s.id(), 0);
                } else {
                    send(on ? Act.PAUSE : Act.PLAY, s.id(), 0);
                }
            });
            Theme.box(g, cx, cy, 76, 98, on ? 0xFF33323E : hot ? 0xFF2C2B36 : 0xFF202027);
            Cover.draw(g, s.id(), s.cover(), cx + 5, cy + 5, 66);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, s.title(), 7, 66), cx + 5, cy + 75, 7, on ? Theme.YELLOW : Theme.WHITE);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, s.artist(), 6, 66), cx + 5, cy + 86, 6, Theme.MUTED);
            if (hot && may || on) {
                Draw.lift(g, 200, () -> go(g, cx + 59, cy + 59, 11, on && !d.paused(), hot, true));
            }
        }
    }

    private String name() {
        return switch (filter) {
            case "all" -> "All songs";
            case "liked" -> "Favourites";
            case "mine" -> "Added by me";
            default -> filter.substring(1);
        };
    }

    private void list(GuiGraphics g) {
        List<Song> all = found();
        float left = x + SIDE + 24;
        if (all.isEmpty()) {
            Theme.box(g, left, y + 40, 40, 40, 0xFF26252E);
            heart(g, left + 20, y + 60, 9, filter.equals("liked"), false);
        } else {
            Cover.draw(g, all.get(0).id(), all.get(0).cover(), left, y + 40, 40);
        }
        Draw.text(g, Face.TITLE, Draw.clip(Face.TITLE, name(), 16, 220), left, y + 17, 16, Theme.WHITE);
        field(g);
        int total = Math.round((float) all.stream().mapToDouble(Song::length).sum() / 60);
        Draw.text(g, Face.TEXT, (all.size() == 1 ? "1 song" : all.size() + " songs") + ", " + total + " min", left + 50, y + 43, 7, SOFT);
        boolean ready = may && !all.isEmpty();
        pill(g, "Play all", left + 50, y + 59, 54, 16, true, ready, b -> batch(all, false));
        pill(g, "Shuffle", left + 109, y + 59, 54, 16, false, ready, b -> batch(all, true));
        if (all.isEmpty()) {
            String why = !search.isEmpty() ? "No song matches" : filter.equals("liked") ? "Press the heart on a song to keep it here" : filter.equals("mine") ? "Songs you upload show up here" : "No songs yet";
            Draw.centre(g, Face.TEXT, why, x + SIDE + 14 + (sheetW - SIDE - 24) / 2, y + 160, 7.4f, Theme.MUTED);
            return;
        }
        window(g, y + 86, sheetH - BAR - 102, all.size() * ROW);
        for (int i = 0; i < all.size(); i++) {
            float ry = y + 86 + i * ROW - scroll;
            if (ry + ROW < clip[1] || ry > clip[1] + clip[3]) {
                continue;
            }
            row(g, all.get(i), i, left - 4, ry);
        }
        Draw.unwindow(g);
    }

    private void row(GuiGraphics g, Song s, int i, float rx, float ry) {
        boolean on = playing && d.song().equals(s.id());
        float mid = ry + 10.5f;
        boolean hot = zone(rx, ry, 412, ROW - 1, b -> {
            if (may) {
                send(b == 1 ? Act.ADD : on ? Act.PAUSE : Act.PLAY, s.id(), 0);
            }
        });
        if (on || hot) {
            Theme.box(g, rx, ry, 412, ROW - 1, on ? 0xFF33323E : 0xFF26252E);
        }
        if (hot && may) {
            arrow(g, rx + 13, mid, 4, false, Theme.WHITE);
        } else if (on) {
            for (int n = 0; n < 3; n++) {
                float tall = d.paused() ? 2 : 3 + 5 * Math.abs(Mth.sin(Util.getMillis() / 260f + n * 1.7f));
                Draw.rect(g, rx + 9 + n * 3, mid + 4 - tall, 2, tall, Theme.RED);
            }
        } else {
            Draw.centre(g, Face.TEXT, i + 1 + "", rx + 13, mid - Draw.half(Face.TEXT, 6.4f), 6.4f, Theme.MUTED);
        }
        Cover.draw(g, s.id(), s.cover(), rx + 26, ry + 2, 17);
        Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, s.title(), 7, 165), rx + 49, ry + 3, 7, on ? Theme.YELLOW : Theme.WHITE);
        Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, s.artist(), 6, 165), rx + 49, ry + 12.2f, 6, Theme.MUTED);
        text(g, Face.TEXT, Draw.clip(Face.TEXT, s.style(), 6.2f, 62), rx + 222, mid, 6.2f, Theme.MUTED);
        if (s.mine()) {
            boolean ask = sure.equals(s.id()) && Util.getMillis() - since < 3000;
            pill(g, ask ? "Sure?" : "Delete", rx + 288, ry + 4, 34, 13, ask, true, b -> {
                if (ask) {
                    Net.toServer(new MusicPackets.Order(pos, Act.DELETE, s.id(), 0));
                    sure = "";
                } else {
                    sure = s.id();
                    since = Util.getMillis();
                }
            });
        }
        boolean near = zone(rx + 326, ry, 18, ROW - 1, b -> like(s.id()));
        heart(g, rx + 335, mid, 4.2f, Settings.get().liked.contains(s.id()), near);
        Draw.right(g, Face.TEXT, time(s.length()), rx + 372, mid - Draw.half(Face.TEXT, 6.4f), 6.4f, Theme.MUTED);
        pill(g, "+", rx + 382, ry + 4, 22, 13, false, may, b -> send(Act.ADD, s.id(), 0));
    }

    private void queue(GuiGraphics g) {
        float left = x + SIDE + 24;
        Draw.text(g, Face.TITLE, "Queue", left, y + 17, 16, Theme.WHITE);
        List<String> all = d == null ? List.of() : d.queue();
        pill(g, "Stop and clear", x + sheetW - 118, y + 17, 74, 15, false, may && (playing || !all.isEmpty()), b -> send(Act.STOP, "", 0));
        if (all.isEmpty()) {
            Draw.centre(g, Face.TEXT, "Nothing is waiting. Press + on a song to add it", x + SIDE + 14 + (sheetW - SIDE - 24) / 2, y + 136, 7.4f, Theme.MUTED);
            return;
        }
        window(g, y + 40, sheetH - BAR - 56, all.size() * ROW);
        for (int i = 0; i < all.size(); i++) {
            float ry = y + 40 + i * ROW - scroll, rx = left - 4;
            if (ry + ROW < clip[1] || ry > clip[1] + clip[3]) {
                continue;
            }
            String id = all.get(i);
            Song s = song(id);
            if (over(rx, ry, 412, ROW - 1)) {
                Theme.box(g, rx, ry, 412, ROW - 1, 0xFF26252E);
            }
            Draw.centre(g, Face.TEXT, i + 1 + "", rx + 13, ry + 10.5f - Draw.half(Face.TEXT, 6.4f), 6.4f, Theme.MUTED);
            Cover.draw(g, id, s != null && s.cover(), rx + 26, ry + 2, 17);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, s == null ? "Removed song" : s.title(), 7, 250), rx + 49, ry + 3, 7, Theme.WHITE);
            Draw.text(g, Face.TEXT, s == null ? "" : Draw.clip(Face.TEXT, s.artist(), 6, 250), rx + 49, ry + 12.2f, 6, Theme.MUTED);
            Draw.right(g, Face.TEXT, s == null ? "" : time(s.length()), rx + 352, ry + 10.5f - Draw.half(Face.TEXT, 6.4f), 6.4f, Theme.MUTED);
            int at = i;
            pill(g, "Remove", rx + 364, ry + 4, 40, 13, false, may, b -> send(Act.DROP, id, at));
        }
        Draw.unwindow(g);
    }

    private float slot(int i) {
        return x + SIDE + 60 + i * 67.5f;
    }

    private void tone(GuiGraphics g) {
        float left = x + SIDE + 24;
        Draw.text(g, Face.TITLE, "Equalizer", left, y + 17, 16, Theme.WHITE);
        List<Integer> now = d == null ? Equalizer.FLAT : d.tone();
        float px = left, py = y + 40;
        for (int i = 0; i < Equalizer.STYLES.length; i++) {
            float pw = Draw.width(Face.BOLD, Equalizer.STYLES[i], 6.4f) + 16;
            if (px + pw > x + sheetW - 18) {
                px = left;
                py += 18;
            }
            int pick = i;
            pill(g, Equalizer.STYLES[i], px, py, pw, 15, now.equals(Equalizer.PRESETS.get(i)), may, b -> {
                if (!pocket) {
                    Jukebox.DECKS.get(pos).deck = d.with(Equalizer.PRESETS.get(pick));
                }
                send(Act.PRESET, "", pick);
            });
            px += pw + 5;
        }
        float high = 104, top = y + 102, zero = top + high / 2;
        Draw.rect(g, left, zero - 0.4f, 412, 0.8f, 0xFF3A3947);
        for (int i = 0; i < Equalizer.NAMES.length; i++) {
            int band = i;
            int v = drag == i ? level : now.get(i);
            float cx = slot(i), at = zero - v * high / 2 / Equalizer.MOST;
            boolean hot = may && zone(cx - 26, top - 6, 52, high + 12, b -> {
                if (b == 1) {
                    set(band, 0);
                } else {
                    drag = band;
                    slide();
                }
            }) || drag == i;
            Draw.centre(g, Face.BOLD, (v > 0 ? "+" : "") + v + "%", cx, y + 85, 7, v == 0 ? Theme.MUTED : Theme.WHITE);
            Draw.round(g, cx - 2, top, 4, high, 2, LINE);
            if (v != 0) {
                Draw.rect(g, cx - 2, Math.min(at, zero), 4, Math.abs(at - zero), v > 0 ? Theme.RED : Theme.BLUE);
            }
            Draw.diamond(g, cx, at, hot ? 8 : 7, hot ? Theme.WHITE : SOFT);
            Draw.centre(g, Face.BOLD, Equalizer.NAMES[i], cx, y + 214, 6.8f, SOFT);
            Draw.centre(g, Face.TEXT, Equalizer.TONES[i], cx, y + 224, 5.8f, Theme.MUTED);
        }
        Draw.text(g, Face.TEXT, may ? "Drag a slider, or right-click it for 0. " + (pocket && !Pocket.speaker() ? "Only you hear this." : "Everyone nearby hears it.") : "The owners of this land choose the sound", left, y + 236, 6.2f, Theme.MUTED);
    }

    private void bar(GuiGraphics g, Jukebox.View v) {
        float by = y + sheetH - BAR - 7, bx = x + 10, bw = sheetW - 20;
        Theme.box(g, bx, by, bw, BAR, 0xFF202027);
        float mid = by + BAR / 2;
        if (playing) {
            Cover.draw(g, d.song(), d.cover(), bx + 7, by + 7, 34);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, d.title(), 7.6f, 88), bx + 48, by + 13, 7.6f, Theme.WHITE);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, d.artist(), 6.4f, 88), bx + 48, by + 26, 6.4f, Theme.MUTED);
            boolean near = zone(bx + 138, mid - 9, 18, 18, b -> like(d.song()));
            heart(g, bx + 147, mid, 5, Settings.get().liked.contains(d.song()), near);
        } else {
            Draw.text(g, Face.BOLD, "Nothing playing", bx + 12, by + 13, 7.6f, SOFT);
            Draw.text(g, Face.TEXT, may ? "Choose a song to start" : "The owners of this land choose", bx + 12, by + 26, 6.4f, Theme.MUTED);
        }
        float cx = x + sheetW / 2, cy = by + 16;
        int mode = d == null ? 0 : d.mode();
        boolean ready = may && playing;
        pill(g, "Shuffle", cx - 98, cy - 6.5f, 42, 13, mode == 2, may, b -> send(Act.MODE, "", mode == 2 ? 0 : 2));
        pill(g, "Repeat", cx + 56, cy - 6.5f, 42, 13, mode == 1, may, b -> send(Act.MODE, "", mode == 1 ? 0 : 1));
        boolean back = ready && zone(cx - 42, cy - 10, 20, 20, b -> send(Act.BACK, "", 0));
        step(g, cx - 32, cy, 5, true, ready ? back ? Theme.WHITE : SOFT : Theme.DIM);
        boolean skip = ready && zone(cx + 22, cy - 10, 20, 20, b -> send(Act.SKIP, "", 0));
        step(g, cx + 32, cy, 5, false, ready ? skip ? Theme.WHITE : SOFT : Theme.DIM);
        boolean play = ready && zone(cx - 13, cy - 13, 26, 26, b -> send(Act.PAUSE, "", 0));
        go(g, cx, cy, 13, playing && !d.paused(), play, ready);
        float length = playing ? Math.max(1, d.length()) : 1;
        float at = !playing ? 0 : drag == SEEK ? level / 1000f : Mth.clamp(v.elapsed(), 0, length);
        float sx = cx - 92, sw = 184;
        boolean seek = ready && zone(sx - 3, by + 34, sw + 6, 10, b -> {
            drag = SEEK;
            slide();
        }) || drag == SEEK;
        slider(g, sx, by + 39, sw, at / length, seek);
        Draw.right(g, Face.TEXT, time(at), sx - 6, by + 39 - Draw.half(Face.TEXT, 6), 6, Theme.MUTED);
        text(g, Face.TEXT, playing ? Jukebox.loading(d.song()) ? "Loading" : time(length) : "0:00", sx + sw + 6, by + 39, 6, Theme.MUTED);
        int loud = drag == LOUD ? level : d == null ? 60 : d.volume();
        float vx = x + sheetW - 92;
        text(g, Face.TEXT, "Volume", vx - 32, mid - 5, 6.4f, SOFT);
        boolean vol = may && zone(vx - 3, mid - 10, 66, 12, b -> {
            drag = LOUD;
            slide();
        }) || drag == LOUD;
        slider(g, vx, mid - 5, 60, loud / 100f, vol);
        int speakers = d == null ? 0 : d.speakers().size();
        String note = speakers == 0 ? "No speakers nearby" : speakers == 1 ? "1 speaker joined" : speakers + " speakers joined";
        Draw.right(g, Face.TEXT, loud + "%", x + sheetW - 16, mid - 5 - Draw.half(Face.TEXT, 6), 6, Theme.MUTED);
        if (pocket) {
            pill(g, "Earphones", vx - 32, mid + 4, 53, 12, !Pocket.speaker(), true, b -> Pocket.speaker(false));
            pill(g, "Speaker", vx + 24, mid + 4, 44, 12, Pocket.speaker(), true, b -> Pocket.speaker(true));
        } else {
            text(g, Face.TEXT, note, vx - 32, mid + 9, 6, Theme.MUTED);
        }
    }

    private void slide() {
        if (drag == SEEK) {
            level = Math.round(Mth.clamp((mx - (x + sheetW / 2 - 92)) / 184, 0, 1) * (d == null ? 0 : d.length()) * 1000);
        } else if (drag == LOUD) {
            level = Mth.clamp(Math.round((mx - (x + sheetW - 92)) / 60 * 20) * 5, pocket ? 0 : 10, 100);
        } else if (drag >= 0) {
            int v = Math.round((y + 102 + 52 - my) / 52 * Equalizer.MOST / 10) * 10;
            level = Math.abs(v) < 20 ? 0 : Mth.clamp(v, -Equalizer.MOST, Equalizer.MOST);
        }
    }

    private void set(int band, int v) {
        if (d == null || d.tone().get(band) == v) {
            return;
        }
        if (!pocket) {
            List<Integer> all = new ArrayList<>(d.tone());
            all.set(band, v);
            Jukebox.DECKS.get(pos).deck = d.with(all);
        }
        send(Act.TONE, "", band << 11 | v + Equalizer.MOST);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (drag < 0) {
            return super.mouseDragged(mouseX, mouseY, button, dx, dy);
        }
        place(mouseX, mouseY);
        slide();
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        int was = drag;
        drag = -1;
        if (was == SEEK) {
            send(Act.SEEK, "", level);
        } else if (was == LOUD) {
            send(Act.VOLUME, "", level);
        } else if (was >= 0) {
            set(was, level);
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    protected boolean press(int button) {
        for (int i = zones.size() - 1; i >= 0; i--) {
            Zone z = zones.get(i);
            if (over(z.x, z.y, z.w, z.h)) {
                click(1);
                z.act.accept(button);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double by) {
        scroll = Mth.clamp(scroll - (float) by * 26, 0, most);
        return true;
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (c >= ' ' && c != '\u00A7' && search.length() < 26 && (view == View.HOME || view == View.LIST)) {
            view = View.LIST;
            search += c;
            scroll = 0;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            scroll = 0;
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
