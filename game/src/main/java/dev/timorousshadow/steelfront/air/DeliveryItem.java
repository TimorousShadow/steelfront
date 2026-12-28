package dev.timorousshadow.steelfront.air;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.item.InfoItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

public class DeliveryItem extends InfoItem {
    public DeliveryItem(Content.ItemSpec spec) {
        super(spec);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getPlayer() instanceof ServerPlayer p && !p.getCooldowns().isOnCooldown(this)) {
            return Airmail.use(p, context.getItemInHand(), context);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }
}
