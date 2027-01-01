package dev.timorousshadow.steelfront.client.god;

import dev.timorousshadow.steelfront.client.Quality;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

final class FxMarks {
    private record Scorch(Vec3 at, double size, long born) {
    }

    private static final int BURN = 130;
    private static final List<Scorch> SCORCH = new ArrayList<>();
    private static long time;

    private FxMarks() {
    }

    static void clear() {
        SCORCH.clear();
    }

    static boolean any() {
        return !SCORCH.isEmpty();
    }

    static void tick() {
        time++;
        SCORCH.removeIf(s -> time - s.born > BURN);
    }

    static void scorch(Vec3 at, double size) {
        for (Scorch s : SCORCH) {
            if (time - s.born < 50 && s.at.distanceToSqr(at) < size * size * 0.3) {
                return;
            }
        }
        if (SCORCH.size() > (Quality.now() == Quality.LOW ? 36 : 110)) {
            SCORCH.remove(0);
        }
        SCORCH.add(new Scorch(at, size, time));
    }

    static void burns(float partial) {
        for (Scorch s : SCORCH) {
            float t = (time - s.born + partial) / BURN, fade = Mth.clamp((1 - t) * 2.5f, 0, 1), heat = (float) Math.pow(Math.max(0, 1 - t * 1.7), 1.5);
            FxGeo.ground(FxGeo.paint, s.at, 0, s.size, 0, FxGeo.TAU, 0x1A0D06, 0.62f * fade, 0, 0.03);
            FxGeo.ground(FxGeo.paint, s.at, 0, s.size * 0.7, 0, FxGeo.TAU, 0xFF6A18, 0.75f * heat, 0, 0.035);
            FxGeo.ground(FxGeo.glow, s.at, 0, s.size * 0.45, 0, FxGeo.TAU, FxGeo.SUN, 0.8f * heat, 0, 0.04);
        }
    }

    private static float beat(float p, float t) {
        return p < 0.72f ? 0.75f + 0.25f * Mth.sin(t * 0.45f) : 0.6f + 0.4f * Mth.sin(t * 1.7f);
    }

    static void circle(Vec3 at, double r, float t, float p) {
        float in = Mth.clamp(t / 4, 0, 1), beat = beat(p, t);
        double turn = t * 0.03, fill = Math.max(0.05, r * p), band = Math.min(0.5, r * 0.12);
        FxGeo.ground(FxGeo.paint, at, 0, r, 0, FxGeo.TAU, 0x1C0502, 0.34f * in, 0.5f * in, 0.05);
        FxGeo.ground(FxGeo.paint, at, 0, fill, 0, FxGeo.TAU, p > 0.82f ? 0xFF6A1C : FxGeo.BLOOD, 0.3f * in, (0.62f + 0.2f * p) * in, 0.055);
        FxGeo.ground(FxGeo.paint, at, fill - band * 0.5, fill, 0, FxGeo.TAU, 0xFFE9B0, 0, 0.95f * in, 0.06);
        FxGeo.ground(FxGeo.paint, at, r - band * 1.5, r + band * 0.3, 0, FxGeo.TAU, 0x140300, 0.85f * in, 0.85f * in, 0.065);
        FxGeo.ground(FxGeo.paint, at, r - band * 1.1, r - band * 0.1, 0, FxGeo.TAU, 0xFFD02E, in, in, 0.07);
        int teeth = Mth.clamp((int) (r * 1.5), 6, 20);
        for (int i = 0; i < teeth; i++) {
            double a = turn + FxGeo.TAU * i / teeth, wide = FxGeo.TAU / teeth;
            for (int s = 0; s < 3; s++) {
                double out = r - band * (1.7 + s * 0.7), w = wide * (0.34 - s * 0.1);
                FxGeo.ground(FxGeo.paint, at, out - band * 0.7, out, a - w / 2, w, 0xFFD02E, 0.9f * in, 0.9f * in, 0.07);
            }
        }
        FxGeo.ground(FxGeo.glow, at, r - band * 1.6, r, 0, FxGeo.TAU, 0xFF8A1E, 0, 0.55f * beat * in, 0.075);
        FxGeo.wall(FxGeo.paint, at, r, 0.9 + 0.5 * p, 0xFF9A22, 0.55f * beat * in);
        FxGeo.wall(FxGeo.glow, at, r, 1.8 + p, 0xFF6A14, 0.35f * beat * in);
    }

