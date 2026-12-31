package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.industry.MachineBlock;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

public class MachineRenderer implements BlockEntityRenderer<MachineEntity> {
    private static final Map<String, String> MOVING = Map.of("wind_turbine", "wind_rotor", "pumpjack", "pumpjack_beam", "tidal_turbine", "tidal_rotor", "underwater_fan", "fan_rotor");
    private final Map<MachineEntity, float[]> motion = new WeakHashMap<>();

    public MachineRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(MachineEntity machine, float partial, PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
        if (Vault.sealed()) {
            return;
        }
        Plugs.render(machine, stack, buffers, light);
        if (machine.patriot()) {
            top(machine, partial, stack, buffers, light);
            return;
        }
        String id = MOVING.get(machine.id);
        if (id == null) {
            return;
        }
        float now = machine.getLevel().getGameTime() % 1_000_000 + partial;
        float[] m = motion.computeIfAbsent(machine, k -> new float[]{0, 0, now});
        float dt = Mth.clamp(now - m[2], 0, 5);
        m[1] += ((machine.getBlockState().getValue(MachineBlock.LIT) ? 1 : 0) - m[1]) * Math.min(1, dt * 0.04f);
        m[0] += dt * m[1];
        m[2] = now;
        MeshModel mesh = MeshModel.get(id);
        stack.pushPose();
        stack.translate(0.5, 0, 0.5);
        stack.mulPose(Axis.YP.rotationDegrees(180 - machine.getBlockState().getValue(MachineBlock.FACING).toYRot()));
        stack.translate(-0.5, 0, -0.5);
        stack.scale(1 / 16f, 1 / 16f, 1 / 16f);
        mesh.render("root", stack, buffers.getBuffer(mesh.layer), light, OverlayTexture.NO_OVERLAY, 1, (part, pose) -> {
            if (part.equals("spin")) {
                pose.mulPose(Axis.ZP.rotationDegrees(m[0] * (id.equals("fan_rotor") ? 31 : 7)));
            } else if (part.equals("beam")) {
                pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(m[0] * 0.09f) * 13));
            }
        });
        stack.popPose();
    }

    private void top(MachineEntity machine, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        if (Float.isNaN(machine.goalYaw)) {
            machine.rest();
        }
        float now = machine.getLevel().getGameTime() % 1_000_000 + partial;
        float[] m = motion.computeIfAbsent(machine, k -> new float[]{machine.goalYaw, machine.goalPitch, now});
        float dt = Mth.clamp(now - m[2], 0, 5);
        m[0] = Mth.approachDegrees(m[0], machine.goalYaw, dt * Math.min(MachineEntity.YAW_RATE, 0.3f + Math.abs(Mth.wrapDegrees(machine.goalYaw - m[0])) * 0.35f));
        m[1] = Mth.approach(m[1], machine.goalPitch, dt * Math.min(MachineEntity.PITCH_RATE, 0.3f + Math.abs(machine.goalPitch - m[1]) * 0.35f));
        m[2] = now;
        int lit = net.minecraft.client.renderer.LevelRenderer.getLightColor(machine.getLevel(), machine.getBlockPos().above());
        MeshModel mesh = MeshModel.get("pac3_top");
        MeshModel.full();
        stack.pushPose();
        stack.scale(1 / 16f, 1 / 16f, 1 / 16f);
        mesh.render("root", stack, buffers.getBuffer(mesh.layer), lit, OverlayTexture.NO_OVERLAY, 1, (part, pose) -> {
            if (part.equals("turn")) {
                pose.mulPose(Axis.YP.rotationDegrees(180 - m[0]));
            } else if (part.equals("tubes")) {
                pose.mulPose(Axis.XP.rotationDegrees(m[1]));
            }
        });
        stack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(MachineEntity machine) {
        return machine.patriot() || MOVING.containsKey(machine.id);
    }

    @Override
    public int getViewDistance() {
        return Quality.far(160);
    }
}
