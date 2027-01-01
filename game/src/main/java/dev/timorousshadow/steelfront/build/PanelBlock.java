package dev.timorousshadow.steelfront.build;

import dev.timorousshadow.steelfront.tech.DecorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PanelBlock extends DecorBlock {
    public static final EnumProperty<AttachFace> FACE = BlockStateProperties.ATTACH_FACE;
    private final VoxelShape floor, north, south, east, west;

    public PanelBlock(double rim, double thick, int light) {
        super(Block.box(rim, 16 - thick, rim, 16 - rim, 16, 16 - rim), light);
        double far = 16 - rim, back = 16 - thick;
        floor = Block.box(rim, 0, rim, far, thick, far);
        north = Block.box(rim, rim, back, far, far, 16);
        south = Block.box(rim, rim, 0, far, far, thick);
        east = Block.box(0, rim, rim, thick, far, far);
        west = Block.box(back, rim, rim, 16, far, far);
        registerDefaultState(defaultBlockState().setValue(FACE, AttachFace.CEILING));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction side = context.getClickedFace();
        if (side.getAxis().isVertical()) {
            return super.getStateForPlacement(context).setValue(FACE, side == Direction.UP ? AttachFace.FLOOR : AttachFace.CEILING);
        }
        return defaultBlockState().setValue(FACING, side).setValue(FACE, AttachFace.WALL);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACE)) {
            case CEILING -> super.getShape(state, level, pos, context);
            case FLOOR -> floor;
            case WALL -> switch (state.getValue(FACING)) {
                case SOUTH -> south;
                case EAST -> east;
                case WEST -> west;
                default -> north;
            };
        };
    }
}
