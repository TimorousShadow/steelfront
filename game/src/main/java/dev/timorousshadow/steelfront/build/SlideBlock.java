package dev.timorousshadow.steelfront.build;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SlideBlock extends HorizontalDirectionalBlock {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final IntegerProperty ROLE = Keycard.ROLE;
    public static final BooleanProperty LOW = BlockStateProperties.BOTTOM;
    private static final int MOST = 96;
    private final int pace;
    private final boolean card;
    private final VoxelShape alongX, alongZ, sillX, sillZ;

    public SlideBlock(float strength, float blast, int pace, boolean card, double thick) {
        super(Properties.of().strength(strength, blast).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops());
        this.pace = pace;
        this.card = card;
        double a = 8 - thick / 2, z = 8 + thick / 2;
        alongX = Block.box(0, 0, a, 16, 16, z);
        alongZ = Block.box(a, 0, 0, z, 16, 16);
        sillX = Block.box(0, 0, a, 16, 1, z);
        sillZ = Block.box(a, 0, 0, z, 1, 16);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false).setValue(POWERED, false).setValue(LOW, true).setValue(ROLE, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, POWERED, LOW, ROLE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        for (Direction d : Direction.values()) {
            BlockState next = context.getLevel().getBlockState(context.getClickedPos().relative(d));
            if (next.is(this)) {
                return next.setValue(POWERED, false).setValue(LOW, !context.getLevel().getBlockState(context.getClickedPos().below()).is(this));
            }
        }
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean x = state.getValue(FACING).getAxis() == Direction.Axis.Z;
        return state.getValue(OPEN) ? x ? sillX : sillZ : x ? alongX : alongZ;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? Shapes.empty() : getShape(state, level, pos, context);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState next, net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockPos from) {
        return side == Direction.DOWN ? state.setValue(LOW, !next.is(this)) : state;
    }

    public List<BlockPos> group(Level level, BlockPos from) {
        List<BlockPos> all = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>(Set.of(from));
        ArrayDeque<BlockPos> open = new ArrayDeque<>(Set.of(from));
        while (!open.isEmpty() && all.size() < MOST) {
            BlockPos at = open.poll();
            all.add(at);
            for (Direction d : Direction.values()) {
                BlockPos next = at.relative(d);
                if (level.isLoaded(next) && level.getBlockState(next).is(this) && seen.add(next)) {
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
        int low = all.stream().mapToInt(BlockPos::getY).min().orElse(0);
        int high = all.stream().mapToInt(BlockPos::getY).max().orElse(0);
        for (BlockPos p : all) {
            if (level.getBlockState(p).getValue(OPEN) != open) {
                level.scheduleTick(p, this, 1 + pace * (open ? p.getY() - low : high - p.getY()));
            }
        }
        level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.8f, pace > 6 ? 0.5f : 0.8f);
        return true;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
        if (level.isClientSide || card) {
            return;
        }
        boolean on = level.hasNeighborSignal(pos);
        if (on != state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, on), 2);
            if (on || group(level, pos).stream().noneMatch(level::hasNeighborSignal)) {
                slide(level, pos, on);
            }
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (card && player instanceof ServerPlayer p) {
            if (Keycard.refused(p, level, pos, state.getValue(ROLE))) {
                return InteractionResult.CONSUME;
            }
            if (p.isShiftKeyDown()) {
                Keycard.change(p, level, pos, group(level, pos));
                return InteractionResult.CONSUME;
            }
        }
        slide(level, pos, !state.getValue(OPEN));
        return InteractionResult.CONSUME;
    }
}
