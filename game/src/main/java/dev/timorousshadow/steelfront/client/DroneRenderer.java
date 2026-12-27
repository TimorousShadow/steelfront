package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.scout.DroneEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class DroneRenderer extends EntityRenderer<DroneEntity> {
    public DroneRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.3f;
    }

    @Override
    public void render(DroneEntity drone, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        stack.pushPose();
        stack.translate(0, 0.25, 0);
        stack.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partial, drone.yRotO, drone.getYRot())));
        stack.mulPose(Axis.XP.rotationDegrees(-8));
        Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(Content.item("recon_drone")), ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, stack, buffers, drone.level(), drone.getId());
        stack.popPose();
        super.render(drone, yaw, partial, stack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(DroneEntity drone) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
