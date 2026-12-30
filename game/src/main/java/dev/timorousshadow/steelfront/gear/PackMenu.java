package dev.timorousshadow.steelfront.gear;

import dev.timorousshadow.steelfront.Content;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class PackMenu extends AbstractContainerMenu {
    public static final int LEFT = 17, TOP = 50;
    public final String back, vest;
    public final int own, vestX, bagX, bagY, width, height;

    public PackMenu(int id, Inventory inventory, String back, String vest, Container pack, Container rig) {
        super(Content.PACK_MENU.get(), id);
        this.back = back;
        this.vest = vest;
        boolean both = pack.getContainerSize() > 0 && rig.getContainerSize() > 0;
        vestX = both ? LEFT + 176 : LEFT;
        width = both ? 264 : 196;
        bagX = both ? (width - 162) / 2 : LEFT;
        lay(pack, back, LEFT, 9);
        lay(rig, vest, vestX, both ? 3 : 9);
        own = slots.size();
        int y = TOP + (both ? 3 : own / 9) * 18 + 16;
        bagY = y;
        for (int i = 0; i < 27; i++) {
            addSlot(new Slot(inventory, 9 + i, bagX + i % 9 * 18, y + i / 9 * 18));
        }
        for (int i = 0; i < 9; i++) {
            addSlot(new Slot(inventory, i, bagX + i * 18, y + 58));
        }
        height = y + 90;
    }

    private void lay(Container from, String id, int x, int across) {
        for (int i = 0; i < from.getContainerSize(); i++) {
            addSlot(new Slot(from, i, x + i % across * 18, TOP + i / across * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return Packs.fits(id, stack);
                }
            });
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        if (index < own ? !moveItemStackTo(stack, own, slots.size(), true) : !moveItemStackTo(stack, 0, own, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return before;
    }

    @Override
    public boolean stillValid(Player player) {
        if (!(player instanceof ServerPlayer)) {
            return true;
        }
        String[] ids = Gear.worn(player);
        return player.isAlive() && ids[Gear.Slot.BACK.ordinal()].equals(back) && ids[Gear.Slot.VEST.ordinal()].equals(vest);
    }
}
