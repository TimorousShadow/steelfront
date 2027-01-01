package dev.timorousshadow.steelfront.tech;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class DecoyBlock extends DecorBlock {
    public DecoyBlock() {
        super(Block.box(0, 0, 0, 16, 16, 16), 0);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState before, boolean moved) {
        super.onPlace(state, level, pos, before, moved);
        if (!state.is(before.getBlock()) && level instanceof ServerLevel server) {
            Network.decoy(server, pos, true);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        super.onRemove(state, level, pos, next, moved);
        if (!state.is(next.getBlock()) && level instanceof ServerLevel server) {
            Network.decoy(server, pos, false);
        }
    }
}
