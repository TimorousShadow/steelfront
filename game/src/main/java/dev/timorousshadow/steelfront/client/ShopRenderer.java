package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.trade.ShopEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;

public class ShopRenderer implements BlockEntityRenderer<ShopEntity> {
    public ShopRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ShopEntity shop, float partial, PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
        if (shop.item.isEmpty()) {
            return;
        }
        float time = (shop.getLevel().getGameTime() % 360 + partial) * 2;
        stack.pushPose();
        stack.translate(0.5, 0.86 + Math.sin(Math.toRadians(time)) * 0.03, 0.5);
        stack.mulPose(Axis.YP.rotationDegrees(time));
        stack.scale(1.7f, 1.7f, 1.7f);
        int above = net.minecraft.client.renderer.LevelRenderer.getLightColor(shop.getLevel(), shop.getBlockPos().above());
        Minecraft.getInstance().getItemRenderer().renderStatic(shop.item, ItemDisplayContext.GROUND, above, overlay, stack, buffers, shop.getLevel(), 0);
        stack.popPose();
    }
}
