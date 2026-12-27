package dev.timorousshadow.steelfront.nuclear;

import dev.timorousshadow.steelfront.Content;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class WatchBlock extends HorizontalDirectionalBlock {
    public static final IntegerProperty POWER = BlockStateProperties.POWER;
    private final boolean siren;

    public WatchBlock(boolean siren) {
        super(Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(2, 8).sound(SoundType.METAL).noOcclusion().lightLevel(s -> s.getValue(POWER) > 0 ? 12 : 2));
        this.siren = siren;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWER, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWER);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (!old.is(this)) {
            level.scheduleTick(pos, this, 20);
        }
    }

    public static double hottest(Level level, BlockPos pos) {
        double heat = 0;
        for (ReactorEntity reactor : ReactorEntity.LIVE) {
            if (reactor.getLevel() == level && !reactor.isRemoved() && reactor.getBlockPos().distSqr(pos) < ConsoleBlock.RANGE * ConsoleBlock.RANGE) {
                heat = Math.max(heat, reactor.core.heat);
            }
        }
        return heat;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return !siren;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return siren ? 0 : state.getValue(POWER);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) {
            player.displayClientMessage(siren ? Component.translatable("steelfront.siren.info", Math.round(hottest(level, pos))) : Component.translatable("steelfront.monitor.info", String.format("%.2f", Radiation.at((ServerLevel) level, Vec3.atCenterOf(pos)))), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
