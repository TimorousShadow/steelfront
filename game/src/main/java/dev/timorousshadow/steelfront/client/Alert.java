package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.StrikePacket;
import dev.timorousshadow.steelfront.net.StrikePacket.State;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public final class Alert {
    private static final String[] WIND = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
    private static final float WIDE = 232;

    private Alert() {
    }

    private static void ring(String id, float pitch, float volume) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(Content.sound(id), pitch, volume));
    }

    public static void tick() {
        StrikePacket.LIVE.removeIf(l -> l.over > 160);
        for (StrikePacket.Live l : StrikePacket.LIVE) {
            boolean inbound = l.at.state() == State.INBOUND;
            if (inbound) {
                l.left = Math.max(0, l.left - 1);
                if (l.at.mine() ? l.age < 200 && l.age % 40 == 0 || l.left > 0 && l.left < 600 && l.left % 40 == 0 : l.age == 0) {
                    ring("alarm", 1, l.at.mine() ? 0.7f : 0.35f);
                }
                l.over = l.left == 0 ? l.over + 1 : 0;
            } else {
                l.over++;
            }
            l.age++;
        }
    }

    public static float used;

    private static ItemStack bomb(String name) {
        return dev.timorousshadow.steelfront.Specs.BOMBS.entrySet().stream().filter(e -> name.equals(e.getValue().name)).findFirst().map(e -> new ItemStack(Content.item(e.getKey()))).orElse(ItemStack.EMPTY);
    }

    private static String clock(int left) {
        int s = (left + 19) / 20;
        return s / 60 + ":" + String.format("%02d", s % 60);
    }

    static void strip(GuiGraphics g, float x, float y, float w, float h, int colour) {
        Draw.sideways(g, x - 40, y, 40, h, 0, colour);
        Draw.rect(g, x, y, w, h, colour);
        Draw.sideways(g, x + w, y, 40, h, colour, 0);
    }

    public static void render(GuiGraphics g, LocalPlayer player, float partial, float w, float h, float top) {
        used = 0;
        EventBar.clear();
        if (StrikePacket.LIVE.isEmpty() && dev.timorousshadow.steelfront.net.EventPacket.live.isEmpty()) {
            return;
        }
        Layout.draw(g, "alert", w, h, () -> bars(g, player, partial, w, top));
        if (Layout.moved("alert")) {
            used = 0;
        }
        for (StrikePacket.Live l : StrikePacket.LIVE) {
            if (l.at.mine() && l.at.state() == State.INBOUND) {
                float in = Mth.clamp((l.age + partial) / 9, 0, 1);
                Layout.draw(g, "strike", w, h, () -> panel(g, player, l, w, h, 1 - (1 - in) * (1 - in)));
                return;
            }
        }
    }

    private static void bars(GuiGraphics g, LocalPlayer player, float partial, float w, float top) {
        if (net.minecraft.client.Minecraft.getInstance().options.keyPlayerList.isDown()) {
            return;
        }
        float y = top;
        int shown = 0;
        for (StrikePacket.Live l : StrikePacket.LIVE.stream().sorted(java.util.Comparator.comparing(l -> !l.at.mine())).limit(3).toList()) {
            StrikePacket p = l.at;
            boolean inbound = p.state() == State.INBOUND;
            float in = Mth.clamp((l.age + partial) / 9, 0, 1);
            float out = Mth.clamp((160 - l.over) / 12f, 0, 1);
            float ease = (1 - (1 - in) * (1 - in)) * out;
            boolean big = shown++ == 0;
            float high = big ? 55 : 33;
            float at = y - (1 - ease) * (high + 12);
            int colour = p.state() == State.INTERCEPTED ? 0xFF1E9A52 : Theme.RED;
            boolean flash = inbound && (p.mine() || l.left < 600) && l.left / 10 % 2 == 0;
            String title = p.state() == State.INTERCEPTED ? "Intercepted" : p.state() == State.IMPACT ? "Impact" : "Nuclear strike";
            String text = p.by() + (inbound ? " is attacking " : " attacked ") + p.target();
            float share = inbound ? 1 - (l.left - partial) / Math.max(1, p.total()) : 1;
            float x = w / 2 - WIDE / 2;
            if (big) {
                Theme.title(g, title, x, at, 10, inbound ? flash ? 0xFFFF7A6A : Theme.RED : colour);
                String side = inbound ? clock(l.left) : "";
                Theme.title(g, side, x + WIDE - Draw.width(Face.TITLE, side, 10), at, 10, Theme.WHITE);
                Theme.stripes(g, x, at + 13, WIDE, 13, share, colour, inbound ? player.tickCount % 40 / 4f : 0);
                for (int m = 1; m < 5; m++) {
                    float mark = x + WIDE * m / 5;
                    Draw.convex(g, 0xF0FFFFFF, mark, at + 16.4f, mark + 1.6f, at + 17.8f, mark + 1.6f, at + 21.2f, mark, at + 22.6f, mark - 1.6f, at + 21.2f, mark - 1.6f, at + 17.8f);
                }
                Draw.glow(g, w / 2, at + 19.5f, 26, 26, Draw.fade(colour, flash ? 0.6f : 0.35f));
                Draw.diamond(g, w / 2, at + 19.5f, 16, 0xFFFFC9C2);
                Draw.diamond(g, w / 2, at + 19.5f, 14.4f, 0xFF19181D);
                ItemStack stack = bomb(p.weapon());
                if (!stack.isEmpty()) {
                    Draw.model(g, stack, w / 2, at + 19.5f, 13, 20, (player.tickCount + partial) * 2.4f, 0);
                }
                if (inbound) {
                    String tag = p.ready() > 0 && p.mine() ? p.ready() + " ready" : Math.round(share * 100) + "%";
                    float tw = Draw.width(Face.PIXEL, tag, 6) + 8;
                    float tip = x + 1.2f + (WIDE - 2.4f) * share;
                    float tx = Mth.clamp(tip - tw / 2, x, x + WIDE - tw);
                    if (Math.abs(tip - w / 2) > 18 + tw / 2) {
                        Draw.convex(g, colour, tip, at + 27, tip + 2.6f, at + 30, tip - 2.6f, at + 30);
                        Draw.rect(g, tx, at + 29.8f, tw, 9, colour);
                        Draw.centre(g, Face.PIXEL, tag, tx + tw / 2, at + 34.3f - Draw.half(Face.PIXEL, 6), 6, Theme.WHITE);
                    }
                }
                float tw = Math.max(Draw.width(Face.PIXEL, text, 7.6f), 130);
                strip(g, w / 2 - tw / 2, at + 41, tw, 19, 0xB0101115);
                Draw.centre(g, Face.PIXEL, text, w / 2, at + 43.4f, 7.6f, Theme.WHITE);
                Draw.centre(g, Face.TEXT, "with a " + p.weapon().substring(0, 1).toLowerCase(java.util.Locale.ROOT) + p.weapon().substring(1), w / 2, at + 52, 6.2f, 0xFFD6D5DE);
            } else {
                String line = text + (inbound ? "  " + clock(l.left) : ", " + (p.state() == State.INTERCEPTED ? "intercepted" : "impact"));
                float tw = Math.max(Draw.width(Face.PIXEL, line, 6.4f), 150);
                strip(g, w / 2 - tw / 2, at + 9, tw, 18, 0xB0101115);
                Draw.centre(g, Face.PIXEL, line, w / 2, at + 12, 6.4f, Theme.WHITE);
                Draw.rect(g, w / 2 - 80, at + 21, 160, 3.4f, 0xFF101115);
                Draw.rect(g, w / 2 - 79.4f, at + 21.6f, 158.8f * share, 2.2f, colour);
            }
            y += (high + 8) * ease;
        }
        y += EventBar.render(g, player, partial, w, y, !StrikePacket.LIVE.isEmpty());
        used = y - top;
    }

    private static void row(GuiGraphics g, String name, String value, float x, float y, int colour) {
        Draw.text(g, Face.PIXEL, name, x + 9, y, 6.6f, Theme.WHITE);
        Theme.box(g, x + 9, y + 9, 86, 13, 0xFF141418);
        Draw.centre(g, Face.PIXEL, value, x + 52, y + 15.5f - Draw.half(Face.PIXEL, 7.4f), 7.4f, colour);
    }

    private static void panel(GuiGraphics g, LocalPlayer player, StrikePacket.Live l, float w, float h, float ease) {
        float[] at = Layout.ALL.get("strike").spot().at(w, h);
        float x = at[0] + 5 + (at[0] < w / 2 ? -1 : 1) * 126 * (1 - ease);
        float y = at[1] + 5;
        Theme.notched(g, x - 5, y - 5, 114, 124, 4, 0xFF19181D);
        Theme.inside(g, x, y, 104, 114, 1.8f, 0xFF24232B, 0xFF18181D);
        Theme.open(g, x, y, 104, 114, 1.8f, Theme.FRAME);
        Theme.title(g, "Alert", x + 9, y + 9, 13, Theme.RED);
        double dx = l.at.x() + 0.5 - player.getX();
        double dz = l.at.z() + 0.5 - player.getZ();
        int turn = Math.floorMod(Math.round((float) Math.toDegrees(Math.atan2(-dx, dz)) / 45), 8);
        row(g, "Impact in", clock(l.left), x, y + 27, 0xFFFF6554);
        row(g, "Target " + WIND[turn] + ", " + Math.round(Math.sqrt(dx * dx + dz * dz)) + " m", "X " + l.at.x() + "  Z " + l.at.z(), x, y + 54, 0xFFFF6554);
        row(g, "Interceptors", l.at.ready() > 0 ? l.at.ready() + " ready" : "None ready", x, y + 81, l.at.ready() > 0 ? Theme.GREEN : 0xFFFF6554);
    }
}
