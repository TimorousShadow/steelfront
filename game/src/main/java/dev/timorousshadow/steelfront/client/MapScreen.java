package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.net.CardPacket;
import dev.timorousshadow.steelfront.net.EventPacket;
import dev.timorousshadow.steelfront.net.FactionPacket;
import dev.timorousshadow.steelfront.world.SafeZone;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import org.lwjgl.glfw.GLFW;

public class MapScreen extends PaperScreen {
    static final int[] COLOURS = {0xF03A28, 0xFFC43D, 0x35B86B, 0x4AA3FF, 0xB58CFF, 0xFFFFFF};
    private static final float WIDE = 448, HIGH = 276, SIDE = 126;
    private static final int ROWS = 6;
    private static boolean land = true, marks = true, people = true;
    private static float zoom = 1;
    private double cx, cz;
    private Atlas.Point chosen;
    private boolean typing, dragging, fleet;
    private int scroll;
    private String bot = "";
    private String coords = "";
    private boolean asking;

    public MapScreen() {
        super(Component.literal("Map"), 616, 336);
        var player = net.minecraft.client.Minecraft.getInstance().player;
        cx = player.getX();
        cz = player.getZ();
    }

    public MapScreen robots() {
        fleet = true;
        return this;
    }

    private void robots(GuiGraphics g) {
        for (Locator.Bot b : Locator.bots) {
            if (!b.here()) {
                continue;
            }
            float px = sx(b.x() + 0.5);
            float py = sy(b.z() + 0.5);
            boolean on = b.id().equals(bot);
            Draw.rect(g, px - 4, py - 4, 8, 8, on ? Theme.WHITE : 0xFF101115);
            Draw.rect(g, px - 2.8f, py - 2.8f, 5.6f, 5.6f, b.colour());
            Draw.rect(g, px - 1.7f, py - 0.8f, 1.2f, 1.6f, 0xFF101115);
            Draw.rect(g, px + 0.5f, py - 0.8f, 1.2f, 1.6f, 0xFF101115);
            if (on || inside() && Math.abs(mx - px) < 5 && Math.abs(my - py) < 5) {
                tag(g, b.name(), px, py, Theme.WHITE);
            }
        }
    }

