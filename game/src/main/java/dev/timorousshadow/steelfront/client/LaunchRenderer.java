package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.launch.LaunchEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

public class LaunchRenderer implements BlockEntityRenderer<LaunchEntity> {
    public LaunchRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(LaunchEntity ramp, float partial, PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
        if (Vault.sealed()) {
            return;
        }
        int lit = ramp.getLevel() == null ? light : LevelRenderer.getLightColor(ramp.getLevel(), ramp.getBlockPos().above());
        float up = ramp.raised(partial) * 90;
        double turn = Math.toRadians(up);
        double dy = 4 + 26 * Math.sin(turn);
        double dz = 48 - 26 * Math.cos(turn);
        float reach = (float) (Math.sqrt(dy * dy + dz * dz) - 21) / 2;
        float lean = (float) -Math.toDegrees(Math.atan2(dy, dz));
        MeshModel rail = MeshModel.get("launch_rail");
        stack.pushPose();
        stack.translate(0.5, 0, 0.5);
        stack.mulPose(Axis.YP.rotationDegrees(180 - ramp.getBlockState().getValue(HorizontalDirectionalBlock.FACING).toYRot()));
        stack.translate(-0.5, 0, -0.5);
        stack.scale(1 / 16f, 1 / 16f, 1 / 16f);
        rail.render("root", stack, buffers.getBuffer(rail.layer), lit, OverlayTexture.NO_OVERLAY, 1, (part, pose) -> {
            switch (part) {
                case "arm" -> pose.mulPose(Axis.XP.rotationDegrees(up));
                case "ram" -> pose.mulPose(Axis.XP.rotationDegrees(lean));
                case "ram_mid", "ram_top" -> pose.translate(0, 0, Math.max(0, reach));
                default -> {
                }
            }
        });
        if (ramp.body) {
            stack.translate(8, 8, 28);
            stack.mulPose(Axis.XP.rotationDegrees(up));
            stack.translate(-8, -8, -28 - ramp.climb(partial) * 16);
            if (ramp.step == LaunchEntity.Step.COUNTDOWN && ramp.left < 40) {
                float shake = (40 - ramp.left) / 40f * 0.12f;
                float now = ramp.left - partial;
                stack.translate(Mth.sin(now * 9) * shake, 0, 0);
            }
            draw("launch_rocket", stack, buffers, lit);
            if (!ramp.bomb.isEmpty()) {
                draw("launch_nose_" + (ramp.bomb.endsWith("pure") ? "pure" : ramp.bomb.endsWith("refined") ? "refined" : "basic"), stack, buffers, lit);
            }
        }
        stack.popPose();
    }

    private static void draw(String id, PoseStack stack, MultiBufferSource buffers, int light) {
        MeshModel mesh = MeshModel.get(id);
        mesh.render("root", stack, buffers.getBuffer(mesh.layer), light, OverlayTexture.NO_OVERLAY, 1, (part, pose) -> {
        });
    }

    @Override
    public boolean shouldRenderOffScreen(LaunchEntity ramp) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return Quality.far(256);
    }
}
