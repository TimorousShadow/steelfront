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
            } else if (!in.isEmpty() && (blank || !in.is(want.stack().getItem()))) {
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
