package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.BeaconScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.resource.PathPackResources;

public final class Skin {
    private Skin() {
    }

    @Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Packs {
        @SubscribeEvent
        public static void find(AddPackFindersEvent event) {
            if (event.getPackType() == PackType.CLIENT_RESOURCES) {
                Path root = ModList.get().getModFileById(Steelfront.ID).getFile().findResource("ui");
                Pack.Info info = new Pack.Info(Component.literal("Menus in the Steelfront style"), 15, FeatureFlagSet.of());
                event.addRepositorySource(add -> add.accept(Pack.create("steelfront_menus", Component.literal("Steelfront menus"), true, id -> new PathPackResources(id, true, root), info, PackType.CLIENT_RESOURCES, Pack.Position.TOP, true, PackSource.BUILT_IN)));
            }
        }
    }

    private static boolean ours(Screen screen) {
        return screen instanceof AbstractContainerScreen<?> && (screen.getClass().getName().startsWith("net.minecraft.") || screen.getClass().getSimpleName().equals("AmmoCrateScreen")) && !(screen instanceof CreativeModeInventoryScreen);
    }

    public static Screen replace(Screen next) {
        Minecraft mc = Minecraft.getInstance();
        if (next == null) {
            return next;
        }
        if (next.getClass() == net.minecraft.client.gui.screens.controls.KeyBindsScreen.class) {
            return new KeysScreen(mc.screen);
        }
        if (next.getClass() == net.minecraft.client.gui.screens.OptionsScreen.class) {
            return new OptionsMenu(mc.screen);
        }
        if (mc.player == null) {
            return next;
        }
        if (next.getClass() == CreativeModeInventoryScreen.class) {
            return new CreativeScreen(mc.player, mc.player.connection.enabledFeatures(), mc.options.operatorItemsTab().get());
        }
        if (next.getClass() == PauseScreen.class && next.getTitle().getContents() instanceof TranslatableContents t && t.getKey().equals("menu.game")) {
            return new PauseMenu();
        }
        return next.getClass() == DeathScreen.class ? new DeathMenu(((DeathScreen) next).causeOfDeath, ((DeathScreen) next).hardcore) : next;
    }

    public static void sheet(GuiGraphics g, String title, float x, float y, float w, float h, float room) {
        float before = Draw.scale;
        g.flush();
        Draw.scale = 1;
        float top = Math.min(32, room - 10);
        boolean above = top >= 26;
        top = above ? top : Math.max(2, Math.min(5, top));
        float low = Math.max(2, Math.min(12, room - 10));
        Theme.sheet(g, x - 12, y - top, w + 24, h + top + low);
        Theme.title(g, Draw.clip(Face.TITLE, title, above ? 15 : 9, w - 14), x + 7, y + (above ? 9 - top : 5), above ? 15 : 9, Theme.RED);
        g.flush();
        Draw.scale = before;
    }

    @Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.CLIENT)
    public static final class Events {
        @SubscribeEvent
        public static void tip(net.minecraftforge.client.event.RenderTooltipEvent.Color event) {
            event.setBackgroundStart(0xF024232B);
            event.setBackgroundEnd(0xF018181D);
            event.setBorderStart(0xFF5A5968);
            event.setBorderEnd(0xFF43424F);
        }

        @SubscribeEvent
        public static void init(ScreenEvent.Init.Post event) {
            if (ours(event.getScreen())) {
                AbstractContainerScreen<?> s = (AbstractContainerScreen<?>) event.getScreen();
                s.titleLabelX = -9000;
                s.inventoryLabelX = -9000;
            }
        }

        @SubscribeEvent
        public static void back(ScreenEvent.BackgroundRendered event) {
            if (ours(event.getScreen())) {
                AbstractContainerScreen<?> s = (AbstractContainerScreen<?>) event.getScreen();
                sheet(event.getGuiGraphics(), s.getTitle().getString(), s.getGuiLeft(), s.getGuiTop(), s.getXSize(), s.getYSize(), Math.min(s.getGuiTop(), s.height - s.getGuiTop() - s.getYSize()));
                if (!(s instanceof BeaconScreen) && s.getXSize() == 176) {
                    float before = Draw.scale;
                    Draw.scale = 1;
                    Draw.text(event.getGuiGraphics(), Face.PIXEL, "Inventory", s.getGuiLeft() + 8, s.getGuiTop() + s.getYSize() - 92, 6.6f, Theme.WHITE);
                    event.getGuiGraphics().flush();
                    Draw.scale = before;
                }
            }
        }
    }
}
