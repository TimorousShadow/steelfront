package dev.timorousshadow.steelfront.farm;

import dev.timorousshadow.steelfront.Content;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class SeedItem extends ItemNameBlockItem {
    private final String info;

    public SeedItem(Block crop, Content.ItemSpec spec) {
        super(crop, new Properties().stacksTo(spec.stack));
        info = spec.info;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        if (info != null) {
            lines.add(Component.literal(info).withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        dev.timorousshadow.steelfront.client.ClientItems.attach(consumer);
    }
}
