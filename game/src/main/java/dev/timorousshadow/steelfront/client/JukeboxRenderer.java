package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import org.joml.Matrix4f;

public final class JukeboxRenderer implements BlockEntityRenderer<JukeboxBlockEntity> {
    private static final float WIDE = 141, HIGH = 95, UNIT = 14.1f / 16 / WIDE;
    private static final int READ = 24;

    public JukeboxRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public boolean shouldRenderOffScreen(JukeboxBlockEntity box) {
        return true;
    }

    @Override
    public void render(JukeboxBlockEntity box, float partial, PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
        BlockPos pos = box.getBlockPos();
        var level = box.getLevel();
        if (Vault.sealed() || level == null || !level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Jukebox.View view = Jukebox.DECKS.get(pos);
        double far = pos.distToCenterSqr(mc.gameRenderer.getMainCamera().getPosition());
        var eye = mc.gameRenderer.getMainCamera().getPosition();
        Direction face = view == null || view.deck.face() < 0 ? Direction.getNearest(eye.x - pos.getX() - 0.5, 0, eye.z - pos.getZ() - 0.5) : Direction.from2DDataValue(view.deck.face());
        stack.pushPose();
        stack.translate(0.5, 1, 0.5);
        stack.mulPose(Axis.YP.rotationDegrees(180 - face.toYRot()));
        MeshModel mesh = MeshModel.get("jukebox_screen");
        stack.pushPose();
        stack.scale(1 / 16f, 1 / 16f, 1 / 16f);
        MeshModel.near(Math.sqrt(far));
        mesh.render(mesh.root, stack, buffers.getBuffer(mesh.layer), LevelRenderer.getLightColor(level, pos.above()), OverlayTexture.NO_OVERLAY, 1, (p, pose) -> {
        });
        MeshModel.full();
        stack.popPose();
        if (far < READ * READ) {
            stack.mulPose(Axis.YP.rotationDegrees(180));
            stack.translate(-7.05 / 16, 12.3 / 16, 1.27 / 16);
            stack.scale(UNIT, -UNIT, UNIT);
            boolean disc = box.getBlockState().getValue(JukeboxBlock.HAS_RECORD);
            if (view == null || view.deck.song().isEmpty() || disc) {
                idle(mc, disc, stack, buffers);
            } else {
                playing(mc, view, stack, buffers);
            }
        }
        stack.popPose();
    }

    private static void text(Font font, String text, float x, float y, float size, int colour, PoseStack stack, MultiBufferSource buffers) {
        stack.pushPose();
        stack.translate(x, y, 0.7);
        stack.scale(size, size, 1);
        font.drawInBatch(text, 0, 0, colour, false, stack.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        stack.popPose();
    }

    private static void centre(Font font, String text, float y, float size, int colour, PoseStack stack, MultiBufferSource buffers) {
        text(font, text, (WIDE - font.width(text) * size) / 2, y, size, colour, stack, buffers);
    }

    private static String fit(Font font, String text, float room) {
        return font.width(text) <= room ? text : font.plainSubstrByWidth(text, (int) room - font.width("...")).stripTrailing() + "...";
    }

    private static String time(float s) {
        return (int) s / 60 + ":" + String.format(Locale.ROOT, "%02d", (int) s % 60);
    }

    private static void bars(VertexConsumer out, Matrix4f m, float x, float low, float high, int count, boolean moving, int colour) {
        float t = Util.getMillis() / 1000f;
        for (int i = 0; i < count; i++) {
            float wave = 0.5f + 0.5f * Mth.sin(t * (4.1f + i * 0.73f % 2.3f) + i * 1.9f) * Mth.sin(t * 2.3f + i * 0.8f);
            float tall = moving ? Math.max(2, high * (0.2f + 0.8f * wave)) : 2;
            DisplayRenderer.quad(out, m, x + i * 6, low - tall, 4, tall, 0.4f, colour);
        }
    }

    private static void idle(Minecraft mc, boolean disc, PoseStack stack, MultiBufferSource buffers) {
        Matrix4f m = stack.last().pose();
        VertexConsumer out = buffers.getBuffer(RenderType.textBackground());
        DisplayRenderer.quad(out, m, 0, 0, WIDE, HIGH, 0.1f, 0xFF101015);
        bars(out, m, 43.5f, 38, 20, 9, disc, disc ? 0xFFFFC43D : 0xFF45444F);
        DisplayRenderer.quad(out, m, 0, HIGH - 3, WIDE, 3, 0.3f, 0xFFF03A28);
        centre(mc.font, "Steelwave", 45, 1.6f, 0xFFF6F4EC, stack, buffers);
        centre(mc.font, disc ? "Playing a disc" : "Right-click to play music", 67, 0.9f, 0xFFB9B8C4, stack, buffers);
    }

    private static void playing(Minecraft mc, Jukebox.View view, PoseStack stack, MultiBufferSource buffers) {
        var d = view.deck;
        Font font = mc.font;
        Matrix4f m = stack.last().pose();
        VertexConsumer out = buffers.getBuffer(RenderType.textBackground());
        float at = Mth.clamp(view.elapsed(), 0, d.length());
        DisplayRenderer.quad(out, m, 0, 0, WIDE, HIGH, 0.1f, 0xFF101015);
        DisplayRenderer.quad(out, m, 7, 7, 42, 42, 0.25f, 0xFF24232B);
        bars(out, m, 57, 49, 22, 13, !d.paused(), 0xFFF03A28);
        DisplayRenderer.quad(out, m, 7, 77, WIDE - 14, 3, 0.25f, 0xFF33323C);
        DisplayRenderer.quad(out, m, 7, 77, (WIDE - 14) * at / Math.max(1, d.length()), 3, 0.4f, 0xFFF03A28);
        ResourceLocation art = Cover.at(d.song(), d.cover());
        if (art != null) {
            VertexConsumer pic = buffers.getBuffer(RenderType.text(art));
            for (float[] v : new float[][]{{7, 7, 0, 0}, {7, 49, 0, 1}, {49, 49, 1, 1}, {49, 7, 1, 0}}) {
                pic.vertex(m, v[0], v[1], 0.5f).color(255, 255, 255, 255).uv(v[2], v[3]).uv2(LightTexture.FULL_BRIGHT).endVertex();
            }
        } else {
            stack.pushPose();
            stack.translate(28, 28, 1);
            stack.scale(36, -36, 0.5f);
            mc.getItemRenderer().renderStatic(Cover.disc(d.song()), ItemDisplayContext.GUI, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, stack, buffers, mc.level, 0);
            stack.popPose();
        }
        text(font, d.paused() ? "Paused" : "Now playing", 57, 8, 0.8f, d.paused() ? 0xFFFFC43D : 0xFF25E874, stack, buffers);
        text(font, fit(font, d.title(), 105), 7, 54, 1.2f, 0xFFFFFFFF, stack, buffers);
        text(font, fit(font, d.artist(), 145), 7, 66, 0.85f, 0xFFB9B8C4, stack, buffers);
        String clock = time(at) + " / " + time(d.length());
        text(font, clock, 7, 84, 0.75f, 0xFF9A99A6, stack, buffers);
        String next = d.next().isEmpty() ? d.mode() == 1 ? "On repeat" : d.mode() == 2 ? "Shuffling" : "" : fit(font, "Next: " + d.next(), 95);
        text(font, next, WIDE - 7 - font.width(next) * 0.75f, 84, 0.75f, 0xFFD6D5DE, stack, buffers);
    }
}
