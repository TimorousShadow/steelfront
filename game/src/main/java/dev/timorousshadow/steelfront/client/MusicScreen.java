package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.MusicPackets;
import dev.timorousshadow.steelfront.net.MusicPackets.Act;
import dev.timorousshadow.steelfront.net.MusicPackets.Song;
import dev.timorousshadow.steelfront.net.Net;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.Locale;

public class MusicScreen extends PaperScreen {
    private static final int GREY = 0xFF5B5A67, BLUE = 0xFF2F5FA8, ROWS = 8;
    private static final String[] MODES = {"Play once", "Repeat song", "Shuffle all"};
    private final BlockPos pos;
    private String search = "", sure = "";
    private long since;
    private int slid;

    public MusicScreen(BlockPos pos) {
        super(Component.literal("Music"), 480, 268);
        this.pos = pos;
    }

    private MusicPackets.Deck deck() {
        var v = Jukebox.DECKS.get(pos);
        return v == null ? null : v.deck;
    }

    private List<Song> found() {
        String word = search.toLowerCase(Locale.ROOT);
        return Jukebox.songs.stream().filter(s -> (s.title() + " " + s.artist() + " " + s.style() + " " + s.name()).toLowerCase(Locale.ROOT).contains(word)).toList();
    }

    private static String time(float s) {
        return (int) s / 60 + ":" + String.format(Locale.ROOT, "%02d", (int) s % 60);
    }

