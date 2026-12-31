package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.relic.DragonEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;

public class DragonRenderer extends EntityRenderer<DragonEntity> {
    public DragonRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 1.8f;
    }

    @Override
    public void render(DragonEntity e, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        if (Vault.sealed()) {
            return;
        }
        MeshModel mesh = MeshModel.get("dragon");
        float flap = Mth.lerp(partial, e.flapOld, e.flap), beat = Mth.sin(flap);
        boolean ground = e.onGround();
        float turn = Mth.wrapDegrees(e.yBodyRot - e.yBodyRotO);
        stack.pushPose();
        stack.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot)));
        stack.translate(0, ground ? 0 : beat * -0.12, 0);
        stack.mulPose(Axis.XP.rotationDegrees(ground ? 0 : -Mth.lerp(partial, e.xRotO, e.getXRot())));
        stack.mulPose(Axis.ZP.rotationDegrees(Mth.clamp(-turn * 2.5f, -28, 28)));
        stack.scale(1 / 16f, 1 / 16f, 1 / 16f);
        mesh.render(mesh.root, stack, buffers.getBuffer(mesh.layer), light, OverlayTexture.NO_OVERLAY, 1, (p, pose) -> {
            switch (p) {
                case "wing_l" -> pose.mulPose(Axis.ZP.rotationDegrees(ground ? 38 : beat * 34 + 6));
                case "wing_r" -> pose.mulPose(Axis.ZP.rotationDegrees(ground ? -38 : -beat * 34 - 6));
                case "tip_l" -> pose.mulPose(Axis.ZP.rotationDegrees(ground ? -100 : Mth.sin(flap - 0.9f) * 38));
                case "tip_r" -> pose.mulPose(Axis.ZP.rotationDegrees(ground ? 100 : -Mth.sin(flap - 0.9f) * 38));
                case "neck", "neck_b" -> pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(flap * 0.5f) * 4 + (ground ? 9 : 0)));
                case "head" -> pose.mulPose(Axis.XP.rotationDegrees((ground ? -20 : 0) + Mth.sin(flap * 0.5f + 1) * -5));
                case "jaw" -> pose.mulPose(Axis.XP.rotationDegrees(-6 + Mth.sin(flap * 0.3f) * 5));
                case "tail_a", "tail_b", "tail_c" -> {
                    float k = p.charAt(5) - 'a';
                    pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(flap * 0.6f - k) * 7));
                    pose.mulPose(Axis.YP.rotationDegrees(Mth.sin(flap * 0.35f - k * 0.8f) * 9 + turn));
                }
                case "leg_fl", "leg_fr", "leg_bl", "leg_br" -> pose.mulPose(Axis.XP.rotationDegrees(ground ? 0 : 52));
                default -> {
                }
            }
        });
        stack.popPose();
        super.render(e, yaw, partial, stack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(DragonEntity e) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
