package dev.timorousshadow.steelfront.item;

import dev.timorousshadow.steelfront.Content;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class InfoItem extends Item {
    private final String info;

    public InfoItem(Content.ItemSpec spec) {
        super(spec.uses > 0 ? new Properties().durability(spec.uses) : new Properties().stacksTo(spec.stack));
        info = spec.info;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        if (info != null) {
            lines.add(Component.literal(info).withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        dev.timorousshadow.steelfront.client.ClientItems.attach(consumer);
    }
}
