package dev.timorousshadow.steelfront.build;

import dev.timorousshadow.steelfront.tech.DecorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FixtureBlock extends DecorBlock {
    private final boolean bed;

    public FixtureBlock(VoxelShape shape, boolean bed) {
        super(shape, 0);
        this.bed = bed;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (bed) {
            if (player instanceof ServerPlayer p) {
                BlockPos side = pos.relative(state.getValue(FACING));
                if (!level.getBlockState(side).getCollisionShape(level, side).isEmpty() || !level.getBlockState(side.above()).getCollisionShape(level, side.above()).isEmpty()) {
                    p.displayClientMessage(Component.literal("Leave free space in front of the bed"), true);
                } else {
                    p.setRespawnPosition(level.dimension(), side, state.getValue(FACING).getOpposite().toYRot(), true, true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        ItemStack held = player.getItemInHand(hand);
        ItemStack full = held.is(Items.BUCKET) ? new ItemStack(Items.WATER_BUCKET) : held.is(Items.GLASS_BOTTLE) ? PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER) : ItemStack.EMPTY;
        if (full.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, full));
            level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.7f, 1.2f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
