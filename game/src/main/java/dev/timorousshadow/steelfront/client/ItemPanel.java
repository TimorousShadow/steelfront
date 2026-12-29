package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.CLIENT)
public final class ItemPanel {
    private static final int CELL = 18, FOOT = 20;
    private static final KeyMapping MAKE = key("recipe", GLFW.GLFW_KEY_R), USE = key("uses", GLFW.GLFW_KEY_U), KEEP = key("keep", GLFW.GLFW_KEY_A);
    private static String search = "", made;
    private static int row;
    private static boolean typing;
    private static List<ItemStack> shown = List.of();

    private record Box(int x, int y, int cols, int rows, int foot) {
        int wide() {
            return cols * CELL;
        }
    }

    @Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Keys {
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent event) {
            event.register(MAKE);
            event.register(USE);
            event.register(KEEP);
        }
    }

    private ItemPanel() {
    }

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.steelfront." + name, KeyConflictContext.GUI, InputConstants.Type.KEYSYM, code, "key.categories.steelfront");
    }

    private static Box box(Screen screen) {
        if (!(screen instanceof AbstractContainerScreen<?> s) || screen instanceof CreativeModeInventoryScreen || Minecraft.getInstance().player == null) {
            return null;
        }
        int left = s.getGuiLeft() + s.getXSize() + 16, cols = Math.min(9, (s.width - 6 - left) / CELL), rows = (s.height - 12 - FOOT) / CELL;
        return cols < 3 || rows < 3 ? null : new Box(s.width - 6 - cols * CELL, 6, cols, rows, s.height - FOOT - 2);
    }

    private static void filter() {
        List<String> kept = Settings.get().kept;
        String now = search + "|" + kept.size() + String.join(",", kept);
        if (now.equals(made)) {
            return;
        }
        made = now;
        String word = search.toLowerCase(Locale.ROOT);
        List<ItemStack> first = new ArrayList<>(), rest = new ArrayList<>();
        for (ItemStack stack : RecipeScreen.stock()) {
            if (word.isEmpty() || stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(word)) {
                (kept.contains(Guide.id(stack)) ? first : rest).add(stack);
            }
        }
        first.addAll(rest);
        shown = first;
        row = 0;
    }

    private static int most(Box b) {
        return Math.max(0, Mth.positiveCeilDiv(shown.size(), b.cols) - b.rows);
    }

    private static ItemStack at(Box b, double mx, double my) {
        int c = Mth.floor((mx - b.x) / CELL), r = Mth.floor((my - b.y) / CELL), i = (row + r) * b.cols + c;
        return !Settings.get().items || c < 0 || r < 0 || c >= b.cols || r >= b.rows || i >= shown.size() ? ItemStack.EMPTY : shown.get(i);
    }

    private static boolean over(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }

    private static void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.1f));
    }

    private static void open(Screen from, ItemStack stack, boolean uses) {
        RecipeScreen next = new RecipeScreen(from, stack);
        if (uses) {
            next.uses(true);
        }
        typing = false;
        click();
        Minecraft.getInstance().setScreen(next);
    }

    @SubscribeEvent
    public static void draw(ScreenEvent.Render.Post event) {
        Box b = box(event.getScreen());
        if (b == null) {
            return;
        }
        GuiGraphics g = event.getGuiGraphics();
        int mx = event.getMouseX(), my = event.getMouseY();
        float before = Draw.scale;
        g.flush();
        Draw.scale = 1;
        if (!Settings.get().items) {
            Theme.solid(g, "Items", b.x + b.wide() - 40, b.foot + 1, 40, 15, 0xFF5B5A67, true, over(mx, my, b.x + b.wide() - 40, b.foot + 1, 40, 15), false);
            g.flush();
            Draw.scale = before;
            return;
        }
        filter();
        row = Mth.clamp(row, 0, most(b));
        Theme.box(g, b.x - 3, b.y - 3, b.wide() + 6, b.rows * CELL + 6, 0xE01C1B22);
        List<String> kept = Settings.get().kept;
        for (int i = 0; i < b.cols * b.rows && row * b.cols + i < shown.size(); i++) {
            ItemStack stack = shown.get(row * b.cols + i);
            int cx = b.x + i % b.cols * CELL, cy = b.y + i / b.cols * CELL;
            boolean hover = over(mx, my, cx, cy, CELL, CELL);
            if (hover || kept.contains(Guide.id(stack))) {
                Theme.box(g, cx + 0.5f, cy + 0.5f, CELL - 1, CELL - 1, hover ? 0xFF4A4959 : 0xFF4A3A1E);
            }
            g.renderFakeItem(stack, cx + 1, cy + 1);
        }
        if (most(b) > 0) {
            float all = b.rows * CELL, bar = Math.max(12, all * b.rows / (b.rows + most(b)));
            Draw.rect(g, b.x + b.wide() + 3.6f, b.y + (all - bar) * row / most(b), 1.6f, bar, 0xFF6C6B7A);
        }
        int sw = b.wide() - 36;
        Theme.box(g, b.x, b.foot, sw, 16, typing ? 0xFFF4F3F8 : 0xFF45444F);
        Theme.box(g, b.x + 1, b.foot + 1, sw - 2, 14, Theme.WELL);
        String text = search.isEmpty() && !typing ? "Search items" : search + (typing && net.minecraft.Util.getMillis() / 500 % 2 == 0 ? "|" : "");
        while (Draw.width(Face.TEXT, text, 6.6f) > sw - 10) {
            text = text.substring(1);
        }
        Draw.text(g, Face.TEXT, text, b.x + 5, b.foot + 8 - Draw.half(Face.TEXT, 6.6f), 6.6f, search.isEmpty() && !typing ? Theme.DIM : Theme.WHITE);
        Theme.solid(g, "Hide", b.x + sw + 3, b.foot, 33, 16, 0xFF5B5A67, true, over(mx, my, b.x + sw + 3, b.foot, 33, 16), false);
        if (shown.isEmpty()) {
            Draw.centre(g, Face.TEXT, "Nothing found", b.x + b.wide() / 2f, b.y + 20, 6.6f, Theme.MUTED);
        }
        g.flush();
        Draw.scale = before;
        ItemStack hovered = at(b, mx, my);
        if (!hovered.isEmpty()) {
            List<net.minecraft.network.chat.Component> lines = new ArrayList<>(Screen.getTooltipFromItem(Minecraft.getInstance(), hovered));
            lines.add(net.minecraft.network.chat.Component.literal(MAKE.getTranslatedKeyMessage().getString() + " recipe, " + USE.getTranslatedKeyMessage().getString() + " uses, " + KEEP.getTranslatedKeyMessage().getString() + (kept.contains(Guide.id(hovered)) ? " unpin" : " pin")).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
            g.renderComponentTooltip(Minecraft.getInstance().font, lines, mx, my);
        }
    }

    @SubscribeEvent
    public static void press(ScreenEvent.MouseButtonPressed.Pre event) {
        Box b = box(event.getScreen());
        if (b == null) {
            return;
        }
        double mx = event.getMouseX(), my = event.getMouseY();
        Settings s = Settings.get();
        typing = false;
        if (!s.items) {
            if (over(mx, my, b.x + b.wide() - 40, b.foot + 1, 40, 15)) {
                s.items = true;
                Settings.save();
                click();
                event.setCanceled(true);
            }
            return;
        }
        if (!over(mx, my, b.x - 3, b.y - 3, b.wide() + 6, b.foot + 16 - b.y + 3)) {
            return;
        }
        event.setCanceled(true);
        ItemStack stack = at(b, mx, my);
        if (over(mx, my, b.x, b.foot, b.wide() - 36, 16)) {
            typing = true;
            if (event.getButton() == 1) {
                search = "";
            }
        } else if (over(mx, my, b.x + b.wide() - 33, b.foot, 33, 16)) {
            s.items = false;
            Settings.save();
            click();
        } else if (!stack.isEmpty()) {
            open(event.getScreen(), stack, event.getButton() == 1);
        }
    }

    @SubscribeEvent
    public static void wheel(ScreenEvent.MouseScrolled.Pre event) {
        Box b = box(event.getScreen());
        if (b != null && Settings.get().items && over(event.getMouseX(), event.getMouseY(), b.x - 3, 0, b.wide() + 9, b.foot)) {
            row = Mth.clamp(row - (int) Math.signum(event.getScrollDelta()) * 2, 0, most(b));
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void type(ScreenEvent.CharacterTyped.Pre event) {
        if (typing && box(event.getScreen()) != null) {
            char c = event.getCodePoint();
            if (c >= ' ' && c != '\u00A7' && search.length() < 30) {
                search += c;
            }
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void key(ScreenEvent.KeyPressed.Pre event) {
        Screen screen = event.getScreen();
        Box b = box(screen);
        if (b == null) {
            typing = false;
            return;
        }
        int code = event.getKeyCode();
        if (typing) {
            if (code == GLFW.GLFW_KEY_ESCAPE || code == GLFW.GLFW_KEY_ENTER) {
                typing = false;
            } else if (code == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
                search = search.substring(0, search.length() - 1);
            }
            event.setCanceled(true);
            return;
        }
        if (screen.getFocused() instanceof EditBox) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        double mx = mc.mouseHandler.xpos() * screen.width / mc.getWindow().getScreenWidth(), my = mc.mouseHandler.ypos() * screen.height / mc.getWindow().getScreenHeight();
        ItemStack stack = at(b, mx, my);
        boolean listed = !stack.isEmpty();
        var slot = ((AbstractContainerScreen<?>) screen).getSlotUnderMouse();
        if (!listed && slot != null) {
            stack = slot.getItem();
        }
        if (stack.isEmpty()) {
            return;
        }
        InputConstants.Key pressed = InputConstants.getKey(code, event.getScanCode());
        if (MAKE.isActiveAndMatches(pressed) || USE.isActiveAndMatches(pressed)) {
            open(screen, stack, USE.isActiveAndMatches(pressed));
            event.setCanceled(true);
        } else if (KEEP.isActiveAndMatches(pressed) && listed) {
            String id = Guide.id(stack);
            if (!Settings.get().kept.remove(id) && Settings.get().kept.size() < 40) {
                Settings.get().kept.add(id);
            }
            int was = row;
            filter();
            row = was;
            Settings.save();
            click();
            event.setCanceled(true);
        }
    }

    public static void demo(String text) {
        search = text;
    }
}
