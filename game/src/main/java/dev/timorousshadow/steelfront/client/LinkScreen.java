package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.LinkPacket;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

public class LinkScreen extends PaperScreen {
    private static final String[] WHAT = {"Discord tells us your ID and username", "You join the Steelfront Discord server", "You only do this once"};
    private static final int BLURPLE = 0xFF5865F2;
    private static String url = "";
    private long copied;
    private boolean opened;

    public LinkScreen() {
        super(Component.literal("Link Discord"), 360, 204);
    }

    public static void receive(LinkPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        url = packet.url().startsWith("https://steelfront.xyz/link/#") ? packet.url() : "";
        if (url.isEmpty() && mc.screen instanceof LinkScreen) {
            mc.setScreen(null);
        }
    }

    public static void tick(Minecraft mc) {
        if (mc.level == null) {
            url = "";
        } else if (!url.isEmpty() && !(mc.screen instanceof LinkScreen) && mc.getOverlay() == null) {
            mc.setScreen(new LinkScreen());
        }
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Theme.title(g, "Link Discord", x + 18, y + 13, 18, Theme.RED);
        Draw.text(g, Face.TEXT, "You need a linked Discord account to play here.", x + 18, y + 40, 8, Theme.WHITE);
        Theme.box(g, x + 18, y + 56, 324, 60, Theme.WELL);
        for (int i = 0; i < WHAT.length; i++) {
            Draw.diamond(g, x + 30, y + 69 + i * 17, 2.4f, Theme.RED);
            Draw.text(g, Face.TEXT, WHAT[i], x + 39, y + 69 + i * 17 - Draw.half(Face.TEXT, 7.4f), 7.4f, 0xFFD5D4DE);
        }
        Draw.centre(g, Face.TEXT, opened ? "Finish in your browser. You'll join by yourself." : "This opens a page in your browser.", x + 180, y + 125, 7.2f, opened ? 0xFFFFC43D : 0xFFB9B8C4);
        Theme.solid(g, "", x + 18, y + 142, 206, 28, BLURPLE, true, over(x + 18, y + 142, 206, 28), false);
        float left = x + 121 - (Draw.width(Face.PIXEL, "Open Discord", 9) + 24) / 2;
        g.flush();
        g.pose().pushPose();
        g.pose().translate(left, y + 146, 1);
        g.pose().scale(18 / 96f, 18 / 96f, 1);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(Steelfront.id("textures/home/discord.png"), 0, 0, 0, 0, 96, 96, 96, 96);
        g.pose().popPose();
        Draw.text(g, Face.PIXEL, "Open Discord", left + 24, y + 155.2f - Draw.half(Face.PIXEL, 9), 9, Theme.WHITE);
        boolean done = Util.getMillis() - copied < 1600;
        Theme.solid(g, done ? "Copied" : "Copy link", x + 230, y + 142, 112, 28, done ? 0xFF1E8A4C : 0xFF5B5A67, true, over(x + 230, y + 142, 112, 28), false);
        Draw.centre(g, Face.TEXT, "Don't share the link. To leave the server, press the X.", x + 180, y + 180, 6.8f, 0xFF92919E);
    }

    @Override
    protected boolean press(int button) {
        if (url.isEmpty()) {
            return false;
        }
        if (over(x + 18, y + 142, 206, 28)) {
            click(1);
            opened = true;
            Util.getPlatform().openUri(url);
            return true;
        }
        if (over(x + 230, y + 142, 112, 28)) {
            click(1.1f);
            minecraft.keyboardHandler.setClipboard(url);
            copied = Util.getMillis();
            opened = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void onClose() {
        url = "";
        if (minecraft.level != null) {
            minecraft.level.disconnect();
        }
        minecraft.clearLevel();
        minecraft.setScreen(HomeScreen.on() ? new HomeScreen() : new TitleScreen());
    }
}