    static void gather(Vec3 at, double r, float t, float p) {
        float in = Mth.clamp(t / 5, 0, 1);
        for (int i = 0; i < 5; i++) {
            double f = 1 - (p * 1.4 + i / 5.0) % 1, d = 2 + (r - 2) * f;
            float a = in * (float) Math.sin(f * Math.PI) * (0.5f + 0.5f * p);
            FxGeo.ground(FxGeo.paint, at, d, d + 2.2, 0, FxGeo.TAU, FxGeo.NILE, 0.85f * a, 0, 0.045);
            FxGeo.ground(FxGeo.glow, at, d, d + 1, 0, FxGeo.TAU, FxGeo.NILE, 0.6f * a, 0, 0.05);
        }
        FxGeo.ground(FxGeo.paint, at, r - 0.7, r, 0, FxGeo.TAU, FxGeo.NILE, 0.9f * in, 0.9f * in, 0.05);
        FxGeo.wall(FxGeo.paint, at, r, 2 + 2 * p, FxGeo.NILE, 0.4f * in);
        FxGeo.ground(FxGeo.glow, at, 0, 3 + 3 * p, 0, FxGeo.TAU, FxGeo.NILE, 0.8f * p, 0, 0.055);
    }

    static void fan(Vec3 at, List<Vec3> to, float t, float p) {
        Vec3 sum = Vec3.ZERO;
        double r = 0, wide = 0;
        for (Vec3 v : to) {
            Vec3 way = v.subtract(at).multiply(1, 0, 1);
            r = Math.max(r, way.length());
            sum = sum.add(way.normalize());
        }
        sum = sum.normalize();
        for (Vec3 v : to) {
            wide = Math.max(wide, Math.acos(Mth.clamp(v.subtract(at).multiply(1, 0, 1).normalize().dot(sum), -1, 1)));
        }
        double half = Math.min(Math.PI, wide * (1 + 1.0 / to.size()) + 0.12), start = Math.atan2(sum.z, sum.x) - half, arc = half * 2;
        float in = Mth.clamp(t / 4, 0, 1), beat = beat(p, t);
        double fill = Math.max(0.1, arc * p);
        FxGeo.ground(FxGeo.paint, at, 0, r, start, arc, 0x1C0502, 0.38f * in, 0.5f * in, 0.05);
        FxGeo.ground(FxGeo.paint, at, 0, r * p, start, arc, p > 0.82f ? 0xFF6A1C : FxGeo.BLOOD, 0.35f * in, 0.75f * in, 0.055);
        FxGeo.ground(FxGeo.paint, at, Math.max(0, r * p - 0.35), r * p, start, arc, 0xFFE9B0, 0.1f * in, 0.95f * in, 0.06);
        for (double d = 4; d < r - 1; d += 3.2) {
            FxGeo.ground(FxGeo.paint, at, d, d + 0.3, start + fill - Math.min(fill, 0.5), Math.min(fill, 0.5), 0xFFD02E, 0.85f * in, 0.85f * in, 0.065);
        }
        FxGeo.ground(FxGeo.paint, at, r - 0.75, r + 0.15, start, arc, 0x140300, 0.85f * in, 0.85f * in, 0.066);
        FxGeo.ground(FxGeo.paint, at, r - 0.55, r - 0.05, start, arc, 0xFFD02E, in, in, 0.07);
        FxGeo.ground(FxGeo.glow, at, r - 1.5, r, start, arc, 0xFF8A1E, 0, 0.55f * beat * in, 0.075);
        for (int s = 0; s < 2; s++) {
            Vec3 way = FxGeo.round(start + arc * s);
            FxGeo.strip(FxGeo.paint, at, way, 0, r, -0.38, 0.38, 0x140300, 0.85f * in, 0.85f * in, 0.066);
            FxGeo.strip(FxGeo.paint, at, way, 0, r, -0.24, 0.24, 0xFFD02E, in, in, 0.07);
            FxGeo.rail(FxGeo.paint, at, way, 0, r, 0, 0.9 + 0.5 * p, 0xFF9A22, 0.5f * beat * in);
            FxGeo.rail(FxGeo.glow, at, way, 0, r, 0, 1.8 + p, 0xFF6A14, 0.32f * beat * in);
        }
    }

