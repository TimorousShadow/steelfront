package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Fit;
import dev.timorousshadow.steelfront.client.ui.Theme;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

public abstract class PaperScreen extends Screen {
    protected final float sheetW, sheetH;
    protected float k = 1, w, h, x, y, mx, my;
    private final long opened = Util.getMillis();

    protected PaperScreen(Component title, float sheetW, float sheetH) {
        super(title);
        this.sheetW = sheetW;
        this.sheetH = sheetH;
    }

    protected abstract void draw(GuiGraphics g, float partial);

    protected abstract boolean press(int button);

    protected void place(double mouseX, double mouseY) {
        k = Math.min(width / (sheetW + 24), height / (sheetH + 24));
        k = Math.min(k, Fit.base(width, height) * 1.15f);
        w = width / k;
        h = height / k;
        x = (w - sheetW) / 2;
        y = (h - sheetH) / 2;
        mx = (float) mouseX / k;
        my = (float) mouseY / k;
    }

    protected boolean over(float x, float y, float w, float h) {
        return Theme.over(mx, my, x, y, w, h);
    }

    private boolean shut() {
        return over(x + sheetW - 24, y + shutY() - 3, 17, 17);
    }

    public boolean aims(double mouseX, double mouseY) {
        place(mouseX, mouseY);
        return this instanceof ReportScreen && over(x + 338, y + 256, 84, 20);
    }

    protected float shutY() {
        return 12;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        place(mouseX, mouseY);
        g.fill(0, 0, width, height, 0xA80A0A0D);
        float t = Math.min(1, (Util.getMillis() - opened) / 200f);
        float slide = (1 - t) * (1 - t) * (1 - t) * 26;
        float before = Draw.scale;
        g.flush();
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        g.pose().translate(0, slide, 0);
        Draw.scale = k;
        Theme.sheet(g, x, y, sheetW, sheetH);
        draw(g, partial);
        Draw.lift(g, 260, () -> Theme.close(g, x + sheetW - 21, y + shutY(), shut()));
        g.pose().popPose();
        Draw.scale = before;
        tips(g, mouseX, mouseY);
    }

    protected void tips(GuiGraphics g, int mouseX, int mouseY) {
    }

    protected void stage(GuiGraphics g, float vx, float vy, float vw, float vh, int light) {
        Draw.vertical(g, vx, vy, vw, vh, 0xFF1B1E26, 0xFF121317);
        Draw.window(g, vx, vy, vw, vh);
        Draw.glow(g, vx + vw / 2, vy + vh * 0.42f, vw * 0.62f, vh * 0.75f, Draw.fade(light, 0.3f));
        for (float at = 9; at < vw; at += 9) {
            Draw.rect(g, vx + at, vy, 0.4f, vh, 0x0EFFFFFF);
        }
        for (float at = 9; at < vh; at += 9) {
            Draw.rect(g, vx, vy + at, vw, 0.4f, 0x0EFFFFFF);
        }
        Draw.unwindow(g);
        Theme.brackets(g, vx + 4, vy + 4, vw - 8, vh - 8, 11, 1.6f, 0xFF3A3D49);
    }

    protected void halo(GuiGraphics g, float cx, float cy, float r, int light) {
        Draw.glow(g, cx, cy, r, r * 0.27f, Draw.fade(light, 0.35f));
        Draw.ellipse(g, cx, cy, r, r * 0.26f, 0.7f, Draw.fade(light, 0.5f));
        Draw.ellipse(g, cx, cy, r * 0.68f, r * 0.17f, 0.6f, Draw.fade(light, 0.32f));
    }

    protected void badge(GuiGraphics g, String text, float cx, float top) {
        float size = 9.5f;
        float bw = Draw.width(Draw.Face.PIXEL, text, size) + 22;
        Draw.lift(g, 250, () -> {
            Theme.notched(g, cx - bw / 2, top + 2.4f, bw, 17, 3, Theme.BLUE_DARK);
            Theme.notched(g, cx - bw / 2, top, bw, 17, 3, Theme.BLUE);
            Draw.centre(g, Draw.Face.PIXEL, text, cx, top + 5.6f, size, Theme.WHITE);
        });
    }

    protected void fact(GuiGraphics g, String name, String value, float fx, float fy, float fw, float fh) {
        Theme.box(g, fx, fy, fw, fh, Theme.BOX);
        Draw.diamond(g, fx + 7, fy + 6.6f, 2, Theme.BLUE);
        Draw.text(g, Draw.Face.PIXEL, Draw.clip(Draw.Face.PIXEL, name, 6.2f, fw - 15), fx + 12, fy + 4.6f, 6.2f, Theme.WHITE);
        float size = Math.max(5, Math.min(6.6f, 6.6f * (fw - 9) / Math.max(1, Draw.width(Draw.Face.TEXT, value, 6.6f))));
        Draw.text(g, Draw.Face.TEXT, Draw.clip(Draw.Face.TEXT, value, size, fw - 8.5f), fx + 5, fy + 13.4f + (6.6f - size) * 0.4f, size, 0xFFB9B8C4);
    }

    protected void click(float pitch) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, pitch));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        place(mouseX, mouseY);
        if (shut()) {
            click(0.9f);
            onClose();
            return true;
        }
        return press(button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
