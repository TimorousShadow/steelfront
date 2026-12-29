package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Fit;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

public class PauseMenu extends Screen {
    private record Entry(String name, float x, float y, float w, float h, int colour, Runnable press) {
    }

    private static final int GREY = 0xFF43424F;
    private final List<Entry> entries = new ArrayList<>();
    private float k = 1, mx, my;
    private int extra;

    public PauseMenu() {
        super(Component.translatable("menu.game"));
    }

    @Override
    protected void init() {
        entries.clear();
        entries.add(new Entry("Back to game", 0, 0, 220, 26, Theme.RED, this::onClose));
        pair(0, "Faction", () -> minecraft.setScreen(new FactionScreen()), "Gear", () -> minecraft.setScreen(new GearScreen()));
        pair(1, "Advancements", () -> minecraft.setScreen(new AdvancementsScreen(minecraft.player.connection.getAdvancements())), "Statistics", () -> minecraft.setScreen(new StatsScreen(this, minecraft.player.getStats())));
        pair(2, "Players", () -> minecraft.setScreen(new SocialInteractionsScreen()), "Display", () -> minecraft.setScreen(new SettingsScreen()));
        pair(3, "HUD editor", () -> minecraft.setScreen(new LayoutScreen(this)), "Options", () -> minecraft.setScreen(new OptionsMenu(this)));
        extra = net.minecraftforge.fml.ModList.get().isLoaded("create") ? 26 : 0;
        if (extra > 0) {
            entries.add(new Entry("Create guide", 0, 139, 220, 22, GREY, () -> minecraft.player.connection.sendCommand("ponder index")));
        }
        entries.add(new Entry(minecraft.isLocalServer() ? "Save and quit" : "Disconnect", 0, 146 + extra, 220, 22, 0xFF7A1D17, () -> minecraft.getReportingContext().draftReportHandled(minecraft, this, this::leave, true)));
    }

    private void pair(int row, String a, Runnable left, String b, Runnable right) {
        entries.add(new Entry(a, 0, 35 + row * 26, 107, 22, GREY, left));
        entries.add(new Entry(b, 113, 35 + row * 26, 107, 22, GREY, right));
    }

    private void leave() {
        minecraft.level.disconnect();
        minecraft.clearLevel();
        minecraft.setScreen(new TitleScreen());
    }

    private boolean over(Entry e) {
        return Theme.over(mx, my, e.x, e.y, e.w, e.h);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        k = Fit.base(width, height);
        float left = width / k / 2 - 110;
        float top = height / k / 2 - 72 - extra / 2f;
        mx = mouseX / k - left;
        my = mouseY / k - top;
        float before = Draw.scale;
        g.flush();
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        Draw.scale = k;
        Theme.sheet(g, left - 20, top - 48, 260, 236 + extra);
        Theme.title(g, "Steelfront", left, top - 32, 20, Theme.RED);
        String who = minecraft.isLocalServer() ? "Single player" : minecraft.getConnection().getOnlinePlayers().size() + " online";
        Draw.right(g, Face.PIXEL, who, left + 220, top - 25, 7, Theme.MUTED);
        for (Entry e : entries) {
            Theme.solid(g, e.name, left + e.x, top + e.y, e.w, e.h, e.colour, true, over(e), false);
        }
        g.flush();
        g.pose().popPose();
        Draw.scale = before;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        for (Entry e : entries) {
            if (button == 0 && over(e)) {
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
                e.press.run();
                return true;
            }
        }
        return super.mouseClicked(x, y, button);
    }
}
