package dev.timorousshadow.steelfront.works;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.item.InfoItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class PrintItem extends InfoItem {
    private final boolean poster;

    public PrintItem(boolean poster, Content.ItemSpec spec) {
        super(spec);
        this.poster = poster;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (poster) {
            return InteractionResultHolder.pass(stack);
        }
        if (player instanceof ServerPlayer reader) {
            reader.server.getCommands().performPrefixedCommand(reader.createCommandSourceStack(), "events");
            reader.getCooldowns().addCooldown(this, 40);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!poster) {
            return InteractionResult.PASS;
        }
        if (context.getPlayer() instanceof ServerPlayer player) {
            dev.timorousshadow.steelfront.tool.Tools.poster(player, context.getItemInHand(), context);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }
}
