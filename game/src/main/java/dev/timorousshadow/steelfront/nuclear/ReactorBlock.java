package dev.timorousshadow.steelfront.nuclear;

import dev.timorousshadow.steelfront.Content;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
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

public class ReactorBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static Consumer<BlockPos> open = pos -> {
    };

    public ReactorBlock() {
        super(Properties.of().mapColor(MapColor.METAL).strength(6, 30).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion().lightLevel(s -> 5));
        registerDefaultState(stateDefinition.any().setValue(FACING, net.minecraft.core.Direction.NORTH));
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
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ReactorEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return type == Content.REACTOR_ENTITY.get() ? (BlockEntityTicker<T>) (BlockEntityTicker<ReactorEntity>) ReactorEntity::tick : null;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (net.minecraftforge.fluids.FluidUtil.interactWithFluidHandler(player, hand, level, pos, null)) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        String fuel = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(held.getItem()).getPath();
        if (ReactorEntity.FUELS.containsKey(fuel) && level.getBlockEntity(pos) instanceof ReactorEntity reactor) {
            if (!level.isClientSide) {
                boolean room = reactor.insert(fuel);
                if (room) {
                    if (!player.getAbilities().instabuild) {
                        held.shrink(1);
                    }
                    level.playSound(null, pos, Content.BREECH.get(), SoundSource.BLOCKS, 1, 0.8f);
                }
                player.displayClientMessage(Component.translatable(room ? "steelfront.reactor.loaded" : "steelfront.reactor.full"), true);
            }
        } else if (level.isClientSide) {
            open.accept(pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!state.is(next.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof ReactorEntity reactor && reactor.core.heat < Core.MELT) {
            for (String rod : reactor.slots) {
                if (!rod.isEmpty()) {
                    popResource(level, pos, new ItemStack(Content.item(rod)));
                }
            }
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ReactorEntity r ? (int) Math.min(15, r.core.heat / 80) : 0;
    }
}
