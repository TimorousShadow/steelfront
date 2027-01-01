package dev.timorousshadow.steelfront.trade;

import dev.timorousshadow.steelfront.tech.DecorBlock;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class ShopBlock extends DecorBlock implements EntityBlock {
    public static Consumer<BlockPos> open = pos -> {
    };

    public ShopBlock() {
        super(Block.box(0, 0, 0, 16, 14, 16), 6);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShopEntity(pos, state);
    }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        return 3_600_000;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity by, ItemStack stack) {
        if (by instanceof Player player && level.getBlockEntity(pos) instanceof ShopEntity shop) {
            shop.owner = player.getUUID();
            shop.name = player.getGameProfile().getName();
            shop.share();
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            open.accept(pos);
        } else if (level.getBlockEntity(pos) instanceof ShopEntity shop) {
            shop.refresh();
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moved) {
        if (!state.is(now.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof ShopEntity shop) {
            for (int left = shop.stock; left > 0; left -= shop.item.getMaxStackSize()) {
                Block.popResource(level, pos, shop.item.copyWithCount(Math.min(left, shop.item.getMaxStackSize())));
            }
        }
        super.onRemove(state, level, pos, now, moved);
    }
}
