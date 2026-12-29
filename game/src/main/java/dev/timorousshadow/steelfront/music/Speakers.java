package dev.timorousshadow.steelfront.music;

import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class Speakers {
    public static final double RANGE = 48, CARRIED = 16;

    public record Mix(Vec3 from, float volume) {
    }

    private Speakers() {
    }

    public static Mix mix(Vec3 ears, Vec3 look, List<Vec3> all) {
        return mix(ears, look, all, RANGE);
    }

    public static Mix mix(Vec3 ears, Vec3 look, List<Vec3> all, double range) {
        Vec3 pull = Vec3.ZERO;
        double power = 0, sum = 0;
        for (Vec3 at : all) {
            Vec3 way = at.subtract(ears);
            double loud = Math.max(0, 1 - way.length() / range);
            loud *= loud;
            pull = pull.add(way.normalize().scale(loud * Math.min(1, way.length() / 2)));
            power += loud;
            sum += loud;
        }
        if (sum < 1.0E-6) {
            return new Mix(ears.add(look), 0);
        }
        pull = pull.scale(1 / sum);
        Vec3 way = pull.add(look.scale(1 - Math.min(1, pull.length())));
        way = way.lengthSqr() < 1.0E-6 ? look : way.normalize();
        return new Mix(ears.add(way.scale(2)), (float) Mth.clamp(Math.sqrt(power), 0, 1));
    }
}
