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
        if (Minecraft.getInstance().player.distanceToSqr(shop.getBlockPos().getCenter()) < 100) {
            var font = Minecraft.getInstance().font;
            String[] lines = {shop.lot + " x " + shop.item.getHoverName().getString(), shop.total() < shop.lot ? "Sold out" : QuestScreen.money(shop.price)};
            stack.pushPose();
            stack.translate(0.5, 1.9, 0.5);
            stack.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
            stack.scale(-0.016f, -0.016f, 0.016f);
            for (int i = 0; i < 2; i++) {
                font.drawInBatch(lines[i], -font.width(lines[i]) / 2f, i * 11, i == 0 ? 0xFFFFFFFF : shop.total() < shop.lot ? 0xFFE8362A : 0xFF58D07A, false, stack.last().pose(), buffers, net.minecraft.client.gui.Font.DisplayMode.NORMAL, 0xA016161C, net.minecraft.client.renderer.LightTexture.FULL_BRIGHT);
            }
            stack.popPose();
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
