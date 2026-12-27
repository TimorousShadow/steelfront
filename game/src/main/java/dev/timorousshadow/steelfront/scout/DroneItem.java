package dev.timorousshadow.steelfront.scout;

import dev.timorousshadow.steelfront.item.InfoItem;
import dev.timorousshadow.steelfront.Content;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DroneItem extends InfoItem {
    public DroneItem(Content.ItemSpec spec) {
        super(spec);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer pilot && Scouting.launch(pilot)) {
            stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
