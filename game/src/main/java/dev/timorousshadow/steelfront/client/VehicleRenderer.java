package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.ballistics.Frame;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class VehicleRenderer extends EntityRenderer<VehicleEntity> {
    public VehicleRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 2.4f;
        shadowStrength = 0.8f;
    }

    @Override
    public void render(VehicleEntity vehicle, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        if (Vault.sealed()) {
            return;
        }
        MeshModel mesh = MeshModel.get(vehicle.spec.mesh);
        VertexConsumer out = buffers.getBuffer(Paint.layer(mesh, vehicle.spec.mesh, vehicle.colour()));
        MeshModel.near(Math.sqrt(entityRenderDispatcher.distanceToSqr(vehicle)) - 5);
        float left = Mth.lerp(partial, vehicle.leftTrackO, vehicle.leftTrack);
        float right = Mth.lerp(partial, vehicle.rightTrackO, vehicle.rightTrack);
        float turret = Mth.rotLerp(partial, vehicle.turretYawO, vehicle.turretYaw);
        float gun = Mth.lerp(partial, vehicle.gunPitchO, vehicle.gunPitch);
        float recoil = Mth.lerp(partial, vehicle.recoilO, vehicle.recoil);
        float tint = vehicle.wrecked() ? 0.28f : 1;
        stack.pushPose();
        stack.mulPose(Frame.body(Mth.rotLerp(partial, vehicle.yRotO, vehicle.getYRot()), Mth.lerp(partial, vehicle.bodyPitchO, vehicle.bodyPitch), Mth.lerp(partial, vehicle.bodyRollO, vehicle.bodyRoll)));
        if (vehicle.engineOn()) {
            float time = vehicle.tickCount + partial;
            stack.translate(0, Mth.sin(time * 2.7f) * 0.003, 0);
        }
        stack.scale(1 / 16f, 1 / 16f, 1 / 16f);
        float spin = Mth.lerp(partial, vehicle.spinO, vehicle.spin);
        float gear = Mth.lerp(partial, vehicle.gearO, vehicle.gear);
        draw(mesh, stack, out, light, tint, turret, gun, recoil * (vehicle.spec.flight != null ? 0 : 5), left, right, (part, pose) -> {
            if (part.equals("main_rotor")) {
                pose.mulPose(Axis.YP.rotationDegrees(-spin));
            } else if (part.equals("tail_rotor")) {
                pose.mulPose(Axis.XP.rotationDegrees(spin * 1.7f));
            } else if (part.startsWith("propeller")) {
                pose.mulPose(Axis.ZP.rotationDegrees(spin));
            } else if (part.equals("gear")) {
                pose.translate(0, (1 - gear) * 9, 0);
                float s = Math.max(0.001f, gear);
                pose.scale(gear < 0.02f ? 0.001f : 1, s, gear < 0.02f ? 0.001f : 1);
            } else if (part.equals("turret_blast")) {
                float t = vehicle.blown(partial);
                if (t > 0) {
                    float air = Math.min(1, t / 46);
                    float down = 4 - mesh.parts.get("turret").pivot[1];
                    pose.translate(air * 104, 4 * 270 * air * (1 - air) + down * air * air, air * 12);
                    pose.mulPose(Axis.ZP.rotationDegrees(air * 372));
                    pose.mulPose(Axis.YP.rotationDegrees(air * 215));
                    pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(air * 3.1416f) * 70));
                }
            } else if (part.equals("canopy")) {
                if (VehicleControl.riding() == vehicle && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
                    pose.scale(0.0001f, 0.0001f, 0.0001f);
                }
            } else if (part.startsWith("store_")) {
                int cut = part.lastIndexOf('_');
                if (vehicle.ammo(part.substring(6, cut)) <= Integer.parseInt(part.substring(cut + 1))) {
                    pose.scale(0.0001f, 0.0001f, 0.0001f);
                }
            }
        });
        if (mesh.track != null) {
            if (vehicle.health("left_track") > 0) {
                mesh.renderTrack(-1, left, stack, out, light, OverlayTexture.NO_OVERLAY, tint);
            }
            if (vehicle.health("right_track") > 0) {
                mesh.renderTrack(1, right, stack, out, light, OverlayTexture.NO_OVERLAY, tint);
            }
        }
        MeshModel.full();
        var carried = vehicle.carried();
        if (!carried.isAir()) {
            stack.pushPose();
            stack.scale(16, 16, 16);
            stack.translate(-0.5, vehicle.spec.id.equals("mobile_crane") ? 0.3 : 0.24, -vehicle.spec.nose - (vehicle.spec.id.equals("mobile_crane") ? 0.4 : 0));
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(carried, stack, buffers, light, OverlayTexture.NO_OVERLAY);
            stack.popPose();
        }
        stack.popPose();
        super.render(vehicle, yaw, partial, stack, buffers, light);
    }

    public static void draw(MeshModel mesh, PoseStack stack, VertexConsumer out, int light, float tint, float turret, float gun, float recoil, float left, float right) {
        draw(mesh, stack, out, light, tint, turret, gun, recoil, left, right, (part, pose) -> {
        });
    }

    private static void draw(MeshModel mesh, PoseStack stack, VertexConsumer out, int light, float tint, float turret, float gun, float recoil, float left, float right, MeshModel.Poser extra) {
        mesh.render(mesh.root, stack, out, light, OverlayTexture.NO_OVERLAY, tint, (part, pose) -> {
            Float radius = mesh.wheels.get(part);
            if (radius != null) {
                pose.mulPose(Axis.XP.rotation(-(part.contains("_l") ? left : right) / radius));
            } else if (part.equals("turret")) {
                extra.pose("turret_blast", pose);
                pose.mulPose(Axis.YP.rotationDegrees(-turret));
            } else if (part.equals("gun")) {
                pose.mulPose(Axis.XP.rotationDegrees(-gun));
                pose.translate(0, 0, recoil);
            } else {
                extra.pose(part, pose);
            }
        });
    }

    @Override
    protected boolean shouldShowName(VehicleEntity vehicle) {
        return false;
    }

    @Override
    public ResourceLocation getTextureLocation(VehicleEntity vehicle) {
        return Steelfront.id("textures/mesh/" + vehicle.spec.mesh + ".png");
    }
}
