package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.net.FactionPacket;
import dev.timorousshadow.steelfront.net.Net;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class FactionScreen extends PaperScreen {
    public static final int HOME = 0, LAND = 1, LIST = 2;
    private static final String[] TABS = {"Faction", "Land", "Directory"};
    private static final float CELL = 12.6f;
    private int tab, people, others;

    public FactionScreen() {
        this(HOME);
    }

    public FactionScreen(int tab) {
        super(Component.literal("Faction"), 520, 286);
        this.tab = tab;
    }

    private static int colour(Faction.Relation relation) {
        return switch (relation) {
            case ALLY -> 0xFF3F7FC4;
            case ENEMY -> 0xFFE8262A;
            case OWN -> 0xFF1E8A4C;
            case NEUTRAL -> 0xFF565564;
        };
    }

    @Override
    protected float shutY() {
        return 7.6f;
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        FactionPacket f = FactionPacket.last;
        for (int i = 0; i < TABS.length; i++) {
            float tx = x + 4 + i * 86;
            boolean on = i == tab;
            boolean hot = over(tx, y + 3.2f, 84, 17.8f);
            if (on) {
                Draw.vertical(g, tx, y + 3.2f, 84, 17.8f, 0xFFF4483A, 0xFFDC2A20);
                Draw.rect(g, tx, y + 18.4f, 84, 2.6f, 0xFFB0201A);
            }
            Draw.centre(g, Face.TITLE, TABS[i], tx + 42, y + 7.4f, 9, on || hot ? Theme.WHITE : 0xFFD6D5DE);
        }
        Draw.rect(g, x + 4, y + 21, sheetW - 8, 1, Theme.EDGE);
        if (tab == LAND) {
            land(g, f);
        } else if (tab == LIST) {
            directory(g, f);
        } else if (f.role() >= 0) {
            home(g, f);
        } else {
            lone(g, f);
        }
    }

    private void banner(GuiGraphics g, String mark, int colour, float bx, float by, float bw, float bh) {
        int lit = Draw.mix(colour, 0xFFFFFFFF, 0.12f);
        int dark = Draw.mix(colour, 0xFF000000, 0.55f);
        float mid = bx + bw / 2;
        Draw.vertical(g, bx, by, bw, bh - 18, lit, colour);
        Draw.convex(g, colour, bx, by + bh - 18, mid, by + bh - 18, mid, by + bh - 18, bx, by + bh);
        Draw.convex(g, colour, mid, by + bh - 18, bx + bw, by + bh - 18, bx + bw, by + bh, mid, by + bh - 18);
        Draw.vertical(g, bx + 5, by, bw - 10, bh - 24, Draw.mix(colour, 0xFF000000, 0.25f), dark);
        float s = bw - 26;
        float sx = bx + 13;
        float sy = by + 32;
        Draw.rect(g, sx - 3, sy - 3, s + 6, s + 6, 0xFFB36A12);
        Draw.rect(g, sx - 3, sy - 3, s + 6, 1.6f, 0xFFFFD98A);
        Draw.rect(g, sx - 1.4f, sy - 1.4f, s + 2.8f, s + 2.8f, 0xFFFFC43D);
        Draw.vertical(g, sx, sy, s, s, Draw.mix(colour, 0xFF000000, 0.18f), Draw.mix(colour, 0xFF000000, 0.42f));
        float size = Math.min(24, 24 * (s - 10) / Math.max(1, Draw.width(Face.TITLE, mark, 24)));
        float tw = Draw.width(Face.TITLE, mark, size);
        Theme.title(g, mark, mid - tw / 2, sy + s / 2 - size * 0.42f, size, Theme.WHITE);
    }

    private static void well(GuiGraphics g, float x, float y, float w, float h) {
        Draw.vertical(g, x, y, w, h, 0xFF1A1B20, 0xFF131417);
    }

    private void stat(GuiGraphics g, String name, String value, int ink, float sx, float sy, float sw) {
        Draw.text(g, Face.TEXT, name, sx, sy, 5.8f, Theme.WHITE);
        well(g, sx, sy + 9, sw, 18);
        Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, value, 9, sw - 10), sx + 5, sy + 18 - Draw.half(Face.BOLD, 9), 9, ink);
    }

    private void grey(GuiGraphics g, String text, float bx, float by, float bw, boolean enabled) {
        int fill = !enabled ? 0xFF3A3944 : over(bx, by, bw, 15) ? 0xFFC9C9CC : 0xFFA9A9AC;
        Draw.rect(g, bx + 1.6f, by, bw - 3.2f, 15, fill);
        Draw.rect(g, bx, by + 1.6f, bw, 10.4f, fill);
        Draw.rect(g, bx + 1.6f, by, bw - 3.2f, 1.4f, Draw.mix(fill, 0xFFFFFFFF, 0.4f));
        Draw.rect(g, bx + 1.6f, by + 13.2f, bw - 3.2f, 1.8f, Draw.mix(fill, 0xFF000000, 0.35f));
        Draw.centre(g, Face.PIXEL, text, bx + bw / 2, by + 4.8f, 6.4f, enabled ? Theme.WHITE : Theme.DIM);
    }

    private void home(GuiGraphics g, FactionPacket f) {
        boolean officer = f.role() >= Faction.Role.OFFICER.ordinal();
        int colour = 0xFF000000 | f.colour();
        banner(g, f.tag(), Draw.mix(colour, 0xFF000000, 0.12f), x + 22, y + 22, 106, 148);
        float cx = x + 144;
        long wars = f.others().stream().filter(o -> o.relation() == Faction.Relation.ENEMY).count();
        long allies = f.others().stream().filter(o -> o.relation() == Faction.Relation.ALLY).count();
        float at = cx;
        at += Theme.tag(g, Faction.Role.values()[f.role()].name().toLowerCase(), at, y + 32, 0xFFFF7A2E, Theme.WHITE) + 4;
        if (wars > 0) {
            Theme.tag(g, "At war", at, y + 32, 0xFFE8262A, Theme.WHITE);
        }
        Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, f.name(), 14, 200), cx, y + 47, 14, Theme.WHITE);
        long online = f.people().stream().filter(FactionPacket.Person::online).count();
        Draw.disc(g, cx + 3, y + 67, 2.6f, 0xFF1EDC6E);
        Draw.text(g, Face.TEXT, online + (online == 1 ? " member online" : " members online"), cx + 9, y + 64.4f, 6.4f, 0xFFB9B8C4);
        stat(g, "POWER", f.limit() > 1e6f ? String.format("%.0f", f.power()) : String.format("%.0f/%.0f", f.power(), f.limit()), f.limit() < 1e6f && f.power() < f.land() ? Theme.RED : Theme.WHITE, cx, y + 82, 66);
        stat(g, "CLAIMED LAND", held(f), Theme.WHITE, cx + 72, y + 82, 66);
        stat(g, "YOUR ROLE", Theme.label(Faction.Role.values()[f.role()].name().toLowerCase()), Theme.YELLOW, cx + 144, y + 82, 66);
        stat(g, "ALLIES", String.valueOf(allies), 0xFF6FA8DC, cx, y + 118, 102);
        stat(g, "ENEMIES", String.valueOf(wars), wars > 0 ? 0xFFF03A28 : Theme.WHITE, cx + 108, y + 118, 102);
        Draw.text(g, Face.PIXEL, "Motto", x + 22, y + 184, 8.4f, Theme.WHITE);
        well(g, x + 22, y + 197, 332, 68);
        float ty = y + 204;
        for (String line : Draw.wrap(Face.TEXT, f.motto().isEmpty() ? officer ? "Nothing here yet. Click to write one." : "Nothing here yet." : f.motto(), 7, 316)) {
            Draw.text(g, Face.TEXT, line, x + 28, ty, 7, 0xFF93929F);
            ty += 10;
        }
        float rx = x + 368;
        grey(g, "Teleport home", rx + 10, y + 32, 122, true);
        grey(g, "Invite a player", rx + 10, y + 51, 122, officer);
        grey(g, f.open() ? "Open to everyone" : "Invited players only", rx + 10, y + 70, 122, f.role() == Faction.Role.LEADER.ordinal());
        well(g, rx, y + 92, 134, 173);
        Draw.rect(g, rx, y + 111, 134, 2, Theme.BACK);
        Draw.text(g, Face.PIXEL, "Members", rx + 7, y + 98.6f, 8, Theme.WHITE);
        Draw.right(g, Face.TEXT, "[" + f.people().size() + "]", rx + 127, y + 98.8f, 6.6f, Theme.WHITE);
        people = Mth.clamp(people, 0, Math.max(0, f.people().size() - 9));
        Faction.Role last = null;
        float ry = y + 117;
        for (int i = people; i < f.people().size() && ry < y + 252; i++) {
            FactionPacket.Person p = f.people().get(i);
            if (p.role() != last) {
                last = p.role();
                Draw.text(g, Face.TEXT, last.name(), rx + 7, ry, 5.6f, 0xFFB9B8C4);
                ry += 9;
            }
            Draw.rect(g, rx + 4, ry, 126, 13, 0xFF1E1F25);
            String name = Draw.clip(Face.BOLD, p.name(), 7.2f, 100);
            Draw.text(g, Face.BOLD, name, rx + 9, ry + 4, 7.2f, p.online() ? Theme.WHITE : Theme.MUTED);
            Draw.disc(g, rx + 15 + Draw.width(Face.BOLD, name, 7.2f), ry + 6.6f, 2.2f, p.online() ? 0xFF1EDC6E : 0xFF565564);
            ry += 16;
        }
    }

    private void lone(GuiGraphics g, FactionPacket f) {
        banner(g, "?", 0xFF5B5A67, x + 22, y + 22, 106, 148);
        float cx = x + 144;
        Draw.text(g, Face.BOLD, "No faction", cx, y + 40, 14, Theme.WHITE);
        float ty = y + 62;
        for (String line : Draw.wrap(Face.TEXT, "A faction shares land, chat and defence. Its power decides how many chunks it can hold. Every member adds power, and every death takes some away.", 7.2f, 300)) {
            Draw.text(g, Face.TEXT, line, cx, ty, 7.2f, 0xFFB9B8C4);
            ty += 11;
        }
        Theme.solid(g, "Find a faction", cx, y + 118, 130, 22, 0xFFE8362A, true, over(cx, y + 118, 130, 22), false);
        long open = f.others().stream().filter(FactionPacket.Other::invited).count();
        if (open > 0) {
            Theme.solid(g, open == 1 ? "1 invitation" : open + " invitations", cx + 138, y + 118, 130, 22, 0xFF1E8A4C, true, over(cx + 138, y + 118, 130, 22), false);
        }
    }

    private void land(GuiGraphics g, FactionPacket f) {
        float mx0 = x + 22;
        float my0 = y + 40;
        float size = CELL * FactionPacket.SIDE;
        Draw.rect(g, mx0 - 2, my0 - 2, size + 4, size + 4, Theme.WELL);
        ground(g, f, mx0, my0, size);
        int hot = -1;
        for (int i = 0; i < f.claims().length; i++) {
            float cx = mx0 + i % FactionPacket.SIDE * CELL;
            float cy = my0 + i / FactionPacket.SIDE * CELL;
            int c = f.claims()[i];
            boolean on = over(cx, cy, CELL, CELL);
            hot = on ? i : hot;
            if (c != 0) {
                int line = c | 0xFF000000;
                Draw.rect(g, cx, cy, CELL, CELL, c & 0xFFFFFF | (c >>> 24 == 0xFF ? 0x70000000 : 0x58000000));
                if (i < FactionPacket.SIDE || f.claims()[i - FactionPacket.SIDE] != c) {
                    Draw.rect(g, cx, cy, CELL, 1, line);
                }
                if (i + FactionPacket.SIDE >= f.claims().length || f.claims()[i + FactionPacket.SIDE] != c) {
                    Draw.rect(g, cx, cy + CELL - 1, CELL, 1, line);
                }
                if (i % FactionPacket.SIDE == 0 || f.claims()[i - 1] != c) {
                    Draw.rect(g, cx, cy, 1, CELL, line);
                }
                if (i % FactionPacket.SIDE == FactionPacket.SIDE - 1 || f.claims()[i + 1] != c) {
                    Draw.rect(g, cx + CELL - 1, cy, 1, CELL, line);
                }
            }
            if (on) {
                Draw.rect(g, cx, cy, CELL, CELL, 0x50FFFFFF);
            }
        }
        float mid = FactionPacket.REACH * CELL + CELL / 2;
        Draw.rhomb(g, mx0 + mid, my0 + mid, 5.4f, 1.5f, Theme.WHITE);
        Draw.centre(g, Face.TITLE, "N", mx0 + size / 2, my0 - 13, 8, Theme.RED);
        float rx = mx0 + size + 22;
        float rw = sheetW - 44 - size - 22;
        Draw.text(g, Face.BOLD, "Land around you", rx, y + 38, 12, Theme.WHITE);
        boolean officer = f.role() >= Faction.Role.OFFICER.ordinal();
        float ty = y + 58;
        for (String line : Draw.wrap(Face.TEXT, officer ? "Each square is one chunk. Click a free square to claim it, or your own to give it up. Land of an enemy can be taken when they hold more than their power allows." : "Each square is one chunk. Leaders and officers can claim land here.", 7, rw)) {
            Draw.text(g, Face.TEXT, line, rx, ty, 7, 0xFFB9B8C4);
            ty += 10.4f;
        }
        if (f.role() >= 0) {
            stat(g, "CLAIMED LAND", held(f), Theme.WHITE, rx, y + 122, rw);
        }
        if (hot >= 0) {
            int c = f.claims()[hot];
            String owner = c == 0 ? "Wilderness" : c >>> 24 == 0xFF ? f.name() : f.others().stream().filter(o -> (o.colour() & 0xFFFFFF) == (c & 0xFFFFFF)).map(FactionPacket.Other::name).findFirst().orElse("Claimed");
            stat(g, "CHUNK " + (f.cx() - FactionPacket.REACH + hot % FactionPacket.SIDE) + ", " + (f.cz() - FactionPacket.REACH + hot / FactionPacket.SIDE), owner, c == 0 ? Theme.MUTED : c | 0xFF000000, rx, y + 160, rw);
        }
    }

    private static String held(FactionPacket f) {
        return f.limit() > 1e6f ? f.land() + " (no limit)" : f.land() + "/" + (int) f.power();
    }

    private void ground(GuiGraphics g, FactionPacket f, float x0, float y0, float size) {
        float zoom = CELL / 16;
        int bx = (f.cx() - FactionPacket.REACH) * 16;
        int bz = (f.cz() - FactionPacket.REACH) * 16;
        int span = FactionPacket.SIDE * 16;
        Draw.window(g, x0, y0, size, size);
        for (int tx = Math.floorDiv(bx, Atlas.SIDE); tx <= Math.floorDiv(bx + span - 1, Atlas.SIDE); tx++) {
            for (int tz = Math.floorDiv(bz, Atlas.SIDE); tz <= Math.floorDiv(bz + span - 1, Atlas.SIDE); tz++) {
                Atlas.Tile tile = Atlas.tile(tx, tz, false);
                if (tile != null) {
                    Atlas.ready(tile);
                    g.flush();
                    g.pose().pushPose();
                    g.pose().translate(x0 + (tx * Atlas.SIDE - bx) * zoom, y0 + (tz * Atlas.SIDE - bz) * zoom, 0);
                    g.pose().scale(zoom, zoom, 1);
                    g.blit(tile.id, 0, 0, 0, 0, Atlas.SIDE, Atlas.SIDE, Atlas.SIDE, Atlas.SIDE);
                    g.pose().popPose();
                }
            }
        }
        for (int i = 1; i < FactionPacket.SIDE; i++) {
            Draw.rect(g, x0 + i * CELL - 0.25f, y0, 0.5f, size, 0x38101115);
            Draw.rect(g, x0, y0 + i * CELL - 0.25f, size, 0.5f, 0x38101115);
        }
        Draw.unwindow(g);
    }

    private void directory(GuiGraphics g, FactionPacket f) {
        Theme.title(g, "Factions", x + 22, y + 34, 16, Theme.RED);
        Draw.right(g, Face.TEXT, f.others().size() + (f.role() >= 0 ? 1 : 0) + " on this server", x + sheetW - 30, y + 41, 7, Theme.MUTED);
        others = Mth.clamp(others, 0, Math.max(0, f.others().size() - 7));
        if (f.others().isEmpty()) {
            Draw.text(g, Face.TEXT, "No other factions yet", x + 22, y + 66, 7.4f, 0xFFB9B8C4);
        }
        for (int i = 0; i < Math.min(7, f.others().size() - others); i++) {
            FactionPacket.Other o = f.others().get(i + others);
            float ry = y + 60 + i * 29;
            well(g, x + 22, ry, sheetW - 44, 26);
            Draw.sideways(g, x + 22, ry, 150, 26, 0x38000000 | o.colour() & 0xFFFFFF, o.colour() & 0xFFFFFF);
            Draw.rect(g, x + 27, ry + 4, 34, 18, Draw.mix(0xFF000000 | o.colour(), 0xFF000000, 0.2f));
            Draw.mid(g, Face.PIXEL, o.tag(), x + 44, ry + 13, Math.min(6.4f, 6.4f * 28 / Math.max(1, Draw.width(Face.PIXEL, o.tag(), 6.4f))), Theme.WHITE);
            Draw.text(g, Face.BOLD, o.name(), x + 69, ry + 6, 8, Theme.WHITE);
            Draw.text(g, Face.TEXT, o.members() + (o.members() == 1 ? " member" : " members"), x + 69, ry + 17, 5.8f, Theme.MUTED);
            Draw.text(g, Face.TEXT, "POWER", x + 236, ry + 5, 5.4f, Theme.MUTED);
            Draw.text(g, Face.BOLD, String.valueOf(o.power()), x + 236, ry + 13.6f, 7.6f, Theme.WHITE);
            Draw.text(g, Face.TEXT, "LAND", x + 286, ry + 5, 5.4f, Theme.MUTED);
            Draw.text(g, Face.BOLD, String.valueOf(o.land()), x + 286, ry + 13.6f, 7.6f, Theme.WHITE);
            Theme.label(g, Theme.label(o.relation().name().toLowerCase()), x + 330, ry + 8, 50, colour(o.relation()), Theme.WHITE);
            String act = action(f, o);
            if (act != null) {
                grey(g, act, x + 400, ry + 5.5f, 90, true);
            }
        }
    }

    private static String action(FactionPacket f, FactionPacket.Other o) {
        if (f.role() < 0) {
            return o.invited() || o.open() ? "Join" : null;
        }
        return f.role() < Faction.Role.OFFICER.ordinal() ? null : o.relation() == Faction.Relation.NEUTRAL ? "Offer alliance" : o.relation() == Faction.Relation.ENEMY ? "Make peace" : "End alliance";
    }

    private void run(String command) {
        minecraft.player.connection.sendCommand(command);
        click(1);
    }

    @Override
    protected boolean press(int button) {
        FactionPacket f = FactionPacket.last;
        boolean officer = f.role() >= Faction.Role.OFFICER.ordinal();
        for (int i = 0; i < TABS.length; i++) {
            if (over(x + 4 + i * 86, y + 3.2f, 84, 17.8f)) {
                tab = i;
                click(1);
                return true;
            }
        }
        if (tab == LAND) {
            float size = CELL * FactionPacket.SIDE;
            if (officer && over(x + 22, y + 40, size, size)) {
                Net.toServer(new FactionPacket.Claim(f.cx() - FactionPacket.REACH + (int) ((mx - x - 22) / CELL), f.cz() - FactionPacket.REACH + (int) ((my - y - 40) / CELL)));
                click(1);
                return true;
            }
        } else if (tab == LIST) {
            for (int i = 0; i < Math.min(7, f.others().size() - others); i++) {
                FactionPacket.Other o = f.others().get(i + others);
                if (action(f, o) != null && over(x + 400, y + 65.5f + i * 29, 90, 15)) {
                    run(f.role() < 0 ? "f join " + o.name() : (o.relation() == Faction.Relation.NEUTRAL ? "f ally " : "f neutral ") + o.name());
                    return true;
                }
            }
        } else if (f.role() < 0) {
            if (over(x + 144, y + 118, 130, 22)) {
                minecraft.setScreen(new JoinScreen(false));
                return true;
            }
            if (f.others().stream().anyMatch(FactionPacket.Other::invited) && over(x + 282, y + 118, 130, 22)) {
                tab = LIST;
                click(1);
                return true;
            }
        } else {
            if (over(x + 378, y + 32, 122, 15)) {
                onClose();
                run("f home");
                return true;
            }
            if (officer && over(x + 378, y + 51, 122, 15)) {
                minecraft.setScreen(new ChatScreen("/f invite "));
                return true;
            }
            if (f.role() == Faction.Role.LEADER.ordinal() && over(x + 378, y + 70, 122, 15)) {
                run(f.open() ? "f close" : "f open");
                return true;
            }
            if (officer && over(x + 22, y + 197, 332, 68)) {
                minecraft.setScreen(new ChatScreen("/f motto "));
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (tab == LIST) {
            others -= (int) Math.signum(amount);
        } else {
            people -= (int) Math.signum(amount);
        }
        return true;
    }
}
