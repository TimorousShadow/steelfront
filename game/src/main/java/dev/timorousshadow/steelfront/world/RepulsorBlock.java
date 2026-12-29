package dev.timorousshadow.steelfront.world;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.tech.DecorBlock;
import dev.timorousshadow.steelfront.tool.Tools;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public class RepulsorBlock extends DecorBlock {
    public static final IntegerProperty TIER = IntegerProperty.create("tier", 1, 4);

    public RepulsorBlock() {
        super(Block.box(3, 0, 3, 13, 16, 13), 6);
        registerDefaultState(defaultBlockState().setValue(TIER, 1));
    }

    public static int range(int tier) {
        return tier * 32;
    }

    public static int cost(int tier) {
        return tier * 2;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(TIER);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (level instanceof ServerLevel s) {
            Repulsors.put(s, pos, state.getValue(TIER));
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (level instanceof ServerLevel s && !next.is(this)) {
            Repulsors.put(s, pos, 0);
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player instanceof ServerPlayer p) {
            int tier = state.getValue(TIER);
            ItemStack held = p.getItemInHand(hand);
            if (held.is(Content.item("antenna")) && tier < 4) {
                int cost = cost(tier);
                if (!Tools.allowed(p, pos)) {
                    p.displayClientMessage(Component.literal("Only the owners of this land can upgrade it"), true);
                    return InteractionResult.CONSUME;
                }
                if (held.getCount() < cost && !p.isCreative()) {
                    p.displayClientMessage(Component.literal("This upgrade takes " + cost + " antennas"), true);
                    return InteractionResult.CONSUME;
                }
                if (!p.isCreative()) {
                    held.shrink(cost);
                }
                level.setBlock(pos, state.setValue(TIER, ++tier), 3);
                level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.6f, 1.2f);
            }
            Repulsors.ring(p, pos, range(tier));
            p.displayClientMessage(Component.literal("Keeps hostile mobs out within " + range(tier) + " blocks" + (tier < 4 ? ". Use " + cost(tier) + " antennas on it for " + range(tier + 1) : ", the maximum")), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
