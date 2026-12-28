package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.BodyPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;

final class Vitals {
    private static boolean muffled;
    private static float shown = 20;

    private Vitals() {
    }

    static boolean down() {
        return BodyPacket.last.down() > 0;
    }

    static void tick(Minecraft mc, LocalPlayer player) {
        BodyPacket b = BodyPacket.last;
        if (down()) {
            player.setForcedPose(Pose.SWIMMING);
            player.input.jumping = false;
        } else if (player.getForcedPose() == Pose.SWIMMING) {
            player.setForcedPose(null);
        }
        shown += (b.water() - shown) * 0.12f;
        if (b.loud() != muffled) {
            muffled = b.loud();
            mc.getSoundManager().updateSourceVolume(SoundSource.MASTER, mc.options.getSoundSourceVolume(SoundSource.MASTER) * (muffled ? 0.45f : 1));
        }
    }

    static boolean sick() {
        BodyPacket b = BodyPacket.last;
        return b.on() && (b.infection() > 0 || b.dust() > 0.05f || b.thin() || b.water() < 4);
    }

    static void tags(GuiGraphics g, float x, float y) {
        BodyPacket b = BodyPacket.last;
        if (!b.on()) {
            return;
        }
        if (b.water() < 4) {
            x += Theme.tag(g, "Thirsty", x, y, Theme.BLUE_DARK, Theme.WHITE) + 3;
        }
        if (b.infection() > 0) {
            x += Theme.tag(g, "Infected", x, y, 0xFF7A8A2A, Theme.WHITE) + 3;
        }
        if (b.dust() > 0.05f) {
            x += Theme.tag(g, "Radioactive dust", x, y, 0xFF3F8A3A, Theme.WHITE) + 3;
        }
        if (b.thin()) {
            Theme.tag(g, "Thin air", x, y, 0xFF4A6A8A, Theme.WHITE);
        }
    }

    static void draw(GuiGraphics g, LocalPlayer player, float w, float h) {
        BodyPacket b = BodyPacket.last;
        if (b.on() && !player.getAbilities().instabuild) {
            Layout.draw(g, "body", w, h, () -> panel(g, w / 2 + 112, h - 29, b));
        }
        if (down()) {
            fallen(g, b, w, h);
        }
    }

    private static void panel(GuiGraphics g, float x, float y, BodyPacket b) {
        Theme.plate(g, x, y, 92, 28, Layout.glass());
        int ink = b.water() < 4 ? Theme.RED : Theme.WHITE;
        Draw.text(g, Face.PIXEL, "Water", x + 7, y + 5, 6, ink);
        Draw.rect(g, x + 41, y + 6, 44, 4, 0xFF101115);
        Draw.rect(g, x + 41, y + 6, 44 * Mth.clamp(shown / 20, 0, 1), 4, b.water() < 4 ? Theme.RED : 0xFF4AA3FF);
        float t = b.warmth();
        boolean fine = Math.abs(t) < 0.3f;
        Draw.text(g, Face.PIXEL, fine ? "Warm" : t < 0 ? "Cold" : "Hot", x + 7, y + 16, 6, fine ? Theme.WHITE : t < 0 ? 0xFF8FD0FF : 0xFFFF9A3C);
        Draw.rect(g, x + 41, y + 17, 44, 4, 0xFF101115);
        float at = x + 63 + t * 20;
        Draw.rect(g, x + 62.5f, y + 16, 1, 6, 0xFF55565F);
        Draw.rect(g, at - 1.5f, y + 15.5f, 3, 7, fine ? Theme.GREEN : t < 0 ? 0xFF8FD0FF : 0xFFFF9A3C);
    }

    private static void fallen(GuiGraphics g, BodyPacket b, float w, float h) {
        float edge = h * 0.26f;
        for (int i = 0; i < 16; i++) {
            int shade = (6 + i / 2) << 24 | 0x5A0A08;
            int t = (int) (edge * (16 - i) / 16);
            g.fill(0, 0, (int) Math.ceil(w), t, shade);
            g.fill(0, (int) h - t, (int) Math.ceil(w), (int) Math.ceil(h), shade);
        }
        float x = w / 2 - 105;
        float y = h * 0.3f;
        Theme.plate(g, x, y, 210, 74, 0.94f);
        Draw.centre(g, Face.PIXEL, "You are down", w / 2, y + 9, 13, Theme.RED);
        boolean helped = b.revive() > 0;
        int left = (b.down() + 19) / 20;
        Draw.centre(g, Face.TEXT, helped ? "Someone is reviving you" : left + " seconds left for someone to revive you", w / 2, y + 30, 7, Theme.WHITE);
        float part = helped ? b.revive() / 25f : b.down() / 1200f;
        Draw.rect(g, x + 14, y + 43, 182, 5, 0xFF101115);
        Draw.rect(g, x + 14, y + 43, 182 * Mth.clamp(part, 0, 1), 5, helped ? Theme.GREEN : Theme.RED);
        Draw.centre(g, Face.TEXT, "Hold sneak for 3 seconds to give up", w / 2, y + 56, 6.4f, Theme.MUTED);
    }
}
