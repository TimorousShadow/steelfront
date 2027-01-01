package dev.timorousshadow.steelfront.client.god;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.client.Alert;
import dev.timorousshadow.steelfront.client.Layout;
import dev.timorousshadow.steelfront.client.Settings;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Fit;
import dev.timorousshadow.steelfront.god.GodView;
import dev.timorousshadow.steelfront.god.Stage;
import dev.timorousshadow.steelfront.net.GodPackets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

public final class GodHud {
    public static boolean speaking;
    public static String line = "";
    public static float tall;
    private static final String[] WIND = {"south", "south west", "west", "north west", "north", "north east", "east", "south east"};
    private static Stage stage = Stage.NONE;
    private static GodView last = GodView.NONE;
    private static long began, ended, ticked;
    private static float lent = -1, base;
    private static int cue;

    record Aim(float far, float turn, String wind, boolean here) {
        String distance() {
            return here ? String.format(java.util.Locale.ROOT, "%,d m", Math.round(far)) : "Overworld";
        }
    }

    private GodHud() {
    }

    public static void start() {
        HudVoice.load();
        GodPackets.Say.listener = HudVoice::say;
        MinecraftForge.EVENT_BUS.addListener(GodHud::tick);
        MinecraftForge.EVENT_BUS.addListener(GodHud::leave);
    }

    private static void leave(ClientPlayerNetworkEvent.LoggingOut event) {
        HudVoice.clear();
        HudStone.clear();
        GodView.now = last = GodView.NONE;
        GodView.at = GodView.turned = 0;
        stage = Stage.NONE;
        began = ended = 0;
        tall = 0;
        lent = -1;
    }

    public static float duck() {
        return HudVoice.duck();
    }

    public static boolean loud() {
        long age = System.currentTimeMillis() - began;
        LocalPlayer p = Minecraft.getInstance().player;
        if (p != null && stage != Stage.NONE && stage != Stage.SIGNAL && p.level().dimension() == net.minecraft.world.level.Level.OVERWORLD && last.inside(p.getX(), p.getZ())) {
            return true;
        }
        return stage == Stage.SIGNAL && age < 6000 || (stage == Stage.WON || stage == Stage.LOST) && age < HudStone.BANNER * 1000;
    }

