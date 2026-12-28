package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.EventPacket;
import dev.timorousshadow.steelfront.net.EventPacket.Kind;
import dev.timorousshadow.steelfront.net.EventPacket.Mark;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class EventBar {
    private static final float WIDE = 232, HIGH = 55, SMALL = 33;
    private static final int FRESH = 90, NEAR = 160;
    private static final Map<String, Long> SEEN = new HashMap<>();
    private static final Set<String> DRAWN = new HashSet<>();

    private EventBar() {
    }

    private static String id(Mark m) {
        return m.kind() + "|" + m.x() + "|" + m.z();
    }

    public static boolean has(Mark m) {
        return DRAWN.contains(id(m));
    }

    public static void clear() {
        DRAWN.clear();
    }

    private static boolean over(Mark m) {
        return m.note().equals(EventPacket.OVER) || m.kind() == Kind.OUTPOST && m.note().startsWith("Captured by");
    }

    private static boolean soon(Mark m) {
        return m.part() > 0;
    }

    private static int total(Mark m) {
        return switch (m.kind()) {
            case DROP -> soon(m) ? 60 : 1800;
            case CRASH -> 1800;
            case STORM -> soon(m) ? 120 : 300;
            default -> 0;
        };
    }

    private static float left(Mark m) {
        return Math.max(0, m.left() - (System.currentTimeMillis() - EventPacket.at) / 1000f);
    }

    private static double far(LocalPlayer p, Mark m) {
        return Math.hypot(m.x() + 0.5 - p.getX(), m.z() + 0.5 - p.getZ());
    }

    public static boolean wanted(Mark m, double far) {
        return switch (m.kind()) {
            case STORM -> true;
            case DROP, CRASH, OUTPOST -> over(m) ? far < 400 : running(m, far);
            default -> false;
        };
    }

    private static boolean running(Mark m, double far) {
        return switch (m.kind()) {
            case DROP -> soon(m) || m.left() > total(m) - FRESH;
            case CRASH -> m.left() > total(m) - FRESH;
            case OUTPOST -> far < NEAR && (m.part() > 0 || m.note().equals("Contested"));
            default -> false;
        };
    }

    private static ItemStack icon(Mark m) {
        return switch (m.kind()) {
            case DROP -> new ItemStack(Content.block("supply_crate"));
            case CRASH -> new ItemStack(Content.item("scrap"));
            case STORM -> new ItemStack(Content.item("geiger_counter"));
            default -> new ItemStack(Items.WHITE_BANNER);
        };
    }

    private static String title(Mark m) {
        if (over(m)) {
            return switch (m.kind()) {
                case DROP -> "Crate emptied";
                case CRASH -> "Wreck cleared";
                case STORM -> "Storm over";
                default -> "Outpost captured";
            };
        }
        return switch (m.kind()) {
            case DROP -> soon(m) ? "Supply drop" : "Crate landed";
            case CRASH -> "Aircraft down";
            case STORM -> "Radiation storm";
            default -> "Outpost fight";
        };
    }

    private static String line(LocalPlayer p, Mark m) {
        if (over(m)) {
            return m.kind() == Kind.OUTPOST ? m.name() + ", " + m.note().substring(0, 1).toLowerCase(java.util.Locale.ROOT) + m.note().substring(1) : m.kind() == Kind.STORM ? "It's safe outside again" : "Nothing left to take";
        }
        return switch (m.kind()) {
            case STORM -> soon(m) ? "Find a roof before it starts" : "Stay under a roof";
            case OUTPOST -> m.name() + (m.note().equals("Contested") ? " is contested" : " is being captured");
            default -> Math.round(far(p, m)) + " m away";
        };
    }

    private static String more(Mark m) {
        if (over(m)) {
            return "This event is finished";
        }
        return switch (m.kind()) {
            case DROP -> soon(m) ? "First come, first served" : "Take what you need";
            case CRASH -> "Its cargo is still there";
            case STORM -> soon(m) ? "It lasts 5 minutes" : "Protective gear helps";
            default -> "Stand on the platform to take it";
        } + (m.kind() == Kind.STORM ? "" : "   X " + m.x() + "  Z " + m.z());
    }

    private static String clock(float left) {
        int s = Mth.ceil(left);
        return s / 60 + ":" + String.format("%02d", s % 60);
    }

    public static float render(GuiGraphics g, LocalPlayer player, float partial, float w, float top, boolean under) {
        List<Mark> marks = EventPacket.live.stream().filter(m -> wanted(m, far(player, m)))
            .sorted(Comparator.comparingInt((Mark m) -> m.kind() == Kind.STORM ? 0 : m.kind() == Kind.OUTPOST ? 1 : 2).thenComparingDouble(m -> far(player, m))).limit(under ? 1 : 2).toList();
        long now = System.currentTimeMillis();
        Set<String> ids = new HashSet<>();
        marks.forEach(m -> ids.add(id(m)));
        SEEN.keySet().retainAll(ids);
        float y = top;
        for (int i = 0; i < marks.size(); i++) {
            Mark m = marks.get(i);
            DRAWN.add(id(m));
            float in = Mth.clamp((now - SEEN.computeIfAbsent(id(m), k -> now)) / 450f, 0, 1);
            float ease = 1 - (1 - in) * (1 - in);
            boolean big = i == 0 && !under;
            float high = big ? HIGH : SMALL;
            float at = y - (1 - ease) * (high + 12);
            int colour = over(m) ? 0xFF1FA463 : m.kind() == Kind.STORM ? Theme.RED : m.kind() == Kind.OUTPOST ? 0xFF000000 | m.colour() : Theme.YELLOW;
            float left = left(m);
            float share = over(m) ? 1 : m.kind() == Kind.OUTPOST ? Mth.clamp(m.part(), 0, 1) : Mth.clamp(soon(m) ? 1 - left / total(m) : left / total(m), 0, 1);
            String side = over(m) ? "Done" : m.kind() == Kind.OUTPOST ? Math.round(share * 100) + "%" : clock(left);
            String text = line(player, m);
            if (big) {
                float x = w / 2 - WIDE / 2;
                Theme.title(g, title(m), x, at, 10, colour);
                Theme.title(g, side, x + WIDE - Draw.width(Face.TITLE, side, 10), at, 10, Theme.WHITE);
                Theme.stripes(g, x, at + 13, WIDE, 13, share, colour, player.tickCount % 40 / 4f);
                Draw.glow(g, w / 2, at + 19.5f, 26, 26, Draw.fade(colour, 0.35f));
                Draw.diamond(g, w / 2, at + 19.5f, 16, 0xFFF4F3F8);
                Draw.diamond(g, w / 2, at + 19.5f, 14.4f, 0xFF19181D);
                Draw.model(g, icon(m), w / 2, at + 19.5f, 13, 20, (player.tickCount + partial) * 2.4f, 0);
                float tw = Math.max(Math.max(Draw.width(Face.PIXEL, text, 7.6f), Draw.width(Face.TEXT, more(m), 6.2f)), 130);
                Alert.strip(g, w / 2 - tw / 2, at + 38, tw, 19, 0xB0101115);
                Draw.centre(g, Face.PIXEL, text, w / 2, at + 40.4f, 7.6f, Theme.WHITE);
                Draw.centre(g, Face.TEXT, more(m), w / 2, at + 49, 6.2f, 0xFFD6D5DE);
            } else {
                String all = title(m) + ", " + text.substring(0, 1).toLowerCase(java.util.Locale.ROOT) + text.substring(1) + "  " + side;
                float tw = Math.max(Draw.width(Face.PIXEL, all, 6.4f), 150);
                Alert.strip(g, w / 2 - tw / 2, at + 9, tw, 18, 0xB0101115);
                Draw.centre(g, Face.PIXEL, all, w / 2, at + 12, 6.4f, Theme.WHITE);
                Draw.rect(g, w / 2 - 80, at + 21, 160, 3.4f, 0xFF101115);
                Draw.rect(g, w / 2 - 79.4f, at + 21.6f, 158.8f * share, 2.2f, colour);
            }
            y += (high + 8) * ease;
        }
        return y - top;
    }
}
