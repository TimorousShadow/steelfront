package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.ballistics.Frame;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Fit;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Parts;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.item.GunItem;
import dev.timorousshadow.steelfront.net.HitReportPacket;
import dev.timorousshadow.steelfront.vehicle.VehicleAction;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class Hud {
    private record Hint(KeyMapping key, String text) {
    }

    static final net.minecraft.resources.ResourceLocation ICONS = new net.minecraft.resources.ResourceLocation("textures/gui/icons.png");
    private static final float BELT = 212;
    private static final Matrix4f VIEW = new Matrix4f();
    private static final String[] POINTS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
    private static Vec3 eye = Vec3.ZERO;
    private static HitReportPacket report;
    private static long reportAt;
    private static float card, speed, fuel, pick, hurt;
    private static float lastHealth;
    private static ItemStack named = ItemStack.EMPTY;
    private static long namedAt;

    private Hud() {
    }

    public static void remember(Matrix4f projection, Matrix4f pose, Vec3 camera) {
        VIEW.set(projection).mul(pose);
        eye = camera;
    }

    public static void receive(HitReportPacket packet) {
        report = packet;
        reportAt = Util.getMillis();
    }

    private static float fit(int width, int height) {
        return Fit.base(width, height) * Settings.get().size;
    }

    public static int chatLift() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.isSpectator()) {
            return 0;
        }
        float k = fit(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
        return VehicleControl.riding() != null ? Math.max(0, (int) (108 * k) - 40) : Settings.get().footHud ? Math.max(0, (int) (24 * k) - 10) : 0;
    }

    static Vec3 eye() {
        return eye;
    }

    static float[] project(Vec3 at, float w, float h) {
        Vector4f v = new Vector4f((float) (at.x - eye.x), (float) (at.y - eye.y), (float) (at.z - eye.z), 1).mul(VIEW);
        return v.w <= 0.01f ? null : new float[]{(v.x / v.w * 0.5f + 0.5f) * w, (0.5f - v.y / v.w * 0.5f) * h};
    }

    public static void render(ForgeGui gui, GuiGraphics g, float partial, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui || player.isSpectator() || GunKeys.refitting(mc.screen) || mc.screen instanceof WheelScreen || mc.screen instanceof PaperScreen && !(mc.screen instanceof SettingsScreen) || Draw.shader == null) {
            return;
        }
        float k = fit(width, height);
        float w = width / k;
        float h = height / k;
        float before = Draw.scale;
        g.flush();
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        Draw.scale = k;
        float ease = 1 - (float) Math.pow(0.72, mc.getDeltaFrameTime() * 2);
        Overhead.render(g, partial, w, h);
        g.pose().translate(0, 0, 60);
        VehicleEntity vehicle = VehicleControl.riding();
        if (vehicle != null) {
            boolean gunner = vehicle.controlsGun(player);
            boolean sighted = VehicleControl.zoom(partial) > 0.6f;
            if (!sighted && mc.screen == null) {
                Trail.points(g, player, partial, w, h);
            }
            if (gunner) {
                sights(g, vehicle, partial, sighted, w, h);
            }
            if (!sighted) {
                Layout.draw(g, "compass", w, h, () -> compass(g, vehicle, player, partial, w));
            }
            Layout.draw(g, "engine", w, h, () -> instruments(g, vehicle, ease, h));
            if (vehicle.spec.flight != null) {
                Layout.draw(g, "flight", w, h, () -> flight(g, vehicle, partial, h));
            }
            if (gunner) {
                Layout.draw(g, "shells", w, h, () -> ammunition(g, vehicle, ease, w, h));
            }
            Layout.draw(g, "crew", w, h, () -> repeater(g, vehicle, player, partial, w, h));
            Layout.draw(g, "hints", w, h, () -> hints(g, vehicle, player, w, h));
        } else if (Optics.on()) {
            Optics.view(g, player, w, h);
        } else {
            boolean gun = player.getMainHandItem().getItem() instanceof GunItem;
            if (gun) {
                reticle(g, player, partial, w, h);
            }
            GunKeys.draw(g, player, partial, w, h);
            if (mc.screen == null) {
                Holo.hud(g, player, w, h);
            }
            final VehicleEntity looking = VehicleControl.looking;
            card = looking == null ? 0 : card + (1 - card) * ease;
            if (looking != null) {
                if (Settings.get().callouts) {
                    callouts(g, looking, partial, w, h);
                }
                Layout.draw(g, "card", w, h, () -> plate(g, looking, partial, w, h));
                prompt(g, looking, player, w, h);
            }
            if (Settings.get().footHud) {
                if (mc.screen == null) {
                    Trail.draw(g, player, partial, w, h);
                }
                if (QuestScreen.active() && !(mc.screen instanceof TutorialScreen)) {
                    Layout.draw(g, "quest", w, h, () -> QuestScreen.card(g, w, h));
                }
                if (!EventHud.shown(player).isEmpty()) {
                    Layout.draw(g, "events", w, h, () -> EventHud.draw(g, player, w, h));
                }
                Layout.draw(g, "vitals", w, h, () -> vitals(g, player, ease, w, h));
                Vitals.draw(g, player, w, h);
                Layout.draw(g, "hotbar", w, h, () -> belt(g, player, partial, ease, w, h));
                if (mc.screen == null || mc.screen instanceof LayoutScreen) {
                    Layout.draw(g, "map", w, h, () -> Radar.draw(g, player, partial));
                }
                if (looking == null) {
                    if (!Vitals.down()) {
                        LookAt.render(g, player, w, h);
                    }
                }
                Layout.draw(g, "heading", w, h, () -> compass(g, null, player, partial, w));
            }
            if (gun) {
                Layout.draw(g, "weapon", w, h, () -> magazine(g, Rounds.of((GunItem) player.getMainHandItem().getItem(), player.getMainHandItem(), player, partial), player, w, h));
            } else if (GunKeys.holding()) {
                Rounds rounds = GunKeys.rounds(player);
                if (rounds != null) {
                    Layout.draw(g, "weapon", w, h, () -> magazine(g, rounds, player, w, h));
                }
            }
        }
        Optics.marks(g, player, w, h);
        Alert.render(g, player, partial, w, h, Layout.ALL.get("alert").spot().at(w, h)[1]);
        Notice.render(g, partial, w, h);
        boolean feed = KillFeed.any();
        if (NowPlaying.any()) {
            Layout.draw(g, "playing", w, h, () -> NowPlaying.draw(g, w, h));
        }
        if (feed) {
            Layout.draw(g, "feed", w, h, () -> KillFeed.draw(g, w - 8, KillFeed.base(h)));
        }
        HomeScreen.tag(g, w);
        Extras.render(g, player, partial, w, h);
        if (!Optics.on()) {
            Optics.health(g, player, partial, w / 2 - BELT / 2, w, h);
        }
        DevPanel.overlay(g, w, h);
        RadHud.render(g, player, w, h);
        if (report != null) {
            Layout.draw(g, "hits", w, h, () -> hits(g, w, h));
        }
        g.flush();
        g.pose().popPose();
        Draw.scale = before;
        g.pose().pushPose();
        g.pose().translate(0, 0, 60);
        Chat.hud(g, height, vehicle == null ? 0 : (vehicle.spec.flight != null ? 134 : 98) * k, w * k / 2 - 112 * k, k);
        g.pose().popPose();
    }

    private static float glass() {
        return Layout.glass();
    }

    private static void sights(GuiGraphics g, VehicleEntity vehicle, float partial, boolean sighted, float w, float h) {
        float cx = w / 2;
        float cy = h / 2;
        Frame frame = vehicle.frame(partial);
        Vec3 muzzle = frame.gunToWorld(vehicle.spec.turret.muzzle);
        Specs.Round round = Specs.ROUNDS.get(vehicle.shell());
        double distance = Math.max(30, vehicle.range() > 0 ? vehicle.range() : 120);
        double t = distance / round.velocity;
        float[] at = project(muzzle.add(frame.gunDirection().scale(distance)).add(0, vehicle.range() > 0 ? -0.5 * round.gravity * t * t : 0, 0), w, h);
        boolean empty = vehicle.ammo(vehicle.shell()) == 0 || vehicle.health("gun") <= 0;
        float ready = empty ? 0 : 1 - vehicle.reload() / (float) Math.max(1, vehicle.reloadTime());
        if (sighted) {
            float r = h * 0.46f;
            Draw.arc(g, cx, cy, r, w, 0, 360, 0xFF050605);
            Draw.arc(g, cx, cy, r - 14, r - 7, 0, 360, 0x20050605);
            Draw.arc(g, cx, cy, r - 7, r + 1, 0, 360, 0x50050605);
            int ink = 0xF00B0D0A;
            int halo = 0x48FFFFFF;
            Draw.line(g, cx - r + 6, cy, cx - 16, cy, 2.4f, halo);
            Draw.line(g, cx + 16, cy, cx + r - 6, cy, 2.4f, halo);
            Draw.line(g, cx, cy + 16, cx, cy + r - 40, 2.4f, halo);
            Draw.line(g, cx - r + 6, cy, cx - 16, cy, 0.9f, ink);
            Draw.line(g, cx + 16, cy, cx + r - 6, cy, 0.9f, ink);
            Draw.line(g, cx, cy + 16, cx, cy + r - 40, 0.9f, ink);
            Draw.convex(g, ink, cx, cy, cx + 4, cy + 8, cx - 4, cy + 8);
            for (int i = 1; i <= 8; i++) {
                float half = i % 2 == 0 ? 6 : 3;
                for (int s = -1; s <= 1; s += 2) {
                    float x = cx + s * (16 + i * 13);
                    Draw.line(g, x, cy - half, x, cy + half, 0.8f, ink);
                    if (i % 2 == 0) {
                        mark(g, String.valueOf(i * 4), x, cy + 9.5f, ink);
                    }
                }
                if (i <= 6) {
                    float y = cy + 14 + i * 12;
                    Draw.line(g, cx - half, y, cx + half, y, 0.8f, ink);
                    if (i % 2 == 0) {
                        mark(g, String.valueOf(i * 2), cx + 13, y - 2.2f, ink);
                    }
                }
            }
            String range = vehicle.range() == 0 ? "---" : String.format("%03d", vehicle.range());
            Theme.plate(g, cx - 36, cy - r + 9, 72, 20, 1);
            Theme.title(g, range, cx - 29, cy - r + 13.5f, 10.5f, vehicle.range() == 0 ? Theme.MUTED : Theme.YELLOW);
            Draw.text(g, Face.PIXEL, "metres", cx + 1, cy - r + 17f, 7, Theme.WHITE);
        } else {
            Draw.disc(g, cx, cy, 1.9f, 0x80000000);
            Draw.disc(g, cx, cy, 1.3f, 0xFFFFFFFF);
        }
        if (at != null) {
            int colour = empty ? Theme.RED : ready < 1 ? Theme.YELLOW : 0xFFFFFFFF;
            Draw.rhomb(g, at[0], at[1], 9, 3, 0x80000000);
            Draw.rhomb(g, at[0], at[1], 9, 1.5f, Draw.fade(colour, ready < 1 ? 0.35f : 1));
            if (ready < 1) {
                Parts.bar(g, at[0] - 9, at[1] + 13, 18, 2, ready, 0xA0000000, colour);
            }
        }
    }

    private static void mark(GuiGraphics g, String text, float x, float y, int ink) {
        float half = Draw.width(Face.BOLD, text, 6) / 2;
        Draw.round(g, x - half - 1.8f, y - 1.6f, half * 2 + 3.6f, 7.6f, 1.6f, 0x70FFFFFF);
        Draw.centre(g, Face.BOLD, text, x, y, 6, ink);
    }

    private static void compass(GuiGraphics g, VehicleEntity vehicle, LocalPlayer player, float partial, float w) {
        float cx = w / 2;
        float half = 112;
        float y = 9;
        int rim = 0xFFAFC0FF;
        Draw.rect(g, cx - half - 1.6f, y - 1.6f, half * 2 + 3.2f, 19.2f, Draw.fade(rim, glass()));
        Draw.rect(g, cx - half, y, half * 2, 16, Draw.fade(0xFF0A0D1E, glass()));
        float look = Mth.wrapDegrees(player.getViewYRot(partial) + 180);
        float per = half / 58;
        for (int a = 0; a < 360; a += 5) {
            float d = Mth.wrapDegrees(a - look) * per;
            float edge = Mth.clamp((half - Math.abs(d)) / 26, 0, 1);
            if (edge <= 0) {
                continue;
            }
            boolean named = a % 45 == 0;
            if (named) {
                edge = Mth.clamp((half - Math.abs(d) - Draw.width(Face.TITLE, POINTS[a / 45], 8) / 2 - 2) / 16, 0, 1);
                if (edge <= 0) {
                    continue;
                }
                Draw.centre(g, Face.TITLE, POINTS[a / 45], cx + d, y + 4, 8, Draw.fade(a == 0 ? Theme.RED : Theme.WHITE, edge));
            } else if (a % 15 == 0) {
                edge = Mth.clamp((half - Math.abs(d) - Draw.width(Face.PIXEL, String.valueOf(a), 5.6f) / 2 - 2) / 16, 0, 1);
                if (edge <= 0) {
                    continue;
                }
                Draw.centre(g, Face.PIXEL, String.valueOf(a), cx + d, y + 6.2f, 5.6f, Draw.fade(0xFF8E9AD0, edge));
            } else {
                Draw.rect(g, cx + d - 0.4f, y + 12, 0.8f, 4, Draw.fade(0xFF4A57A8, edge));
            }
        }
        Draw.diamond(g, cx, y - 1, 5.4f, rim);
        Draw.diamond(g, cx, y - 1, 3.4f, 0xFF4257E8);
        if (vehicle == null) {
            return;
        }
        float hull = Mth.wrapDegrees(Mth.rotLerp(partial, vehicle.yRotO, vehicle.getYRot()) + 180 - look) * per;
        float hx = cx + Mth.clamp(hull, -half + 12, half - 12);
        Draw.convex(g, 0xFF4257E8, hx - 3, y + 21, hx, y + 17.6f, hx + 3, y + 21);
        Draw.rect(g, hx - 12, y + 21, 24, 9, 0xFF4257E8);
        Draw.centre(g, Face.PIXEL, "Hull", hx, y + 23.4f, 6.2f, Theme.WHITE);
    }

    private static void instruments(GuiGraphics g, VehicleEntity vehicle, float ease, float h) {
        speed += (Math.abs(vehicle.kmh()) - speed) * ease;
        fuel += (vehicle.fuel() - fuel) * ease;
        float x = 8;
        float y = h - 92;
        Theme.plate(g, x, y, 204, 84, glass());
        boolean dead = vehicle.health("engine") <= 0;
        boolean dry = vehicle.fuel() <= 0;
        String state = vehicle.burning() ? "On fire" : dead ? "Engine dead" : dry ? "No fuel" : vehicle.engineOn() ? "Running" : "Engine off";
        boolean bad = vehicle.burning() || dead || dry;
        Draw.text(g, Face.PIXEL, "Engine", x + 9, y + 9.4f, 8, Theme.WHITE);
        Theme.tag(g, state, x + 48, y + 7, bad ? Theme.RED : vehicle.engineOn() ? 0xFF1E8A4C : Theme.YELLOW, bad || vehicle.engineOn() ? Theme.WHITE : 0xFF3A2A08);
        String text = String.valueOf(Math.round(speed));
        Theme.title(g, text, x + 9, y + 23, 25, Theme.WHITE);
        Draw.text(g, Face.PIXEL, "km/h", x + 14 + Draw.width(Face.TITLE, text, 25), y + 41, 8, Theme.MUTED);
        float share = fuel / vehicle.spec.fuel;
        int colour = share > 0.15f ? Theme.GREEN : Theme.RED;
        Draw.text(g, Face.PIXEL, "Fuel", x + 9, y + 56.6f, 6.6f, Theme.WHITE);
        Draw.right(g, Face.PIXEL, Math.round(share * 100) + " %", x + 124, y + 56.6f, 6.6f, Theme.WHITE);
        Parts.bar(g, x + 9, y + 64, 115, 3.4f, share, 0xFF2A2B33, colour);
        Draw.text(g, Face.PIXEL, Math.round(fuel) + " / " + Math.round(vehicle.spec.fuel) + " L", x + 9, y + 71.6f, 6, 0xFFC9C8D2);
        boolean flash = Util.getMillis() / 350 % 2 == 0;
        String[][] lamps = vehicle.spec.flight != null ? airLamps(vehicle) : vehicle.spec.boat || vehicle.spec.rail ? new String[][]{{"engine", "Engine"}, {"fuel_tank", "Tank"}} : !vehicle.spec.armed() ? new String[][]{{"engine", "Engine"}, {"fuel_tank", "Tank"}, {"left_track", vehicle.spec.wheeled ? "L wheels" : "L track"}, {"right_track", vehicle.spec.wheeled ? "R wheels" : "R track"}} : new String[][]{{"left_track", "L track"}, {"right_track", "R track"}, {"gun", "Gun"}, {"turret_ring", "Turret"}, {"ammo_rack", "Ammo"}};
        float ly = y + 7;
        if (vehicle.spec.wheeled) {
            lamps = java.util.Arrays.copyOf(lamps, lamps.length + 1);
            lamps[lamps.length - 1] = new String[]{"tread", "Tyres"};
        }
        float step = Math.min(14.4f, 72f / lamps.length);
        for (String[] lamp : lamps) {
            float c = lamp[0].equals("tread") ? Math.min(1, 0.05f + vehicle.tread() * 2) : vehicle.condition(lamp[0]);
            boolean lit = c < 0.7f && (c > 0 || flash);
            Draw.rect(g, x + 134, ly, 63, step - 1.8f, Draw.fade(lit ? c <= 0 ? 0xFF5A1712 : 0xFF4B3A12 : 0xFF23242C, glass()));
            Draw.diamond(g, x + 141, ly + step / 2 - 0.9f, 2.6f, Theme.lamp(c));
            Draw.text(g, Face.PIXEL, lamp[1], x + 148, ly + step / 2 - 3.1f, 6.4f, c < 0.7f ? Theme.WHITE : 0xFFB9B8C4);
            ly += step;
        }
    }

    private static String[][] airLamps(VehicleEntity vehicle) {
        return vehicle.spec.modules.stream().filter(m -> !m.name.equals("engine")).map(m -> new String[]{m.name, Theme.label(m.name).replace("Main rotor", "Rotor").replace("Fuel tank", "Tank")}).toArray(String[][]::new);
    }

    private static void flight(GuiGraphics g, VehicleEntity vehicle, float partial, float h) {
        boolean heli = vehicle.spec.flight.heli();
        float height = Math.max(0, (float) vehicle.height());
        double climb = (vehicle.getY() - vehicle.yo) * 20;
        float top = 126;
        float base = h - 146;
        float gx = 22;
        float share = 1 - Mth.clamp(height / 160, 0, 1);
        float at = top + (base - top) * share;
        Draw.shaded(g, Face.PIXEL, "160 m", gx - 12, top - 11, 6.4f, Theme.WHITE);
        Draw.shaded(g, Face.PIXEL, "Ground", gx - 14, base + 6, 6.4f, Theme.WHITE);
        for (float dot = top; dot < base; dot += 3.4f) {
            Draw.rect(g, gx - 0.9f, dot, 1.8f, 2, dot < at ? 0xB0D8D8E0 : Theme.GREEN);
        }
        int light = height < 15 && climb < -4 ? Theme.RED : Theme.GREEN;
        Draw.diamond(g, gx, at, 6.6f, 0xB0101115);
        Draw.rhomb(g, gx, at, 6, 1, light);
        Draw.diamond(g, gx, at, 2.8f, light);
        Draw.convex(g, light, gx + 10, at, gx + 14, at - 3, gx + 14, at + 3);
        String metres = Math.round(height) + " m";
        Draw.text(g, Face.TITLE, metres, gx + 18.8f, at - 5.2f, 10, 0x90000000);
        Draw.text(g, Face.TITLE, metres, gx + 18, at - 6, 10, Theme.WHITE);
        Draw.shaded(g, Face.PIXEL, String.format("%+.0f m/s", climb), gx + 18, at + 7, 6.6f, light);
        float y = h - 128;
        Theme.plate(g, 8, y, 204, 30, glass());
        float power = Mth.clamp((float) vehicle.throttle(), 0, 1);
        Draw.text(g, Face.PIXEL, vehicle.spec.flight.balloon() ? "Burner" : heli ? "Rotor" : "Throttle", 17, y + 7, 7, Theme.WHITE);
        Draw.right(g, Face.PIXEL, Math.round(power * 100) + " %", 168, y + 7, 7, Theme.WHITE);
        Parts.bar(g, 17, y + 17, 151, 4, power, 0xFF2A2B33, Theme.GREEN);
        float cx = 191;
        float cy = y + 15;
        float roll = -Mth.lerp(partial, vehicle.bodyRollO, vehicle.bodyRoll);
        float pitch = Mth.clamp(Mth.lerp(partial, vehicle.bodyPitchO, vehicle.bodyPitch) * 0.2f, -8, 8);
        Draw.disc(g, cx, cy, 12.6f, 0xFF43424F);
        Draw.disc(g, cx, cy, 11.4f, 0xFF4257E8);
        float edge = (float) Math.toDegrees(Math.acos(pitch / 11.4));
        double a = Math.toRadians(roll + 90);
        for (int i = 0; i < 12; i++) {
            double a0 = Math.toRadians(roll + 90 - edge + edge * 2 * i / 12);
            double a1 = Math.toRadians(roll + 90 - edge + edge * 2 * (i + 1) / 12);
            Draw.convex(g, 0xFF6B4A2C, cx + (float) Math.cos(a) * pitch, cy + (float) Math.sin(a) * pitch, cx + (float) Math.cos(a0) * 11.4f, cy + (float) Math.sin(a0) * 11.4f, cx + (float) Math.cos(a1) * 11.4f, cy + (float) Math.sin(a1) * 11.4f);
        }
        Draw.line(g, cx - 7, cy, cx - 2.6f, cy, 1.4f, Theme.WHITE);
        Draw.line(g, cx + 2.6f, cy, cx + 7, cy, 1.4f, Theme.WHITE);
        Draw.diamond(g, cx, cy, 1.6f, Theme.WHITE);
        if (!heli && !vehicle.onGround() && vehicle.speed() < vehicle.spec.flight.stall * 1.05f && height > 2) {
            Theme.title(g, "Stall", 72, y - 20, 14, Util.getMillis() / 250 % 2 == 0 ? Theme.RED : Theme.WHITE);
        }
    }

    private static void ammunition(GuiGraphics g, VehicleEntity vehicle, float ease, float w, float h) {
        List<String> shells = vehicle.spec.gun.shells;
        boolean air = vehicle.spec.flight != null;
        float cell = 44;
        float pw = cell * shells.size() + 58;
        float x = Math.max(220, w / 2 - pw / 2);
        float y = h - 46;
        int index = shells.indexOf(vehicle.shell());
        pick += (index - pick) * Math.min(1, ease * 1.4f);
        Draw.rect(g, x - 1, y - 1, pw + 2, 40, Draw.fade(0xFF08090B, glass()));
        for (int i = 0; i < shells.size(); i++) {
            Draw.vertical(g, x + i * cell + 0.6f, y + 0.6f, cell - 1.2f, 36.8f, Draw.fade(0xFF3A3B45, glass()), Draw.fade(0xFF2B2C35, glass()));
        }
        Draw.vertical(g, x + shells.size() * cell + 0.6f, y + 0.6f, 56.8f, 36.8f, Draw.fade(0xFF23242C, glass()), Draw.fade(0xFF1A1B21, glass()));
        float sx = x + pick * cell;
        Draw.rect(g, sx - 1, y - 4, cell + 2, 43, 0xFF8E1912);
        Draw.vertical(g, sx, y - 3, cell, 41, 0xFFF0392B, 0xFFBE2219);
        Draw.rect(g, sx, y - 3, cell, 1.4f, 0xFFFF7A6C);
        for (int i = 0; i < shells.size(); i++) {
            Specs.Round round = Specs.ROUNDS.get(shells.get(i));
            int count = vehicle.ammo(shells.get(i));
            float left = x + i * cell;
            boolean on = i == index;
            String label = Parts.shortName(shells.get(i));
            if (air) {
                Draw.item(g, new ItemStack(dev.timorousshadow.steelfront.Content.item(round.item)), left + 3, y + 5, 18);
            } else {
                Parts.shell(g, round.kind, left + 6, y + 4, 30, count == 0 ? 0.35f : 1);
            }
            Draw.lift(g, 220, () -> {
                Draw.right(g, Face.TITLE, String.valueOf(count), left + cell - 4, y + 7.6f, 10, count == 0 ? on ? Theme.WHITE : 0xFFFF6B5C : Theme.WHITE);
                String name = Draw.clip(Face.PIXEL, label, 6, air ? 40 : 28);
                Draw.right(g, Face.PIXEL, name, left + cell - 4, y + 26.6f, 6, on ? Theme.WHITE : 0xFFB9B8C4);
            });
        }
        float mx = x + shells.size() * cell + 7;
        int belt = vehicle.ammo(vehicle.spec.coax.round);
        Draw.text(g, Face.PIXEL, air ? "Gun" : "Coax", mx, y + 7.6f, 7, 0xFFB9B8C4);
        Theme.title(g, String.valueOf(belt), mx, y + 18.6f, 11, belt == 0 ? Theme.RED : Theme.WHITE);
        boolean dead = vehicle.health("gun") <= 0;
        boolean empty = vehicle.ammo(vehicle.shell()) == 0;
        float ready = empty || dead ? 0 : 1 - vehicle.reload() / (float) Math.max(1, vehicle.reloadTime());
        int colour = dead || empty ? Theme.RED : ready >= 1 ? 0xFF1FA463 : 0xFF4257E8;
        int light = Draw.mix(colour, 0xFFFFFFFF, 0.4f);
        String state = dead ? "Gun destroyed" : empty ? air ? "None left" : "No shells" : vehicle.reload() > 0 ? "Loading" : "Ready to fire";
        String side = vehicle.reload() > 0 && !dead && !empty ? String.format("%.1f s", vehicle.reload() / 20f) : Math.round(ready * 100) + "%";
        for (int pass = 0; pass < 2; pass++) {
            float off = pass == 0 ? 0.8f : 0;
            int ink = pass == 0 ? 0xA0000000 : light;
            Draw.text(g, Face.TITLE, state, x + off, y - 25 + off, 7, ink);
            Draw.right(g, Face.TITLE, side, x + pw + off, y - 25 + off, 7, ink);
        }
        Theme.stripes(g, x - 1, y - 16, pw + 2, 9, ready, colour, ready < 1 ? Util.getMillis() % 1000 / 50f : 0);
    }

    private static void repeater(GuiGraphics g, VehicleEntity vehicle, LocalPlayer player, float partial, float w, float h) {
        float pw = 164;
        float x = w - pw - 8;
        float y = h - 108;
        Theme.plate(g, x, y, pw, 100, glass());
        float vx = x + 6;
        float vy = y + 6;
        Draw.rect(g, vx, vy, 88, 88, 0xFF16181F);
        Draw.window(g, vx, vy, 88, 88);
        Draw.glow(g, vx + 44, vy + 44, 60, 60, 0x406FA8DC);
        Draw.unwindow(g);
        for (int i = 1; i < 8; i++) {
            Draw.rect(g, vx + i * 11, vy, 0.4f, 88, 0x12FFFFFF);
            Draw.rect(g, vx, vy + i * 11, 88, 0.4f, 0x12FFFFFF);
        }
        Theme.brackets(g, vx + 2, vy + 2, 84, 84, 8, 1.3f, 0xFF4A4D5C);
        Parts.plan(g, vehicle, vx + 44, vy + 44, 0.56f, partial, null);
        float lx = x + 100;
        String name = vehicle.spec.flight != null ? vehicle.spec.name.split(" ")[0] : vehicle.spec.name;
        Theme.title(g, name, lx, y + 8, Math.min(9, 9 * 57 / Draw.width(Face.TITLE, name, 9)), Theme.WHITE);
        for (int i = 0; i < vehicle.spec.seats.size(); i++) {
            Entity who = vehicle.occupant(i);
            float ry = y + 22 + i * 12.4f;
            Draw.rect(g, lx, ry, 58, 10.6f, Draw.fade(who == player ? Theme.RED : 0xFF23242C, glass()));
            Draw.diamond(g, lx + 6, ry + 5.3f, 2.3f, who != null ? Theme.WHITE : Theme.DIM);
            Draw.text(g, Face.PIXEL, Theme.label(vehicle.spec.seats.get(i).role), lx + 11.5f, ry + 3.2f, 6.2f, who != null ? Theme.WHITE : Theme.MUTED);
        }
        if (!player.getAbilities().instabuild) {
            float health = player.getHealth() / player.getMaxHealth();
            Draw.text(g, Face.PIXEL, "Health", lx, y + 80, 6.2f, Theme.WHITE);
            Draw.right(g, Face.PIXEL, String.valueOf(Mth.ceil(player.getHealth())), lx + 58, y + 80, 6.2f, Theme.WHITE);
            Parts.bar(g, lx, y + 88, 58, 3.4f, health, 0xFF2A2B33, Theme.lamp(health));
        }
    }

    private static void hints(GuiGraphics g, VehicleEntity vehicle, LocalPlayer player, float w, float h) {
        List<Hint> rows = new ArrayList<>();
        if (vehicle.seatOf(player) == vehicle.seat("driver")) {
            rows.add(new Hint(ClientSetup.ENGINE, vehicle.engineOn() ? "Stop engine" : "Start engine"));
        }
        if (vehicle.spec.flight != null && vehicle.seatOf(player) == vehicle.seat("driver")) {
            net.minecraft.client.Options o = Minecraft.getInstance().options;
            boolean heli = vehicle.spec.flight.heli();
            rows.add(new Hint(heli ? o.keyJump : o.keyUp, heli ? "Climb" : vehicle.spec.flight.glide ? "Winch launch" : "More throttle"));
            if (!vehicle.spec.flight.glide) {
                rows.add(new Hint(heli ? o.keySprint : o.keyDown, heli ? "Descend" : "Less throttle"));
            }
            if (vehicle.spec.job.equals("dust") || vehicle.spec.job.equals("drop")) {
                rows.add(new Hint(o.keyJump, vehicle.spec.job.equals("dust") ? "Spread bone meal" : "Drop a crate"));
            }
        }
        if (vehicle.controlsGun(player)) {
            rows.add(new Hint(ClientSetup.RELOAD, vehicle.spec.flight != null ? "Next weapon" : "Next shell"));
            if (vehicle.spec.flight == null) {
                rows.add(new Hint(ClientSetup.RANGE, "Measure range"));
            }
            rows.add(new Hint(ClientSetup.COAX, vehicle.spec.flight == null ? "Coaxial gun" : "Cannon"));
        }
        rows.add(new Hint(ClientSetup.WHEEL, "Actions"));
        rows.add(new Hint(ClientSetup.PAGE, "Vehicle page"));
        rows.add(new Hint(Minecraft.getInstance().options.keyShift, "Get out"));
        float y = h - 114 - rows.size() * 16.4f;
        for (Hint row : rows) {
            String key = Theme.name(row.key);
            Theme.hint(g, key, row.text, w - 8 - Theme.hintWidth(key, row.text), y, glass());
            y += 16.4f;
        }
    }

    private static void reticle(GuiGraphics g, LocalPlayer player, float partial, float w, float h) {
        float alpha = 1 - GunControl.aim(partial) * 1.6f;
        if (alpha <= 0.05f || GunControl.sprint(partial) >= 0.5f || !Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            return;
        }
        float moving = (float) Math.min(1.5, player.getDeltaMovement().horizontalDistance() * 9);
        float gap = 5 + (moving + GunControl.bloom()) * 7;
        cross(g, w / 2, h / 2, gap, alpha);
    }

    static void cross(GuiGraphics g, float cx, float cy, float gap, float alpha) {
        for (int pass = 0; pass < 2; pass++) {
            float t = pass == 0 ? 2.4f : 1.1f;
            int c = Draw.fade(pass == 0 ? 0x90000000 : 0xFFFFFFFF, alpha);
            Draw.line(g, cx - gap - 6, cy, cx - gap, cy, t, c);
            Draw.line(g, cx + gap, cy, cx + gap + 6, cy, t, c);
            Draw.line(g, cx, cy + gap, cx, cy + gap + 6, t, c);
            Draw.line(g, cx, cy - gap - 6, cx, cy - gap, t, c);
        }
        Draw.disc(g, cx, cy, 1.4f, Draw.fade(0x90000000, alpha));
        Draw.disc(g, cx, cy, 0.8f, Draw.fade(0xFFFFFFFF, alpha));
    }

    private static float fed = 20;

    static void slim(GuiGraphics g, float x, float y, float w, float part, int colour) {
        Draw.rect(g, x, y, w, 3, 0xD0101115);
        Draw.rect(g, x + 0.4f, y + 0.5f, (w - 0.8f) * Mth.clamp(part, 0, 1), 2, colour);
    }

    private static void drop(GuiGraphics g, float x, float y) {
        Draw.rect(g, x + 1.9f, y, 1.2f, 1.2f, 0xFF9AD0FF);
        Draw.rect(g, x + 1.3f, y + 1.2f, 2.4f, 1.2f, 0xFF6FB8FF);
        Draw.rect(g, x + 0.7f, y + 2.4f, 3.6f, 2.2f, 0xFF4AA3FF);
        Draw.rect(g, x + 1.3f, y + 4.6f, 2.4f, 0.9f, 0xFF2F7FD6);
        Draw.rect(g, x + 1.3f, y + 2.7f, 0.8f, 1.2f, 0xFFD6EEFF);
    }

    private static void small(GuiGraphics g, float x, float y, int u, int v) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(0.64f, 0.64f, 1);
        g.blit(ICONS, 0, 0, u, v, 9, 9);
        g.pose().popPose();
    }

    private static void sprite(GuiGraphics g, float x, float y, int u, int v) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(1.14f, 1.14f, 1);
        g.blit(ICONS, 0, 0, u, v, 9, 9);
        g.pose().popPose();
    }

    private static void row(GuiGraphics g, float x, float y, float step, float value, int count, int back, int backV, int full, int half, int v) {
        for (int i = 0; i < count; i++) {
            float at = x + i * step;
            sprite(g, at, y, back, backV);
            if (value >= i * 2 + 2) {
                sprite(g, at, y, full, v);
            } else if (value > i * 2) {
                sprite(g, at, y, half, v);
            }
        }
    }

    private static void vitals(GuiGraphics g, LocalPlayer player, float ease, float w, float h) {
        if (player.getAbilities().instabuild) {
            return;
        }
        g.flush();
        float health = player.getHealth();
        if (health < lastHealth) {
            hurt = 1;
        }
        lastHealth = health;
        hurt = Math.max(0, hurt - ease * 0.25f);
        float left = w / 2 - BELT / 2;
        float y = h - (dev.timorousshadow.steelfront.net.BodyPacket.last.on() ? 61 : 48);
        int shift = player.hasEffect(MobEffects.POISON) ? 36 : player.hasEffect(MobEffects.WITHER) ? 72 : 0;
        int hearts = Mth.clamp(Mth.ceil(player.getMaxHealth() / 2), 1, 20);
        int rows = (hearts + 9) / 10;
        for (int line = 0; line < rows; line++) {
            row(g, left, y - line * 9.6f - hurt * 1.5f, 9.3f, Mth.ceil(health) - line * 20, Math.min(10, hearts - line * 10), hurt > 0.5f ? 25 : 16, 0, 52 + shift, 61 + shift, 0);
        }
        float up = y - rows * 9.6f;
        float extra = player.getAbsorptionAmount();
        if (extra > 0) {
            row(g, left, up, 9.3f, Mth.ceil(extra), Math.min(10, Mth.ceil(extra / 2)), 16, 0, 160, 169, 0);
            up -= 9.6f;
        }
        if (player.getArmorValue() > 0) {
            row(g, left + BELT - 93, y, 9.3f, player.getArmorValue(), 10, 16, 9, 34, 25, 9);
        }
        boolean hungry = player.hasEffect(MobEffects.HUNGER);
        int food = player.getFoodData().getFoodLevel();
        var body = dev.timorousshadow.steelfront.net.BodyPacket.last;
        float low = body.on() ? h - 43 : h - 37;
        fed += (food - fed) * Math.min(1, ease * 0.5f);
        small(g, left - 0.5f, low - 1.4f, hungry ? 88 : 52, 27);
        slim(g, left + 7, low, BELT - 7, fed / 20, food <= 6 ? Theme.RED : hungry ? 0xFF7A8A2A : 0xFFE0912F);
        if (body.on()) {
            drop(g, left, h - 38.4f);
            slim(g, left + 7, h - 37, BELT - 7, Vitals.water() / 20, body.water() < 4 ? Theme.RED : 0xFF4AA3FF);
        }
        if (player.getAirSupply() < player.getMaxAirSupply()) {
            int bubbles = Mth.ceil(Math.max(0, player.getAirSupply()) * 10f / player.getMaxAirSupply());
            for (int i = 0; i < bubbles; i++) {
                sprite(g, left + BELT - 10.3f - i * 9.3f, y - (player.getArmorValue() > 0 ? 9.6f : 0), 16, 18);
            }
        }
        float by = h - 31;
        slim(g, left, by, BELT, player.experienceProgress, Theme.GREEN);
        String level = "Lv." + player.experienceLevel;
        float half = Draw.width(Face.TITLE, level, 7) / 2;
        Draw.rect(g, w / 2 - half - 3, by - 2.4f, half * 2 + 6, 8.6f, 0xE0101115);
        Draw.text(g, Face.TITLE, level, w / 2 - half, by - 1.6f, 7, Theme.GREEN);
    }

    private static void belt(GuiGraphics g, LocalPlayer player, float partial, float ease, float w, float h) {
        float cell = BELT / 9;
        float x = w / 2 - BELT / 2;
        float y = h - 25.6f;
        pick += (player.getInventory().selected - pick) * Math.min(1, ease * 1.8f);
        Draw.rect(g, x - 0.8f, y - 0.8f, BELT + 1.6f, 25.2f, Draw.fade(0xFF08090B, glass()));
        for (int i = 0; i < 9; i++) {
            cell(g, x + i * cell, y, cell);
        }
        float sx = x + pick * cell;
        Draw.rect(g, sx - 0.6f, y - 3, cell + 1.2f, 27.4f, 0xFF7E150F);
        Draw.vertical(g, sx + 0.5f, y - 2, cell - 1, 25.6f, 0xFFF0392B, 0xFFBE2219);
        Draw.rect(g, sx + 0.5f, y - 2, cell - 1, 1.2f, 0xFFFF7A6C);
        for (int i = 0; i < 9; i++) {
            slot(g, player, player.getInventory().items.get(i), x + 2.8f + i * cell, y + 2.6f, partial);
        }
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty()) {
            Draw.rect(g, x - 31.8f, y - 0.8f, cell + 1.6f, 25.2f, Draw.fade(0xFF08090B, glass()));
            cell(g, x - 31, y, cell);
            slot(g, player, off, x - 28.2f, y + 2.6f, partial);
        }
        ItemStack held = player.getMainHandItem();
        if (!ItemStack.isSameItem(held, named)) {
            namedAt = Util.getMillis();
        }
        named = held;
        float age = (Util.getMillis() - namedAt) / 1000f;
        if (!held.isEmpty() && age < 2.2f) {
            String text = held.getHoverName().getString();
            Draw.shaded(g, Face.PIXEL, text, w / 2 - Draw.width(Face.PIXEL, text, 9) / 2, h - (player.getAbilities().instabuild ? 40 : 92), 9, Draw.fade(Theme.WHITE, (2.2f - age) * 3));
        }
    }

    private static void cell(GuiGraphics g, float x, float y, float cell) {
        Draw.vertical(g, x + 0.5f, y, cell - 1, 23.6f, Draw.fade(0xFF3D3E49, glass()), Draw.fade(0xFF31323B, glass()));
        Draw.rect(g, x + 0.5f, y, cell - 1, 0.9f, Draw.fade(0xFF565764, glass()));
        Draw.rect(g, x + 0.5f, y + 22.7f, cell - 1, 0.9f, Draw.fade(0xFF24252C, glass()));
    }

    private static void slot(GuiGraphics g, LocalPlayer player, ItemStack stack, float x, float y, float partial) {
        if (stack.isEmpty()) {
            return;
        }
        float pop = Math.max(0, stack.getPopTime() - partial) / 5;
        Draw.item(g, stack, x - pop * 1.5f, y - pop * 3, 18 + pop * 3);
        Draw.lift(g, 220, () -> {
            float wait = player.getCooldowns().getCooldownPercent(stack.getItem(), partial);
            if (wait > 0) {
                Draw.rect(g, x - 2, y - 2 + 22 * (1 - wait), 22, 22 * wait, 0x90F6F4EC);
            }
            if (stack.isBarVisible()) {
                Parts.bar(g, x, y + 16.4f, 18, 1.8f, stack.getBarWidth() / 13f, 0xFF000000, 0xFF000000 | stack.getBarColor());
            }
            if (stack.getCount() > 1) {
                String count = String.valueOf(stack.getCount());
                float tx = x + 19.4f - Draw.width(Face.PIXEL, count, 8.5f);
                Draw.text(g, Face.PIXEL, count, tx + 0.8f, y + 13f, 8.5f, 0xFF000000);
                Draw.text(g, Face.PIXEL, count, tx, y + 12.2f, 8.5f, 0xFFFFFFFF);
            }
        });
    }

    public record Rounds(String name, int ammo, int size, float reload, java.util.List<String> modes, String mode, int reserve) {
        static Rounds of(GunItem gun, ItemStack stack, LocalPlayer player, float partial) {
            return new Rounds(gun.spec.name, GunItem.ammo(stack), gun.spec.magazine, GunControl.reload(stack, gun, partial), java.util.List.copyOf(gun.spec.modes), gun.mode(stack), gun.reserve(player));
        }
    }

    private static void magazine(GuiGraphics g, Rounds gun, LocalPlayer player, float w, float h) {
        float pw = 150;
        float x = w - pw - 8;
        float y = h - 72;
        int ammo = gun.ammo;
        int size = Math.max(1, gun.size);
        float reload = gun.reload;
        Theme.plate(g, x, y, pw, 64, glass());
        float top = x + 9;
        Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, gun.name, 8, 86), top, y + 9.4f, 8, Theme.WHITE);
        boolean low = ammo <= size / 4;
        String count = String.valueOf(ammo);
        Theme.title(g, count, top, y + 21, 18, ammo == 0 ? Theme.RED : low ? Theme.YELLOW : Theme.WHITE);
        float after = x + 15 + Draw.width(Face.TITLE, count, 18);
        Draw.text(g, Face.PIXEL, "/ " + size, after, y + 23, 8, Theme.WHITE);
        Draw.text(g, Face.PIXEL, player.getAbilities().instabuild ? "Unlimited" : gun.reserve + " spare", after, y + 34, 6.4f, Theme.MUTED);
        float mx = x + 9;
        String mode = gun.mode;
        if (reload > 0) {
            Draw.text(g, Face.PIXEL, "Reloading", mx, y + 46, 6.4f, Theme.YELLOW);
            Parts.bar(g, mx, y + 54, 84, 3.4f, reload, 0xFF2A2B33, Theme.YELLOW);
        } else {
            for (String option : gun.modes) {
                boolean on = option.equals(mode);
                mx += Theme.tag(g, Theme.label(option.toLowerCase()), mx, y + 47, on ? Theme.YELLOW : 0xFF2E2F38, on ? 0xFF3A2A08 : Theme.MUTED) + 3;
            }
        }
        float well = 42;
        float wx = x + pw - well - 7;
        float drop = reload <= 0 ? 0 : reload < 0.35f ? reload / 0.35f : reload < 0.66f ? 1 - (reload - 0.35f) / 0.31f : 0;
        boolean fresh = reload > 0.5f;
        Draw.rect(g, wx, y + 7, well, 50, Theme.WELL);
        Draw.window(g, wx, y + 7, well, 50);
        int columns = Mth.clamp((size + 14) / 15, 1, 3);
        int rows = (size + columns - 1) / columns;
        float pitch = Math.min(3.4f, 46f / rows);
        float rw = Math.min(26, (well - 6f) / columns);
        float rx = wx + well / 2 - rw * columns / 2;
        float slide = drop * drop * 56;
        int shown = fresh ? size : ammo;
        for (int i = 0; i < size; i++) {
            int column = i / rows;
            float ry = y + 55 - (i % rows + 1) * pitch + slide;
            float cx = rx + column * rw;
            if (i < shown) {
                Draw.rect(g, cx + 0.8f, ry, rw * 0.62f, pitch - 0.9f, 0xFFC29A45);
                Draw.convex(g, 0xFFB4672F, cx + 0.8f + rw * 0.64f, ry, cx + rw - 3, ry + 0.2f, cx + rw - 1, ry + (pitch - 0.9f) / 2, cx + rw - 3, ry + pitch - 1.1f, cx + 0.8f + rw * 0.64f, ry + pitch - 0.9f);
            } else {
                Draw.rect(g, cx + 0.8f, ry, rw - 1.8f, pitch - 0.9f, 0xFF25262E);
            }
        }
        Draw.unwindow(g);
    }

    public static String describe(VehicleEntity vehicle, LocalPlayer player, VehicleAction action) {
        return switch (action) {
            case ENTER -> "Get in as " + vehicle.spec.seats.get(vehicle.freeSeat()).role;
            case REFUEL -> "Refuel";
            case REPAIR -> "Repair " + vehicle.worst().replace('_', ' ');
            case LOAD -> "Load " + Specs.ROUNDS.get(vehicle.roundFor(player.getMainHandItem())).name;
            case SALVAGE -> "Strip for parts";
            case EXTINGUISH -> "Put out the fire";
            case HITCH -> "Attach or release";
            case FILL -> "Fill from a machine nearby";
            case CARGO -> vehicle.spec.cargo > 0 ? "Open the hold" : vehicle.spec.stock > 0 ? "Load or let out animals" : "Load or set down a vehicle";
            default -> "";
        };
    }

    private static void prompt(GuiGraphics g, VehicleEntity vehicle, LocalPlayer player, float w, float h) {
        VehicleAction action = vehicle.primary(player);
        float y = h / 2 + 26;
        String text = action == null ? vehicle.wrecked() ? "Strip this wreck with a heavy wrench" : "No free seats" : describe(vehicle, player, action);
        if (action == null) {
            float half = Draw.width(Face.PIXEL, text, 7.4f) / 2 + 7;
            Draw.rect(g, w / 2 - half, y, half * 2, 14, 0xC0101115);
            Draw.frame(g, w / 2 - half, y, half * 2, 14, 0.7f, 0xFF8D8C9A);
            Draw.centre(g, Face.PIXEL, text, w / 2, y + 4.8f, 7.4f, Theme.WHITE);
        } else {
            String use = Theme.name(Minecraft.getInstance().options.keyUse);
            use = use.equals("Right Button") ? "Right click" : use;
            float tw = Theme.hintWidth(use, text);
            Theme.hint(g, use, text, w / 2 - tw / 2, y, 1);
            float wait = player.getCooldowns().getCooldownPercent(player.getMainHandItem().getItem(), 0);
            if (action != VehicleAction.ENTER && wait > 0) {
                Parts.bar(g, w / 2 - tw / 2, y + 15, tw, 2, 1 - wait, 0x90000000, Theme.GREEN);
            }
        }
        if (!vehicle.wrecked()) {
            String key = Theme.name(ClientSetup.PAGE);
            Theme.hint(g, key, "Vehicle page", w / 2 - Theme.hintWidth(key, "Vehicle page") / 2, y + 19, 1);
        }
    }

    private static void plate(GuiGraphics g, VehicleEntity vehicle, float partial, float w, float h) {
        float pw = 158;
        float x = w - pw - 8 + (1 - card) * 24;
        float y = 69;
        float a = glass() * card;
        Theme.plate(g, x, y, pw, 92, a);
        boolean bad = vehicle.wrecked() || vehicle.burning();
        String type = vehicle.wrecked() ? "Wreck" : vehicle.burning() ? "On fire" : vehicle.spec.type;
        float size = Math.min(14, 14 * 142 / Draw.width(Face.TITLE, vehicle.spec.name, 14));
        Theme.title(g, vehicle.spec.name, x + 8, y + 9, size, Draw.fade(Theme.WHITE, card));
        Theme.tag(g, type, x + 8, y + 27, Draw.fade(bad ? Theme.RED : 0xFF3D6FA8, card), Draw.fade(Theme.WHITE, card));
        int aboard = 0;
        for (int i = 0; i < vehicle.spec.seats.size(); i++) {
            aboard += vehicle.occupant(i) != null ? 1 : 0;
        }
        String worst = vehicle.worst();
        String[][] rows = {
            {vehicle.spec.armed() ? "Crew" : "Seats", vehicle.spec.seats.isEmpty() ? "None" : aboard + "/" + vehicle.spec.seats.size()},
            {"Fuel", vehicle.spec.fuel <= 0 ? "None" : Math.round(vehicle.fuel() / vehicle.spec.fuel * 100) + "%"},
            vehicle.spec.armed() ? new String[]{"Ammo", String.valueOf(vehicle.totalShells())} : new String[]{"Cargo", vehicle.spec.cargo > 0 ? vehicle.spec.cargo + " stacks" : vehicle.spec.tank > 0 ? vehicle.spec.tank / 1000 + " B" : "None"},
            {worst == null ? "State" : Theme.label(worst), worst == null ? "Good" : Math.round(vehicle.condition(worst) * 100) + "%"}};
        for (int i = 0; i < 4; i++) {
            float bx = x + 6 + i % 2 * 74.5f;
            float by = y + 42 + i / 2 * 24;
            Draw.rect(g, bx, by, 71.5f, 21.4f, Draw.fade(0xFF23242C, a));
            Draw.diamond(g, bx + 6, by + 6.4f, 1.9f, Draw.fade(i == 3 ? Theme.lamp(worst == null ? 1 : vehicle.condition(worst)) : Theme.BLUE, card));
            Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, rows[i][0], 6, 58), bx + 11, by + 4.4f, 6, Draw.fade(0xFFB9B8C4, card));
            Draw.text(g, Face.PIXEL, rows[i][1], bx + 5, by + 13, 7, Draw.fade(Theme.WHITE, card));
        }
    }

    private static void callouts(GuiGraphics g, VehicleEntity vehicle, float partial, float w, float h) {
        if (vehicle.wrecked()) {
            return;
        }
        Frame frame = vehicle.frame(partial);
        List<Float> used = new ArrayList<>();
        for (Specs.Zone module : vehicle.spec.modules) {
            float c = vehicle.condition(module.name);
            Specs.Zone zone = Parts.box(vehicle.spec, module);
            if (c > 0.995f || zone == null) {
                continue;
            }
            float[] mid = {(zone.from[0] + zone.to[0]) / 2, zone.to[1], (zone.from[2] + zone.to[2]) / 2};
            float[] at = project(module.turret ? frame.turretToWorld(mid) : frame.hullToWorld(mid), w, h);
            if (at == null || at[0] < 10 || at[0] > w - 10 || at[1] < 20 || at[1] > h - 60) {
                continue;
            }
            String text = Theme.label(module.name);
            String value = c <= 0 ? "Destroyed" : Math.round(c * 100) + "%";
            float tw = Math.max(Draw.width(Face.PIXEL, text, 6.8f), Draw.width(Face.PIXEL, value, 6.8f)) + 12;
            boolean left = at[0] < w / 2 || at[0] + 20 > w - tw - 172;
            float tx = left ? Math.max(8, Math.min(w / 2 - 90, at[0] - 34) - tw) : Math.max(w / 2 + 90, Math.min(w - tw - 172, at[0] + 34));
            float ty = Mth.clamp(at[1] - 34, 48, h - 120);
            for (boolean clash = true; clash; ) {
                clash = false;
                for (int i = 0; i < used.size(); i += 2) {
                    if (used.get(i) == (left ? 0f : 1f) && Math.abs(used.get(i + 1) - ty) < 27) {
                        ty = used.get(i + 1) + 27.5f;
                        clash = true;
                    }
                }
            }
            used.add(left ? 0f : 1f);
            used.add(ty);
            int colour = Draw.fade(Theme.lamp(c), card);
            float ex = left ? tx + tw : tx;
            float knee = left ? ex + 9 : ex - 9;
            Draw.line(g, ex, ty + 12, knee, ty + 12, 2.2f, Draw.fade(0x80000000, card));
            Draw.line(g, knee, ty + 12, at[0], at[1], 2.2f, Draw.fade(0x80000000, card));
            Draw.line(g, ex, ty + 12, knee, ty + 12, 1, colour);
            Draw.line(g, knee, ty + 12, at[0], at[1], 1, colour);
            Draw.diamond(g, at[0], at[1], 5, Draw.fade(0xB0000000, card));
            Draw.diamond(g, at[0], at[1], 3.4f, colour);
            Theme.plate(g, tx, ty, tw, 24, glass() * card);
            Draw.text(g, Face.PIXEL, text, tx + 6, ty + 5, 6.8f, Draw.fade(Theme.WHITE, card));
            Draw.text(g, Face.PIXEL, value, tx + 6, ty + 14, 6.8f, colour);
        }
    }

    private static void hits(GuiGraphics g, float w, float h) {
        if (report == null) {
            return;
        }
        float age = (Util.getMillis() - reportAt) / 1000f;
        boolean soft = report.zone().isEmpty();
        float life = soft ? 0.4f : 4.5f;
        if (age > life) {
            report = null;
            return;
        }
        String outcome = report.outcome();
        boolean through = outcome.equals("PENETRATED") || outcome.equals("DESTROYED");
        int colour = outcome.equals("KILL") || outcome.equals("DESTROYED") ? Theme.RED : outcome.equals("HEAD") || through ? Theme.YELLOW : 0xFFFFFFFF;
        float cx = w / 2;
        float cy = h / 2;
        if (age < 0.4f) {
            float out = 5 + age * 9;
            int c = Draw.fade(colour, 1 - age / 0.4f);
            for (int s = 0; s < 4; s++) {
                Draw.spoke(g, cx, cy, out, out + 7, 45 + s * 90, 1.5f, c);
            }
        }
        if (soft) {
            return;
        }
        float a = Mth.clamp((life - age) * 2, 0, 1);
        float in = Mth.clamp(age * 6, 0, 1);
        in = 1 - (1 - in) * (1 - in);
        String title = switch (outcome) {
            case "DESTROYED" -> "Target destroyed";
            case "PENETRATED" -> "Penetrated";
            case "RICOCHET" -> "Ricochet";
            default -> "Did not penetrate";
        };
        String parts = report.modules().stream().distinct().map(m -> m.replace('_', ' ')).collect(Collectors.joining(", "));
        float pw = 206;
        float ph = 66;
        boolean aside = VehicleControl.riding() != null && VehicleControl.sighted() && !Layout.moved("hits");
        float x = aside ? w - pw - 8 : w / 2 - pw / 2;
        float y = (aside ? 72 : Layout.ALL.get("hits").spot().at(w, h)[1]) + (1 - in) * 10;
        a *= in;
        Theme.plate(g, x, y, pw, ph, a);
        Draw.rect(g, x + 7, y + 7, 52, 52, Draw.fade(Theme.WELL, a));
        float px = x + 39;
        float py = y + 33;
        float thick = Mth.clamp(report.effective() / 18f, 4, 12);
        Draw.rect(g, px, y + 11, thick, 44, Draw.fade(0xFF6A6978, a));
        double angle = Math.toRadians(Math.min(80, report.angle()));
        float dx = (float) Math.cos(angle);
        float dy = (float) Math.sin(angle);
        float reach = Math.min(28 / Math.max(0.2f, dx), 21 / Math.max(0.2f, dy));
        Draw.line(g, px - dx * reach, py - dy * reach, px, py, 1.8f, Draw.fade(colour, a));
        if (through) {
            float on = Math.min((x + 57 - px) / Math.max(0.2f, dx), 20 / Math.max(0.2f, dy));
            Draw.line(g, px, py, px + dx * on, py + dy * on, 1.8f, Draw.fade(Theme.RED, a));
        } else if (outcome.equals("RICOCHET")) {
            Draw.line(g, px, py, px - dx * reach * 0.8f, py + dy * reach * 0.8f, 1.8f, Draw.fade(colour, a));
        }
        Draw.disc(g, px, py, 2.4f, Draw.fade(colour, a));
        float tx = x + 66;
        Theme.title(g, title, tx, y + 8, Math.min(9, 9 * 133 / Draw.width(Face.TITLE, title, 9)), Draw.fade(outcome.equals("DESTROYED") ? Theme.RED : through ? Theme.YELLOW : Theme.WHITE, a));
        Draw.text(g, Face.TEXT, Theme.label(report.zone()) + ", hit at " + report.angle() + "°", tx, y + 22, 7, Draw.fade(Theme.MUTED, a));
        float most = Math.max(1, Math.max(report.penetration(), report.effective()));
        compare(g, "Shell", report.penetration(), most, tx, y + 33, Draw.fade(Theme.RED, a), a);
        compare(g, "Armour", report.effective(), most, tx, y + 42, Draw.fade(0xFF9AA195, a), a);
        Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, parts.isEmpty() ? "No parts damaged" : Theme.label(parts), 6.4f, pw - 74), tx, y + 53, 6.4f, Draw.fade(parts.isEmpty() ? Theme.MUTED : Theme.YELLOW, a));
    }

    private static void compare(GuiGraphics g, String name, int value, float most, float x, float y, int colour, float a) {
        Draw.text(g, Face.PIXEL, name, x, y, 6.2f, Draw.fade(Theme.MUTED, a));
        Parts.bar(g, x + 35, y + 1, 58, 3.4f, value / most, Draw.fade(0xFF2A2B33, a), colour);
        Draw.right(g, Face.PIXEL, value + " mm", x + 133, y, 6.2f, Draw.fade(Theme.WHITE, a));
    }
}
