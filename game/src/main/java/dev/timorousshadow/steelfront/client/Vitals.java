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
            Layout.draw(g, "body", w, h, () -> panel(g, w / 2 - 106, h - 51, b));
        }
        if (down()) {
            fallen(g, b, w, h);
        }
    }

    static float water() {
        return shown;
    }

    private static void face(GuiGraphics g, String name, float x, float y) {
        var sprite = Minecraft.getInstance().getTextureAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS).apply(new net.minecraft.resources.ResourceLocation(name));
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(0.43f, 0.43f, 1);
        g.blit(0, 0, 0, 14, 14, sprite);
        g.pose().popPose();
    }

    private static void panel(GuiGraphics g, float x, float y, BodyPacket b) {
        needle += (Mth.clamp(b.warmth(), -1, 1) - needle) * 0.06f;
        boolean fine = Math.abs(b.warmth()) < 0.3f;
        face(g, "minecraft:block/ice", x, y + 0.5f);
        face(g, "minecraft:block/campfire_fire", x + 206, y);
        float bx = x + 8;
        float bw = 196;
        Draw.rect(g, bx, y + 2, bw, 3, 0xD0101115);
        Draw.sideways(g, bx + 0.4f, y + 2.5f, bw / 2 - 0.4f, 2, 0xFF5CC4FF, 0xFF3A3D46);
        Draw.sideways(g, bx + bw / 2, y + 2.5f, bw / 2 - 0.4f, 2, 0xFF3A3D46, 0xFFFF7A2C);
        float at = bx + bw / 2 + needle * (bw / 2 - 2);
        Draw.rect(g, at - 1.5f, y, 3, 7, 0xE0101115);
        Draw.rect(g, at - 0.8f, y + 0.7f, 1.6f, 5.6f, fine ? Theme.WHITE : b.warmth() < 0 ? 0xFF8FD0FF : 0xFFFF9A3C);
    }

    private static float needle;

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
