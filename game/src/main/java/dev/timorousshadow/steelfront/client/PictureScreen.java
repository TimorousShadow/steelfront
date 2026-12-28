package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Fit;
import dev.timorousshadow.steelfront.client.ui.Theme;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class PictureScreen extends Screen {
    private final Screen back;
    private final String url;
    private long copied;

    public PictureScreen(Screen back, String url) {
        super(Component.literal("Picture"));
        this.back = back;
        this.url = url;
    }

    private float k() {
        return Fit.base(width, height);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, 0xD80A0A0D);
        g.flush();
        float k = k();
        float before = Draw.scale;
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        Draw.scale = before * k;
        float w = width / k;
        float h = height / k;
        if (!WebGif.large(g, url, w / 2, (h - 34) / 2 + 4, w - 40, h - 60)) {
            Draw.centre(g, Draw.Face.TEXT, "Loading", w / 2, h / 2, 8, Theme.MUTED);
        }
        float mx = mouseX / k;
        float my = mouseY / k;
        Theme.solid(g, Util.getMillis() - copied < 1500 ? "Copied" : "Copy link", w / 2 - 88, h - 27, 84, 20, 0xFF2F5FA8, true, Theme.over(mx, my, w / 2 - 88, h - 27, 84, 20), false);
        Theme.solid(g, "Close", w / 2 + 4, h - 27, 84, 20, Theme.RED, true, Theme.over(mx, my, w / 2 + 4, h - 27, 84, 20), false);
        g.flush();
        Draw.scale = before;
        g.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        float k = k();
        float w = width / k;
        float h = height / k;
        float mx = (float) mouseX / k;
        float my = (float) mouseY / k;
        if (Theme.over(mx, my, w / 2 - 88, h - 27, 84, 20)) {
            minecraft.keyboardHandler.setClipboard(url);
            copied = Util.getMillis();
        } else if (!Theme.over(mx, my, (w - WebGif.SHOWN[0]) / 2, (h - 34) / 2 + 4 - WebGif.SHOWN[1] / 2, WebGif.SHOWN[0], WebGif.SHOWN[1])) {
            onClose();
        }
        return true;
    }

    @Override
    public void onClose() {
        minecraft.setScreen(back);
    }

    @Override
    public void removed() {
        WebGif.drop(url);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
