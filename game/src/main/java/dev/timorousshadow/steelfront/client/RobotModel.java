package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.robot.RobotEntity;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public class RobotModel extends EntityModel<RobotEntity> implements ArmedModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Steelfront.id("robot"), "main");
    private final ModelPart root, head, body, right, left, legR, legL;

    public RobotModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        head = root.getChild("head");
        right = root.getChild("right");
        left = root.getChild("left");
        legR = root.getChild("leg_right");
        legL = root.getChild("leg_left");
    }

    public static LayerDefinition build() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 13).addBox(-5, -9, -3, 10, 9, 6).texOffs(32, 13).addBox(-4, -8, 3, 8, 7, 3), PartPose.offset(0, 15, 0));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -6, -3.5f, 8, 6, 7).texOffs(30, 0).addBox(2, -10, 0, 1, 4, 1).texOffs(34, 0).addBox(1.5f, -12, -0.5f, 2, 2, 2), PartPose.offset(0, 6, 0));
        root.addOrReplaceChild("right", CubeListBuilder.create().texOffs(0, 28).addBox(-3, -1.5f, -1.5f, 3, 10, 3), PartPose.offset(-5, 8, 0));
        root.addOrReplaceChild("left", CubeListBuilder.create().texOffs(0, 28).mirror().addBox(0, -1.5f, -1.5f, 3, 10, 3), PartPose.offset(5, 8, 0));
        root.addOrReplaceChild("leg_right", CubeListBuilder.create().texOffs(12, 28).addBox(-2, 0, -2, 4, 7, 4).texOffs(28, 28).addBox(-2.5f, 7, -3.5f, 5, 2, 6), PartPose.offset(-2.5f, 15, 0));
        root.addOrReplaceChild("leg_left", CubeListBuilder.create().texOffs(12, 28).mirror().addBox(-2, 0, -2, 4, 7, 4).texOffs(28, 28).addBox(-2.5f, 7, -3.5f, 5, 2, 6), PartPose.offset(2.5f, 15, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(RobotEntity r, float walk, float speed, float age, float yaw, float pitch) {
        boolean dead = r.power() <= 0;
        head.yRot = dead ? 0 : yaw * Mth.DEG_TO_RAD;
        head.xRot = dead ? 0.5f : pitch * Mth.DEG_TO_RAD;
        float stride = Mth.cos(walk * 0.8f) * Math.min(1, speed) * 0.9f;
        legR.xRot = stride;
        legL.xRot = -stride;
        right.xRot = -stride * 0.7f - 0.15f - (attackTime > 0 ? Mth.sin(attackTime * Mth.PI) * 1.6f : 0);
        left.xRot = stride * 0.7f;
        right.zRot = 0.05f;
        left.zRot = -0.05f;
        body.xRot = dead ? 0.12f : 0;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
        root.render(pose, buffer, light, overlay, r, g, b, a);
    }

    @Override
    public void translateToHand(HumanoidArm arm, PoseStack pose) {
        (arm == HumanoidArm.RIGHT ? right : left).translateAndRotate(pose);
        pose.translate(arm == HumanoidArm.RIGHT ? -0.03 : 0.03, -0.1, 0);
    }
}
