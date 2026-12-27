package dev.timorousshadow.steelfront.gear;

import dev.timorousshadow.steelfront.client.ClientItems;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class GearItem extends Item {
    public final String id;

    public GearItem(String id) {
        super(new Properties().stacksTo(1));
        this.id = id;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer server) {
            Gear.wear(server, id);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        Gear.Spec spec = Gear.SPECS.get(id);
        lines.add(Component.literal(spec.info).withStyle(ChatFormatting.GRAY));
        String stats = "Protection " + Math.round(spec.protect) + "%, " + String.format("%.1f kg", spec.weight);
        lines.add(Component.literal(stats).withStyle(ChatFormatting.GRAY));
        if (spec.rad > 0) {
            lines.add(Component.literal("Blocks " + Math.round(spec.rad * 100) + "% of radiation").withStyle(ChatFormatting.GRAY));
        }
        if (spec.fire > 0) {
            lines.add(Component.literal("Blocks " + Math.round(spec.fire * 100) + "% of fire damage").withStyle(ChatFormatting.GRAY));
        }
        lines.add(Component.literal("Right-click to wear").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        ClientItems.attach(consumer);
    }
}
