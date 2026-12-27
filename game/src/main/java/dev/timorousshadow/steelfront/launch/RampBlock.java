package dev.timorousshadow.steelfront.launch;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.nuclear.Strikes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RampBlock extends HorizontalDirectionalBlock implements EntityBlock {
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 9, 16);

    public RampBlock() {
        super(Properties.of().mapColor(MapColor.METAL).strength(5, 14).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LaunchEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return type == Industry.RAMP.get() ? (BlockEntityTicker<T>) (BlockEntityTicker<LaunchEntity>) LaunchEntity::tick : null;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND || !(level.getBlockEntity(pos) instanceof LaunchEntity ramp)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack held = player.getItemInHand(hand);
        String bomb = Strikes.warhead(held);
        String say;
        if (ramp.step != LaunchEntity.Step.IDLE) {
            say = "steelfront.launch.busy";
        } else if (held.is(Content.item("rocket_body")) && !ramp.body) {
            ramp.body = true;
            held.shrink(1);
            say = "steelfront.launch.body";
        } else if (bomb != null && ramp.body && ramp.bomb.isEmpty()) {
            ramp.bomb = bomb;
            held.shrink(1);
            say = "steelfront.launch.warhead";
        } else if (held.isEmpty() && player.isShiftKeyDown() && ramp.body) {
            ItemStack out = new ItemStack(Content.item(ramp.bomb.isEmpty() ? "rocket_body" : ramp.bomb));
            if (ramp.bomb.isEmpty()) {
                ramp.body = false;
            } else {
                ramp.bomb = "";
            }
            if (!player.addItem(out)) {
                popResource(level, pos.above(), out);
            }
            say = "steelfront.launch.taken";
        } else {
            say = !ramp.body ? "steelfront.launch.need_body" : ramp.bomb.isEmpty() ? "steelfront.launch.need_warhead" : "steelfront.launch.loaded";
        }
        ramp.sync();
        player.displayClientMessage(Component.translatable(say), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!state.is(next.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof LaunchEntity ramp && ramp.step != LaunchEntity.Step.LIFTOFF) {
            if (ramp.body) {
                popResource(level, pos, new ItemStack(Content.item("rocket_body")));
            }
            if (!ramp.bomb.isEmpty()) {
                popResource(level, pos, new ItemStack(Content.item(ramp.bomb)));
            }
        }
        super.onRemove(state, level, pos, next, moving);
    }
}
