package dev.timorousshadow.steelfront.essentials;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class Pockets implements Container {
    private final ServerPlayer owner;
    private final boolean edit;

    public Pockets(ServerPlayer owner, boolean edit) {
        this.owner = owner;
        this.edit = edit;
    }

    private static int slot(int slot) {
        return 0;
    }

    @Override
    public int getContainerSize() {
        return 0;
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public ItemStack getItem(int slot) {
        return null;
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        return null;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return null;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return false;
    }

    @Override
    public boolean canTakeItem(Container to, int slot, ItemStack stack) {
        return false;
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(Player viewer) {
        return false;
    }

    @Override
    public void clearContent() {
    }
}
