package dev.timorousshadow.steelfront.farm;

import dev.timorousshadow.steelfront.Steelfront;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.ItemStackedOnOtherEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Stacking {
    private Stacking() {
    }

    @SubscribeEvent
    public static void stacked(ItemStackedOnOtherEvent event) {
        ItemStack there = event.getSlot().getItem(), held = event.getPlayer().containerMenu.getCarried();
        if (there.is(held.getItem()) && there.getCount() < there.getMaxStackSize()) {
            pair(there, held);
        }
    }

    private static void pair(ItemStack a, ItemStack b) {
        boolean one = a.hasTag() && a.getTag().contains(Farm.DAY), two = b.hasTag() && b.getTag().contains(Farm.DAY);
        if (!one && !two || !ItemStack.isSameItemSameTags(plain(a), plain(b))) {
            return;
        }
        int day = one && two ? Math.min(a.getTag().getInt(Farm.DAY), b.getTag().getInt(Farm.DAY)) : (one ? a : b).getTag().getInt(Farm.DAY);
        a.getOrCreateTag().putInt(Farm.DAY, day);
        b.getOrCreateTag().putInt(Farm.DAY, day);
    }

    private static ItemStack plain(ItemStack stack) {
        ItemStack copy = stack.copy();
        copy.removeTagKey(Farm.DAY);
        return copy;
    }
}
