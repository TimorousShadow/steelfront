package dev.timorousshadow.steelfront.god;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class GodItem extends Item {
    public static final String ASLEEP = "Asleep";
    public final String id;
    private final String[] lines;

    public GodItem(String id, String... lines) {
        super(new Properties().stacksTo(1).fireResistant());
        this.id = id;
        this.lines = lines;
    }

    public static boolean asleep(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean(ASLEEP);
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.GOLD);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> out, TooltipFlag flag) {
        for (String line : lines) {
            out.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
        }
        if (asleep(stack)) {
            out.add(Component.literal("Asleep").withStyle(ChatFormatting.GRAY));
        }
        out.add(Component.literal("Relic of Osiris").withStyle(ChatFormatting.DARK_AQUA));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (id.equals("ankh_of_return")) {
            return InteractionResultHolder.pass(stack);
        }
        if (player instanceof ServerPlayer p) {
            GodPowers.use(p, stack, id, p.isShiftKeyDown());
        }
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (entity.tickCount % 20 == 0 && id.equals("scarab_charm") && entity instanceof ServerPlayer p) {
            GodPowers.carry(p, stack);
        }
    }

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        dev.timorousshadow.steelfront.client.ClientItems.attach(consumer);
    }

    public static final class Crown extends GodItem implements Equipable {
        public Crown(String id, String... lines) {
            super(id, lines);
        }

        @Override
        public EquipmentSlot getEquipmentSlot() {
            return EquipmentSlot.HEAD;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_GOLD;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            return swapWithEquipmentSlot(this, level, player, hand);
        }
    }
}
