package dev.timorousshadow.steelfront.client;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.timorousshadow.steelfront.compat.Drives;
import dev.timorousshadow.steelfront.compat.kinetic.SteamDriveEntity;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.EntityRenderersEvent;

public class SteamDriveRenderer extends KineticBlockEntityRenderer<SteamDriveEntity> {
    public SteamDriveRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @SuppressWarnings("unchecked")
    public static void join(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer((BlockEntityType<SteamDriveEntity>) Drives.type.get(), SteamDriveRenderer::new);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(SteamDriveEntity be, BlockState state) {
        return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state);
    }
}
