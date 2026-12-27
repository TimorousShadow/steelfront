package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.world.RotorEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class RotorRenderer extends EntityRenderer<RotorEntity> {
    public RotorRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static void slab(PoseStack stack, MultiBufferSource buffers, int light, BlockState state, float x, float y, float z, float w, float h, float d) {
        stack.pushPose();
        stack.translate(x, y, z);
        stack.scale(w, h, d);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, stack, buffers, light, OverlayTexture.NO_OVERLAY);
        stack.popPose();
    }

    @Override
    public void render(RotorEntity rotor, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        float r = rotor.radius();
        for (int layer = 0; layer < 2; layer++) {
            stack.pushPose();
            stack.translate(0, layer * 1.6f - 0.8f, 0);
            stack.mulPose(Axis.YP.rotationDegrees((rotor.tickCount + partial) * 11 * rotor.turn() * (layer == 0 ? 1 : -1)));
            for (int i = 0; i < 5; i++) {
                stack.pushPose();
                stack.mulPose(Axis.YP.rotationDegrees(i * 72));
                stack.mulPose(Axis.XP.rotationDegrees(layer == 0 ? 14 : -14));
                slab(stack, buffers, light, Blocks.GRAY_CONCRETE.defaultBlockState(), 2.1f, -0.12f, -0.75f, r - 3.1f, 0.24f, 1.5f);
                slab(stack, buffers, light, Blocks.YELLOW_CONCRETE.defaultBlockState(), r - 1, -0.12f, -0.75f, 0.7f, 0.24f, 1.5f);
                stack.popPose();
            }
            stack.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(RotorEntity rotor) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