    private static void ring(SoundEvent sound, float pitch, float volume) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
    }

    private static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.player == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (mc.isPaused()) {
            long gone = ticked == 0 ? 0 : now - ticked;
            began += gone;
            HudVoice.hold(gone);
            ticked = now;
            return;
        }
        ticked = now;
        HudVoice.tick(mc, now);
        GodView v = GodView.now;
        if (v.stage() != stage) {
            long spent = Math.max(0, v.total() - v.left()) * 50L;
            boolean late = stage == Stage.NONE;
            boolean known = late && v.stage() == Stage.SIGNAL && last.x() == v.x() && last.z() == v.z();
            boolean over = v.stage() == Stage.WON || v.stage() == Stage.LOST;
            began = known ? now - 7000 : late && over ? now - 60_000 : late && v.stage() == Stage.AWAKENING && spent > 3000 ? now - spent : now;
            cue = now - began > 1000 ? 9 : 0;
            if (v.stage() == Stage.NONE) {
                ended = now;
            } else if (v.stage() == Stage.SIGNAL && spent < 8000) {
                ring(Content.sound("alarm"), 0.6f, 0.45f);
            }
            if (v.stage() == Stage.AWAKENING) {
                HudStone.clear();
            }
            stage = v.stage();
        }
        if (stage != Stage.NONE) {
            last = v;
        }
        if (stage == Stage.AWAKENING) {
            long age = now - began;
            int[] at = {0, 180, 360, 620, 1000, 1400, 1950};
            while (cue < at.length && age >= at[cue]) {
                switch (cue++) {
                    case 0 -> ring(SoundEvents.GLASS_BREAK, 0.5f, 0.5f);
                    case 1 -> ring(SoundEvents.DEEPSLATE_BREAK, 0.7f, 0.9f);
                    case 2 -> ring(SoundEvents.DEEPSLATE_BREAK, 0.5f, 1);
                    case 3, 4, 5 -> ring(SoundEvents.SAND_FALL, 0.5f + cue * 0.05f, 1);
                    default -> ring(SoundEvents.BELL_RESONATE, 0.6f, 0.7f);
                }
            }
        }
        if (stage == Stage.FIGHT && v.inside(mc.player.getX(), mc.player.getZ())) {
            hush(mc);
        }
    }

    static void hush(Minecraft mc) {
        var song = mc.getSituationalMusic();
        if (song != null && mc.getMusicManager().isPlayingMusic(song)) {
            mc.getMusicManager().stopPlaying(song);
        }
    }

    static float left(GodView v, long now) {
        return Math.max(0, v.left() / 20f - Math.max(0, now - GodView.at) / 1000f);
    }

    private static Aim aim(Minecraft mc, LocalPlayer p, GodView v) {
        double dx = v.x() - p.getX(), dz = v.z() - p.getZ();
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        return new Aim((float) Math.hypot(dx, dz), yaw - mc.gameRenderer.getMainCamera().getYRot(), WIND[Math.floorMod(Math.round(yaw / 45), 8)], p.level().dimension() == Level.OVERWORLD);
    }

    public static void render(GuiGraphics g, float partial, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        tall = 0;
        if (p == null || mc.options.hideGui || Draw.shader == null) {
            return;
        }
        long now = System.currentTimeMillis();
        boolean gone = stage == Stage.NONE && now - ended > 450;
        if (gone && !HudVoice.shown(now)) {
            return;
        }
        float k = Fit.base(width, height) * Settings.get().size;
        float w = width / k, h = height / k, before = Draw.scale;
        g.flush();
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        g.pose().translate(0, 0, 30);
        Draw.scale = k;
        if (!gone) {
            if (Alert.used != lent) {
                base = Alert.used;
            }
            float top = p.isSpectator() ? 8 : Layout.ALL.get("alert").spot().at(w, h)[1] + base;
            boolean tab = mc.options.keyPlayerList.isDown();
            Aim aim = aim(mc, p, last);
            tall = draw(g, w, h, top, last, aim, now, now - began, stage == Stage.NONE ? (now - ended) / 450f : 0, tab, aim.here && last.inside(p.getX(), p.getZ()));
            if (!Layout.moved("alert") && !tab && tall > 0) {
                Alert.used = lent = base + tall + 0.013f;
            } else {
                lent = -1;
            }
        }
        var vehicle = dev.timorousshadow.steelfront.client.VehicleControl.riding();
        HudVoice.draw(g, w, h - (vehicle != null && vehicle.spec.flight != null ? 134 : vehicle != null ? 98 + 20 / k : Math.max(92, 78 / k + 6)), now);
        g.flush();
        g.pose().popPose();
        Draw.scale = before;
    }

    static float draw(GuiGraphics g, float w, float h, float top, GodView v, Aim aim, long now, long age, float out, boolean tab, boolean inside) {
        float in = Mth.clamp(age / 420f, 0, 1);
        float slide = (v.stage() == Stage.SIGNAL ? (1 - in) * (1 - in) : 0) + out * out;
        float left = left(v, now), y = top - slide * 72, t = age / 1000f;
        float high = switch (v.stage()) {
            case SIGNAL, AWAKENING -> 52;
            case FIGHT -> 54;
            default -> 0;
        };
        switch (v.stage()) {
            case SIGNAL -> {
                if (!tab) {
                    HudSignal.panel(g, w / 2 - HudSignal.WIDE / 2, y, v, left, aim, now, 0);
                }
                if (t < 6 && out == 0) {
                    HudSignal.announce(g, w, h, Math.max(h * 0.36f, top + high + 48), v, aim, now, t);
                }
            }
            case AWAKENING -> {
                if (!tab) {
                    HudStone.awake(g, w, y, v, left, aim, now, t);
                }
            }
            case FIGHT -> {
                if (!tab) {
                    HudStone.fight(g, w, y, v, left, aim, now, t, inside);
                }
                if (v.quiet() > 0 && inside && out == 0) {
                    HudStone.silence(g, w, h, Math.max(h / 2 - 54, top + high + 8), v.quiet() / 20f - (now - GodView.at) / 1000f, now);
                }
            }
            default -> {
                if (t < HudStone.BANNER && out == 0) {
                    HudStone.banner(g, w, Math.max(h * 0.36f, top + 56), v.stage() == Stage.WON, t);
                } else if (!tab && left > 0 && inside) {
                    HudStone.after(g, w, y, left);
                    high = 20;
                }
            }
        }
        return tab || high == 0 ? 0 : (high + 8) * (1 - slide);
    }

    static float roll(long n) {
        long a = n * 0x9E3779B97F4A7C15L;
        a = (a ^ a >>> 30) * 0xBF58476D1CE4E5B9L;
        a = (a ^ a >>> 27) * 0x94D049BB133111EBL;
        return ((a ^ a >>> 31) >>> 40) / (float) (1 << 24);
    }

    static float ease(float t) {
        float c = 1 - Mth.clamp(t, 0, 1);
        return 1 - c * c * c;
    }

    static void band(GuiGraphics g, float cx, float y, float half, float high, int colour) {
        float core = half * 0.56f;
        int clear = colour & 0xFFFFFF;
        Draw.sideways(g, cx - half, y, half - core, high, clear, colour);
        Draw.rect(g, cx - core, y, core * 2, high, colour);
        Draw.sideways(g, cx + core, y, half - core, high, colour, clear);
    }

    static String clock(float left) {
        int s = Mth.ceil(left);
        return String.format(java.util.Locale.ROOT, "%02d:%02d", Math.min(99, s / 60), s % 60);
    }

    static void arrow(GuiGraphics g, float x, float y, float r, float turn, int colour) {
        double a = Math.toRadians(turn);
        float c = (float) Math.cos(a), s = (float) Math.sin(a);
        float[][] half = {{0, -1, 0.72f, 0.8f, 0, 0.38f}, {0, -1, 0, 0.38f, -0.72f, 0.8f}};
        for (int i = 0; i < 2; i++) {
            float[] p = new float[6];
            for (int j = 0; j < 3; j++) {
                float px = half[i][j * 2] * r, py = half[i][j * 2 + 1] * r;
                p[j * 2] = x + px * c - py * s;
                p[j * 2 + 1] = y + px * s + py * c;
            }
            Draw.convex(g, i == 0 ? Draw.mix(colour, colour & 0xFF000000, 0.28f) : colour, p);
        }
    }
}
