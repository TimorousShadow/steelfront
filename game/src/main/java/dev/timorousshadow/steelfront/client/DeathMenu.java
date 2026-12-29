package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.network.chat.Component;

public class DeathMenu extends DeathScreen {
    public DeathMenu(Component cause, boolean hardcore) {
        super(cause, hardcore);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fillGradient(0, 0, width, height, 0x90100406, 0xD0300808);
        float before = Draw.scale;
        g.flush();
        Draw.scale = 1;
        float x = width / 2f;
        float y = height / 4f;
        Theme.sheet(g, x - 128, y - 26, 256, 156);
        String title = "You died";
        Theme.title(g, title, x - Draw.width(Face.TITLE, title, 22) / 2, y - 12, 22, Theme.RED);
        if (causeOfDeath != null) {
            Draw.centre(g, Face.TEXT, Draw.clip(Face.TEXT, causeOfDeath.getString(), 7.4f, 236), x, y + 20, 7.4f, Theme.WHITE);
        }
        var graves = Atlas.graves();
        if (graves.isEmpty()) {
            Draw.centre(g, Face.PIXEL, "Score " + minecraft.player.getScore(), x, y + 33, 6.6f, Theme.YELLOW);
        } else {
            var last = graves.get(0);
            Draw.centre(g, Face.TEXT, "Your grave is at " + last.x + ", " + last.y + ", " + last.z + " for " + last.minutes() + " min. It is on your map.", x, y + 33, 6.6f, Theme.YELLOW);
        }
        g.flush();
        Draw.scale = before;
        renderables.forEach(r -> r.render(g, mouseX, mouseY, partial));
    }
}
