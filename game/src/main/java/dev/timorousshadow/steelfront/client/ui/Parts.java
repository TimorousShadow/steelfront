package dev.timorousshadow.steelfront.client.ui;

import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public final class Parts {
    private Parts() {
    }

    public static String shortName(String round) {
        String name = Specs.ROUNDS.get(round).name;
        if (Specs.ROUNDS.get(round).tag != null) {
            return Specs.ROUNDS.get(round).tag;
        }
        return name.substring(name.lastIndexOf(' ') + 1);
    }

    public static void shell(GuiGraphics g, String kind, float x, float y, float h, float alpha) {
        float w = h * 0.27f;
        float neck = y + h * 0.44f;
        float cx = x + w / 2;
        int body = Draw.fade(kind.equals("HE") ? 0xFF6B7044 : kind.equals("HEAT") ? 0xFF5B5F55 : 0xFF4C4F4A, alpha);
        int band = Draw.fade(kind.equals("AP") ? 0xFFECE5D0 : 0xFFE4B33C, alpha);
        float b = w * 0.41f;
        if (kind.equals("HEAT")) {
            Draw.convex(g, body, cx - w * 0.1f, y, cx + w * 0.1f, y, cx + w * 0.12f, y + h * 0.13f, cx - w * 0.12f, y + h * 0.13f);
            Draw.convex(g, body, cx - w * 0.12f, y + h * 0.12f, cx + w * 0.12f, y + h * 0.12f, cx + b, y + h * 0.26f, cx - b, y + h * 0.26f);
        } else {
            Draw.convex(g, body, cx, y, cx + b * 0.42f, y + h * 0.07f, cx + b * 0.8f, y + h * 0.16f, cx + b, y + h * 0.26f, cx - b, y + h * 0.26f, cx - b * 0.8f, y + h * 0.16f, cx - b * 0.42f, y + h * 0.07f);
        }
        Draw.rect(g, cx - b, y + h * 0.255f, b * 2, neck - y - h * 0.255f, body);
        Draw.rect(g, cx - b, y + h * 0.29f, b * 2, h * 0.045f, band);
        Draw.rect(g, cx - b, neck - h * 0.045f, b * 2, h * 0.03f, Draw.fade(0xFFB4672F, alpha));
        int brass = Draw.fade(0xFFC29A45, alpha);
        int dark = Draw.fade(0xFF7E5F24, alpha);
        Draw.convex(g, brass, cx - b, neck, cx + b, neck, x + w, neck + h * 0.07f, x + w, y + h * 0.96f, x, y + h * 0.96f, x, neck + h * 0.07f);
        Draw.sideways(g, x + w * 0.62f, neck + h * 0.07f, w * 0.38f, h * 0.46f, Draw.fade(dark, 0), dark);
        Draw.sideways(g, x + w * 0.16f, neck + h * 0.07f, w * 0.16f, h * 0.46f, Draw.fade(0xFFF3DC98, alpha * 0.7f), Draw.fade(0x00F3DC98, 0));
        Draw.rect(g, x - w * 0.07f, y + h * 0.95f, w * 1.14f, h * 0.05f, dark);
    }

    public static void plan(GuiGraphics g, VehicleEntity vehicle, float x, float y, float scale, float partial, String hot) {
        plan(g, vehicle, x, y, scale * vehicle.spec.plan, partial, hot, 0f);
    }

    private static void plan(GuiGraphics g, VehicleEntity vehicle, float x, float y, float scale, float partial, String hot, float lift) {
        float turret = Mth.rotLerp(partial, vehicle.turretYawO, vehicle.turretYaw);
        Draw.vehicle(g, vehicle.spec.mesh, x, y, scale, 90, 0, turret, 0, vehicle.wrecked() ? 0.3f : 1);
        float beat = 0.55f + 0.25f * Mth.sin(Util.getMillis() / 260f);
        Draw.lift(g, 220, () -> {
            for (int pass = 0; pass < 2; pass++) {
                boolean spun = pass == 1;
                g.pose().pushPose();
                g.pose().translate(x, y, 0);
                g.pose().scale(scale, scale, 1);
                g.pose().translate(0, -20, 0);
                if (spun) {
                    float[] p = vehicle.spec.turret.pivot;
                    g.pose().translate(p[0], p[2], 0);
                    g.pose().mulPose(Axis.ZP.rotationDegrees(turret));
                    g.pose().translate(-p[0], -p[2], 0);
                }
                for (Specs.Zone module : vehicle.spec.modules) {
                    if (module.turret != spun) {
                        continue;
                    }
                    Specs.Zone zone = box(vehicle.spec, module);
                    float c = vehicle.condition(module.name);
                    boolean on = module.name.equals(hot);
                    if (zone == null || c > 0.995f && !on) {
                        continue;
                    }
                    int colour = Theme.lamp(c);
                    float w = zone.to[0] - zone.from[0];
                    float h = zone.to[2] - zone.from[2];
                    Draw.rect(g, zone.from[0], zone.from[2], w, h, Draw.fade(colour, c > 0.995f ? 0.35f : beat));
                    Draw.frame(g, zone.from[0], zone.from[2], w, h, 0.8f / scale, colour);
                }
                g.pose().popPose();
            }
        });
    }

    public static Specs.Zone box(Specs.Vehicle spec, Specs.Zone module) {
        if (module.from != null) {
            return module;
        }
        for (Specs.Zone zone : spec.armor) {
            if (module.name.equals(zone.module)) {
                return zone;
            }
        }
        return null;
    }

    public static void bar(GuiGraphics g, float x, float y, float w, float h, float value, int back, int colour) {
        Draw.rect(g, x, y, w, h, back);
        Draw.rect(g, x, y, w * Mth.clamp(value, 0, 1), h, colour);
    }
}
