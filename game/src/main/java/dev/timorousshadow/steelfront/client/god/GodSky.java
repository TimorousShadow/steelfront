package dev.timorousshadow.steelfront.client.god;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.client.Quality;
import dev.timorousshadow.steelfront.client.fx.Puff;
import dev.timorousshadow.steelfront.god.GodView;
import dev.timorousshadow.steelfront.god.Stage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.CLIENT)
public final class GodSky {
    private static final Vec3 SUN = new Vec3(-0.95, 0.27, 0.16).normalize(), SIDE = SUN.cross(new Vec3(0, 1, 0)).normalize(), TOP = SIDE.cross(SUN).normalize();
    private static final double[] ROWS = {-90, -14, -3, 3, 10, 22, 42, 68, 90};
    private static final double FAR = 90;
    private static float mood, moodO, dusk, duskO, blood, bloodO, beacon, beaconO;
    private static Vec3 site = Vec3.ZERO;
    private static boolean pack;
    private static int age;

    private GodSky() {
    }

    static float strength(float partial) {
        float k = Mth.clamp(Mth.lerp(partial, moodO, mood), 0, 1);
        return k * k * (3 - 2 * k);
    }

    static float dusk(float partial) {
        return Mth.lerp(partial, duskO, dusk);
    }

    static float blood(float partial) {
        return Mth.lerp(partial, bloodO, blood);
    }

    static void clear() {
        mood = moodO = dusk = duskO = blood = bloodO = beacon = beaconO = 0;
    }

    private static float near(float now, float want, float step) {
        return now < want ? Math.min(want, now + step) : Math.max(want, now - step);
    }

    private static boolean shaders() {
        try {
            Class<?> type = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            return (boolean) type.getMethod("isShaderPackInUse").invoke(type.getMethod("getInstance").invoke(null));
        } catch (ReflectiveOperationException | LinkageError e) {
            return false;
        }
    }

    static void tick(Minecraft mc) {
        if (age++ % 40 == 0) {
            pack = shaders();
        }
        moodO = mood;
        duskO = dusk;
        bloodO = blood;
        beaconO = beacon;
        GodView v = GodView.now;
        Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
        boolean here = mc.level.dimension() == Level.OVERWORLD;
        boolean on = here && v.stage() != Stage.NONE && v.stage() != Stage.SIGNAL;
        float want = 0;
        if (on) {
            double far = Math.sqrt((eye.x - v.x()) * (eye.x - v.x()) + (eye.z - v.z()) * (eye.z - v.z())) - v.radius();
            want = (float) Mth.clamp(1 - far / 45, 0, 1);
            if (v.stage() == Stage.AWAKENING) {
                want *= Mth.clamp((System.currentTimeMillis() - GodView.turned) / 14000f, 0, 1);
            }
        }
        mood = near(mood, want, on ? 0.02f : 0.008f);
        boolean fight = on && (v.stage() == Stage.FIGHT || v.stage() == Stage.LOST);
        dusk = near(dusk, fight && v.phase() == 2 ? 1 : 0, 0.008f);
        blood = near(blood, fight && v.phase() >= 3 ? 1 : 0, 0.01f);
        boolean signal = here && v.stage() == Stage.SIGNAL;
        if (signal) {
            site = new Vec3(v.x(), v.y(), v.z());
        }
        beacon = near(beacon, signal ? 1 : 0, 0.02f);
        if (mood > 0.1f) {
            drift(eye);
        }
    }

    private static void drift(Vec3 eye) {
        float power = mood * (1 + blood * 1.2f + dusk * 0.4f);
        Vec3 wind = new Vec3(0.34, 0, 0.12).scale(0.7 + 0.5 * blood + 0.25 * Mth.sin(age * 0.02f));
        int grains = Math.round((Quality.now() == Quality.LOW ? 1 : Quality.now() == Quality.MEDIUM ? 3 : 6) * power);
        for (int i = 0; i < grains; i++) {
            Vec3 at = eye.add((FxSand.R.nextDouble() - 0.7) * 34, (FxSand.R.nextDouble() - 0.35) * 14, (FxSand.R.nextDouble() - 0.5) * 34);
            Puff.at(at, Puff.SQUARE).move(wind.add(FxSand.any(0.03))).size(0.07f, 0.05f).life(46).colour(0xF2D595).alpha(0.75f, 0.15f).forces(1, -0.0008f).spin(0.3f).add();
        }
        if (age % (Quality.now() == Quality.LOW ? 9 : 4) == 0) {
            double a = FxSand.turn(), d = 12 + FxSand.R.nextDouble() * 24;
            Vec3 at = FxGeo.land(eye.x + Math.cos(a) * d, eye.y, eye.z + Math.sin(a) * d);
            FxSand.dust(at.add(0, 0.35, 0), wind.scale(0.8), 1.2f, 4.2f, 52, 0.16f * Math.min(1.4f, power));
        }
    }

