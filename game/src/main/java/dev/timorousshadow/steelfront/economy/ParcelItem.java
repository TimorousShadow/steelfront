package dev.timorousshadow.steelfront.economy;

import dev.timorousshadow.steelfront.Content;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ParcelItem extends dev.timorousshadow.steelfront.item.InfoItem {
    public ParcelItem(Content.ItemSpec spec) {
        super(spec);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer p) {
            Courier.use(p, stack);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
