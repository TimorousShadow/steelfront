package dev.timorousshadow.steelfront.ballistics;

import dev.timorousshadow.steelfront.Specs;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class Armor {
    public enum Outcome { MISS, RICOCHET, STOPPED, PENETRATED }

    public record Entry(Specs.Zone zone, float distance, Vector3f normal, float thickness) {
    }

    public record Module(String name, float distance) {
    }

    public record Result(Outcome outcome, String zone, float distance, float angle, float effective, float penetration, float residual, Vec3 normal, List<Module> modules) {
    }

    private static final Result MISS = new Result(Outcome.MISS, "", 0, 0, 0, 0, 0, Vec3.ZERO, List.of());

    private Armor() {
    }

    public static Entry enter(Specs.Zone zone, Vector3f start, Vector3f dir, float reach) {
        float near = 0;
        float far = reach;
        int axis = -1;
        float sign = 0;
        for (int i = 0; i < 3; i++) {
            float d = dir.get(i);
            float s = start.get(i);
            if (Math.abs(d) < 1e-6f) {
                if (s < zone.from[i] || s > zone.to[i]) {
                    return null;
                }
                continue;
            }
            float a = (zone.from[i] - s) / d;
            float b = (zone.to[i] - s) / d;
            if (Math.min(a, b) > near) {
                near = Math.min(a, b);
                axis = i;
                sign = d > 0 ? -1 : 1;
            }
            far = Math.min(far, Math.max(a, b));
        }
        if (near > far) {
            return null;
        }
        Vector3f normal = new Vector3f();
        float thickness = 0;
        if (axis == 0) {
            normal.set(sign, 0, 0);
            thickness = zone.side;
        } else if (axis == 1) {
            normal.set(0, sign, 0);
            thickness = sign > 0 ? zone.top : zone.bottom;
        } else if (axis == 2) {
            double slope = sign < 0 ? Math.toRadians(zone.slope) : 0;
            normal.set(0, (float) Math.sin(slope), (float) (sign * Math.cos(slope)));
            thickness = sign < 0 ? zone.front : zone.rear;
        }
        return new Entry(zone, near, normal, thickness);
    }

    public static double distance(Specs.Vehicle spec, Frame frame, Vec3 from, Vec3 dir, double reach) {
        double best = Double.MAX_VALUE;
        for (Specs.Zone zone : spec.armor) {
            Entry entry = enter(zone, frame.toLocal(from, zone.turret), frame.directionToLocal(dir, zone.turret), (float) reach * 16);
            if (entry != null) {
                best = Math.min(best, entry.distance / 16);
            }
        }
        return best;
    }

    public static Result trace(Specs.Vehicle spec, Frame frame, Vec3 from, Vec3 dir, double reach, Specs.Round round, float penetration) {
        return null;
    }

    private static Specs.Zone inflate(Specs.Zone zone, float by) {
        Specs.Zone out = new Specs.Zone();
        out.name = zone.name;
        out.from = new float[]{zone.from[0] - by, zone.from[1] - by, zone.from[2] - by};
        out.to = new float[]{zone.to[0] + by, zone.to[1] + by, zone.to[2] + by};
        return out;
    }

    private static Result result(Outcome outcome, Frame frame, Entry entry, float angle, float effective, float penetration, float residual, List<Module> modules) {
        return null;
    }
}
