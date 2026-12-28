package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.item.BinocularsItem;
import dev.timorousshadow.steelfront.medical.Medical;
import dev.timorousshadow.steelfront.medical.MedicalItem;
import dev.timorousshadow.steelfront.net.MarkPackets;
import dev.timorousshadow.steelfront.net.Net;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class Optics {
    private static final float[] STEPS = {4, 7, 12};
    private static final String[] WIND = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
    private static int step = 1;
    private static float zoom = 1, zoomO = 1, yaw, pitch;
    private static boolean held;
    private static double range = -1;
    private static Entity seen;
    private static Vec3 spot;

    private Optics() {
    }

    public static boolean on() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.isUsingItem() && player.getUseItem().getItem() instanceof BinocularsItem && Minecraft.getInstance().options.getCameraType().isFirstPerson();
    }

    public static float power(float partial) {
        return on() ? Mth.lerp(partial, zoomO, zoom) : 1;
    }

    public static boolean scroll(double by) {
        if (!on()) {
            return false;
        }
        int next = Mth.clamp(step + (by > 0 ? 1 : -1), 0, STEPS.length - 1);
        if (next != step) {
            step = next;
            Minecraft.getInstance().player.playSound(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), 0.15f, 1.8f);
        }
        return true;
    }

    public static void steady(LocalPlayer player) {
        if (on() && held) {
            float k = 1 / (float) Math.pow(zoom, 0.8);
            float dy = Mth.wrapDegrees(player.getYRot() - yaw) * (1 - k);
            float dp = (player.getXRot() - pitch) * (1 - k);
            player.setYRot(player.getYRot() - dy);
            player.yRotO -= dy;
            player.setXRot(player.getXRot() - dp);
            player.xRotO -= dp;
        }
        held = on();
        yaw = player.getYRot();
        pitch = player.getXRot();
    }

    private static boolean pressed;

    public static void tick(Minecraft mc, LocalPlayer player) {
        MarkPackets.Seen.LIVE.removeIf(l -> --l.left <= 0);
        zoomO = zoom;
        if (!on()) {
            zoom = zoomO = 1;
            seen = null;
            return;
        }
        zoom += (STEPS[step] - zoom) * 0.45f;
        if (player.tickCount % 2 == 0) {
            look(mc, player);
        }
        boolean down = mc.options.keyAttack.isDown();
        boolean mark = down && !pressed;
        pressed = down;
        if (mark && spot != null) {
            Net.toServer(new MarkPackets.Point(spot, seen == null ? -1 : seen.getId()));
        }
    }

    private static void look(Minecraft mc, LocalPlayer player) {
        Vec3 eye = player.getEyePosition();
        HitResult hit = player.pick(MarkPackets.REACH - 8, 1, false);
        Vec3 end = hit.getLocation();
        var found = ProjectileUtil.getEntityHitResult(player, eye, end, player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1), e -> !e.isSpectator() && !e.isInvisible() && e.isPickable(), eye.distanceToSqr(end));
        seen = found == null ? null : found.getEntity();
        spot = seen != null ? seen.getBoundingBox().getCenter() : hit.getType() == HitResult.Type.MISS ? null : end;
        range = spot == null ? -1 : spot.distanceTo(eye);
    }

    public static void view(GuiGraphics g, LocalPlayer player, float w, float h) {
        float cx = w / 2;
        float cy = h / 2;
        float r = h * 0.44f;
        float d = Math.min(r * 0.52f, cx - r - 4);
        for (int s = -1; s <= 1; s += 2) {
            Draw.window(g, s < 0 ? 0 : cx, 0, cx, h);
            Draw.arc(g, cx + s * d, cy, r, w * 1.2f, 0, 360, 0xFF050605);
            Draw.arc(g, cx + s * d, cy, r - 12, r - 6, 0, 360, 0x20050605);
            Draw.arc(g, cx + s * d, cy, r - 6, r + 1, 0, 360, 0x50050605);
            Draw.unwindow(g);
        }
        int ink = 0xD00B0D0A;
        int halo = 0x40FFFFFF;
        for (int s = -1; s <= 1; s += 2) {
            Draw.line(g, cx + s * 6, cy, cx + s * 46, cy, 2.2f, halo);
            Draw.line(g, cx, cy + s * 6, cx, cy + s * 26, 2.2f, halo);
            Draw.line(g, cx + s * 6, cy, cx + s * 46, cy, 0.8f, ink);
            Draw.line(g, cx, cy + s * 6, cx, cy + s * 26, 0.8f, ink);
            for (int i = 1; i <= 4; i++) {
                Draw.line(g, cx + s * i * 10, cy - 2.5f, cx + s * i * 10, cy + 2.5f, 0.8f, ink);
            }
        }
        float turn = Mth.positiveModulo(player.getYRot() + 180, 360);
        String[] names = {"Range", "Bearing", "Zoom"};
        String[] values = {range < 0 ? "---" : Math.round(range) + " m", WIND[Math.round(turn / 45) % 8] + " " + String.format("%03d", Math.round(turn) % 360), Math.round(STEPS[step]) + "x"};
        float cell = 62;
        float x = cx - cell * 1.5f;
        float y = cy + r - 52;
        Theme.plate(g, x, y, cell * 3, 26, 0.92f);
        for (int i = 0; i < 3; i++) {
            Draw.centre(g, Face.TEXT, names[i], x + cell * (i + 0.5f), y + 4.5f, 6, Theme.MUTED);
            Draw.centre(g, Face.PIXEL, values[i], x + cell * (i + 0.5f), y + 13, 8, Theme.WHITE);
        }
        if (seen != null) {
            String name = seen.getName().getString();
            float wide = Draw.width(Face.PIXEL, name, 7.4f) + 14;
            Theme.plate(g, cx - wide / 2, cy - 48, wide, 15, 0.92f);
            Draw.centre(g, Face.PIXEL, name, cx, cy - 44.2f, 7.4f, Theme.WHITE);
        }
        if (Layout.on("hints")) {
            Draw.centre(g, Face.TEXT, "Scroll to zoom, attack key to mark for your faction", cx, y + 31, 6.4f, 0xFFE4E2DA);
        }
    }

    public static void marks(GuiGraphics g, LocalPlayer player, float w, float h) {
        for (MarkPackets.Live l : MarkPackets.Seen.LIVE) {
            float[] at = Hud.project(l.mark.at(), w, h);
            if (at == null || at[0] < 0 || at[1] < 0 || at[0] > w || at[1] > h) {
                continue;
            }
            float a = Math.min(1, l.left / 20f);
            float pop = 1 + Math.max(0, l.left - MarkPackets.LIFE + 8) * 0.12f;
            Draw.diamond(g, at[0], at[1], 5 * pop, Draw.fade(0xFF101115, a));
            Draw.diamond(g, at[0], at[1], 3.6f * pop, Draw.fade(Theme.RED, a));
            String top = l.mark.what().isEmpty() ? "Marked" : l.mark.what();
            String low = Math.round(l.mark.at().distanceTo(Hud.eye())) + " m, " + l.mark.by();
            float wide = Math.max(Draw.width(Face.PIXEL, top, 6.6f), Draw.width(Face.TEXT, low, 6)) + 10;
            Theme.plate(g, at[0] - wide / 2, at[1] - 29, wide, 21, 0.85f * a);
            Draw.centre(g, Face.PIXEL, top, at[0], at[1] - 26, 6.6f, Draw.fade(Theme.WHITE, a));
            Draw.centre(g, Face.TEXT, low, at[0], at[1] - 17, 6, Draw.fade(Theme.MUTED, a));
        }
    }

    public static void health(GuiGraphics g, LocalPlayer player, float partial, float left, float w, float h) {
        if (player.hasEffect(Medical.BLEEDING.get()) || player.hasEffect(Medical.BROKEN_LEG.get()) || player.hasEffect(Medical.PAINKILLER.get()) || Vitals.sick()) {
            Layout.draw(g, "conditions", w, h, () -> {
                float x = left;
                float y = h - 84;
                if (player.hasEffect(Medical.BLEEDING.get())) {
                    x += Theme.tag(g, "Bleeding", x, y, Theme.RED, Theme.WHITE) + 3;
                }
                if (player.hasEffect(Medical.BROKEN_LEG.get())) {
                    x += Theme.tag(g, "Broken leg", x, y, 0xFFC97A1E, Theme.WHITE) + 3;
                }
                if (player.hasEffect(Medical.PAINKILLER.get())) {
                    x += Theme.tag(g, "Painkiller", x, y, Theme.BLUE_DARK, Theme.WHITE) + 3;
                }
                Vitals.tags(g, x, y);
            });
        }
        if (player.isUsingItem() && (player.getUseItem().getItem() instanceof MedicalItem || player.getUseItem().getItem() instanceof dev.timorousshadow.steelfront.body.BodyItem body && !body.id.equals("canteen"))) {
            Player patient = MedicalItem.patient(player);
            String text = player.getUseItem().getItem().getDescription().getString() + ": " + (patient == player ? "yourself" : patient.getGameProfile().getName());
            float done = Mth.clamp((player.getTicksUsingItem() + partial) / player.getUseItem().getUseDuration(), 0, 1);
            float wide = Math.max(110, Draw.width(Face.PIXEL, text, 7) + 16);
            float bx = w / 2 - wide / 2;
            float by = h / 2 + 26;
            Theme.plate(g, bx, by, wide, 25, 0.95f);
            Draw.centre(g, Face.PIXEL, text, w / 2, by + 5, 7, Theme.WHITE);
            Draw.rect(g, bx + 7, by + 16, wide - 14, 4, 0xFF101115);
            Draw.rect(g, bx + 7, by + 16, (wide - 14) * done, 4, Theme.GREEN);
        }
    }
}
