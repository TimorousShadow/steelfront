package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.timorousshadow.steelfront.nuclear.ReactorEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class ReactorRenderer implements BlockEntityRenderer<ReactorEntity> {
    private static final ResourceLocation WHITE = new ResourceLocation("textures/misc/white.png");
    private static final float[] GROW = {1.1f, 0.7f, 0.38f, 0.16f, 0.02f};
    private static final float[] GLOW = {0.1f, 0.14f, 0.2f, 0.26f, 0.34f};
    private static final int[][] FACES = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};

    public ReactorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ReactorEntity be, float partial, PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
        float power = (float) Math.min(1, be.core.power + be.core.decay);
        if (power < 0.02f || be.sides == 0) {
            return;
        }
        float beat = 0.94f + 0.06f * (float) Math.sin(net.minecraft.Util.getMillis() / 420.0);
        VertexConsumer out = buffers.getBuffer(RenderType.beaconBeam(WHITE, true));
        Matrix4f m = stack.last().pose();
        for (int i = 0; i < GROW.length; i++) {
            float lo = -GROW[i];
            float hi = 1 + GROW[i];
            for (int[] face : FACES) {
                for (int c : face) {
                    out.vertex(m, (c & 1) == 0 ? lo : hi, (c & 2) == 0 ? lo : hi, (c & 4) == 0 ? lo : hi).color(0.2f + i * 0.08f, 0.66f + i * 0.07f, 1, GLOW[i] * power * beat).uv(0.5f, 0.5f).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0, 1, 0).endVertex();
                }
            }
        }
    }

    @Override
    public boolean shouldRenderOffScreen(ReactorEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return Quality.far(96);
    }
}
