package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.timorousshadow.steelfront.ballistics.RoundEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class RoundRenderer extends EntityRenderer<RoundEntity> {
    public RoundRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(RoundEntity round, Frustum frustum, double x, double y, double z) {
        return round.tickCount > 0;
    }

    @Override
    public void render(RoundEntity round, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        boolean shell = round.round().calibre > 40;
        if (!shell && round.getId() % 2 != 0) {
            return;
        }
        Vec3 dir = round.getDeltaMovement().normalize();
        Vec3 view = round.getPosition(partial).subtract(entityRenderDispatcher.camera.getPosition());
        Vec3 side = dir.cross(view).normalize().scale(shell ? 0.2 : round.round().calibre > 10 ? 0.09 : 0.035);
        Vec3 back = dir.scale(shell ? -14 : round.round().calibre > 10 ? -9 : -5);
        VertexConsumer out = buffers.getBuffer(RenderType.lightning());
        Matrix4f pose = stack.last().pose();
        put(out, pose, side, 0.95f);
        put(out, pose, side.scale(-1), 0.95f);
        put(out, pose, back.subtract(side.scale(0.3)), 0);
        put(out, pose, back.add(side.scale(0.3)), 0);
    }

    private static void put(VertexConsumer out, Matrix4f pose, Vec3 p, float alpha) {
        out.vertex(pose, (float) p.x, (float) p.y, (float) p.z).color(1f, 0.72f, 0.36f, alpha).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(RoundEntity round) {
        return new ResourceLocation("textures/misc/white.png");
    }
}
