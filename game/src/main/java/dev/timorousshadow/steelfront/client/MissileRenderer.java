package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.launch.MissileEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class MissileRenderer extends EntityRenderer<MissileEntity> {
    public MissileRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(MissileEntity missile, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        if (Vault.sealed()) {
            return;
        }
        MeshModel mesh = MeshModel.get(missile.mesh());
        MeshModel.full();
        stack.pushPose();
        stack.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partial, missile.yRotO, missile.getYRot())));
        stack.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partial, missile.xRotO, missile.getXRot())));
        stack.scale(0.08f, 0.08f, 0.08f);
        stack.translate(0, -3, 0);
        mesh.render(mesh.root, stack, buffers.getBuffer(mesh.layer), light, OverlayTexture.NO_OVERLAY, 1, (part, pose) -> {
        });
        stack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(MissileEntity missile) {
        return Steelfront.id("textures/mesh/" + missile.mesh() + ".png");
    }
}
