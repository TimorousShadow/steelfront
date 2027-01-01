package dev.timorousshadow.steelfront.build;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class HatchBlock extends Block {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    private static final Map<Direction, BooleanProperty> SIDES = PipeBlock.PROPERTY_BY_DIRECTION;
    private static final VoxelShape HIGH = box(0, 13, 0, 16, 16, 16), LOW = box(0, 0, 0, 16, 3, 16);
    private static final int MOST = 96;

    public HatchBlock() {
        super(Properties.of().strength(8, 30).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops());
        BlockState state = stateDefinition.any().setValue(OPEN, false).setValue(HALF, Half.TOP).setValue(Keycard.ROLE, 1);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            state = state.setValue(SIDES.get(d), false);
        }
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN, HALF, Keycard.ROLE);
        Direction.Plane.HORIZONTAL.forEach(d -> builder.add(SIDES.get(d)));
    }

    private boolean joins(BlockState mine, BlockState next) {
        return next.is(this) && next.getValue(HALF) == mine.getValue(HALF);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        boolean low = face == Direction.UP || face != Direction.DOWN && context.getClickLocation().y - pos.getY() < 0.5;
        BlockState state = defaultBlockState().setValue(HALF, low ? Half.BOTTOM : Half.TOP);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockState next = context.getLevel().getBlockState(pos.relative(d));
            if (next.is(this)) {
                state = state.setValue(HALF, next.getValue(HALF)).setValue(OPEN, next.getValue(OPEN)).setValue(Keycard.ROLE, next.getValue(Keycard.ROLE));
                break;
            }
        }
        for (Direction d : Direction.Plane.HORIZONTAL) {
            state = state.setValue(SIDES.get(d), joins(state, context.getLevel().getBlockState(pos.relative(d))));
        }
        return state;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState next, LevelAccessor level, BlockPos pos, BlockPos from) {
        return side.getAxis().isHorizontal() ? state.setValue(SIDES.get(side), joins(state, next)) : state;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        BlockState now = state;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            now = now.setValue(SIDES.get(rotation.rotate(d)), state.getValue(SIDES.get(d)));
        }
        return now;
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        BlockState now = state;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            now = now.setValue(SIDES.get(mirror.mirror(d)), state.getValue(SIDES.get(d)));
        }
        return now;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HALF) == Half.TOP ? HIGH : LOW;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? Shapes.empty() : getShape(state, level, pos, context);
    }

    public List<BlockPos> group(Level level, BlockPos from) {
        BlockState mine = level.getBlockState(from);
        List<BlockPos> all = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>(Set.of(from));
        ArrayDeque<BlockPos> open = new ArrayDeque<>(Set.of(from));
        while (!open.isEmpty() && all.size() < MOST) {
            BlockPos at = open.poll();
            all.add(at);
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos next = at.relative(d);
                if (level.isLoaded(next) && joins(mine, level.getBlockState(next)) && seen.add(next)) {
                    open.add(next);
                }
            }
        }
        return all;
    }

    public boolean slide(Level level, BlockPos pos, boolean open) {
        List<BlockPos> all = group(level, pos);
        if (all.stream().anyMatch(p -> level.getBlockTicks().hasScheduledTick(p, this))) {
            return false;
        }
        for (BlockPos p : all) {
            if (level.getBlockState(p).getValue(OPEN) != open) {
                level.scheduleTick(p, this, 1 + 3 * p.distManhattan(pos));
            }
        }
        level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.8f, 0.8f);
        return true;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide || !(player instanceof ServerPlayer p)) {
            return InteractionResult.SUCCESS;
        }
        if (!Keycard.refused(p, level, pos, state.getValue(Keycard.ROLE))) {
            if (p.isShiftKeyDown()) {
                Keycard.change(p, level, pos, group(level, pos));
            } else {
                slide(level, pos, !state.getValue(OPEN));
            }
        }
        return InteractionResult.CONSUME;
    }
}
