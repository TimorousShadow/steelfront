package dev.timorousshadow.steelfront.tech;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.item.InfoItem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

public class DriveItem extends InfoItem {
    public DriveItem(Content.ItemSpec spec) {
        super(spec);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof RackEntity rack)) {
            return InteractionResult.PASS;
        }
        if (context.getPlayer() instanceof ServerPlayer p) {
            String no = Mainframe.insert(p, rack);
            if (no.isEmpty()) {
                if (!p.getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
                p.level().playSound(null, rack.getBlockPos(), SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.4f, 1.6f);
                no = "Plugged in. Break in from a computer within 30 minutes";
            }
            p.displayClientMessage(Component.literal(no), true);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }
}
