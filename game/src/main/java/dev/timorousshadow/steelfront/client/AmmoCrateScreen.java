package dev.timorousshadow.steelfront.client;

import com.tacz.guns.client.gui.AmmoStorageScreen;
import com.tacz.guns.inventory.AmmoStorageEntry;
import com.tacz.guns.inventory.AmmoStorageMenu;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Parts;
import dev.timorousshadow.steelfront.client.ui.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;

public class AmmoCrateScreen extends AmmoStorageScreen {
    private static final ResourceLocation CHEST = new ResourceLocation("textures/gui/container/generic_54.png");

    public AmmoCrateScreen(AmmoStorageMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        g.blit(CHEST, leftPos, topPos, 0, 0, imageWidth, 17);
        g.blit(CHEST, leftPos, topPos + 17, imageWidth, 26, 0, 7, imageWidth, 1, 256, 256);
        g.blit(CHEST, leftPos, topPos + 43, 0, 17, imageWidth, 54);
        g.blit(CHEST, leftPos, topPos + 97, 0, 126, imageWidth, 96);
        g.flush();
        float before = Draw.scale;
        Draw.scale = 1;
        long used = menu.getUsedStacks();
        int most = menu.getCapacityStacks();
        float full = most <= 0 ? 0 : Math.min(1, used / (float) most);
        Draw.text(g, Face.PIXEL, used + " / " + most + " stacks", leftPos + 8, topPos + 20, 6.6f, Theme.WHITE);
        Draw.right(g, Face.PIXEL, menu.getEntries().size() + " / 27 types", leftPos + 168, topPos + 20, 6.6f, Theme.MUTED);
        Parts.bar(g, leftPos + 8, topPos + 32, 160, 4, full, 0xFF101116, full >= 1 ? Theme.RED : full >= 0.75f ? Theme.YELLOW : Theme.GREEN);
        g.flush();
        for (int i = 0; i < Math.min(27, menu.getEntries().size()); i++) {
            AmmoStorageEntry entry = (AmmoStorageEntry) menu.getEntries().get(i);
            int x = leftPos + 8 + i % 9 * 18;
            int y = topPos + 44 + i / 9 * 18;
            g.renderItem(entry.sample(), x, y);
            Draw.lift(g, 200, () -> {
                Draw.right(g, Face.PIXEL, count(entry.count()), x + 16.8f, y + 11.4f, 5.4f, 0xFF000000);
                Draw.right(g, Face.PIXEL, count(entry.count()), x + 16.2f, y + 10.8f, 5.4f, Theme.WHITE);
            });
        }
        g.flush();
        Draw.scale = before;
        int cell = cell(mouseX, mouseY);
        if (cell >= 0) {
            renderSlotHighlight(g, leftPos + 8 + cell % 9 * 18, topPos + 44 + cell / 9 * 18, 0);
        }
    }

    private int cell(double mouseX, double mouseY) {
        for (int i = 0; i < 27; i++) {
            if (isHovering(8 + i % 9 * 18, 44 + i / 9 * 18, 16, 16, mouseX, mouseY)) {
                return i;
            }
        }
        return -1;
    }

    private static String count(long n) {
        return n >= 1000000 ? n / 1000000 + "m" : n >= 10000 ? n / 1000 + "k" : String.valueOf(n);
    }

    @Override
    protected void renderTooltip(GuiGraphics g, int mouseX, int mouseY) {
        int cell = cell(mouseX, mouseY);
        if (cell >= 0 && cell < menu.getEntries().size() && menu.getCarried().isEmpty()) {
            AmmoStorageEntry entry = (AmmoStorageEntry) menu.getEntries().get(cell);
            g.renderTooltip(font, entry.sample(), mouseX, mouseY);
        } else if (cell < 0 && !isHovering(8, 17, 160, 21, mouseX, mouseY) && menu.getCarried().isEmpty() && hoveredSlot != null && hoveredSlot.hasItem()) {
            g.renderTooltip(font, hoveredSlot.getItem(), mouseX, mouseY);
        }
    }
}