    private void key(GuiGraphics g, String text, float bx, float by, float bw, int colour, boolean on) {
        Theme.solid(g, text, bx, by, bw, 18, colour, on, on && over(bx, by, bw, 18), false);
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        MusicPackets.Deck d = deck();
        boolean may = d != null && d.may();
        boolean playing = d != null && !d.song().isEmpty();
        Theme.title(g, "Music", x + 18, y + 13, 18, Theme.RED);
        Theme.box(g, x + 18, y + 42, 272, 17, Theme.WELL);
        Draw.text(g, Face.TEXT, search.isEmpty() ? "Type to search" : search + "_", x + 25, y + 50.5f - Draw.half(Face.TEXT, 7), 7, search.isEmpty() ? Theme.MUTED : Theme.WHITE);
        List<Song> all = found();
        slid = Mth.clamp(slid, 0, Math.max(0, all.size() - ROWS));
        for (int i = 0; i < ROWS && i + slid < all.size(); i++) {
            Song s = all.get(i + slid);
            float ry = y + 63 + i * 22;
            boolean on = playing && d.song().equals(s.id());
            Theme.box(g, x + 18, ry, 272, 20, on ? 0xFF3D3C4B : over(x + 18, ry, 272, 20) ? 0xFF2C2B36 : Theme.BOX);
            float room = s.mine() ? 142 : 172;
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, s.title(), 7, room), x + 24, ry + 3, 7, on ? Theme.YELLOW : Theme.WHITE);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, s.artist() + ", " + s.style(), 5.8f, room), x + 24, ry + 11.6f, 5.8f, Theme.MUTED);
            Draw.right(g, Face.TEXT, time(s.length()), x + (s.mine() ? 190 : 218), ry + 10 - Draw.half(Face.TEXT, 6), 6, Theme.MUTED);
            if (s.mine()) {
                boolean ask = sure.equals(s.id()) && Util.getMillis() - since < 3000;
                Theme.solid(g, ask ? "Sure" : "Del", x + 194, ry + 3, 26, 14, ask ? Theme.RED : GREY, true, over(x + 194, ry + 3, 26, 14), false);
            }
            Theme.solid(g, "Play", x + 223, ry + 3, 32, 14, 0xFF1E8A4C, may, may && over(x + 223, ry + 3, 32, 14), false);
            Theme.solid(g, "Add", x + 258, ry + 3, 28, 14, BLUE, may, may && over(x + 258, ry + 3, 28, 14), false);
        }
        if (all.isEmpty()) {
            Draw.centre(g, Face.TEXT, Jukebox.songs.isEmpty() ? "No songs yet. Type /music upload to add the first one" : "No song matches", x + 154, y + 130, 7, Theme.MUTED);
        }
        if (all.size() > ROWS) {
            float bar = 174f * ROWS / all.size();
            Draw.rect(g, x + 293, y + 63, 2, 174, 0xFF24232B);
            Draw.rect(g, x + 293, y + 63 + (174 - bar) * slid / (all.size() - ROWS), 2, bar, GREY);
        }
        Draw.text(g, Face.TEXT, (all.size() == 1 ? "1 song" : all.size() + " songs") + ". Add your own with /music upload", x + 18, y + 246, 6.2f, Theme.MUTED);
        float px = x + 304;
        Theme.box(g, px, y + 42, 158, 62, Theme.WELL);
        Draw.text(g, Face.PIXEL, playing ? d.paused() ? "Paused" : Jukebox.loading(d.song()) ? "Loading" : "Now playing" : "Nothing playing", px + 9, y + 49, 6.4f, playing ? Theme.GREEN : Theme.MUTED);
        if (playing) {
            float at = Mth.clamp(Jukebox.DECKS.get(pos).elapsed(), 0, d.length());
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, d.title(), 8.4f, 140), px + 9, y + 60, 8.4f, Theme.WHITE);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, d.artist(), 6.4f, 140), px + 9, y + 72, 6.4f, 0xFFC9C8D2);
            Draw.rect(g, px + 9, y + 85, 140, 3, 0xFF33323C);
            Draw.rect(g, px + 9, y + 85, 140 * at / Math.max(1, d.length()), 3, Theme.RED);
            Draw.text(g, Face.TEXT, time(at), px + 9, y + 92, 5.8f, Theme.MUTED);
            Draw.right(g, Face.TEXT, time(d.length()), px + 149, y + 92, 5.8f, Theme.MUTED);
        }
        key(g, d != null && d.paused() ? "Resume" : "Pause", px, y + 109, 50, GREY, may && playing);
        key(g, "Skip", px + 54, y + 109, 50, GREY, may && playing);
        key(g, "Stop", px + 108, y + 109, 50, Theme.RED, may && playing);
        key(g, MODES[d == null ? 0 : Mth.clamp(d.mode(), 0, 2)], px, y + 131, 158, GREY, may);
        key(g, "-", px, y + 153, 24, GREY, may);
        Draw.centre(g, Face.BOLD, "Volume " + (d == null ? 60 : d.volume()) + "%", px + 79, y + 162 - Draw.half(Face.BOLD, 7), 7, Theme.WHITE);
        key(g, "+", px + 134, y + 153, 24, GREY, may);
        int waiting = d == null ? 0 : d.queue().size();
        Theme.header(g, "Next", waiting + "", px, y + 177, 158);
        for (int i = 0; i < Math.min(3, waiting); i++) {
            String id = d.queue().get(i);
            String name = Jukebox.songs.stream().filter(s -> s.id().equals(id)).map(Song::title).findFirst().orElse("Removed song");
            float qy = y + 192 + i * 14;
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, name, 6.6f, 128), px + 4, qy + 6 - Draw.half(Face.TEXT, 6.6f), 6.6f, Theme.WHITE);
            Theme.solid(g, "x", px + 142, qy, 14, 12, GREY, may, may && over(px + 142, qy, 14, 12), false);
        }
        int speakers = d == null ? 0 : d.speakers().size();
        Draw.text(g, Face.TEXT, may ? speakers == 0 ? "Speakers within 48 blocks join in" : speakers == 1 ? "1 speaker joins in" : speakers + " speakers join in" : "The owners of this land choose the music", px, y + 246, 6.2f, Theme.MUTED);
    }

    private boolean send(Act act, String id, int value) {
        click(1);
        Net.toServer(new MusicPackets.Order(pos, act, id, value));
        return true;
    }

    @Override
    protected boolean press(int button) {
        MusicPackets.Deck d = deck();
        boolean may = d != null && d.may();
        boolean playing = d != null && !d.song().isEmpty();
        List<Song> all = found();
        for (int i = 0; i < ROWS && i + slid < all.size(); i++) {
            Song s = all.get(i + slid);
            float ry = y + 66 + i * 22;
            if (s.mine() && over(x + 194, ry, 26, 14)) {
                if (sure.equals(s.id()) && Util.getMillis() - since < 3000) {
                    sure = "";
                    return send(Act.DELETE, s.id(), 0);
                }
                sure = s.id();
                since = Util.getMillis();
                click(1);
                return true;
            }
            if (may && over(x + 223, ry, 32, 14)) {
                return send(Act.PLAY, s.id(), 0);
            }
            if (may && over(x + 258, ry, 28, 14)) {
                return send(Act.ADD, s.id(), 0);
            }
        }
        float px = x + 304;
        if (!may) {
            return false;
        }
        for (int i = 0; playing && i < 3; i++) {
            if (over(px + i * 54, y + 109, 50, 18)) {
                return send(new Act[]{Act.PAUSE, Act.SKIP, Act.STOP}[i], "", 0);
            }
        }
        if (over(px, y + 131, 158, 18)) {
            return send(Act.MODE, "", (d.mode() + 1) % 3);
        }
        if (over(px, y + 153, 24, 18) || over(px + 134, y + 153, 24, 18)) {
            return send(Act.VOLUME, "", d.volume() + (over(px, y + 153, 24, 18) ? -10 : 10));
        }
        for (int i = 0; i < Math.min(3, d.queue().size()); i++) {
            if (over(px + 142, y + 192 + i * 14, 14, 12)) {
                return send(Act.DROP, d.queue().get(i), i);
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double by) {
        slid -= (int) Math.signum(by) * 2;
        return true;
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (c >= ' ' && c != '\u00A7' && search.length() < 30) {
            search += c;
            slid = 0;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            slid = 0;
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
