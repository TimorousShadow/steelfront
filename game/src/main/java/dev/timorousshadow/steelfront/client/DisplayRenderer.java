package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.nuclear.DisplayBlock;
import dev.timorousshadow.steelfront.nuclear.DisplayEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.joml.Matrix4f;

public class DisplayRenderer implements BlockEntityRenderer<DisplayEntity> {
    private static final float WIDE = 104, TALL = 62;
    private final Font font;

    public DisplayRenderer(BlockEntityRendererProvider.Context context) {
        font = context.getFont();
    }

    private static void quad(VertexConsumer out, Matrix4f m, float x, float y, float w, float h, float z, int argb) {
        int a = argb >>> 24;
        int r = argb >> 16 & 255;
        int g = argb >> 8 & 255;
        int b = argb & 255;
        out.vertex(m, x, y, z).color(r, g, b, a).uv2(LightTexture.FULL_BRIGHT).endVertex();
        out.vertex(m, x, y + h, z).color(r, g, b, a).uv2(LightTexture.FULL_BRIGHT).endVertex();
        out.vertex(m, x + w, y + h, z).color(r, g, b, a).uv2(LightTexture.FULL_BRIGHT).endVertex();
        out.vertex(m, x + w, y, z).color(r, g, b, a).uv2(LightTexture.FULL_BRIGHT).endVertex();
    }

    @Override
    public void render(DisplayEntity be, float partial, PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
        stack.pushPose();
        stack.translate(0.5, 0.5, 0.5);
        stack.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(DisplayBlock.FACING).toYRot()));
        stack.translate(0, 0, -0.29);
        float s = 1.75f / WIDE;
        stack.scale(s, -s, s);
        stack.translate(-WIDE / 2, -TALL / 2, 0);
        Matrix4f m = stack.last().pose();
        VertexConsumer out = buffers.getBuffer(RenderType.textBackground());
        int colour = be.alert ? 0xFFE23022 : 0xFF21C36B;
        quad(out, m, 0, 0, WIDE, TALL, 0, 0xFF111318);
        quad(out, m, 0, 0, WIDE, 13, 0.1f, be.alert ? 0xFF7A1A12 : 0xFF23262F);
        quad(out, m, 4, TALL - 9, WIDE - 8, 5, 0.1f, 0xFF2B2E38);
        quad(out, m, 4, TALL - 9, (WIDE - 8) * be.bar, 5, 0.2f, colour);
        text(be.title, 5, 3, 0xFFFFFFFF, stack, buffers);
        for (int i = 0; i < 3; i++) {
            text(be.names[i], 5, 17 + i * 12, 0xFF9A9BA6, stack, buffers);
            text(be.values[i], WIDE - 5 - font.width(be.values[i]), 17 + i * 12, be.alert ? 0xFFFF8A7A : 0xFFFFFFFF, stack, buffers);
        }
        stack.popPose();
    }

    private void text(String text, float x, float y, int colour, PoseStack stack, MultiBufferSource buffers) {
        stack.pushPose();
        stack.translate(0, 0, 0.4);
        font.drawInBatch(text, x, y, colour, false, stack.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        stack.popPose();
    }

    @Override
    public int getViewDistance() {
        return Quality.far(48);
    }
}
