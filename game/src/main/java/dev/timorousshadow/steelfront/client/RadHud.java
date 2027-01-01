package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Parts;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.DosePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.util.Mth;

public final class RadHud {
    private static float needle;

    private RadHud() {
    }

    private static boolean counter(LocalPlayer player) {
        return player.getInventory().countItem(Content.item("geiger_counter")) > 0;
    }

    public static void tick(Minecraft mc, LocalPlayer player) {
        float rate = DosePacket.last.rate();
        if (counter(player)) {
            double clicks = 0.012 + Math.min(1.6, Math.sqrt(rate) * 0.34);
            while (player.getRandom().nextDouble() < clicks) {
                mc.getSoundManager().play(SimpleSoundInstance.forUI(Content.sound("geiger"), 0.9f + player.getRandom().nextFloat() * 0.2f, 0.4f));
                clicks -= 0.5;
            }
        }
        float jitter = (player.getRandom().nextFloat() - 0.5f) * 0.12f;
        needle += (Mth.clamp((float) (Math.log10(1 + rate * 100) / 3.7) + (rate > 0 ? jitter : 0), 0, 1) - needle) * 0.25f;
    }

    public static void goggles(GuiGraphics g, float w, float h) {
        g.flush();
        com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.DST_COLOR, com.mojang.blaze3d.platform.GlStateManager.DestFactor.ZERO);
        com.mojang.blaze3d.systems.RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionColorShader);
        var tesselator = com.mojang.blaze3d.vertex.Tesselator.getInstance();
        var buffer = tesselator.getBuilder();
        var pose = g.pose().last().pose();
        buffer.begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
        buffer.vertex(pose, 0, h, 0).color(0xFF58F070).endVertex();
        buffer.vertex(pose, w, h, 0).color(0xFF58F070).endVertex();
        buffer.vertex(pose, w, 0, 0).color(0xFF58F070).endVertex();
        buffer.vertex(pose, 0, 0, 0).color(0xFF58F070).endVertex();
        tesselator.end();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
        g.pose().pushPose();
        float edge = h * 0.2f;
        for (int i = 0; i < 12; i++) {
            int shade = (int) (18 + i * 2.5f) << 24;
            int t = (int) (edge * (12 - i) / 12);
            g.fill(0, 0, (int) w, t, shade);
            g.fill(0, (int) h - t, (int) w, (int) h, shade);
            g.fill(0, 0, t * 2, (int) h, shade);
            g.fill((int) w - t * 2, 0, (int) w, (int) h, shade);
        }
        g.pose().popPose();
    }

    public static void render(GuiGraphics g, LocalPlayer player, float w, float h) {
        float dose = DosePacket.last.dose();
        boolean counter = counter(player);
        if (!counter && dose < 0.5f) {
            return;
        }
        Layout.draw(g, "radiation", w, h, () -> panel(g, w, dose, counter));
    }

    private static void panel(GuiGraphics g, float w, float dose, boolean counter) {
        float rate = DosePacket.last.rate();
        float x = w - 142;
        float y = 8;
        Theme.plate(g, x, y, 134, counter ? 58 : 34, Layout.glass());
        int heat = rate > 5 ? Theme.RED : rate > 0.1f ? Theme.YELLOW : Theme.GREEN;
        float dy = y + 9;
        if (counter) {
            String text = rate < 0.01f ? "Safe" : String.format(rate < 10 ? "%.2f" : "%.0f", rate);
            Draw.text(g, Face.PIXEL, "Radiation", x + 8, y + 8, 6.6f, 0xFFB9B8C4);
            float tw = Theme.title(g, text, x + 8, y + 17, 11, heat);
            if (rate >= 0.01f) {
                Draw.text(g, Face.PIXEL, "Sv/h", x + 14 + tw, y + 23, 6.6f, Theme.WHITE);
            }
            for (int i = 0; i < 10; i++) {
                float tall = 5 + i * 1.6f;
                int lit = i < 5 ? Theme.GREEN : i < 8 ? Theme.YELLOW : Theme.RED;
                Draw.rect(g, x + 83 + i * 4.4f, y + 28 - tall, 3.2f, tall, needle * 10 > i + 0.3f ? lit : 0xFF2A2B33);
            }
            dy = y + 35;
        }
        int ink = dose > 4 ? Theme.RED : dose > 1 ? Theme.YELLOW : Theme.GREEN;
        Draw.text(g, Face.PIXEL, "Dose", x + 8, dy, 6.6f, 0xFFB9B8C4);
        Draw.right(g, Face.PIXEL, String.format("%.2f Sv", dose), x + 126, dy, 6.6f, ink);
        Parts.bar(g, x + 8, dy + 10, 118, 4, dose / 8, 0xFF2A2B33, ink);
    }
}