    static void line(Vec3 from, Vec3 to, double wide, float t, float p) {
        Vec3 way = new Vec3(to.x - from.x, 0, to.z - from.z);
        double far = way.length();
        if (far < 0.1) {
            circle(from, Math.max(1, wide), t, p);
            return;
        }
        way = way.scale(1 / far);
        float in = Mth.clamp(t / 4, 0, 1), beat = beat(p, t);
        double band = Math.min(0.4, wide * 0.25), fill = far * p;
        FxGeo.strip(FxGeo.paint, from, way, 0, far, -wide, wide, 0x1C0502, 0.45f * in, 0.45f * in, 0.05);
        FxGeo.strip(FxGeo.paint, from, way, 0, fill, -wide, wide, p > 0.82f ? 0xFF6A1C : FxGeo.BLOOD, 0.45f * in, 0.78f * in, 0.055);
        FxGeo.strip(FxGeo.paint, from, way, Math.max(0, fill - 0.3), fill, -wide, wide, 0xFFE9B0, 0.2f * in, 0.95f * in, 0.06);
        double step = Math.max(2.6, wide * 1.6), slide = t * 0.12 % step;
        int bits = Mth.clamp(Mth.ceil(wide / 0.45), 2, 7);
        for (double s = slide; s < far - 0.4; s += step) {
            for (int b = 0; b < bits; b++) {
                double near = wide * 0.75 * b / bits, next = wide * 0.75 * (b + 1) / bits, back = s - b * wide * 0.7 / bits;
                if (back > 0) {
                    FxGeo.strip(FxGeo.paint, from, way, back, back + 0.42, near, next, 0xFFD02E, 0.85f * in, 0.85f * in, 0.065);
                    FxGeo.strip(FxGeo.paint, from, way, back, back + 0.42, -next, -near, 0xFFD02E, 0.85f * in, 0.85f * in, 0.065);
                }
            }
        }
        for (int s = -1; s <= 1; s += 2) {
            double edge = wide * s;
            FxGeo.strip(FxGeo.paint, from, way, 0, far, Math.min(edge, edge - band * 1.5 * s), Math.max(edge, edge - band * 1.5 * s), 0x140300, 0.85f * in, 0.85f * in, 0.066);
            FxGeo.strip(FxGeo.paint, from, way, 0, far, Math.min(edge, edge - band * s), Math.max(edge, edge - band * s), 0xFFD02E, in, in, 0.07);
            FxGeo.rail(FxGeo.paint, from, way, 0, far, edge, 0.9 + 0.5 * p, 0xFF9A22, 0.5f * beat * in);
            FxGeo.rail(FxGeo.glow, from, way, 0, far, edge, 1.8 + p, 0xFF6A14, 0.32f * beat * in);
        }
        FxGeo.strip(FxGeo.paint, from, way, far - band, far, -wide, wide, 0xFFD02E, in, in, 0.07);
    }

    static void share(Vec3 at, double r, float t, float p, float a) {
        float beat = 0.75f + 0.25f * Mth.sin(t * 0.3f);
        FxGeo.ground(FxGeo.paint, at, 0, r, 0, FxGeo.TAU, 0x03302E, 0.2f * a, 0.5f * a, 0.05);
        FxGeo.ground(FxGeo.paint, at, r - 0.75, r + 0.12, 0, FxGeo.TAU, 0x02201F, 0.9f * a, 0.9f * a, 0.06);
        FxGeo.ground(FxGeo.paint, at, r - 0.55, r - 0.05, -Math.PI / 2, FxGeo.TAU * (1 - p), FxGeo.NILE, a, a, 0.065);
        for (int i = 0; i < 8; i++) {
            double c = FxGeo.TAU * i / 8 - t * 0.02;
            for (int s = 0; s < 3; s++) {
                double out = r - 1 - s * 0.35 - (t * 0.05 % 0.8), w = 0.24 - s * 0.07;
                FxGeo.ground(FxGeo.paint, at, out - 0.33, out, c - w / 2, w, 0xFFD65A, 0.9f * a, 0.9f * a, 0.065);
            }
        }
        FxGeo.wall(FxGeo.paint, at, r, 1.1, FxGeo.NILE, 0.5f * a * beat);
        FxGeo.wall(FxGeo.glow, at, r, 2.2, FxGeo.NILE, 0.35f * a * beat);
    }
}
