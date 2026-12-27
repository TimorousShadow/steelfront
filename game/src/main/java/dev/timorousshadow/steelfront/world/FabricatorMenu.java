package dev.timorousshadow.steelfront.world;

import dev.timorousshadow.steelfront.Content;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class FabricatorMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final BlockPos pos;

    public FabricatorMenu(int id, Inventory inventory, BlockPos pos) {
        super(Content.FABRICATOR_MENU.get(), id);
        this.pos = pos;
        access = ContainerLevelAccess.create(inventory.player.level(), pos);
    }

    public void craft(Player player, int index, int times, boolean chain) {
    }

    private static void give(Player player, String id, int count) {
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, Content.FABRICATOR.get());
    }
}
