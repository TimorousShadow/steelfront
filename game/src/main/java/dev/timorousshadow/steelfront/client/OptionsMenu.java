package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.LanguageSelectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.SkinCustomizationScreen;
import net.minecraft.client.gui.screens.VideoSettingsScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;

public class OptionsMenu extends Screen {
    private static final String[] TABS = {"General", "Video", "Sound", "Controls", "Chat"};
    private static int tab;
    private final Screen parent;
    private float x, y, wide, high;
    private int page, pages;

    public OptionsMenu(Screen parent) {
        super(Component.translatable("options.title"));
        this.parent = parent;
    }

    private void go(List<AbstractWidget> to, int w, String name, Supplier<Screen> next) {
        to.add(Button.builder(Component.literal(name), b -> minecraft.setScreen(next.get())).width(w).build());
    }

    private List<AbstractWidget> widgets(int w) {
        Options o = minecraft.options;
        List<AbstractWidget> all = new ArrayList<>();
        List<OptionInstance<?>> from = new ArrayList<>();
        switch (tab) {
            case 0 -> {
                go(all, w, "HUD editor", () -> new LayoutScreen(this));
                go(all, w, "Keybinds", () -> new KeysScreen(this));
                go(all, w, "Steelfront display", SettingsScreen::new);
                go(all, w, "Skin", () -> new SkinCustomizationScreen(this, o));
                go(all, w, "Language", () -> new LanguageSelectScreen(this, o, minecraft.getLanguageManager()));
                go(all, w, "Resource packs", () -> new PackSelectionScreen(minecraft.getResourcePackRepository(), r -> {
                    o.updateResourcePacks(r);
                    minecraft.setScreen(this);
                }, minecraft.getResourcePackDirectory(), Component.translatable("resourcePack.title")));
                go(all, w, "Accessibility", () -> new AccessibilityOptionsScreen(this, o));
                from.add(o.fov());
            }
            case 1 -> {
                from.addAll(List.of(o.renderDistance(), o.simulationDistance(), o.framerateLimit(), o.enableVsync(), o.guiScale(), o.fullscreen(), o.gamma(), o.ambientOcclusion(), o.cloudStatus(), o.particles(), o.entityShadows(), o.entityDistanceScaling(), o.bobView(), o.fovEffectScale(), o.screenEffectScale()));
                go(all, w, "More video settings", () -> new VideoSettingsScreen(this, o));
            }
            case 2 -> {
                for (SoundSource s : SoundSource.values()) {
                    from.add(o.getSoundSourceOptionInstance(s));
                }
                from.add(o.soundDevice());
                from.add(o.showSubtitles());
                from.add(o.directionalAudio());
            }
            case 3 -> {
                go(all, w, "Keybinds", () -> new KeysScreen(this));
                from.addAll(List.of(o.sensitivity(), o.invertYMouse(), o.mouseWheelSensitivity(), o.discreteMouseScroll(), o.touchscreen(), o.rawMouseInput(), o.toggleCrouch(), o.toggleSprint(), o.autoJump()));
            }
            default -> from.addAll(List.of(o.chatVisibility(), o.chatColors(), o.chatLinks(), o.chatLinksPrompt(), o.chatOpacity(), o.textBackgroundOpacity(), o.chatScale(), o.chatLineSpacing(), o.chatDelay(), o.chatWidth(), o.chatHeightFocused(), o.chatHeightUnfocused(), o.autoSuggestions(), o.hideMatchedNames(), o.reducedDebugInfo()));
        }
        from.forEach(i -> all.add(i.createButton(o, 0, 0, w)));
        return all;
    }

    private void tab(int to) {
        tab = to;
        page = 0;
        rebuildWidgets();
    }

    @Override
    protected void init() {
        wide = Math.min(376, width - 48);
        high = Math.min(202, height - 36);
        x = Math.round((width - wide) / 2);
        y = Math.round((height - high) / 2);
        int side = 70;
        for (int i = 0; i < TABS.length; i++) {
            int to = i;
            Button b = Button.builder(Component.literal(TABS[i]), c -> tab(to)).bounds((int) x, (int) y + 30 + i * 23, side, 20).build();
            if (i == tab) {
                continue;
            }
            addRenderableWidget(b);
        }
        int w = (int) (wide - side - 14) / 2;
        List<AbstractWidget> all = widgets(w);
        int rows = Math.max(1, (int) (high - 56) / 23);
        pages = Math.max(1, (all.size() + rows * 2 - 1) / (rows * 2));
        page = Math.min(page, pages - 1);
        for (int i = page * rows * 2; i < Math.min(all.size(), (page + 1) * rows * 2); i++) {
            int at = i - page * rows * 2;
            AbstractWidget a = all.get(i);
            a.setX((int) x + side + 10 + at % 2 * (w + 4));
            a.setY((int) y + 30 + at / 2 * 23);
            addRenderableWidget(a);
        }
        int by = (int) (y + high - 20);
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds((int) (x + wide) - w, by, w, 20).build());
        if (pages > 1) {
            Button back = Button.builder(Component.literal("<"), b -> turn(-1)).bounds((int) x + side + 10, by, 20, 20).build();
            Button on = Button.builder(Component.literal(">"), b -> turn(1)).bounds((int) x + side + 72, by, 20, 20).build();
            back.active = page > 0;
            on.active = page < pages - 1;
            addRenderableWidget(back);
            addRenderableWidget(on);
        }
    }

    private void turn(int by) {
        page = Math.max(0, Math.min(pages - 1, page + by));
        rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        float before = Draw.scale;
        g.flush();
        Draw.scale = 1;
        Theme.sheet(g, x - 15, y - 13, wide + 30, high + 26);
        Theme.title(g, "Options", x, y + 4, 17, Theme.RED);
        if (pages > 1) {
            Draw.centre(g, Draw.Face.PIXEL, page + 1 + " / " + pages, x + 126, y + high - 10 - Draw.half(Draw.Face.PIXEL, 8), 8, Theme.WHITE);
        }
        g.flush();
        Draw.scale = before;
        super.render(g, mouseX, mouseY, partial);
        Draw.scale = 1;
        Theme.solid(g, "", x, y + 30 + tab * 23, 70, 20, Theme.RED, true, false, false);
        g.flush();
        Draw.scale = before;
        g.drawCenteredString(font, TABS[tab], (int) x + 35, (int) y + 36 + tab * 23, 0xFFFFFF);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        int scale = minecraft.options.guiScale().get();
        boolean done = super.mouseReleased(mouseX, mouseY, button);
        if (minecraft.getWindow().getGuiScale() != minecraft.getWindow().calculateScale(scale, minecraft.isEnforceUnicode())) {
            minecraft.resizeDisplay();
        }
        return done;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double by) {
        if (pages > 1) {
            turn(by > 0 ? -1 : 1);
        }
        return true;
    }

    @Override
    public void removed() {
        minecraft.options.save();
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
