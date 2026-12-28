package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.timorousshadow.steelfront.power.PylonEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class PylonRenderer implements BlockEntityRenderer<PylonEntity> {
    public PylonRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public boolean shouldRenderOffScreen(PylonEntity pylon) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public void render(PylonEntity pylon, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockPos here = pylon.getBlockPos();
        for (BlockPos there : pylon.lines) {
            if (here.asLong() > there.asLong()) {
                continue;
            }
            Vec3 way = Vec3.atLowerCornerOf(there.subtract(here));
            double far = way.length();
            int steps = Math.max(6, (int) (far / 2));
            Vec3 from = arm(pylon.getBlockState());
            Vec3 to = pylon.getLevel() == null ? from : arm(pylon.getLevel().getBlockState(there));
            if (from.dot(to) < 0) {
                to = to.scale(-1);
            }
            for (int pin = -1; pin <= 1; pin += 2) {
                VertexConsumer out = buffers.getBuffer(RenderType.leash());
                for (int i = 0; i <= steps; i++) {
                    double t = i / (double) steps;
                    Vec3 at = new Vec3(0.5, 1.39, 0.5).add(from.scale(pin).lerp(to.scale(pin), t)).add(way.scale(t)).subtract(0, 4 * t * (1 - t) * far * 0.05, 0);
                    strip(out, pose, at, light);
                }
                buffers.getBuffer(RenderType.solid());
            }
        }
    }

    private static Vec3 arm(BlockState state) {
        return state.hasProperty(HorizontalDirectionalBlock.FACING) ? Vec3.atLowerCornerOf(state.getValue(HorizontalDirectionalBlock.FACING).getClockWise().getNormal()).scale(0.4125) : Vec3.ZERO;
    }

    private static void strip(VertexConsumer out, PoseStack pose, Vec3 at, int light) {
        var m = pose.last().pose();
        out.vertex(m, (float) at.x, (float) at.y - 0.03f, (float) at.z).color(0.09f, 0.09f, 0.1f, 1).uv2(light).endVertex();
        out.vertex(m, (float) at.x, (float) at.y + 0.03f, (float) at.z).color(0.09f, 0.09f, 0.1f, 1).uv2(light).endVertex();
    }
}
