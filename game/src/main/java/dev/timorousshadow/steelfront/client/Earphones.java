package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.gear.Gear;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

final class Earphones {
    private static final RenderType WIRE = RenderType.entityCutoutNoCull(new ResourceLocation("textures/misc/white.png"));
    private static final int STEPS = 10;

    private Earphones() {
    }

    private static Vector3f at(ModelPart bone, float x, float y, float z) {
        PoseStack s = new PoseStack();
        bone.translateAndRotate(s);
        return s.last().pose().transformPosition(new Vector3f(x / 16, y / 16, z / 16));
    }

    private static Vector3f plug(PlayerModel<AbstractClientPlayer> model, net.minecraft.world.item.ItemStack item, boolean right) {
        PoseStack s = new PoseStack();
        model.translateToHand(right ? HumanoidArm.RIGHT : HumanoidArm.LEFT, s);
        s.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-90));
        s.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180));
        s.translate((right ? 1 : -1) / 16f, 0.125f, -0.625f);
        var all = net.minecraft.client.Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(item).getTransforms();
        (right ? all.thirdPersonRightHand : all.thirdPersonLeftHand).apply(!right, s);
        MeshModel mesh = MeshModel.get("music_player");
        s.scale(mesh.scale, mesh.scale, mesh.scale);
        s.translate(-mesh.centre[0], -mesh.centre[1], -mesh.centre[2]);
        return s.last().pose().transformPosition(new Vector3f(0, 9.4f, 0));
    }

    static void draw(PlayerModel<AbstractClientPlayer> model, AbstractClientPlayer player, PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
        MeshModel mesh = MeshModel.get("music_player_worn");
        boolean thick = !Gear.worn(player)[Gear.Slot.VEST.ordinal()].isEmpty() || !player.getItemBySlot(EquipmentSlot.CHEST).isEmpty();
        float push = thick ? 1.5f : 0;
        boolean main = player.getMainHandItem().is(Content.item("music_player"));
        boolean held = main || player.getOffhandItem().is(Content.item("music_player"));
        stack.pushPose();
        model.head.translateAndRotate(stack);
        GearLayer.draw(mesh, mesh.parts.get("head"), stack, buffers, light, overlay, 0);
        stack.popPose();
        if (!held) {
            stack.pushPose();
            model.body.translateAndRotate(stack);
            stack.translate(0, 0, -push / 16);
            GearLayer.draw(mesh, mesh.parts.get("body"), stack, buffers, light, overlay, 0);
            stack.popPose();
        }
        float front = -2.45f - push;
        Vector3f join = at(model.body, 0, 5.5f, front);
        VertexConsumer out = buffers.getBuffer(WIRE);
        for (int side = -1; side <= 1; side += 2) {
            Vector3f ear = at(model.head, side * 4.4f, -2.3f, -0.2f);
            Vector3f bend = at(model.body, side * 5.1f, 1.2f, front - 1.6f);
            wire(ear, bend, join, 0.17f, stack, out, light, overlay);
        }
        Vector3f end;
        Vector3f bend;
        if (held) {
            boolean right = main == (player.getMainArm() == HumanoidArm.RIGHT);
            end = plug(model, main ? player.getMainHandItem() : player.getOffhandItem(), right);
            bend = new Vector3f(join).lerp(end, 0.55f).add(0, 3 / 16f, -2.4f / 16);
        } else {
            end = at(model.body, -2.5f, 8.45f, -2.75f - push);
            bend = at(model.body, -0.4f, 9.4f, front - 0.3f);
        }
        wire(join, bend, end, 0.21f, stack, out, light, overlay);
        Vector3f low = new Vector3f(join).add(0, 0.7f / 16, 0);
        wire(new Vector3f(join).add(0, -0.3f / 16, 0), join, low, 0.5f, stack, out, light, overlay);
    }

    private static void wire(Vector3f a, Vector3f b, Vector3f c, float thick, PoseStack stack, VertexConsumer out, int light, int overlay) {
        Matrix4f pose = stack.last().pose();
        Matrix3f normal = stack.last().normal();
        float r = thick / 32;
        Vector3f old = a;
        for (int i = 1; i <= STEPS; i++) {
            float t = i / (float) STEPS, s = 1 - t;
            Vector3f now = new Vector3f(a).mul(s * s).add(new Vector3f(b).mul(2 * s * t)).add(new Vector3f(c).mul(t * t));
            Vector3f along = new Vector3f(now).sub(old);
            if (along.lengthSquared() > 1.0E-9f) {
                along.normalize();
                Vector3f u = Math.abs(along.y) > 0.9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0);
                u.cross(along).normalize();
                Vector3f v = new Vector3f(along).cross(u).normalize();
                strip(old, now, u, v, r, pose, normal, out, light, overlay);
                strip(old, now, v, u, r, pose, normal, out, light, overlay);
            }
            old = now;
        }
    }

    private static void strip(Vector3f a, Vector3f b, Vector3f wide, Vector3f out, float r, Matrix4f pose, Matrix3f normal, VertexConsumer to, int light, int overlay) {
        for (int side = -1; side <= 1; side += 2) {
            float ox = out.x * r * side, oy = out.y * r * side, oz = out.z * r * side;
            Vector3f[] p = {a, b, b, a};
            int[] sign = {-1, -1, 1, 1};
            for (int i = 0; i < 4; i++) {
                to.vertex(pose, p[i].x + wide.x * r * sign[i] + ox, p[i].y + wide.y * r * sign[i] + oy, p[i].z + wide.z * r * sign[i] + oz)
                    .color(0.93f, 0.91f, 0.84f, 1).uv(0.5f, 0.5f).overlayCoords(overlay == 0 ? OverlayTexture.NO_OVERLAY : overlay).uv2(light).normal(normal, out.x * side, out.y * side, out.z * side).endVertex();
            }
        }
    }
}
