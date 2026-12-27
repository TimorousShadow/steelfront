package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.client.settings.KeyModifier;
import org.lwjgl.glfw.GLFW;

public class KeysScreen extends PaperScreen {
    private static final String OURS = "key.categories.steelfront";
    private static final int ROWS = 11;
    private final Screen parent;
    private final List<String> tabs = new ArrayList<>();
    private String tab = OURS, search = "";
    private KeyMapping waiting;
    private float scroll;

    public KeysScreen(Screen parent) {
        super(Component.literal("Keybinds"), 500, 326);
        this.parent = parent;
        LinkedHashSet<String> found = new LinkedHashSet<>(List.of(OURS, "key.categories.movement", "key.categories.gameplay", "key.categories.inventory", "key.categories.multiplayer"));
        Arrays.stream(net.minecraft.client.Minecraft.getInstance().options.keyMappings).map(KeyMapping::getCategory).forEach(found::add);
        tabs.addAll(found);
    }

    @Override
    public void onClose() {
        minecraft.options.save();
        minecraft.setScreen(parent);
    }

    private static String name(KeyMapping key) {
        return I18n.get(key.getName());
    }

    private List<KeyMapping> shown() {
        String find = search.toLowerCase(Locale.ROOT);
        return Arrays.stream(minecraft.options.keyMappings).filter(k -> find.isEmpty() ? k.getCategory().equals(tab) : name(k).toLowerCase(Locale.ROOT).contains(find) || k.getTranslatedKeyMessage().getString().toLowerCase(Locale.ROOT).equals(find)).toList();
    }

    private KeyMapping clash(KeyMapping key) {
        return key.isUnbound() ? null : Arrays.stream(minecraft.options.keyMappings).filter(o -> o != key && o.same(key) && !o.getCategory().equals(KeyMapping.CATEGORY_CREATIVE) && !key.getCategory().equals(KeyMapping.CATEGORY_CREATIVE)).findFirst().orElse(null);
    }

