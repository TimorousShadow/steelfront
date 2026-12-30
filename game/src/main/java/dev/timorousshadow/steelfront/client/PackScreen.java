package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.gear.Gear;
import dev.timorousshadow.steelfront.gear.PackMenu;
import dev.timorousshadow.steelfront.gear.Packs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class PackScreen extends AbstractContainerScreen<PackMenu> {
    public PackScreen(PackMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = menu.width;
        imageHeight = menu.height;
        slotColor = 0x50FFFFFF;
    }

    private void head(GuiGraphics g, String id, int from, int size, float x, float across, float y) {
        int used = 0;
        for (int i = from; i < from + size; i++) {
            used += menu.slots.get(i).hasItem() ? 1 : 0;
        }
        Draw.text(g, Face.PIXEL, across < 100 ? "Rig" : Gear.SPECS.get(id).name + (id.equals("pack_ammo") ? ", ammo only" : ""), leftPos + x, y, 7, Theme.WHITE);
        Draw.right(g, Face.PIXEL, used + "/" + size, leftPos + x + across, y, 7, used == size ? Theme.YELLOW : Theme.MUTED);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        float before = Draw.scale;
        g.flush();
        Draw.scale = 1;
        Theme.sheet(g, leftPos, topPos, imageWidth, imageHeight);
        Theme.title(g, "Pack", leftPos + PackMenu.LEFT - 1, topPos + 13, 15, Theme.RED);
        for (Slot slot : menu.slots) {
            Draw.rect(g, leftPos + slot.x - 1, topPos + slot.y - 1, 18, 18, 0xFF6C6B78);
            Draw.rect(g, leftPos + slot.x - 0.3f, topPos + slot.y - 0.3f, 16.6f, 16.6f, 0xFF17171C);
        }
        int pack = Packs.size(menu.back), rig = Packs.size(menu.vest);
        if (pack > 0) {
            head(g, menu.back, 0, pack, PackMenu.LEFT, 161, topPos + PackMenu.TOP - 11);
        }
        if (rig > 0) {
            head(g, menu.vest, pack, rig, menu.vestX, pack > 0 ? 53 : 161, topPos + PackMenu.TOP - 11);
        }
        Draw.text(g, Face.PIXEL, "Inventory", leftPos + menu.bagX, topPos + menu.bagY - 11, 7, Theme.MUTED);
        g.flush();
        Draw.scale = before;
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (ClientSetup.PACK.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
