package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.air.ParcelEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class ParcelRenderer extends EntityRenderer<ParcelEntity> {
    public ParcelRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.5f;
    }

    @Override
    public void render(ParcelEntity parcel, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        Minecraft mc = Minecraft.getInstance();
        stack.pushPose();
        stack.translate(-0.5, 0, -0.5);
        mc.getBlockRenderer().renderSingleBlock(Content.block("supply_crate").defaultBlockState(), stack, buffers, light, OverlayTexture.NO_OVERLAY);
        stack.popPose();
        stack.pushPose();
        if (parcel.drone()) {
            stack.translate(0, 1.2, 0);
            stack.scale(1.6f, 1.6f, 1.6f);
            mc.getItemRenderer().renderStatic(new ItemStack(Content.item("delivery_drone")), ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, stack, buffers, parcel.level(), 0);
        } else if (!Vault.sealed()) {
            MeshModel mesh = MeshModel.get("parachute");
            stack.scale(1 / 16f, 1 / 16f, 1 / 16f);
            stack.translate(0, -8, 0);
            mesh.render(mesh.root, stack, buffers.getBuffer(mesh.layer), light, OverlayTexture.NO_OVERLAY, 1, (p, pose) -> {
            });
        }
        stack.popPose();
        super.render(parcel, yaw, partial, stack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(ParcelEntity parcel) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
