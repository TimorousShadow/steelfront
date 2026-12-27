package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;

public class CreativeScreen extends CreativeModeInventoryScreen {
    private String counter = "";

    public CreativeScreen(Player player, FeatureFlagSet flags, boolean operator) {
        super(player, flags, operator);
        slotColor = 0x50FFFFFF;
    }

    @Override
    protected void init() {
        super.init();
        children().forEach(c -> {
            if (c instanceof net.minecraft.client.gui.components.Button b && b.getWidth() == 20) {
                b.setPosition(b.getX() < width / 2 ? leftPos - 36 : leftPos + imageWidth + 16, topPos - 24);
            }
        });
    }

    @SuppressWarnings("unchecked")
    private java.util.List<net.minecraftforge.client.gui.CreativeTabsScreenPage> pages() {
        try {
            java.lang.reflect.Field field = CreativeModeInventoryScreen.class.getDeclaredField("pages");
            field.setAccessible(true);
            return (java.util.List<net.minecraftforge.client.gui.CreativeTabsScreenPage>) field.get(this);
        } catch (ReflectiveOperationException e) {
            return java.util.List.of(getCurrentPage());
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        var pages = pages();
        if (pages.size() < 2) {
            super.render(g, mouseX, mouseY, partial);
            return;
        }
        var all = java.util.List.copyOf(pages);
        counter = (all.indexOf(getCurrentPage()) + 1) + " / " + all.size();
        pages.clear();
        pages.add(getCurrentPage());
        try {
            super.render(g, mouseX, mouseY, partial);
        } finally {
            pages.clear();
            pages.addAll(all);
        }
    }

    private void tab(GuiGraphics g, CreativeModeTab tab, int mouseX, int mouseY) {
        boolean top = getCurrentPage().isTop(tab);
        int column = getCurrentPage().getColumn(tab);
        float x = leftPos + (tab.isAlignedRight() ? imageWidth - 27 * (7 - column) + 1 : 27 * column);
        float y = topPos + (top ? -28 : imageHeight - 4);
        boolean chosen = tab == selectedTab;
        boolean hover = Theme.over(mouseX, mouseY, x, y, 26, 32);
        float by = top ? topPos - 27 : topPos + imageHeight + 2;
        Theme.box(g, x + 0.5f, by + 1.6f, 25, 24, chosen ? Theme.RED_DARK : 0xFF111116);
        Theme.box(g, x + 0.5f, by, 25, 24, chosen ? Theme.RED : hover ? 0xFF3C3B48 : Theme.BOX);
        Draw.item(g, tab.getIconItem(), x + 5, by + 4, 16);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        float before = Draw.scale;
        g.flush();
        Draw.scale = 1;
        float x = leftPos;
        float y = topPos;
        Theme.sheet(g, x - 9, y - 34, imageWidth + 18, imageHeight + 68);
        Draw.centre(g, Face.PIXEL, counter, x + imageWidth / 2f, y - 38.5f - Draw.half(Face.PIXEL, 6.4f), 6.4f, 0xFFD6D5DE);
        getCurrentPage().getVisibleTabs().forEach(t -> tab(g, t, mouseX, mouseY));
        boolean pack = selectedTab.getType() == CreativeModeTab.Type.INVENTORY;
        boolean search = selectedTab.hasSearchBar();
        if (!pack) {
            Theme.title(g, Draw.clip(Face.TITLE, search ? "Search" : selectedTab.getDisplayName().getString(), 9, search ? 68 : 176), x + 9, y + 5.5f, 9, Theme.RED);
        }
        if (search) {
            Draw.rect(g, x + 79, y + 3.4f, 92, 11.6f, Theme.FRAME);
            Draw.rect(g, x + 79.8f, y + 4.2f, 90.4f, 10, Theme.WELL);
        }
        for (Slot slot : menu.slots) {
            if (slot.x > -100) {
                Draw.rect(g, x + slot.x - 1, y + slot.y - 1, 18, 18, 0xFFB9B9C4);
            }
        }
        for (Slot slot : menu.slots) {
            if (slot.x > -100) {
                boolean held = slot.y > 100 && slot.x < 170 && (slot.x - 9) / 18 == minecraft.player.getInventory().selected;
                Draw.rect(g, x + slot.x - 0.3f, y + slot.y - 0.3f, 16.6f, 16.6f, held ? 0xFF7A1D17 : 0xFF17171C);
            }
        }
        if (selectedTab.canScroll()) {
            boolean more = menu.items.size() > 45;
            Draw.rect(g, x + 174, y + 17, 14, 112, Theme.FRAME);
            Draw.rect(g, x + 174.8f, y + 17.8f, 12.4f, 110.4f, Theme.WELL);
            float at = y + 18 + 95 * (more ? scrollOffs : 0);
            Theme.box(g, x + 175.4f, at, 11.2f, 15, more ? Theme.RED : 0xFF33323C);
        }
        if (pack) {
            Draw.rect(g, x + 72, y + 5, 33, 45, Theme.DEEP);
            Slot bin = menu.slots.get(menu.slots.size() - 1);
            Draw.line(g, x + bin.x + 4, y + bin.y + 4, x + bin.x + 12, y + bin.y + 12, 1.8f, Theme.RED);
            Draw.line(g, x + bin.x + 12, y + bin.y + 4, x + bin.x + 4, y + bin.y + 12, 1.8f, Theme.RED);
        }
        g.flush();
        Draw.scale = before;
        searchBox.render(g, mouseX, mouseY, partial);
        if (pack) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, leftPos + 88, topPos + 45, 20, leftPos + 88 - mouseX, topPos + 15 - mouseY, minecraft.player);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
    }
}
