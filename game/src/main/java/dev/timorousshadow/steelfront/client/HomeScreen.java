package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.net.StaffPacket;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Fit;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.lock.Seal;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerStatusPinger;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.fml.ModList;

public class HomeScreen extends Screen {
    public static final String ADDRESS = "play.steelfront.xyz";
    private static final ResourceLocation BACK = Steelfront.id("textures/home/back.png");
    private static final ResourceLocation TITLE = Steelfront.id("textures/home/title.png");
    private static final String[] NAMES = {"PLAY", "OPTIONS", "QUIT", "SEND GAME LOG"};
    private final long opened = Util.getMillis();
    private final ServerStatusPinger pinger = new ServerStatusPinger();
    private ServerData server;
    private boolean crashed;
    private float k = 1, mx, my;

    public HomeScreen() {
        super(Component.literal("Steelfront"));
    }

    public static boolean on() {
        return Seal.on() || Boolean.getBoolean("steelfront.home");
    }

    private static String address() {
        return Seal.on() && !net.minecraftforge.fml.loading.FMLEnvironment.production ? System.getProperty("steelfront.address", ADDRESS) : ADDRESS;
    }

    @Override
    protected void init() {
        crashed = Report.crashed();
        if (server == null) {
            server = new ServerData("Steelfront", address(), false);
            server.ping = -2;
            Util.ioPool().execute(() -> {
                try {
                    pinger.pingServer(server, () -> {
                    });
                } catch (Exception e) {
                    server.ping = -1;
                }
            });
        }
    }

    @Override
    public void tick() {
        pinger.tick();
    }

    @Override
    public void removed() {
        pinger.removeAll();
    }

    private float left() {
        return 34;
    }

    private float top(int i) {
        return 196 + i * 34 + (i > 0 ? 8 : 0);
    }

    private float high(int i) {
        return i == 0 ? 34 : 26;
    }

    private boolean over(int i) {
        return Theme.over(mx, my, left(), top(i), 172, high(i));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        float cover = Math.max(width / 1600f, height / 900f);
        int bw = Math.round(1600 * cover);
        int bh = Math.round(900 * cover);
        g.blit(BACK, (width - bw) / 2, (height - bh) / 2, bw, bh, 0, 0, 1600, 900, 1600, 900);
        k = Fit.base(width, height);
        mx = mouseX / k;
        my = mouseY / k;
        float h = height / k;
        float w = width / k;
        float before = Draw.scale;
        g.flush();
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        g.pose().translate(0, (h - 360) / 2, 0);
        my -= (h - 360) / 2;
        Draw.scale = k;
        Draw.sideways(g, 0, -(h - 360) / 2, Math.min(w, 330), h, 0xE00A0A0D, 0x000A0A0D);
        float t = Math.min(1, (Util.getMillis() - opened) / 450f);
        float ease = 1 - (1 - t) * (1 - t) * (1 - t);
        g.pose().pushPose();
        g.pose().translate(left() - 4 - (1 - ease) * 18, 26, 0);
        g.pose().scale(180 / 786f, 180 / 786f, 1);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(TITLE, 0, 0, 0, 0, 786, 486, 786, 486);
        g.pose().popPose();
        Draw.text(g, Face.PIXEL, status(), left() + 11, 164, 7.4f, Theme.WHITE);
        Draw.rhomb(g, left() + 3.5f, 167.4f, 3, 1.2f, server.ping > 0 ? Theme.GREEN : server.ping == -2 ? Theme.YELLOW : Theme.RED);
        for (int i = 0; i < NAMES.length; i++) {
            Theme.solid(g, i == 3 && crashed ? "SEND CRASH LOG" : NAMES[i], left(), top(i), 172, high(i), i == 0 ? Theme.RED : i == 3 && crashed ? 0xFFB07A18 : 0xFF33323C, true, over(i), false);
        }
        g.flush();
        g.pose().popPose();
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        String version = "Steelfront " + ModList.get().getModFileById(Steelfront.ID).versionString();
        Draw.text(g, Face.TEXT, version, left(), h - 15, 6.2f, 0xFFB9B8C4);
        String owner = "Not an official Minecraft product. Not approved by Mojang or Microsoft.";
        Draw.right(g, Face.TEXT, owner, w - 12, h - 15, 6.2f, 0xFFD6D5DE);
        g.flush();
        g.pose().popPose();
        Draw.scale = before;
    }

    private String status() {
        if (server.ping > 0) {
            String count = server.players == null ? "" : server.players.online() + " of " + server.players.max() + " players";
            return count.isEmpty() ? "Server online" : "Online, " + count;
        }
        return server.ping == -2 ? "Checking the server" : "Server offline";
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (int i = 0; i < NAMES.length && button == 0; i++) {
            if (over(i)) {
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
                press(i);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void press(int i) {
        if (i == 0) {
            join(this);
        } else if (i == 1) {
            minecraft.setScreen(new OptionsScreen(this, minecraft.options));
        } else if (i == 3) {
            minecraft.setScreen(new ReportScreen(this));
        } else {
            minecraft.stop();
        }
    }

    public static boolean dev;

    public static void move(dev.timorousshadow.steelfront.net.MovePacket packet) {
        Minecraft mc = Minecraft.getInstance();
        ServerData now = mc.getCurrentServer();
        if (now == null) {
            return;
        }
        String to = ServerAddress.parseString(now.ip).getHost() + ":" + packet.port();
        mc.tell(() -> {
            if (mc.level != null) {
                mc.level.disconnect();
            }
            mc.clearLevel();
            dev = packet.dev();
            Screen home = on() ? new HomeScreen() : new net.minecraft.client.gui.screens.TitleScreen();
            ConnectScreen.startConnecting(home, mc, ServerAddress.parseString(to), new ServerData(packet.dev() ? "Steelfront dev" : "Steelfront", to, false), false);
        });
    }

    public static void tag(net.minecraft.client.gui.GuiGraphics g, float w) {
        if (dev && Minecraft.getInstance().getCurrentServer() != null) {
            Draw.rect(g, w - 72, 6, 66, 14, Theme.RED);
            Draw.centre(g, Face.PIXEL, "DEV SERVER", w - 39, 10, 6.4f, Theme.WHITE);
        }
        var staff = StaffPacket.now;
        if (staff.duty() || staff.hidden()) {
            String text = !staff.watching().isEmpty() ? "WATCHING " + staff.watching().toUpperCase(java.util.Locale.ROOT) + "   SNEAK TO STOP" : staff.duty() ? "STAFF MODE" + (staff.hidden() ? "   HIDDEN" : "   VISIBLE") : "HIDDEN";
            float tw = Draw.width(Face.PIXEL, text, 6.4f) + 16;
            Draw.rect(g, w / 2 - tw / 2, 40, tw, 14, 0xF02F5FA8);
            Draw.centre(g, Face.PIXEL, text, w / 2, 47 - Draw.half(Face.PIXEL, 6.4f), 6.4f, Theme.WHITE);
        }
    }

    public static void join(Screen from) {
        dev = false;
        ConnectScreen.startConnecting(from, Minecraft.getInstance(), ServerAddress.parseString(address()), new ServerData("Steelfront", address(), false), false);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == 257 || key == 335) {
            press(0);
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
