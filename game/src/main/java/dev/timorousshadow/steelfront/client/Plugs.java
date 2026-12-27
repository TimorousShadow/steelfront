package dev.timorousshadow.steelfront.client;

import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.industry.ConduitBlock;
import dev.timorousshadow.steelfront.industry.MachineBlock;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.registries.ForgeRegistries;

public final class Plugs {
    public static final List<String> TYPES = List.of("power_cable", "fluid_pipe", "item_tube");
    private static final Map<String, Map<String, float[]>> PORTS = Specs.read("ports.json", new TypeToken<Map<String, Map<String, float[]>>>() {}.getType());

    private Plugs() {
    }

    public static ResourceLocation part(String type, String part) {
        return Steelfront.id("block/" + type + "_" + part);
    }

    public static void render(MachineEntity machine, PoseStack stack, MultiBufferSource buffers, int light) {
        Map<String, float[]> ports = PORTS.get(machine.id);
        if (ports == null || machine.getLevel() == null) {
            return;
        }
        Direction facing = machine.getBlockState().getValue(MachineBlock.FACING);
        for (Direction side : Direction.values()) {
            BlockState near = machine.getLevel().getBlockState(machine.getBlockPos().relative(side));
            if (!(near.getBlock() instanceof ConduitBlock) || near.getValue(ConduitBlock.SIDES.get(side.getOpposite())) == ConduitBlock.Join.NONE) {
                continue;
            }
            Direction local = side.getAxis().isVertical() ? side : Direction.from2DDataValue(side.get2DDataValue() - facing.get2DDataValue() + 6);
            float[] port = ports.get(local.getName());
            if (port == null) {
                continue;
            }
            String type = ForgeRegistries.BLOCKS.getKey(near.getBlock()).getPath();
            stack.pushPose();
            stack.translate(0.5, 0.5, 0.5);
            stack.mulPose(side == Direction.UP ? Axis.XP.rotationDegrees(90) : side == Direction.DOWN ? Axis.XP.rotationDegrees(-90) : Axis.YP.rotationDegrees(180 - side.toYRot()));
            piece(stack, buffers, light, type, "wire", 0, port[0]);
            if (port.length == 1) {
                piece(stack, buffers, light, type, "band", port[0] - 1.6f, port[0]);
            } else {
                piece(stack, buffers, light, type, "core", 0, 0);
                stack.mulPose(Axis.XP.rotationDegrees(-90));
                piece(stack, buffers, light, type, "wire", port[1], 8);
                piece(stack, buffers, light, type, "band", port[1], port[1] + 1.6f);
            }
            stack.popPose();
        }
    }

    private static void piece(PoseStack stack, MultiBufferSource buffers, int light, String type, String part, float from, float to) {
        Minecraft mc = Minecraft.getInstance();
        BakedModel model = mc.getModelManager().getModel(part(type, part));
        stack.pushPose();
        if (!part.equals("core")) {
            float reach = (part.equals("band") ? 1.6f : type.equals("power_cable") ? 5.7f : 4.7f) / 16;
            stack.translate(0, 0, -0.5 + from / 16);
            stack.scale(1, 1, (to - from) / 16 / reach);
            stack.translate(-0.5, -0.5, 0);
        } else {
            stack.translate(-0.5, -0.5, -0.5);
        }
        mc.getBlockRenderer().getModelRenderer().renderModel(stack.last(), buffers.getBuffer(RenderType.cutout()), null, model, 1, 1, 1, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        stack.popPose();
    }
}
