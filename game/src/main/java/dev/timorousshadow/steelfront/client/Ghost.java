package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Steelfront;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.CLIENT)
public final class Ghost {
    private static Guide.Way pinned;

    private Ghost() {
    }

    public static void pin(Guide.Way way) {
        pinned = way;
    }

    public static boolean pinned(Guide.Way way) {
        return pinned == way;
    }

    private static int side(net.minecraft.client.gui.screens.Screen screen) {
        return screen instanceof CraftingScreen ? 3 : screen instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen ? 2 : 0;
    }

    private static int[] plan(net.minecraft.client.gui.screens.Screen screen, Guide.Way way) {
        int side = side(screen);
        if (side == 0 || !way.table()) {
            return null;
        }
        List<Slot> slots = ((net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) screen).getMenu().slots;
        int first = side == 3 ? 10 : 9;
        int[] left = new int[first + 36], from = new int[9];
        for (int i = 1; i < left.length; i++) {
            left[i] = i > side * side && i < first ? 0 : slots.get(i).getItem().getCount();
        }
        for (int c = 0; c < 9; c++) {
            if (way.grid().get(c).stack().isEmpty()) {
                continue;
            }
            if (c % 3 >= side || c / 3 >= side) {
                return null;
            }
            int cell = 1 + c / 3 * side + c % 3;
            for (int i = left.length - 1; i > 0 && from[c] == 0; i--) {
                if (left[i] > 0 && Guide.accepts(way, c, slots.get(i).getItem())) {
                    left[i]--;
                    from[c] = i;
                }
            }
            if (from[c] == 0 && cell > 0) {
                return null;
            }
        }
        return from;
    }

    public static boolean can(net.minecraft.client.gui.screens.Screen screen, Guide.Way way) {
        return plan(screen, way) != null;
    }

    public static void fill(net.minecraft.client.gui.screens.Screen screen, Guide.Way way) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        int side = side(screen);
        if (side == 0) {
            return;
        }
        var menu = ((net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) screen).getMenu();
        if (!menu.getCarried().isEmpty() || !can(screen, way)) {
            return;
        }
        for (int i = 1; i <= side * side; i++) {
            if (menu.slots.get(i).hasItem()) {
                mc.gameMode.handleInventoryMouseClick(menu.containerId, i, 0, net.minecraft.world.inventory.ClickType.QUICK_MOVE, mc.player);
            }
        }
        int[] from = plan(screen, way);
        for (int c = 0; from != null && c < 9; c++) {
            if (from[c] > side * side) {
                int cell = 1 + c / 3 * side + c % 3;
                mc.gameMode.handleInventoryMouseClick(menu.containerId, from[c], 0, net.minecraft.world.inventory.ClickType.PICKUP, mc.player);
                mc.gameMode.handleInventoryMouseClick(menu.containerId, cell, 1, net.minecraft.world.inventory.ClickType.PICKUP, mc.player);
                if (!menu.getCarried().isEmpty()) {
                    mc.gameMode.handleInventoryMouseClick(menu.containerId, from[c], 0, net.minecraft.world.inventory.ClickType.PICKUP, mc.player);
                }
            }
        }
    }

    @SubscribeEvent
    public static void init(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof CraftingScreen s) {
            event.addListener(Button.builder(Component.literal("Recipes"), b -> {
                ItemStack want = pinned == null ? ItemStack.EMPTY : pinned.out().get(0).stack();
                s.getMinecraft().setScreen(new RecipeScreen(s, want));
            }).bounds(s.getGuiLeft() + 92, s.getGuiTop() + 58, 45, 14).build());
            event.addListener(Button.builder(Component.literal("Clear"), b -> pinned = null).bounds(s.getGuiLeft() + 138, s.getGuiTop() + 58, 33, 14).build());
        }
    }

    @SubscribeEvent
    public static void draw(ContainerScreenEvent.Render.Foreground event) {
        if (pinned == null || !(event.getContainerScreen() instanceof CraftingScreen s)) {
            return;
        }
        GuiGraphics g = event.getGuiGraphics();
        List<Slot> slots = s.getMenu().slots;
        for (int i = 0; i < 9; i++) {
            Guide.Part want = pinned.grid().get(i);
            Slot slot = slots.get(i + 1);
            ItemStack in = slot.getItem();
            boolean blank = want.stack().isEmpty();
            if (in.isEmpty() && !blank) {
                faint(g, want.stack(), slot);
            } else if (!in.isEmpty() && (blank || !Guide.accepts(pinned, i, in))) {
                g.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 0x60F03A28);
            }
        }
        if (!slots.get(0).hasItem()) {
            faint(g, pinned.out().get(0).stack(), slots.get(0));
        }
    }

    private static void faint(GuiGraphics g, ItemStack stack, Slot slot) {
        g.renderFakeItem(stack, slot.x, slot.y);
        g.pose().pushPose();
        g.pose().translate(0, 0, 250);
        g.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 0x9024232B);
        g.pose().popPose();
    }
}
