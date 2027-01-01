package dev.timorousshadow.steelfront.tech;

import dev.timorousshadow.steelfront.industry.Industry;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class RackBlock extends DecorBlock implements EntityBlock {
    public static Consumer<BlockPos> open = pos -> {
    };

    public static final net.minecraft.world.level.block.state.properties.BooleanProperty DRIVE = net.minecraft.world.level.block.state.properties.BooleanProperty.create("drive");

    public RackBlock() {
        super(Block.box(0, 0, 0, 16, 16, 16), 4);
        registerDefaultState(defaultBlockState().setValue(DRIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(DRIVE);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        super.onRemove(state, level, pos, next, moved);
        if (!state.is(next.getBlock()) && level instanceof net.minecraft.server.level.ServerLevel server) {
            Mainframe.forget(server, pos);
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RackEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return type == Industry.RACK.get() && !level.isClientSide ? (BlockEntityTicker<T>) (BlockEntityTicker<RackEntity>) (l, p, s, be) -> Cyber.tick(l, p, be) : null;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            open.accept(pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
