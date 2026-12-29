package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.ScreenPackets;
import dev.timorousshadow.steelfront.net.ScreenPackets.Act;
import dev.timorousshadow.steelfront.net.ScreenPackets.Place;
import dev.timorousshadow.steelfront.net.ScreenPackets.Video;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.Locale;

public class VideoScreen extends PaperScreen {
    private static final String PAGE = System.getProperty("steelfront.videopage", "https://songs.steelfront.xyz/video/#");
    private static final float ROW = 38, LW = 284, LH = 206, RW = 208, RH = 117;
    private static List<Video> videos = List.of();
    private static List<Place> places = List.of();
    private static BlockPos chosen;
    private final BlockPos from;
    private String search = "", sure = "";
    private float scroll, most;
    private int age;

    public VideoScreen(BlockPos from) {
        super(Component.literal("Videos"), 546, 312);
        this.from = from;
    }

    static void receive(ScreenPackets.Shelf s) {
        videos = s.videos();
        places = s.places();
        Minecraft mc = Minecraft.getInstance();
        if (s.show() || chosen == null || places.stream().noneMatch(p -> p.corner().equals(chosen))) {
            chosen = places.isEmpty() ? null : places.get(0).corner();
        }
        if (s.show()) {
            mc.setScreen(new VideoScreen(s.from()));
        }
    }

    static void door(ScreenPackets.Door d) {
        if (d.token().matches("[A-Za-z0-9_-]{40,50}")) {
            Util.getPlatform().openUri(PAGE + d.token());
        }
    }

    static void look(BlockPos from) {
        Net.toServer(new ScreenPackets.Order(from, from, Act.LOOK, "", 0));
    }

    private void order(Act act, String id, int value) {
        Net.toServer(new ScreenPackets.Order(from, chosen == null ? from : chosen, act, id, value));
    }

    private Place place() {
        return places.stream().filter(p -> p.corner().equals(chosen)).findFirst().orElse(null);
    }

    private List<Video> found() {
        String q = search.toLowerCase(Locale.ROOT);
        return videos.stream().filter(v -> (v.title() + " " + v.name()).toLowerCase(Locale.ROOT).contains(q)).toList();
    }

    private static String time(float s) {
        return (int) s / 60 + ":" + String.format(Locale.ROOT, "%02d", (int) s % 60);
    }

    @Override
    public void tick() {
        if (++age % 100 == 0 && videos.stream().anyMatch(v -> v.part() < 100)) {
            Net.toServer(new ScreenPackets.Order(from, from, Act.LOOK, "quiet", 0));
        }
        if (minecraft.player.distanceToSqr(from.getCenter()) > 400) {
            onClose();
        }
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Theme.title(g, "Videos", x + 18, y + 13, 18, Theme.RED);
        float lx = x + 18, ly = y + 62;
        Theme.box(g, lx, y + 39, LW - 94, 18, Theme.WELL);
        boolean blink = Util.getMillis() / 500 % 2 == 0;
        Draw.text(g, Face.TEXT, search.isEmpty() ? "Type to search" : search + (blink ? "|" : ""), lx + 7, y + 48 - Draw.half(Face.TEXT, 7), 7, search.isEmpty() ? Theme.DIM : Theme.WHITE);
        Theme.solid(g, "Add videos", lx + LW - 88, y + 39, 88, 18, Theme.RED, true, over(lx + LW - 88, y + 39, 88, 18), false);
        List<Video> all = found();
        most = Math.max(0, all.size() * ROW - LH);
        scroll = Mth.clamp(scroll, 0, most);
        Place on = place();
        boolean may = on != null && on.may();
        Draw.window(g, lx, ly, LW, LH);
        for (int i = 0; i < all.size(); i++) {
            float ry = ly + i * ROW - scroll;
            if (ry > ly - ROW && ry < ly + LH) {
                row(g, all.get(i), lx, ry, may);
            }
        }
        Draw.unwindow(g);
        if (all.isEmpty()) {
            Theme.box(g, lx, ly, LW, LH, Theme.WELL);
            Draw.centre(g, Face.PIXEL, videos.isEmpty() ? "No videos yet" : "No video matches", lx + LW / 2, ly + 84, 8, Theme.WHITE);
            Draw.centre(g, Face.TEXT, videos.isEmpty() ? "Press Add videos to upload the first one." : "Try another word.", lx + LW / 2, ly + 100, 6.6f, Theme.MUTED);
        }
        Draw.text(g, Face.TEXT, "Uploads and approved links. Staff can see who plays and adds what.", lx, y + 280, 6, Theme.DIM);
        side(g, x + 318, on, may);
    }

