package dev.timorousshadow.steelfront.industry;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class MachineMenu extends AbstractContainerMenu {
    public static final int WIDTH = 300, HEIGHT = 214, PACK_X = 70, PACK_Y = 132, IN_X = 16, OUT_X = 232, SLOT_Y = 44;
    public final MachineEntity machine;
    public final BlockPos pos;

    public MachineMenu(int id, Inventory inventory, BlockPos pos) {
        super(Industry.MENU.get(), id);
        this.pos = pos;
        machine = inventory.player.level().getBlockEntity(pos) instanceof MachineEntity m ? m : null;
        if (machine != null) {
            for (int i = 0; i < machine.spec.in; i++) {
                addSlot(new SlotItemHandler(machine.items, i, IN_X + i % 3 * 18, SLOT_Y + i / 3 * 18));
            }
            for (int i = 0; i < machine.spec.out; i++) {
                addSlot(new SlotItemHandler(machine.items, machine.spec.in + i, OUT_X + i % 3 * 18, SLOT_Y + i / 3 * 18));
            }
        }
        for (int i = 0; i < 27; i++) {
            addSlot(new Slot(inventory, 9 + i, PACK_X + i % 9 * 18, PACK_Y + i / 9 * 18));
        }
        for (int i = 0; i < 9; i++) {
            addSlot(new Slot(inventory, i, PACK_X + i * 18, PACK_Y + 58));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (machine == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        int own = machine.items.getSlots();
        boolean moved = index < own ? moveItemStackTo(stack, own, slots.size(), true) : machine.spec.in > 0 && moveItemStackTo(stack, 0, machine.spec.in, false);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        slot.setByPlayer(stack.isEmpty() ? ItemStack.EMPTY : stack);
        return before;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (machine == null || machine.spec.kind != Industry.Kind.DEFENSE || !(player instanceof net.minecraft.server.level.ServerPlayer p) || !stillValid(player)) {
            return false;
        }
        var factions = dev.timorousshadow.steelfront.faction.Factions.of(p.server);
        var owner = factions.at(p.level(), pos);
        if (owner != null && factions.by(p.getUUID()) != owner) {
            p.displayClientMessage(Component.translatable("steelfront.defense.foreign", owner.name), true);
            return false;
        }
        if (button == 0 || button == 1) {
            machine.bombs = button == 1;
        } else if (button >= 10 && button <= 12 && machine.patriot()) {
            machine.planes = button - 10;
            machine.seen.clear();
        } else {
            return false;
        }
        machine.setChanged();
        p.level().sendBlockUpdated(pos, machine.getBlockState(), machine.getBlockState(), 2);
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return machine != null && !machine.isRemoved() && player.distanceToSqr(pos.getCenter()) < 64;
    }
}
