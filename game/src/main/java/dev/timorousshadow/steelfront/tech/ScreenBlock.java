package dev.timorousshadow.steelfront.tech;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ScreenBlock extends DecorBlock implements EntityBlock {
    public static Consumer<BlockPos> open = pos -> {
    };

    public ScreenBlock() {
        super(Block.box(0, 0, 0, 16, 16, 16), 5);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> box(0, 1, 0, 16, 15, 2);
            case WEST -> box(14, 1, 0, 16, 15, 16);
            case EAST -> box(0, 1, 0, 2, 15, 16);
            default -> box(0, 1, 14, 16, 15, 16);
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ScreenEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            open.accept(pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
