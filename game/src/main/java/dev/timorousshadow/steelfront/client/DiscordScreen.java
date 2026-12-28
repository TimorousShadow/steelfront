package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class DiscordScreen extends PaperScreen {
    public static final String LINK = "https://discord.gg/4rgySbWjzz";
    private static final String[] WHY = {"News and updates before anyone else", "Help from staff and other players", "Report a bug or suggest an idea", "Find a faction to join"};
    private static final int BLURPLE = 0xFF5865F2;
    private long copied;

    public DiscordScreen() {
        super(Component.literal("Discord"), 400, 230);
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Theme.title(g, "Discord", x + 18, y + 13, 18, Theme.RED);
        Theme.box(g, x + 18, y + 42, 144, 114, Theme.WELL);
        Draw.window(g, x + 18, y + 42, 144, 114);
        Draw.glow(g, x + 90, y + 99, 82, 62, 0x50F03A28);
        Draw.unwindow(g);
        g.flush();
        g.pose().pushPose();
        g.pose().translate(x + 26, y + 59.5f, 1);
        g.pose().scale(128 / 786f, 128 / 786f, 1);
        g.blit(Steelfront.id("textures/home/title.png"), 0, 0, 0, 0, 786, 486, 786, 486);
        g.pose().popPose();
        Draw.text(g, Face.PIXEL, "Join the community", x + 176, y + 46, 9, Theme.WHITE);
        for (int i = 0; i < WHY.length; i++) {
            Draw.diamond(g, x + 180, y + 70 + i * 16, 2.4f, Theme.RED);
            Draw.text(g, Face.TEXT, WHY[i], x + 189, y + 70 + i * 16 - Draw.half(Face.TEXT, 7.2f), 7.2f, 0xFFD5D4DE);
        }
        Theme.box(g, x + 176, y + 136, 206, 20, Theme.WELL);
        Draw.centre(g, Face.TEXT, LINK.substring(8), x + 279, y + 146 - Draw.half(Face.TEXT, 7.6f), 7.6f, Theme.WHITE);
        boolean done = Util.getMillis() - copied < 1600;
        Theme.solid(g, "", x + 18, y + 172, 238, 28, BLURPLE, true, over(x + 18, y + 172, 238, 28), false);
        float tw = Draw.width(Face.PIXEL, "Open Discord", 9);
        float left = x + 137 - (tw + 24) / 2;
        g.flush();
        g.pose().pushPose();
        g.pose().translate(left, y + 176, 1);
        g.pose().scale(18 / 96f, 18 / 96f, 1);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(Steelfront.id("textures/home/discord.png"), 0, 0, 0, 0, 96, 96, 96, 96);
        g.pose().popPose();
        Draw.text(g, Face.PIXEL, "Open Discord", left + 24, y + 185.2f - Draw.half(Face.PIXEL, 9), 9, Theme.WHITE);
        Theme.solid(g, done ? "Copied" : "Copy link", x + 262, y + 172, 120, 28, done ? 0xFF1E8A4C : 0xFF5B5A67, true, over(x + 262, y + 172, 120, 28), false);
    }

    @Override
    protected boolean press(int button) {
        if (over(x + 18, y + 172, 238, 28)) {
            click(1);
            Util.getPlatform().openUri(LINK);
            return true;
        }
        if (over(x + 262, y + 172, 120, 28)) {
            click(1.1f);
            minecraft.keyboardHandler.setClipboard(LINK);
            copied = Util.getMillis();
            return true;
        }
        return false;
    }
}
