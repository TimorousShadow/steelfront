package dev.timorousshadow.steelfront.build;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CurtainBlock extends HorizontalDirectionalBlock {
    public CurtainBlock() {
        super(Properties.of().strength(0.4f).sound(SoundType.WOOL).noOcclusion().noCollission().ignitedByLava());
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(BlockStateProperties.OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, BlockStateProperties.OPEN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> box(0, 0, 0, 16, 16, 3);
            case WEST -> box(13, 0, 0, 16, 16, 16);
            case EAST -> box(0, 0, 0, 3, 16, 16);
            default -> box(0, 0, 13, 16, 16, 16);
        };
    }

    private void set(Level level, BlockPos pos, boolean open, Direction facing) {
        Direction side = facing.getClockWise();
        for (int s = -4; s <= 4; s++) {
            for (int y = -4; y <= 4; y++) {
                BlockPos at = pos.relative(side, s).above(y);
                BlockState state = level.getBlockState(at);
                if (state.is(this) && state.getValue(FACING) == facing) {
                    level.setBlock(at, state.setValue(BlockStateProperties.OPEN, open), 2);
                }
            }
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) {
            set(level, pos, !state.getValue(BlockStateProperties.OPEN), state.getValue(FACING));
            level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.7f, 1.1f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
