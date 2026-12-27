package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;

public class KitScreen extends InventoryScreen {
    public KitScreen(Player player) {
        super(player);
        slotColor = 0x50FFFFFF;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        float before = Draw.scale;
        g.flush();
        Draw.scale = 1;
        float x = leftPos;
        float y = topPos;
        float head = Math.max(24, Math.min(32, y - 11));
        Theme.sheet(g, x - 12, y - head, imageWidth + 24, imageHeight + head + 12);
        Theme.title(g, "Inventory", x + 7, y - head + 9, 16, Theme.RED);
        Draw.rect(g, x + 27, y + 7, 48, 72, Theme.DEEP);
        for (Slot slot : menu.slots) {
            Draw.rect(g, x + slot.x - 1, y + slot.y - 1, 18, 18, slot.index == 0 ? 0xFFFFC43D : 0xFFB9B9C4);
        }
        for (Slot slot : menu.slots) {
            boolean held = slot.index - 36 == minecraft.player.getInventory().selected;
            Draw.rect(g, x + slot.x - 0.3f, y + slot.y - 0.3f, 16.6f, 16.6f, held ? 0xFF7A1D17 : 0xFF17171C);
        }
        Draw.rect(g, x + 135, y + 35, 9, 2.4f, 0xFFB9B9C4);
        Draw.convex(g, 0xFFB9B9C4, x + 143, y + 31.6f, x + 148.6f, y + 36.2f, x + 143, y + 40.8f);
        g.flush();
        Draw.scale = before;
        renderEntityInInventoryFollowsMouse(g, leftPos + 51, topPos + 75, 30, leftPos + 51 - mouseX, topPos + 25 - mouseY, minecraft.player);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        float before = Draw.scale;
        Draw.scale = 1;
        Draw.text(g, Face.PIXEL, "Crafting", 97, 7, 7.5f, Theme.WHITE);
        g.flush();
        Draw.scale = before;
    }
}