    private int first() {
        int most = Math.max(0, shown().size() - ROWS);
        scroll = Mth.clamp(scroll, 0, most);
        return Math.round(scroll);
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Theme.title(g, "Keybinds", x + 18, y + 14, 20, Theme.RED);
        Draw.rect(g, x + 300, y + 15, 158, 16, Theme.FRAME);
        Draw.rect(g, x + 301, y + 16, 156, 14, Theme.WELL);
        boolean blink = net.minecraft.Util.getMillis() / 500 % 2 == 0;
        Draw.text(g, Face.TEXT, search.isEmpty() ? "Type to search" : Draw.clip(Face.TEXT, search, 7, 140) + (blink ? "_" : ""), x + 306, y + 23 - Draw.half(Face.TEXT, 7), 7, search.isEmpty() ? Theme.MUTED : Theme.WHITE);
        for (int i = 0; i < tabs.size() && i < 11; i++) {
            float ty = y + 44 + i * 21;
            boolean on = search.isEmpty() && tabs.get(i).equals(tab);
            Theme.box(g, x + 18, ty, 112, 18, on ? Theme.RED : over(x + 18, ty, 112, 18) ? 0xFF3A3947 : Theme.BOX);
            Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, I18n.get(tabs.get(i)), 6.8f, 98), x + 25, ty + 9 - Draw.half(Face.PIXEL, 6.8f), 6.8f, Theme.WHITE);
        }
        List<KeyMapping> keys = shown();
        int from = first();
        for (int i = 0; i < ROWS && from + i < keys.size(); i++) {
            KeyMapping key = keys.get(from + i);
            float ry = y + 44 + i * 21;
            KeyMapping other = clash(key);
            Theme.box(g, x + 138, ry, 334, 18, Theme.BOX);
            Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, name(key), 6.8f, 116), x + 146, ry + 9 - Draw.half(Face.PIXEL, 6.8f), 6.8f, Theme.WHITE);
            if (other != null) {
                String text = "Also " + name(other);
                Draw.right(g, Face.TEXT, Draw.clip(Face.TEXT, text, 6, 82), x + 350, ry + 9 - Draw.half(Face.TEXT, 6), 6, 0xFFFF6554);
            }
            boolean mine = waiting == key;
            String text = mine ? "Press a key" : key.isUnbound() ? "None" : key.getTranslatedKeyMessage().getString();
            Theme.solid(g, Draw.clip(Face.PIXEL, text, 7, 66), x + 356, ry + 2, 72, 14, mine ? 0xFFC9971E : other != null ? 0xFF7A1D17 : Theme.FRAME, true, over(x + 356, ry + 2, 72, 14), false);
            Theme.solid(g, "Reset", x + 432, ry + 2, 36, 14, Theme.FRAME, !key.isDefault(), over(x + 432, ry + 2, 36, 14), false);
        }
        if (keys.isEmpty()) {
            Draw.centre(g, Face.TEXT, "No keybind matches", x + 305, y + 150, 8, Theme.MUTED);
        }
        if (keys.size() > ROWS) {
            float tall = 229f * ROWS / keys.size();
            Draw.rect(g, x + 477, y + 44, 5, 229, Theme.WELL);
            Draw.rect(g, x + 477, y + 44 + (229 - tall) * from / (keys.size() - ROWS), 5, tall, Theme.RED);
        }
        Draw.text(g, Face.TEXT, "Click a key, then press the new one. Escape removes it.", x + 138, y + 293, 6.4f, Theme.MUTED);
        Theme.solid(g, "Reset all", x + 18, y + 286, 112, 20, Theme.FRAME, true, over(x + 18, y + 286, 112, 20), false);
        Theme.solid(g, "Done", x + 382, y + 286, 100, 20, Theme.RED, true, over(x + 382, y + 286, 100, 20), false);
    }

    private void bind(InputConstants.Key to) {
        if (KeyModifier.isKeyCodeModifier(to)) {
            waiting.setKeyModifierAndCode(KeyModifier.NONE, to);
        } else {
            waiting.setKeyModifierAndCode(to == InputConstants.UNKNOWN ? KeyModifier.NONE : KeyModifier.getActiveModifier(), to);
        }
        minecraft.options.setKey(waiting, to);
        waiting = null;
        KeyMapping.resetMapping();
        click(1.1f);
    }

    @Override
    protected boolean press(int button) {
        if (waiting != null) {
            bind(InputConstants.Type.MOUSE.getOrCreate(button));
            return true;
        }
        for (int i = 0; i < tabs.size() && i < 11; i++) {
            if (over(x + 18, y + 44 + i * 21, 112, 18)) {
                tab = tabs.get(i);
                search = "";
                scroll = 0;
                click(1);
                return true;
            }
        }
        List<KeyMapping> keys = shown();
        int from = first();
        for (int i = 0; i < ROWS && from + i < keys.size(); i++) {
            KeyMapping key = keys.get(from + i);
            float ry = y + 44 + i * 21;
            if (over(x + 356, ry + 2, 72, 14)) {
                waiting = key;
                click(1);
                return true;
            }
            if (over(x + 432, ry + 2, 36, 14) && !key.isDefault()) {
                key.setToDefault();
                KeyMapping.resetMapping();
                click(1);
                return true;
            }
        }
        if (over(x + 18, y + 286, 112, 20)) {
            Arrays.stream(minecraft.options.keyMappings).forEach(KeyMapping::setToDefault);
            KeyMapping.resetMapping();
            click(1);
            return true;
        }
        if (over(x + 382, y + 286, 100, 20)) {
            click(1);
            onClose();
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (waiting != null) {
            InputConstants.Key to = key == GLFW.GLFW_KEY_ESCAPE ? InputConstants.UNKNOWN : InputConstants.getKey(key, scan);
            if (key == GLFW.GLFW_KEY_ESCAPE || !KeyModifier.isKeyCodeModifier(to)) {
                bind(to);
            }
            return true;
        }
        if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean keyReleased(int key, int scan, int modifiers) {
        if (waiting != null && KeyModifier.isKeyCodeModifier(InputConstants.getKey(key, scan))) {
            bind(InputConstants.getKey(key, scan));
            return true;
        }
        return super.keyReleased(key, scan, modifiers);
    }

    @Override
    public boolean charTyped(char c, int modifiers) {
        if (waiting == null && search.length() < 24 && c >= ' ') {
            search += c;
            scroll = 0;
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double by) {
        scroll -= (float) by * 2;
        first();
        return true;
    }
}
