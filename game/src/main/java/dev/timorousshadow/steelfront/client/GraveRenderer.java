package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.world.GraveEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class GraveRenderer extends EntityRenderer<GraveEntity> {
    public GraveRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static void box(PoseStack stack, MultiBufferSource buffers, int light, Block block, float x, float y, float z, float w, float h, float d) {
        stack.pushPose();
        stack.translate(x - w / 2, y, z - d / 2);
        stack.scale(w, h, d);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(block.defaultBlockState(), stack, buffers, light, OverlayTexture.NO_OVERLAY);
        stack.popPose();
    }

    @Override
    public void render(GraveEntity grave, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        box(stack, buffers, light, Blocks.COARSE_DIRT, 0, 0, 0.14f, 0.74f, 0.1f, 0.68f);
        box(stack, buffers, light, Blocks.COARSE_DIRT, 0, 0.1f, 0.14f, 0.54f, 0.06f, 0.5f);
        box(stack, buffers, light, Blocks.POLISHED_ANDESITE, 0, 0, -0.34f, 0.76f, 0.12f, 0.26f);
        box(stack, buffers, light, Blocks.SMOOTH_STONE, 0, 0.12f, -0.34f, 0.6f, 0.62f, 0.15f);
        box(stack, buffers, light, Blocks.SMOOTH_STONE, 0, 0.74f, -0.34f, 0.42f, 0.1f, 0.15f);
        Font font = Minecraft.getInstance().font;
        String who = grave.who();
        float k = Math.min(0.011f, 0.5f / Math.max(1, font.width(who)));
        stack.pushPose();
        stack.translate(0, 0.56f, -0.262f);
        stack.scale(k, -k, k);
        font.drawInBatch(who, -font.width(who) / 2f, -4, 0xFF26262B, false, stack.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, light);
        stack.popPose();
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        if (camera.getPosition().distanceToSqr(grave.position()) < 144) {
            String left = grave.minutes() + " min left";
            stack.pushPose();
            stack.translate(0, 1.15f, 0);
            stack.mulPose(Axis.YP.rotationDegrees(-camera.getYRot()));
            stack.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));
            stack.scale(-0.016f, -0.016f, 0.016f);
            font.drawInBatch(left, -font.width(left) / 2f, 0, 0xFFFFFFFF, false, stack.last().pose(), buffers, Font.DisplayMode.NORMAL, 0x70000000, 0xF000F0);
            stack.popPose();
        }
        super.render(grave, yaw, partial, stack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(GraveEntity grave) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
