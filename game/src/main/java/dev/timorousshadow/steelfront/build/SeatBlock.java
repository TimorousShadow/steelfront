package dev.timorousshadow.steelfront.build;

import dev.timorousshadow.steelfront.tech.DecorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SeatBlock extends DecorBlock {
    private final double high;

    public SeatBlock(VoxelShape shape, double high) {
        super(shape, 0);
        this.high = high;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown() || player.isPassenger()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            SeatEntity.sit(level, pos, high, state.getValue(FACING).toYRot(), player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
