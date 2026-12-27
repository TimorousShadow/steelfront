package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.bomb.BombEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class BombRenderer extends EntityRenderer<BombEntity> {
    public BombRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.25f;
    }

    @Override
    public void render(BombEntity bomb, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        if (Vault.sealed()) {
            return;
        }
        MeshModel mesh = MeshModel.get(bomb.spec().mesh);
        boolean thrown = bomb.spec().kind.equals("THROW") || bomb.id().equals("bomblet");
        float s = (thrown ? 0.55f : 1) / 16;
        stack.pushPose();
        if (thrown) {
            stack.translate(0, 0.12, 0);
        }
        stack.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partial, bomb.yRotO, bomb.getYRot())));
        if (bomb.falling()) {
            stack.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partial, bomb.xRotO, bomb.getXRot())));
        }
        if (thrown) {
            stack.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partial, bomb.tumbleO, bomb.tumble) + (bomb.tumble > 0 ? 90 : 0)));
        }
        stack.scale(s, s, s);
        if (thrown || bomb.falling()) {
            stack.translate(0, -mesh.centre[1], 0);
        } else if (bomb.spec().kind.equals("DROP")) {
            stack.translate(0, -mesh.centre[1] * 0.25f, 0);
        }
        mesh.render(mesh.root, stack, buffers.getBuffer(mesh.layer), light, OverlayTexture.NO_OVERLAY, 1, (part, pose) -> {
        });
        stack.popPose();
        super.render(bomb, yaw, partial, stack, buffers, light);
    }

    @Override
    protected boolean shouldShowName(BombEntity bomb) {
        return false;
    }

    @Override
    public ResourceLocation getTextureLocation(BombEntity bomb) {
        return Steelfront.id("textures/mesh/" + bomb.spec().mesh + ".png");
    }
}
