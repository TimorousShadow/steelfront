package dev.timorousshadow.steelfront.sea;

import dev.timorousshadow.steelfront.tech.DecorBlock;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;

public class SignalBlock extends DecorBlock {
    public static final BooleanProperty RED = BooleanProperty.create("red");
    private static final int GUARD = 32;

    public SignalBlock() {
        super(Block.box(4, 0, 4, 12, 30, 12), 7);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(RED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(RED);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        level.scheduleTick(pos, this, 10);
    }

    public static boolean busy(Level level, BlockPos pos, Direction facing) {
        BlockPos far = pos.relative(facing.getOpposite(), GUARD);
        AABB zone = new AABB(pos.relative(facing.getOpposite(), 2), far).inflate(3, 3, 3);
        return !level.getEntitiesOfClass(VehicleEntity.class, zone, v -> v.spec.rail).isEmpty();
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(RED) ? 15 : 0;
    }
}
