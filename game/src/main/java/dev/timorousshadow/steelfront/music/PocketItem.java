package dev.timorousshadow.steelfront.music;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.item.InfoItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PocketItem extends InfoItem {
    public static Runnable toggle = () -> {
    };

    public PocketItem(Content.ItemSpec spec) {
        super(spec);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player.isShiftKeyDown()) {
            if (level.isClientSide) {
                toggle.run();
            }
        } else if (player instanceof ServerPlayer p) {
            Music.pocket(p);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