    private static int blend(int a, int b, double t) {
        t = Mth.clamp(t, 0, 1);
        return (int) Mth.lerp(t, a >> 16 & 255, b >> 16 & 255) << 16 | (int) Mth.lerp(t, a >> 8 & 255, b >> 8 & 255) << 8 | (int) Mth.lerp(t, a & 255, b & 255);
    }

    private static int tone(int calm, int dark, int red, float partial) {
        return blend(blend(calm, dark, dusk(partial)), red, blood(partial));
    }

    private static int haze(float partial) {
        return tone(0xEBC07A, 0x8A6340, 0xC2582A, partial);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void colour(ViewportEvent.ComputeFogColor event) {
        float partial = (float) event.getPartialTick(), k = strength(partial);
        if (k <= 0 || event.getCamera().getFluidInCamera() != FogType.NONE || blind()) {
            return;
        }
        int c = haze(partial);
        event.setRed(Mth.lerp(k, event.getRed(), (c >> 16 & 255) / 255f));
        event.setGreen(Mth.lerp(k, event.getGreen(), (c >> 8 & 255) / 255f));
        event.setBlue(Mth.lerp(k, event.getBlue(), (c & 255) / 255f));
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void fog(ViewportEvent.RenderFog event) {
        float partial = (float) event.getPartialTick(), k = strength(partial);
        if (k <= 0 || event.getType() != FogType.NONE || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN || blind()) {
            return;
        }
        float far = Math.min(event.getFarPlaneDistance(), 190 - 25 * dusk(partial) - 35 * blood(partial)), near = Math.min(event.getNearPlaneDistance(), Math.min(70, far * 0.55f));
        event.setNearPlaneDistance(Mth.lerp(k, event.getNearPlaneDistance(), near));
        event.setFarPlaneDistance(Mth.lerp(k, event.getFarPlaneDistance(), far));
        event.setCanceled(true);
    }

    private static boolean blind() {
        var p = Minecraft.getInstance().player;
        return p == null || p.hasEffect(MobEffects.BLINDNESS) || p.hasEffect(MobEffects.DARKNESS);
    }

    @SubscribeEvent
    public static void sky(RenderLevelStageEvent event) {
        float partial = event.getPartialTick(), k = strength(partial);
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY || k <= 0.002f || pack || event.getCamera().getFluidInCamera() != FogType.NONE || blind()) {
            return;
        }
        FxGeo.open(event.getPoseStack().last().pose(), Vec3.ZERO);
        dome(FxGeo.paint, partial, k);
        sun(partial, k);
        FxGeo.close();
    }

    private static void dome(VertexConsumer out, float partial, float k) {
        int low = haze(partial), mid = tone(0xF0B45E, 0x5B4238, 0x96331C, partial), high = tone(0x8FB0B4, 0x1C1A26, 0x3A1420, partial), warm = tone(0xFFE2A0, 0xC88A4A, 0xFF7A2C, partial);
        int cols = 28;
        for (int i = 0; i < ROWS.length - 1; i++) {
            for (int j = 0; j < cols; j++) {
                for (int n = 0; n < 4; n++) {
                    double e = Math.toRadians(ROWS[n == 1 || n == 2 ? i + 1 : i]), a = FxGeo.TAU * (n > 1 ? j + 1 : j) / cols;
                    Vec3 d = new Vec3(Math.cos(e) * Math.cos(a), Math.sin(e), Math.cos(e) * Math.sin(a));
                    double up = Math.toDegrees(e);
                    int c = up < 3.1 ? low : up < 22.1 ? blend(low, mid, (up - 3) / 19) : blend(mid, high, (up - 22) / 50);
                    double close = Math.max(0, d.dot(SUN));
                    FxGeo.dot(out, d.scale(FAR), blend(c, warm, Math.pow(close, 5) * (up < -2 ? 0.25 : 0.75)), k);
                }
            }
        }
    }

    private static void disc(VertexConsumer out, double x, double y, double in, double to, int colour, float near, float far) {
        FxGeo.hoop(out, SUN.scale(FAR).add(SIDE.scale(x)).add(TOP.scale(y)), SIDE, TOP, in, to, colour, near, far);
    }

    private static void sun(float partial, float k) {
        float dark = dusk(partial), red = blood(partial), t = age + partial;
        double r = 15 + 4 * red + 0.25 * Mth.sin(t * 0.05f);
        int rim = tone(0xFFC65A, 0xFFB050, 0xFF5A1E, partial), core = tone(0xFFF7DA, 0xFFDFA0, 0xFFC070, partial);
        disc(FxGeo.glow, 0, 0, r, r * 3.4, rim, 0.3f * k, 0);
        disc(FxGeo.glow, 0, 0, r, r * 1.35, core, 0.45f * k, 0);
        disc(FxGeo.paint, 0, 0, 0, r, core, k, k);
        disc(FxGeo.paint, 0, 0, r * 0.7, r, rim, 0, 0.35f * k);
        disc(FxGeo.glow, 0, 0, 0, r, core, 0.5f * k, 0.3f * k);
        for (int i = 0; i < 14; i++) {
            double a = FxGeo.TAU * i / 14 + t * 0.0012, long_ = r * (1.7 + 0.5 * Math.sin(i * 2.4 + t * 0.018)) * (1 + 0.3 * dark);
            Vec3 way = FxGeo.spin(SIDE, TOP, a), at = SUN.scale(FAR);
            FxGeo.ray(FxGeo.glow, at.add(way.scale(r)), at.add(way.scale(long_)), 1.3, rim, 0.32f * k, 0);
        }
        if (dark > 0.01f) {
            double off = (1 - dark) * r * 2.3 * (GodView.now.phase() == 2 ? 1 : -1);
            float a = k * Mth.clamp(dark * 2.2f, 0, 1);
            disc(FxGeo.xray, off, off * 0.25, 0, r * 0.94, 0x0B0709, a, a);
            disc(FxGeo.glow, off, off * 0.25, r * 0.94, r * 1.16, 0xFFF0C8, 0.9f * a * dark, 0);
        }
    }

    static void column(float partial) {
        float k = Mth.lerp(partial, beaconO, beacon);
        if (k <= 0.01f) {
            return;
        }
        Vec3 way = site.subtract(FxGeo.eye);
        double far = Math.sqrt(way.x * way.x + way.z * way.z), most = Math.max(48, Minecraft.getInstance().gameRenderer.getRenderDistance() * 2.5);
        double shrink = far > most ? most / far : 1;
        float t = age + partial, flick = 0.86f + 0.14f * Mth.sin(t * 0.31f) * Mth.sin(t * 0.073f);
        float a = k * flick * (float) Mth.clamp(0.62 - far / 9000, 0.16, 0.55) * (float) Mth.clamp(far / 12, 0.25, 1);
        double wide = Math.max(0.3, far * 0.0026) * shrink;
        Vec3 foot = FxGeo.eye.add(way.x * shrink, (way.y - 2) * shrink, way.z * shrink), top = foot.add(0, 420 * shrink, 0);
        FxGeo.ray(FxGeo.paint, foot, top, wide, 0xDDE8F2, a * 0.7f, 0);
        FxGeo.ray(FxGeo.glow, foot, top, wide * 2.4, 0x9FB8D0, a * 0.35f, 0);
    }

    static boolean lit() {
        return beacon > 0.01f;
    }

    @SubscribeEvent
    public static void tint(RenderGuiEvent.Pre event) {
        float k = strength(event.getPartialTick());
        if (!pack || k <= 0.01f) {
            return;
        }
        int c = tone(0xFFB347, 0x3A1E10, 0xC03010, event.getPartialTick());
        event.getGuiGraphics().fill(0, 0, event.getWindow().getGuiScaledWidth(), event.getWindow().getGuiScaledHeight(), Math.round(k * (20 + 26 * dusk(event.getPartialTick()) + 10 * blood(event.getPartialTick()))) << 24 | c);
    }
}
