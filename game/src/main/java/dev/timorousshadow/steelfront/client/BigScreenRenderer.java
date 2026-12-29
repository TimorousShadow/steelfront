package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.tech.BigScreenBlock;
import dev.timorousshadow.steelfront.tech.BigScreenEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.joml.Matrix4f;

public class BigScreenRenderer implements BlockEntityRenderer<BigScreenEntity> {
    private static final float UNIT = 64, RIM = 3;
    private final Font font;

    public BigScreenRenderer(BlockEntityRendererProvider.Context context) {
        font = context.getFont();
    }

    @Override
    public boolean shouldRenderOffScreen(BigScreenEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    private void text(String text, float x, float y, float size, int colour, PoseStack stack, MultiBufferSource buffers) {
        stack.pushPose();
        stack.translate(x, y, 1.2);
        stack.scale(size, size, 1);
        font.drawInBatch(text, 0, 0, colour, false, stack.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        stack.popPose();
    }

    @Override
    public void render(BigScreenEntity be, float partial, PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
        BigScreenEntity.Wall wall = be.wall();
        if (!wall.corner().equals(be.getBlockPos())) {
            return;
        }
        float w = wall.wide() * UNIT, h = wall.high() * UNIT;
        stack.pushPose();
        stack.translate(0.5, 0.5, 0.5);
        stack.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(BigScreenBlock.FACING).toYRot()));
        stack.translate(-0.5, 0.5, -0.306);
        stack.scale(1 / UNIT, -1 / UNIT, 1 / UNIT);
        Matrix4f m = stack.last().pose();
        VertexConsumer back = buffers.getBuffer(RenderType.textBackground());
        DisplayRenderer.quad(back, m, 0, 0, w, h, 0, 0xFF1C1D23);
        DisplayRenderer.quad(back, m, RIM, RIM, w - RIM * 2, h - RIM * 2, 0.2f, 0xFF050608);
        Picture p = Picture.source.apply(wall.corner());
        if (p == null) {
            float size = Math.min(w, h) / 90;
            text("Steelfront", w / 2 - font.width("Steelfront") * size / 2, h / 2 - 4 * size, size, 0xFF5F5E6B, stack, buffers);
            stack.popPose();
            return;
        }
        if (p.texture() == null) {
            float size = Math.min(Math.min(w, h) / 90, (w - 12) / Math.max(1, Math.max(font.width(p.title()), font.width(p.address()))));
            text(p.title(), w / 2 - font.width(p.title()) * size / 2, h / 2 - 10 * size, size, 0xFFF6F4EC, stack, buffers);
            text(p.address(), w / 2 - font.width(p.address()) * size / 2, h / 2 + 2 * size, size, 0xFF8D8C9A, stack, buffers);
            stack.popPose();
            return;
        }
        float room = w - RIM * 2, tall = h - RIM * 2, k = Math.min(room / p.wide(), tall / p.high());
        float pw = p.wide() * k, ph = p.high() * k, px = (w - pw) / 2, py = (h - ph) / 2;
        VertexConsumer out = buffers.getBuffer(RenderType.text(p.texture()));
        out.vertex(m, px, py, 0.5f).color(-1).uv(0, 0).uv2(LightTexture.FULL_BRIGHT).endVertex();
        out.vertex(m, px, py + ph, 0.5f).color(-1).uv(0, 1).uv2(LightTexture.FULL_BRIGHT).endVertex();
        out.vertex(m, px + pw, py + ph, 0.5f).color(-1).uv(1, 1).uv2(LightTexture.FULL_BRIGHT).endVertex();
        out.vertex(m, px + pw, py, 0.5f).color(-1).uv(1, 0).uv2(LightTexture.FULL_BRIGHT).endVertex();
        if (p.done() >= 0) {
            float s = ph / 200;
            VertexConsumer over = buffers.getBuffer(RenderType.textBackground());
            DisplayRenderer.quad(over, m, px, py + ph - 24 * s, pw, 24 * s, 0.8f, 0xC80B0C10);
            DisplayRenderer.quad(over, m, px + 8 * s, py + ph - 7 * s, pw - 16 * s, 2 * s, 1, 0xFF43424F);
            DisplayRenderer.quad(over, m, px + 8 * s, py + ph - 7 * s, (pw - 16 * s) * p.done(), 2 * s, 1.1f, 0xFFF03A28);
            text(p.title(), px + 8 * s, py + ph - 19 * s, s, 0xFFF6F4EC, stack, buffers);
        }
        stack.popPose();
    }
}