    private void fleet(GuiGraphics g, float px) {
        List<Locator.Bot> all = Locator.bots;
        if (all.isEmpty()) {
            String[] text = !Locator.answered ? new String[]{"Looking for robots"} : !Locator.faction ? new String[]{"Robots belong to a faction.", "Join or start one first."} : Locator.lost > 0 ? new String[]{"No robot has reported yet.", "Go near one to find it."} : new String[]{"Your faction has no robots.", "Make one in the fabricator."};
            for (int i = 0; i < text.length; i++) {
                Draw.centre(g, Face.TEXT, text[i], px + SIDE / 2, top() + 76 + i * 11, 6.8f, Theme.MUTED);
            }
            return;
        }
        if (Locator.bot(bot) == null) {
            bot = all.get(0).id();
        }
        scroll = Mth.clamp(scroll, 0, Math.max(0, all.size() - ROWS));
        for (int i = 0; i < ROWS && scroll + i < all.size(); i++) {
            Locator.Bot b = all.get(scroll + i);
            float ry = top() + 60 + i * 18;
            Theme.box(g, px, ry, SIDE, 16, b.id().equals(bot) ? 0xFF4A4959 : over(px, ry, SIDE, 16) ? 0xFF3A3947 : Theme.BOX);
            Draw.rect(g, px + 6, ry + 5, 6, 6, b.colour());
            String away = b.here() ? b.far() + " m" : "Other world";
            Draw.right(g, Face.TEXT, away, px + SIDE - 5, ry + 8 - Draw.half(Face.TEXT, 6), 6, Theme.MUTED);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, b.name(), 6.6f, SIDE - 30 - Draw.width(Face.TEXT, away, 6)), px + 17, ry + 8 - Draw.half(Face.TEXT, 6.6f), 6.6f, b.ago() < 10 ? Theme.WHITE : Theme.MUTED);
        }
        Locator.Bot b = Locator.bot(bot);
        float by = top() + 192;
        if (b != null) {
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, b.name(), 8, SIDE), px, by, 8, Theme.WHITE);
            Draw.text(g, Face.TEXT, b.job() + ", level " + b.level() + ", battery " + b.power() + "%", px, by + 13, 6.4f, 0xFFC9C8D2);
            Draw.text(g, Face.TEXT, "X " + b.x() + "  Y " + b.y() + "  Z " + b.z(), px, by + 23, 6.4f, 0xFFC9C8D2);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, b.seen(), 6.4f, SIDE), px, by + 33, 6.4f, Theme.MUTED);
            boolean on = b.id().equals(Locator.followed);
            if (b.here()) {
                button(g, "Show", px, by + 46, 61, false);
                button(g, on ? "Stop" : "Guide me", px + 65, by + 46, 61, on);
            }
        }
        if (Locator.lost > 0) {
            Draw.text(g, Face.TEXT, Locator.lost + " more not seen yet", px, by + 68, 6.2f, Theme.MUTED);
        }
    }

    private float left() {
        return x + 16;
    }

    private float top() {
        return y + 40;
    }

    private boolean inside() {
        return over(left(), top(), WIDE, HIGH);
    }

    private float sx(double wx) {
        return left() + WIDE / 2 + (float) (wx - cx) * zoom;
    }

    private float sy(double wz) {
        return top() + HIGH / 2 + (float) (wz - cz) * zoom;
    }

    private double wx() {
        return cx + (mx - left() - WIDE / 2) / zoom;
    }

    private double wz() {
        return cz + (my - top() - HIGH / 2) / zoom;
    }

    private List<Atlas.Point> points() {
        return Atlas.all().stream().filter(p -> p.world.equals(Atlas.world())).toList();
    }

    private void add(int wx, int wz) {
        if (Atlas.POINTS.size() >= 100) {
            return;
        }
        Atlas.Point p = new Atlas.Point();
        p.name = "Waypoint " + (points().size() + 1);
        p.world = Atlas.world();
        p.x = wx;
        p.z = wz;
        boolean loaded = minecraft.level.getChunkSource().hasChunk(wx >> 4, wz >> 4);
        p.y = loaded ? minecraft.level.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz) : 70;
        p.colour = COLOURS[points().size() % COLOURS.length];
        Atlas.POINTS.add(p);
        chosen = p;
        typing = true;
        scroll = Math.max(0, points().size() - ROWS);
        Atlas.keep();
    }

    public static int[] parse(String text) {
        String[] parts = text.replaceAll("[^0-9\\-]+", " ").strip().split(" ");
        if (parts.length != 2 && parts.length != 3) {
            return null;
        }
        try {
            int[] at = java.util.Arrays.stream(parts).mapToInt(Integer::parseInt).toArray();
            int east = at[0], south = at[at.length - 1];
            return Math.abs((long) east) > 29_999_984 || Math.abs((long) south) > 29_999_984 ? null : at.length == 3 ? new int[]{east, south, Mth.clamp(at[1], -64, 320)} : new int[]{east, south};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean place() {
        int[] at = parse(coords);
        if (at == null || Atlas.POINTS.size() >= 100) {
            return false;
        }
        add(at[0], at[1]);
        if (at.length == 3) {
            chosen.y = at[2];
            Atlas.keep();
        }
        cx = at[0];
        cz = at[1];
        coords = "";
        asking = false;
        return true;
    }

    private void tag(GuiGraphics g, String text, float px, float py, int colour) {
        float w = Draw.width(Face.TEXT, text, 6.2f) + 6;
        Draw.rect(g, px - w / 2, py + 5, w, 9, 0xD0101115);
        Draw.centre(g, Face.TEXT, text, px, py + 9.5f - Draw.half(Face.TEXT, 6.2f), 6.2f, colour);
    }

    private void claims(GuiGraphics g) {
        float d = 16 * zoom;
        Atlas.LAND.forEach((key, c) -> {
            int kx = ChunkPos.getX(key);
            int kz = ChunkPos.getZ(key);
            float px = sx(kx * 16);
            float py = sy(kz * 16);
            if (px + d < left() || py + d < top() || px > left() + WIDE || py > top() + HIGH) {
                return;
            }
            Draw.rect(g, px, py, d, d, c & 0xFFFFFF | 0x50000000);
            int line = c | 0xFF000000;
            if (!c.equals(Atlas.LAND.get(ChunkPos.asLong(kx, kz - 1)))) {
                Draw.rect(g, px, py, d, 1, line);
            }
            if (!c.equals(Atlas.LAND.get(ChunkPos.asLong(kx, kz + 1)))) {
                Draw.rect(g, px, py + d - 1, d, 1, line);
            }
            if (!c.equals(Atlas.LAND.get(ChunkPos.asLong(kx - 1, kz)))) {
                Draw.rect(g, px, py, 1, d, line);
            }
            if (!c.equals(Atlas.LAND.get(ChunkPos.asLong(kx + 1, kz)))) {
                Draw.rect(g, px + d - 1, py, 1, d, line);
            }
        });
    }

    private static String owner(int c) {
        FactionPacket f = FactionPacket.last;
        return c == 0 ? "Wilderness" : (c & 0xFFFFFF) == SafeZone.COLOUR ? "Safe zone" : c >>> 24 == 0xFF ? f.name() : f.others().stream().filter(o -> (o.colour() & 0xFFFFFF) == (c & 0xFFFFFF)).map(FactionPacket.Other::name).findFirst().orElse("Claimed");
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Theme.title(g, "Map", x + 18, y + 13, 18, Theme.RED);
        String at = inside() ? "X " + Mth.floor(wx()) + "  Z " + Mth.floor(wz()) + "   " + owner(Atlas.LAND.getOrDefault(ChunkPos.asLong(Mth.floor(wx()) >> 4, Mth.floor(wz()) >> 4), 0)) : "Drag to move, scroll to zoom, right-click to add a waypoint";
        Draw.text(g, Face.TEXT, at, x + 84, y + 21, 7, 0xFFC9C8D2);
        Draw.rect(g, left() - 1, top() - 1, WIDE + 2, HIGH + 2, 0xFF43424F);
        Draw.rect(g, left(), top(), WIDE, HIGH, 0xFF101115);
        Draw.window(g, left(), top(), WIDE, HIGH);
        int size = Atlas.SIDE;
        for (int tx = Mth.floor((cx - WIDE / 2 / zoom) / size); tx <= Mth.floor((cx + WIDE / 2 / zoom) / size); tx++) {
            for (int tz = Mth.floor((cz - HIGH / 2 / zoom) / size); tz <= Mth.floor((cz + HIGH / 2 / zoom) / size); tz++) {
                Atlas.Tile tile = Atlas.tile(tx, tz, false);
                if (tile != null) {
                    Atlas.ready(tile);
                    g.flush();
                    g.pose().pushPose();
                    g.pose().translate(sx(tx * size), sy(tz * size), 0);
                    g.pose().scale(zoom, zoom, 1);
                    g.blit(tile.id, 0, 0, 0, 0, size, size, size, size);
                    g.pose().popPose();
                }
            }
        }
        Draw.lift(g, 5, () -> {
            if (land) {
                claims(g);
            }
            if (marks) {
                for (var light : dev.timorousshadow.steelfront.net.LightPacket.live) {
                    float px = sx(light.x() + 0.5);
                    float py = sy(light.z() + 0.5);
                    Draw.diamond(g, px, py, light.tower() ? 5.4f : 3.6f, 0xFF101115);
                    Draw.diamond(g, px, py, light.tower() ? 4 : 2.4f, light.tower() ? 0xFFFFE9A8 : Theme.RED);
                    if (light.tower()) {
                        tag(g, "Lighthouse", px, py, Theme.WHITE);
                    }
                }
                for (EventPacket.Mark m : EventPacket.live) {
                    float px = sx(m.x() + 0.5);
                    float py = sy(m.z() + 0.5);
                    if (m.kind() == EventPacket.Kind.RADIATION) {
                        Draw.disc(g, px, py, sx(m.x() + 0.5 + m.part()) - px, 0x40000000 | m.colour());
                        tag(g, m.name(), px, py, 0xFF000000 | m.colour());
                        continue;
                    }
                    boolean post = m.kind() == EventPacket.Kind.OUTPOST;
                    Draw.rect(g, px - 4.4f, py - 4.4f, 8.8f, 8.8f, 0xFF101115);
                    Draw.rect(g, px - 3.2f, py - 3.2f, 6.4f, 6.4f, post ? 0xFF000000 | m.colour() : Theme.YELLOW);
                    tag(g, m.name(), px, py, Theme.WHITE);
                }
            }
            for (Atlas.Point p : points()) {
                float px = sx(p.x + 0.5);
                float py = sy(p.z + 0.5);
                Draw.diamond(g, px, py, p == chosen ? 7 : 5.6f, p == chosen ? Theme.WHITE : 0xFF101115);
                Draw.diamond(g, px, py, 4.2f, 0xFF000000 | p.colour);
                tag(g, p.name, px, py + 1, Theme.WHITE);
            }
            for (Player other : minecraft.level.players()) {
                CardPacket.Card card = CardPacket.KNOWN.get(other.getUUID());
                if (people && other != minecraft.player && card != null && (card.relation() == Faction.Relation.OWN || card.relation() == Faction.Relation.ALLY)) {
                    Draw.diamond(g, sx(other.getX()), sy(other.getZ()), 4.4f, 0xFF101115);
                    Draw.diamond(g, sx(other.getX()), sy(other.getZ()), 3.2f, card.relation() == Faction.Relation.OWN ? Theme.GREEN : Theme.BLUE);
                    tag(g, other.getGameProfile().getName(), sx(other.getX()), sy(other.getZ()), Theme.WHITE);
                }
            }
            if (people) {
                robots(g);
            }
            float ax = sx(minecraft.player.getX());
            float ay = sy(minecraft.player.getZ());
            double a = Math.toRadians(minecraft.player.getYRot() + 90);
            for (int pass = 0; pass < 2; pass++) {
                float r = pass == 0 ? 9 : 6.8f;
                Draw.convex(g, pass == 0 ? 0xFF101115 : Theme.WHITE, ax + (float) Math.cos(a) * r, ay + (float) Math.sin(a) * r, ax + (float) Math.cos(a + 2.5) * r, ay + (float) Math.sin(a + 2.5) * r, ax + (float) Math.cos(a - 2.5) * r, ay + (float) Math.sin(a - 2.5) * r);
            }
        });
        Draw.unwindow(g);
        panel(g);
    }

    private void button(GuiGraphics g, String text, float px, float py, float w, boolean on) {
        Theme.solid(g, text, px, py, w, 16, on ? Theme.RED : 0xFF5B5A67, true, over(px, py, w, 16), false);
    }

    private void panel(GuiGraphics g) {
        float px = left() + WIDE + 10;
        button(g, "Find me", px, top(), 61, false);
        button(g, "Add here", px + 65, top(), 61, false);
        button(g, "Land", px, top() + 20, 37, land);
        button(g, "Events", px + 40, top() + 20, 46, marks);
        button(g, "Team", px + 89, top() + 20, 37, people);
        List<Atlas.Point> points = points();
        button(g, "Waypoints", px, top() + 40, 68, !fleet);
        button(g, "Robots", px + 71, top() + 40, 55, fleet);
        if (fleet) {
            fleet(g, px);
            return;
        }
        if (points.isEmpty()) {
            Draw.centre(g, Face.TEXT, "Right-click the map", px + SIDE / 2, top() + 76, 6.8f, Theme.MUTED);
            Draw.centre(g, Face.TEXT, "to add your first one.", px + SIDE / 2, top() + 87, 6.8f, Theme.MUTED);
        }
        scroll = Mth.clamp(scroll, 0, Math.max(0, points.size() - ROWS));
        for (int i = 0; i < ROWS && scroll + i < points.size(); i++) {
            Atlas.Point p = points.get(scroll + i);
            float ry = top() + 60 + i * 18;
            boolean on = p == chosen;
            Theme.box(g, px, ry, SIDE, 16, on ? 0xFF4A4959 : over(px, ry, SIDE, 16) ? 0xFF3A3947 : Theme.BOX);
            Draw.diamond(g, px + 9, ry + 8, 3.4f, p.shown ? 0xFF000000 | p.colour : Theme.DIM);
            int far = (int) Math.hypot(p.x - minecraft.player.getX(), p.z - minecraft.player.getZ());
            String away = far + " m";
            Draw.right(g, Face.TEXT, away, px + SIDE - 5, ry + 8 - Draw.half(Face.TEXT, 6), 6, Theme.MUTED);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, p.name, 6.6f, SIDE - 30 - Draw.width(Face.TEXT, away, 6)), px + 17, ry + 8 - Draw.half(Face.TEXT, 6.6f), 6.6f, p.shown ? Theme.WHITE : Theme.MUTED);
        }
        float cy = top() + 170;
        Theme.box(g, px, cy, 88, 16, asking ? Theme.WHITE : Theme.FRAME);
        Theme.box(g, px + 0.8f, cy + 0.8f, 86.4f, 14.4f, Theme.WELL);
        Draw.text(g, Face.TEXT, coords.isEmpty() && !asking ? "Type X Z" : coords + (asking ? "_" : ""), px + 6, cy + 8 - Draw.half(Face.TEXT, 6.6f), 6.6f, coords.isEmpty() && !asking ? Theme.DIM : asking || parse(coords) != null ? Theme.WHITE : Theme.MUTED);
        button(g, "Add", px + 92, cy, 34, parse(coords) != null);
        if (chosen == null || !points.contains(chosen)) {
            return;
        }
        float by = top() + 192;
        Theme.box(g, px, by, SIDE, 16, typing ? Theme.WHITE : Theme.FRAME);
        Theme.box(g, px + 0.8f, by + 0.8f, SIDE - 1.6f, 14.4f, Theme.WELL);
        Draw.text(g, Face.TEXT, chosen.name + (typing ? "_" : ""), px + 6, by + 8 - Draw.half(Face.TEXT, 6.8f), 6.8f, Theme.WHITE);
        for (int i = 0; i < COLOURS.length; i++) {
            if (chosen.colour == COLOURS[i]) {
                Draw.rect(g, px + i * 21.4f - 1.2f, by + 20.8f, 21.4f, 14.4f, Theme.WHITE);
            }
            Draw.rect(g, px + i * 21.4f, by + 22, 19, 12, 0xFF000000 | COLOURS[i]);
        }
        button(g, chosen.shown ? "Shown" : "Hidden", px, by + 41, 61, chosen.shown);
        button(g, "Go to", px + 65, by + 41, 61, false);
        button(g, "Share", px, by + 61, 61, false);
        button(g, "Delete", px + 65, by + 61, 61, false);
    }

    @Override
    protected boolean press(int button) {
        float px = left() + WIDE + 10;
        float by = top() + 192;
        boolean had = typing;
        typing = false;
        asking = false;
        if (had) {
            Atlas.keep();
        }
        if (inside()) {
            if (button == 1) {
                fleet = false;
                add(Mth.floor(wx()), Mth.floor(wz()));
                click(1.2f);
            } else {
                Locator.Bot hit = !people ? null : Locator.bots.stream().filter(b -> b.here() && Math.abs(sx(b.x() + 0.5) - mx) < 5 && Math.abs(sy(b.z() + 0.5) - my) < 5).findFirst().orElse(null);
                if (hit != null) {
                    fleet = true;
                    bot = hit.id();
                    click(1);
                    return true;
                }
                chosen = points().stream().filter(p -> Math.hypot(sx(p.x + 0.5) - mx, sy(p.z + 0.5) - my) < 8).findFirst().orElse(null);
                dragging = true;
            }
            return true;
        }
        if (over(px, top(), 61, 16)) {
            cx = minecraft.player.getX();
            cz = minecraft.player.getZ();
        } else if (over(px + 65, top(), 61, 16)) {
            add(minecraft.player.getBlockX(), minecraft.player.getBlockZ());
        } else if (over(px, top() + 20, 37, 16)) {
            land = !land;
        } else if (over(px + 40, top() + 20, 46, 16)) {
            marks = !marks;
        } else if (over(px + 89, top() + 20, 37, 16)) {
            people = !people;
        } else if (over(px, top() + 40, 68, 16) || over(px + 71, top() + 40, 55, 16)) {
            fleet = mx > px + 69;
            scroll = 0;
        } else if (fleet) {
            for (int i = 0; i < ROWS && scroll + i < Locator.bots.size(); i++) {
                if (over(px, top() + 60 + i * 18, SIDE, 16)) {
                    bot = Locator.bots.get(scroll + i).id();
                    click(1);
                    return true;
                }
            }
            Locator.Bot b = Locator.bot(bot);
            if (b == null || !b.here()) {
                return false;
            }
            if (over(px, by + 46, 61, 16)) {
                cx = b.x();
                cz = b.z();
                people = true;
            } else if (over(px + 65, by + 46, 61, 16)) {
                Locator.followed = b.id().equals(Locator.followed) ? "" : b.id();
            } else {
                return false;
            }
        } else {
            List<Atlas.Point> points = points();
            for (int i = 0; i < ROWS && scroll + i < points.size(); i++) {
                if (over(px, top() + 60 + i * 18, SIDE, 16)) {
                    chosen = points.get(scroll + i);
                    click(1);
                    return true;
                }
            }
            if (over(px, top() + 170, 88, 16)) {
                asking = true;
                click(1);
                return true;
            }
            if (over(px + 92, top() + 170, 34, 16)) {
                asking = !place();
                click(asking ? 0.7f : 1.2f);
                return true;
            }
            if (chosen == null || !points.contains(chosen)) {
                return false;
            }
            if (over(px, by, SIDE, 16)) {
                typing = true;
                return true;
            }
            for (int i = 0; i < COLOURS.length; i++) {
                if (over(px + i * 21.4f, by + 22, 19, 12)) {
                    chosen.colour = COLOURS[i];
                }
            }
            if (over(px, by + 41, 61, 16)) {
                chosen.shown = !chosen.shown;
            } else if (over(px + 65, by + 41, 61, 16)) {
                cx = chosen.x;
                cz = chosen.z;
            } else if (over(px, by + 61, 61, 16)) {
                minecraft.setScreen(new ChatScreen(chosen.name + " at X " + chosen.x + ", Z " + chosen.z));
                return true;
            } else if (over(px + 65, by + 61, 61, 16)) {
                if (!Atlas.POINTS.remove(chosen)) {
                    chosen.shown = false;
                }
                chosen = null;
            }
            Atlas.keep();
        }
        click(1);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (dragging) {
            cx -= dx / k / zoom;
            cz -= dy / k / zoom;
        }
        return dragging;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double by) {
        place(mouseX, mouseY);
        if (inside()) {
            double hx = wx();
            double hz = wz();
            zoom = Mth.clamp(zoom * (by > 0 ? 1.25f : 0.8f), 0.4f, 8);
            cx += hx - wx();
            cz += hz - wz();
        } else {
            scroll -= (int) Math.signum(by);
        }
        return true;
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (asking) {
            if (coords.length() < 22 && (c >= '0' && c <= '9' || c == '-' || c == ' ' || c == ',')) {
                coords += c;
            }
            return true;
        }
        if (typing && chosen != null && c >= ' ' && c != '\u00A7' && chosen.name.length() < 22) {
            chosen.name += c;
            return true;
        }
        return super.charTyped(c, mods);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (asking && key != GLFW.GLFW_KEY_ESCAPE) {
            if (key == GLFW.GLFW_KEY_BACKSPACE && !coords.isEmpty()) {
                coords = coords.substring(0, coords.length() - 1);
            } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                click(place() ? 1.2f : 0.7f);
            } else if (net.minecraft.client.gui.screens.Screen.isPaste(key)) {
                String held = minecraft.keyboardHandler.getClipboard().replaceAll("[^0-9\\-]+", " ").strip();
                coords = (coords + held).substring(0, Math.min(22, coords.length() + held.length()));
            }
            return true;
        }
        if (typing && chosen != null && key != GLFW.GLFW_KEY_ESCAPE) {
            if (key == GLFW.GLFW_KEY_BACKSPACE && !chosen.name.isEmpty()) {
                chosen.name = chosen.name.substring(0, chosen.name.length() - 1);
            } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                typing = false;
                Atlas.keep();
            }
            return true;
        }
        if (!typing && ClientSetup.MAP.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void removed() {
        Atlas.keep();
    }
}
