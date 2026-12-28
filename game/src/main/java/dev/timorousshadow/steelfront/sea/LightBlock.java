package dev.timorousshadow.steelfront.sea;

import dev.timorousshadow.steelfront.tech.DecorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LightBlock extends DecorBlock {
    public final boolean tower;

    public LightBlock(VoxelShape shape, boolean tower) {
        super(shape, tower ? 15 : 10);
        this.tower = tower;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (level instanceof ServerLevel server) {
            Lights.of(server).set(pos, tower);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (level instanceof ServerLevel server && !next.is(this)) {
            Lights.of(server).clear(pos);
        }
        super.onRemove(state, level, pos, next, moved);
    }
}
