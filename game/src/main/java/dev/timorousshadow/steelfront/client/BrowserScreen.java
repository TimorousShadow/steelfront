package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class BrowserScreen extends PaperScreen {
    private static final String[] SITES = {"YouTube", "Steelfront", "Wiki", "Songs"}, HOSTS = {"youtube.com", "steelfront.xyz", "steelfront.xyz/wiki", "songs.steelfront.xyz"};
    private static final int[] TINT = {0xFFAF2218, 0xFF4257E8, 0xFF1E8A4C, 0xFFE0A21E};
    private static final float VW = 440, VH = 247.5f;
    private final Picture page;
    private final int site;

    public BrowserScreen(Picture page, int site) {
        super(Component.literal("Browser"), 580, 340);
        this.page = page;
        this.site = site;
    }

    private void arrow(GuiGraphics g, float ax, float ay, int way) {
        Theme.box(g, ax, ay, 18, 18, over(ax, ay, 18, 18) ? 0xFF3A3947 : Theme.BOX);
        float cx = ax + 9 - way * 2.5f, cy = ay + 9;
        Draw.line(g, cx, cy - 4, cx + way * 5, cy, 1.6f, Theme.WHITE);
        Draw.line(g, cx + way * 5, cy, cx, cy + 4, 1.6f, Theme.WHITE);
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Theme.title(g, "Browser", x + 16, y + 13, 18, Theme.RED);
        float vx = x + 124, vy = y + 62;
        arrow(g, vx, y + 37, -1);
        arrow(g, vx + 22, y + 37, 1);
        Theme.box(g, vx + 46, y + 37, 276, 18, Theme.WELL);
        Draw.disc(g, vx + 56, y + 46, 2.6f, Theme.GREEN);
        Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, page.address(), 7, 250), vx + 64, y + 46 - Draw.half(Face.TEXT, 7), 7, Theme.WHITE);
        Theme.solid(g, "Show on screen", vx + 328, y + 37, 112, 18, Theme.RED, true, over(vx + 328, y + 37, 112, 18), false);
        Theme.header(g, "Approved sites", "", x + 16, y + 40, 98);
        for (int i = 0; i < SITES.length; i++) {
            float sy = y + 58 + i * 32;
            Theme.box(g, x + 16, sy, 98, 28, i == site ? 0xFF43424F : over(x + 16, sy, 98, 28) ? 0xFF343340 : Theme.BOX);
            Draw.round(g, x + 21, sy + 5, 18, 18, 4, TINT[i]);
            Draw.centre(g, Face.PIXEL, SITES[i].substring(0, 1), x + 30, sy + 14 - Draw.half(Face.PIXEL, 9), 9, Theme.WHITE);
            Draw.text(g, Face.PIXEL, SITES[i], x + 45, sy + 6, 6.6f, Theme.WHITE);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, HOSTS[i], 5.2f, 66), x + 45, sy + 17, 5.2f, Theme.MUTED);
        }
        float ny = y + 258;
        for (String line : Draw.wrap(Face.TEXT, "Staff can see the addresses you visit. Don't sign in to accounts here.", 5.8f, 98)) {
            Draw.text(g, Face.TEXT, line, x + 16, ny, 5.8f, Theme.YELLOW);
            ny += 9;
        }
        Draw.rect(g, vx - 1.5f, vy - 1.5f, VW + 3, VH + 3, 0xFF33343C);
        g.flush();
        g.pose().pushPose();
        g.pose().translate(vx, vy, 0);
        g.pose().scale(VW / page.wide(), VH / page.high(), 1);
        g.blit(page.texture(), 0, 0, 0, 0, page.wide(), page.high(), page.wide(), page.high());
        g.pose().popPose();
    }

    @Override
    protected boolean press(int button) {
        return false;
    }
}
