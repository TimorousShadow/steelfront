package dev.timorousshadow.steelfront.air;

import dev.timorousshadow.steelfront.tech.DecorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class GateBlock extends DecorBlock {
    public GateBlock() {
        super(Block.box(3, 0, 3, 13, 14, 13), 6);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (placer instanceof ServerPlayer p) {
            Pilots.of(p.server).gate(p, pos);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (level instanceof ServerLevel server && !next.is(this)) {
            Pilots.of(server.getServer()).lift(server, pos);
        }
        super.onRemove(state, level, pos, next, moved);
    }
}
