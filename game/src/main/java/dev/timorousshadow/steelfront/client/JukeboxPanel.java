package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class JukeboxPanel {
    private static final float WIDE = 152, HIGH = 58, UNIT = 1 / 80f;
    private static final int FAR = 18;

    private JukeboxPanel() {
    }

    private static void text(Font font, String text, float x, float y, float size, int colour, PoseStack stack, MultiBufferSource buffers) {
        stack.pushPose();
        stack.translate(x, y, 0.6);
        stack.scale(size, size, 1);
        font.drawInBatch(text, 0, 0, colour, false, stack.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        stack.popPose();
    }

    private static String fit(Font font, String text, float room) {
        return font.width(text) <= room ? text : font.plainSubstrByWidth(text, (int) room - font.width("...")).stripTrailing() + "...";
    }

    private static String time(float s) {
        return (int) s / 60 + ":" + String.format(Locale.ROOT, "%02d", (int) s % 60);
    }

    public static void world(PoseStack stack, Vec3 camera) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.options.hideGui) {
            return;
        }
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        Jukebox.DECKS.forEach((pos, view) -> {
            BlockPos over = pos.above();
            if (view.deck.song().isEmpty() || pos.distToCenterSqr(camera) > FAR * FAR || !mc.level.getBlockState(pos).is(Blocks.JUKEBOX) || !mc.level.getBlockState(over).getCollisionShape(mc.level, over).isEmpty()) {
                return;
            }
            stack.pushPose();
            stack.translate(pos.getX() + 0.5 - camera.x, pos.getY() + 1.55 - camera.y, pos.getZ() + 0.5 - camera.z);
            stack.mulPose(Axis.YP.rotation((float) Mth.atan2(camera.x - pos.getX() - 0.5, camera.z - pos.getZ() - 0.5)));
            stack.scale(UNIT, -UNIT, UNIT);
            stack.translate(-WIDE / 2, -HIGH / 2, 0);
            panel(mc, view, stack, buffers);
            stack.popPose();
        });
        buffers.endBatch();
    }

    private static void panel(Minecraft mc, Jukebox.View view, PoseStack stack, MultiBufferSource.BufferSource buffers) {
        var d = view.deck;
        Font font = mc.font;
        Matrix4f m = stack.last().pose();
        VertexConsumer out = buffers.getBuffer(RenderType.textBackground());
        DisplayRenderer.quad(out, m, -2, -2, WIDE + 4, HIGH + 4, 0, 0xFF45444F);
        DisplayRenderer.quad(out, m, 0, 0, WIDE, HIGH, 0.15f, 0xFF141419);
        DisplayRenderer.quad(out, m, 6, 6, 34, 34, 0.3f, 0xFF24232B);
        float at = Mth.clamp(view.elapsed(), 0, d.length());
        DisplayRenderer.quad(out, m, 46, 36, 100, 3, 0.3f, 0xFF33323C);
        DisplayRenderer.quad(out, m, 46, 36, 100 * at / Math.max(1, d.length()), 3, 0.45f, 0xFFF03A28);
        ResourceLocation art = Cover.at(d.song(), d.cover());
        if (art != null) {
            VertexConsumer pic = buffers.getBuffer(RenderType.text(art));
            float[][] c = {{6, 6, 0, 0}, {6, 40, 0, 1}, {40, 40, 1, 1}, {40, 6, 1, 0}};
            for (float[] v : c) {
                pic.vertex(m, v[0], v[1], 0.5f).color(255, 255, 255, 255).uv(v[2], v[3]).uv2(LightTexture.FULL_BRIGHT).endVertex();
            }
        } else {
            stack.pushPose();
            stack.translate(23, 23, 1);
            stack.scale(28, -28, 0.5f);
            mc.getItemRenderer().renderStatic(Cover.disc(d.song()), ItemDisplayContext.GUI, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, stack, buffers, mc.level, 0);
            stack.popPose();
        }
        text(font, fit(font, d.title(), 100), 46, 7, 1, 0xFFFFFFFF, stack, buffers);
        text(font, fit(font, d.artist(), 125), 46, 18, 0.8f, 0xFFB9B8C4, stack, buffers);
        String clock = d.paused() ? "Paused" : time(at) + " / " + time(d.length());
        text(font, clock, 46, 27, 0.7f, d.paused() ? 0xFFFFC43D : 0xFF9A99A6, stack, buffers);
        String next = d.next().isEmpty() ? d.mode() == 1 ? "Repeating this song" : d.mode() == 2 ? "Shuffling all songs" : "Right-click to choose songs" : "Next: " + d.next();
        text(font, fit(font, next, 173), 6, 46, 0.8f, 0xFFD6D5DE, stack, buffers);
    }
}