    private void row(GuiGraphics g, Video v, float lx, float ry, boolean may) {
        View now = view();
        boolean live = now != null && now.show().id().equals(v.id());
        Theme.box(g, lx, ry, LW, ROW - 3, live ? 0xFF43424F : inside(lx, ry, LW, ROW - 3) ? 0xFF343340 : Theme.BOX);
        Draw.rect(g, lx + 4, ry + 4, 48, 27, 0xFF08080B);
        boolean ready = v.part() >= 100;
        if (ready) {
            Cinema.poster(g, v.id(), lx + 4, ry + 4, 48, 27);
        }
        float room = LW - 58 - (v.mine() ? 118 : 84);
        Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, v.title(), 7, room), lx + 58, ry + 7, 7, Theme.WHITE);
        Draw.text(g, Face.TEXT, ready ? time(v.length()) + ", from " + v.name() : "Converting, " + v.part() + "%", lx + 58, ry + 20, 6, ready ? Theme.MUTED : Theme.YELLOW);
        float bx = lx + LW - 82;
        if (ready) {
            Theme.solid(g, "Play", bx, ry + 9, 36, 17, Theme.RED, may, inside(bx, ry + 9, 36, 17), false);
            Theme.solid(g, "Queue", bx + 39, ry + 9, 39, 17, 0xFF5B5A67, may, inside(bx + 39, ry + 9, 39, 17), false);
        }
        if (v.mine()) {
            Theme.solid(g, sure.equals(v.id()) ? "Sure" : "Del", bx - 34, ry + 9, 31, 17, sure.equals(v.id()) ? Theme.RED : 0xFF3A3947, true, inside(bx - 34, ry + 9, 31, 17), false);
        }
    }

    private boolean inside(float ax, float ay, float aw, float ah) {
        return over(x + 18, y + 62, LW, LH) && over(ax, ay, aw, ah);
    }

    private record View(ScreenPackets.Show show, float at) {
    }

    private static View view() {
        Cinema.View v = chosen == null ? null : Cinema.VIEWS.get(chosen);
        return v == null ? null : new View(v.show, v.elapsed());
    }

    private void side(GuiGraphics g, float sx, Place on, boolean may) {
        Theme.box(g, sx, y + 39, RW, 18, Theme.BOX);
        if (places.size() > 1) {
            for (int way = -1; way < 2; way += 2) {
                float ax = way < 0 ? sx : sx + RW - 18, cx = ax + 9 - way * 2.5f, cy = y + 48;
                Theme.box(g, ax, y + 39, 18, 18, over(ax, y + 39, 18, 18) ? 0xFF43424F : 0xFF33323C);
                Draw.line(g, cx, cy - 4, cx + way * 5, cy, 1.6f, Theme.WHITE);
                Draw.line(g, cx + way * 5, cy, cx, cy + 4, 1.6f, Theme.WHITE);
            }
        }
        String name = on == null ? "No big screen within 64 blocks" : on.wide() + " x " + on.high() + " screen, " + on.far() + " m away" + (places.size() > 1 ? "  " + (places.indexOf(on) + 1) + "/" + places.size() : "");
        Draw.centre(g, Face.TEXT, name, sx + RW / 2, y + 48 - Draw.half(Face.TEXT, 6.8f), 6.8f, Theme.WHITE);
        float py = y + 62;
        Draw.rect(g, sx, py, RW, RH, 0xFF050608);
        View v = view();
        Picture p = chosen == null ? null : Picture.source.apply(chosen);
        if (p == null || p.texture() == null) {
            String text = on == null ? "Place Big screen blocks side by side" : p == null ? "Nothing is playing" : p.address();
            Draw.centre(g, Face.TEXT, text, sx + RW / 2, py + RH / 2 - 4, 6.8f, Theme.MUTED);
        } else {
            float k = Math.min(RW / p.wide(), RH / p.high());
            g.flush();
            g.pose().pushPose();
            g.pose().translate(sx + (RW - p.wide() * k) / 2, py + (RH - p.high() * k) / 2, 0);
            g.pose().scale(k, k, 1);
            g.blit(p.texture(), 0, 0, 0, 0, p.wide(), p.high(), p.wide(), p.high());
            g.pose().popPose();
        }
        float by = py + RH + 6;
        Draw.rect(g, sx, by, RW, 5, Theme.WELL);
        if (v != null) {
            Draw.rect(g, sx, by, RW * Mth.clamp(v.at / Math.max(1, v.show.length()), 0, 1), 5, Theme.RED);
        }
        Draw.text(g, Face.PIXEL, v == null ? "" : Draw.clip(Face.PIXEL, v.show.title(), 6.8f, RW - 66), sx, by + 9, 6.8f, Theme.WHITE);
        Draw.right(g, Face.TEXT, v == null ? "" : time(Math.min(v.at, v.show.length())) + " / " + time(v.show.length()), sx + RW, by + 9, 6.2f, Theme.MUTED);
        boolean go = may && v != null;
        String[] keys = {v != null && v.show.paused() ? "Resume" : "Pause", "Next", "Stop"};
        for (int i = 0; i < 3; i++) {
            Theme.solid(g, keys[i], sx + i * 43, by + 21, 40, 17, 0xFF5B5A67, go, over(sx + i * 43, by + 21, 40, 17), false);
        }
        Theme.button(g, "-", sx + 134, by + 21, 17, 17, go, over(sx + 134, by + 21, 17, 17));
        Draw.centre(g, Face.PIXEL, v == null ? "" : v.show.volume() + "%", sx + 171, by + 29.5f - Draw.half(Face.PIXEL, 7), 7, Theme.WHITE);
        Theme.button(g, "+", sx + RW - 17, by + 21, 17, 17, go, over(sx + RW - 17, by + 21, 17, 17));
        List<String> queue = v == null ? List.of() : v.show.queue();
        Theme.header(g, "Up next", queue.isEmpty() ? "" : "" + queue.size(), sx, by + 44, RW);
        for (int i = 0; i < Math.min(2, queue.size()); i++) {
            String id = queue.get(i);
            String title = videos.stream().filter(e -> e.id().equals(id)).map(Video::title).findFirst().orElse("Deleted video");
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, title, 6.6f, RW - 48), sx + 2, by + 62 + i * 13, 6.6f, Theme.WHITE);
            if (may) {
                Draw.right(g, Face.PIXEL, "Remove", sx + RW, by + 62 + i * 13, 5.6f, over(sx + RW - 40, by + 59 + i * 13, 40, 12) ? Theme.WHITE : Theme.DIM);
            }
        }
        if (on != null && !on.may()) {
            Draw.text(g, Face.TEXT, "Only the owners of this land control this screen.", sx, y + 280, 6, Theme.YELLOW);
        } else if (queue.isEmpty()) {
            Draw.text(g, Face.TEXT, "Nothing queued", sx + 2, by + 62, 6.6f, Theme.DIM);
        }
    }

    @Override
    protected boolean press(int button) {
        float lx = x + 18, ly = y + 62, sx = x + 318, by = ly + RH + 6;
        if (over(lx + LW - 88, y + 39, 88, 18)) {
            click(1.1f);
            order(Act.UPLOAD, "", 0);
            return true;
        }
        Place on = place();
        if (places.size() > 1 && (over(sx, y + 39, 18, 18) || over(sx + RW - 18, y + 39, 18, 18))) {
            click(1);
            chosen = places.get(Math.floorMod(places.indexOf(on) + (over(sx, y + 39, 18, 18) ? -1 : 1), places.size())).corner();
            return true;
        }
        boolean may = on != null && on.may();
        if (over(lx, ly, LW, LH)) {
            int i = (int) ((my - ly + scroll) / ROW);
            List<Video> all = found();
            if (i < 0 || i >= all.size()) {
                return false;
            }
            Video v = all.get(i);
            float ry = ly + i * ROW - scroll, bx = lx + LW - 82;
            if (v.mine() && inside(bx - 34, ry + 9, 31, 17)) {
                click(0.8f);
                if (sure.equals(v.id())) {
                    order(Act.DELETE, v.id(), 0);
                    sure = "";
                } else {
                    sure = v.id();
                }
                return true;
            }
            sure = "";
            if (may && v.part() >= 100 && (inside(bx, ry + 9, 36, 17) || inside(bx + 39, ry + 9, 39, 17))) {
                click(1.1f);
                order(inside(bx, ry + 9, 36, 17) ? Act.PLAY : Act.ADD, v.id(), 0);
                return true;
            }
            return false;
        }
        View v = view();
        if (!may || v == null) {
            return false;
        }
        if (over(sx, by - 2, RW, 9)) {
            click(1);
            order(Act.SEEK, "", (int) ((mx - sx) / RW * v.show.length() * 1000));
            return true;
        }
        Act[] acts = {Act.PAUSE, Act.SKIP, Act.STOP};
        for (int i = 0; i < 3; i++) {
            if (over(sx + i * 43, by + 21, 40, 17)) {
                click(1);
                order(acts[i], "", 0);
                return true;
            }
        }
        int step = over(sx + 134, by + 21, 17, 17) ? -10 : over(sx + RW - 17, by + 21, 17, 17) ? 10 : 0;
        if (step != 0) {
            click(1);
            order(Act.VOLUME, "", Mth.clamp(v.show.volume() + step, 0, 100));
            return true;
        }
        for (int i = 0; i < Math.min(2, v.show.queue().size()); i++) {
            if (over(sx + RW - 40, by + 59 + i * 13, 40, 12)) {
                click(0.9f);
                order(Act.DROP, v.show.queue().get(i), i);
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
        if (c >= ' ' && c != '\u00A7' && search.length() < 26) {
            search += c;
            scroll = 0;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
