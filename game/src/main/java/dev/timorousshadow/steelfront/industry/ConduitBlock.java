package dev.timorousshadow.steelfront.industry;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ConduitBlock extends Block implements net.minecraft.world.level.block.EntityBlock {
    public enum Join implements StringRepresentable {
        NONE("false"), LINE("true"), PLUG("plug");

        private final String id;

        Join(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return id;
        }
    }

    public static final Map<Direction, EnumProperty<Join>> SIDES = new EnumMap<>(Direction.class);

    static {
        for (Direction d : Direction.values()) {
            SIDES.put(d, EnumProperty.create(d.getName(), Join.class));
        }
    }

    public final Links.Type type;
    private final VoxelShape core;
    private final Map<Direction, VoxelShape> arms = new EnumMap<>(Direction.class);

    public ConduitBlock(Links.Type type) {
        super(Properties.of().strength(1.5f, 4).sound(type == Links.Type.POWER || type == Links.Type.SIGNAL ? SoundType.WOOL : SoundType.COPPER).noOcclusion().forceSolidOn());
        this.type = type;
        double r = type == Links.Type.POWER ? 2 : type == Links.Type.SIGNAL ? 1.5 : 3;
        core = box(8 - r, 8 - r, 8 - r, 8 + r, 8 + r, 8 + r);
        for (Direction d : Direction.values()) {
            double[] lo = {8 - r, 8 - r, 8 - r};
            double[] hi = {8 + r, 8 + r, 8 + r};
            int axis = d.getAxis().ordinal();
            if (d.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
                hi[axis] = 16;
            } else {
                lo[axis] = 0;
            }
            arms.put(d, box(lo[0], lo[1], lo[2], hi[0], hi[1], hi[2]));
        }
        BlockState state = stateDefinition.any();
        for (EnumProperty<Join> side : SIDES.values()) {
            state = state.setValue(side, Join.NONE);
        }
        registerDefaultState(state);
    }

    @Override
    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return type == Links.Type.SIGNAL ? null : new ConduitEntity(pos, state);
    }

    private Join join(BlockGetter level, BlockPos pos, Direction side) {
        if (!Links.joins(level, pos, side, type)) {
            return type == Links.Type.FLUID && dev.timorousshadow.steelfront.compat.Pipes.opens(level, pos, side) ? Join.PLUG : Join.NONE;
        }
        return level.getBlockState(pos).getBlock() instanceof ConduitBlock ? Join.LINE : Join.PLUG;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        SIDES.values().forEach(builder::add);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction d : Direction.values()) {
            state = state.setValue(SIDES.get(d), join(context.getLevel(), context.getClickedPos().relative(d), d.getOpposite()));
        }
        return state;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState near, LevelAccessor level, BlockPos pos, BlockPos nearPos) {
        return state.setValue(SIDES.get(side), join(level, nearPos, side.getOpposite()));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = core;
        for (Direction d : Direction.values()) {
            if (state.getValue(SIDES.get(d)) != Join.NONE) {
                shape = Shapes.or(shape, arms.get(d));
            }
        }
        return shape;
    }
}
