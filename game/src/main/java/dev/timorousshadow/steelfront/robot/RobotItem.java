package dev.timorousshadow.steelfront.robot;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.item.InfoItem;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class RobotItem extends InfoItem {
    public RobotItem(Content.ItemSpec spec) {
        super(spec);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getPlayer() instanceof ServerPlayer player) {
            Robots.place(player, context.getItemInHand(), context.getClickedPos().relative(context.getClickedFace()));
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, level, lines, flag);
        var t = stack.getTagElement("Robot");
        if (t != null && !t.getString("Trade").isEmpty()) {
            lines.add(Component.literal(Trade.valueOf(t.getString("Trade")).title + ", level " + t.getInt("Grade")).withStyle(ChatFormatting.GOLD));
        }
    }
}
