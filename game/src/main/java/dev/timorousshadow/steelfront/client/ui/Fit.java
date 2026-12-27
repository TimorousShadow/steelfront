package dev.timorousshadow.steelfront.client.ui;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;

public final class Fit {
    public static final float WIDE = 640, TALL = 360;

    private Fit() {
    }

    public static float chosen() {
        Minecraft mc = Minecraft.getInstance();
        Window window = mc.getWindow();
        return (float) Math.min(1, window.getGuiScale() / Math.max(1, window.calculateScale(0, mc.isEnforceUnicode())));
    }

    public static float base(float width, float height) {
        return Math.min(width / WIDE, height / TALL) * chosen();
    }

    public static float base() {
        Window window = Minecraft.getInstance().getWindow();
        return base(window.getGuiScaledWidth(), window.getGuiScaledHeight());
    }

    public static float backdrop() {
        return Math.min(1, Minecraft.getInstance().options.textBackgroundOpacity().get().floatValue() * 2);
    }
}
