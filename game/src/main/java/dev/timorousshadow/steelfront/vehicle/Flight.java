package dev.timorousshadow.steelfront.vehicle;

import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.net.FxPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;

final class Flight {
    private static final double G = 0.05;

    private Flight() {
    }

    static Vec3 heading(float yaw, float pitch) {
        double y = Math.toRadians(yaw);
        double p = Math.toRadians(pitch);
        return new Vec3(-Math.sin(y) * Math.cos(p), Math.sin(p), Math.cos(y) * Math.cos(p));
    }

    static double surface(net.minecraft.world.level.Level level, Vec3 at) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = Mth.floor(at.y) + 3; y >= Mth.floor(at.y) - 2; y--) {
            pos.set(at.x, y, at.z);
            if (level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER)) {
                return level.getFluidState(pos.above()).is(net.minecraft.tags.FluidTags.WATER) ? y + 3 : y + level.getFluidState(pos).getHeight(level, pos);
            }
        }
        return Double.NaN;
    }

    static void tick(VehicleEntity v, VehicleInput in) {
        boolean live = !v.level().isClientSide;
        boolean power = v.engineOn() && !v.wrecked() && v.condition("engine") > 0 && v.fuel() > 0;
        if (live && v.engineOn() && !power) {
            v.stopEngine();
        }
        double top = v.spec.flight.water ? surface(v.level(), v.position()) : Double.NaN;
        boolean afloat = !Double.isNaN(top) && v.getY() < top - v.spec.draft + 0.15;
        boolean ground = v.onGround() || afloat;
        Vec3 before = v.air;
        if (v.wrecked()) {
            v.air = ground ? v.air.scale(0.6) : v.air.scale(0.995).add(0, -G, 0);
            if (!ground) {
                v.attitude(Mth.clamp(v.pitch() - 1.2f, -70, 30), v.roll() + 5, 4);
            }
        } else if (v.spec.flight.balloon()) {
            balloon(v, in, power, ground);
        } else if (v.spec.flight.heli()) {
            heli(v, in, power, ground);
        } else {
            plane(v, in, power, ground);
        }
        if (afloat && v.air.y <= 0.01) {
            v.air = new Vec3(v.air.x * 0.997, Mth.clamp((top - v.spec.draft - v.getY()) * 0.25, -0.1, 0.15), v.air.z * 0.997);
        }
        Vec3 wanted = v.air;
        Vec3 from = v.position();
        v.setDeltaMovement(wanted);
        v.move(MoverType.SELF, wanted);
        Vec3 went = v.position().subtract(from);
        double lost = 0;
        if (v.horizontalCollision) {
            lost = wanted.subtract(went).horizontalDistance();
            v.air = new Vec3(went.x, v.air.y, went.z);
        }
        if (v.verticalCollision) {
            lost = Math.max(lost, Math.abs(wanted.y) - 0.08);
            v.air = new Vec3(v.air.x, 0, v.air.z);
        }
        if (live && (lost > 0.3 && !ground || lost > 0.55)) {
            crash(v, lost, before);
        }
        if (live && power) {
            float load = v.spec.flight.heli() ? 0.6f + 0.4f * Math.max(Math.abs(in.lift()), Math.abs(in.throttle())) : 0.15f + 0.85f * v.throttle();
            v.setFuel(v.fuel() - v.spec.fuelBurn / 20 * load * dev.timorousshadow.steelfront.quest.Progress.thrift(v) * (v.condition("fuel_tank") < 0.5f ? 4 : 1));
        }
        v.speedNow((float) v.air.dot(heading(v.getYRot(), 0)));
        v.fallDistance = 0;
    }

    private static void crash(VehicleEntity v, double lost, Vec3 before) {
    }

    static Vec3 wind(VehicleEntity v) {
        double a = v.level().getDayTime() / 9000.0 + Math.sin(v.level().getDayTime() / 3100.0);
        double force = 0.05 + 0.13 * Mth.clamp(v.height() / 80, 0, 1);
        return new Vec3(Math.cos(a) * force, 0, Math.sin(a) * force);
    }

    private static void balloon(VehicleEntity v, VehicleInput in, boolean power, boolean ground) {
        boolean burn = power && in.lift() > 0;
        v.throttle(Mth.clamp(v.throttle() + (burn ? 0.06f : -0.04f), power ? 0.1f : 0, 1));
        float bag = v.condition("envelope");
        double want = burn ? v.spec.flight.climb * bag : in.lift() < 0 ? -0.17 : power ? -0.008 : -0.06;
        if (bag < 0.4f) {
            want = Math.min(want, -0.12 - (0.4 - bag) * 0.4);
        }
        if (v.getY() > v.level().getMaxBuildHeight() - 20) {
            want = Math.min(want, -0.02);
        }
        double y = v.air.y + (want - v.air.y) * 0.05;
        Vec3 wind = ground ? Vec3.ZERO : wind(v);
        v.turnSpeed += (in.steer() * v.spec.turnRate / 20 - v.turnSpeed) * 0.08f;
        v.attitude(0, 0, ground ? 0 : v.turnSpeed);
        v.air = new Vec3(v.air.x + (wind.x - v.air.x) * 0.03, ground && y < 0 ? -0.05 : y, v.air.z + (wind.z - v.air.z) * 0.03);
    }

    static boolean warm(VehicleEntity v) {
        return v.level().isDay() && !v.level().isRaining() && v.height() < 130 && Math.sin(v.getX() / 38) * Math.cos(v.getZ() / 38) > 0.25
            && !v.level().getFluidState(v.level().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, v.blockPosition()).below()).is(net.minecraft.tags.FluidTags.WATER);
    }

    private static void heli(VehicleEntity v, VehicleInput in, boolean power, boolean ground) {
        Specs.Vehicle spec = v.spec;
        float rotor = v.throttle();
        float goal = v.health("main_rotor") <= 0 ? 0 : power ? 0.55f + 0.45f * v.condition("engine") : !ground && v.air.y < -0.2 ? 0.55f : 0;
        rotor += Mth.clamp(goal - rotor, -0.012f, 0.0125f);
        v.throttle(rotor);
        float max = spec.maxSpeed / 72;
        Vec3 fw = heading(v.getYRot(), 0);
        Vec3 rt = new Vec3(-fw.z, 0, fw.x);
        double fs = v.air.dot(fw);
        double ss = v.air.dot(rt);
        boolean flying = rotor > 0.6f && !ground;
        float steer = in.steer() * spec.turnRate / 20 * rotor * (float) (1 - 0.5 * Math.min(1, Math.abs(fs) / max));
        if (ground) {
            steer *= rotor > 0.8f ? 0.3f : 0;
        }
        if (v.health("tail_rotor") <= 0 && !ground) {
            steer += 9 * rotor;
        }
        v.turnSpeed += (steer - v.turnSpeed) * 0.12f;
        float tilt = in.throttle() < 0 ? 11 : 16;
        float wantPitch = !flying ? 0 : in.throttle() != 0 ? -in.throttle() * tilt : (float) Mth.clamp(fs * 9, -12, 12);
        float wantRoll = !flying ? 0 : -in.steer() * 24 * (float) Math.min(1, Math.abs(fs) / max * 1.8);
        v.attitude(v.pitch() + (wantPitch - v.pitch()) * 0.08f, v.roll() + (wantRoll - v.roll()) * 0.08f, v.turnSpeed);
        double push = Math.sin(Math.toRadians(16)) * G;
        fs += -Math.sin(Math.toRadians(v.pitch())) * G * rotor - fs * push / max;
        ss *= 0.94;
        double vy = v.air.y;
        if (rotor > 0.72f) {
            double hold = Math.min(1, (rotor - 0.72) / 0.2);
            double climb = in.lift() * spec.flight.climb * (in.lift() < 0 ? 1.1 : 1);
            vy += (climb - vy) * 0.07 * hold - G * (1 - hold) * 0.5;
            if (ground && in.lift() <= 0) {
                vy = -0.08;
            }
        } else {
            vy = Math.max(vy - G * (1 - rotor * rotor), -0.45 - (1 - rotor) * 1.6);
        }
        if (ground && vy <= 0) {
            fs *= 0.7;
            ss *= 0.7;
        }
        v.air = new Vec3(fw.x * fs + rt.x * ss, vy, fw.z * fs + rt.z * ss);
        if (!v.level().isClientSide && rotor > 0.4f && spec.flight.rotor != null) {
            strike(v, rotor);
        }
    }

    private static void strike(VehicleEntity v, float rotor) {
    }

    private static void plane(VehicleEntity v, VehicleInput in, boolean power, boolean ground) {
        Specs.Vehicle spec = v.spec;
        float lever = Mth.clamp(v.throttle() + in.throttle() * 0.02f, 0, 1);
        v.throttle(power ? lever : Math.max(0, lever - 0.02f));
        float max = spec.maxSpeed / 72;
        float stall = spec.flight.stall;
        Vec3 dir = heading(v.getYRot(), v.pitch());
        double s = Math.max(0, v.air.dot(dir));
        float wings = v.condition("wings");
        double lift = Math.min(1, s * s / (stall * stall)) * Math.min(1, wings * 1.6);
        float hold = (float) Math.min(1, s / stall) * (0.15f + 0.85f * v.condition("tail"));
        float wantYaw = v.getYRot();
        float wantPitch = 0;
        if (in.target() != null) {
            Vec3 to = in.target().subtract(v.position().add(0, 1.5, 0));
            wantYaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
            wantPitch = (float) Mth.clamp(Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())), -65, 55);
        }
        float rate = spec.turnRate / 20;
        float pitch = v.pitch();
        if (ground) {
            float turn = in.steer() * 1.7f * (float) Math.min(1, s * 5);
            v.turnSpeed += (turn - v.turnSpeed) * 0.2f;
            float up = s > stall * 0.9 && wantPitch > 1 ? Math.min(12, wantPitch) : 0;
            v.attitude(pitch + (up - pitch) * 0.12f, v.roll() * 0.7f, v.turnSpeed);
        } else {
            float off = Mth.wrapDegrees(wantYaw - v.getYRot());
            float turn = Mth.clamp(off * 0.13f, -rate, rate) * hold + in.steer() * 0.7f * hold;
            v.turnSpeed += (turn - v.turnSpeed) * 0.13f;
            float bank = -Mth.clamp(v.turnSpeed / rate, -1, 1) * 64 - in.steer() * 14;
            pitch += Mth.clamp((wantPitch - pitch) * 0.12f, -2.2f, 1.9f) * hold;
            pitch -= (float) (1 - lift) * 1.5f;
            if (wings < 0.2f) {
                bank = v.roll() + 60;
            }
            v.attitude(Mth.clamp(pitch, -80, 60), v.roll() + (bank - v.roll()) * 0.1f, v.turnSpeed);
        }
        dir = heading(v.getYRot(), v.pitch());
        double size = v.air.length();
        Vec3 air = v.air.lerp(dir.scale(size), ground ? 0.5 : 0.16 * lift);
        double thrust = power ? spec.flight.thrust * lever * v.condition("engine") : 0;
        if (spec.flight.glide && !v.wrecked()) {
            if (ground && in.throttle() > 0 && v.occupant(v.seat("driver")) != null) {
                v.winch = 70;
            }
            if (v.winch > 0) {
                v.winch--;
                thrust = s < stall * 2.6 ? 0.035 : 0.012;
                if (!ground && in.throttle() > 0) {
                    air = air.add(0, 0.022, 0);
                }
            } else if (!ground && warm(v)) {
                air = air.add(0, 0.016, 0);
            }
        }
        double drag = spec.flight.thrust * s * s / (max * max) + (ground ? 0.0015 : 0);
        double change = thrust - drag - (ground ? 0 : Math.sin(Math.toRadians(v.pitch())) * 0.014);
        air = air.add(dir.scale(change));
        if (in.brake() && (ground || spec.job.isEmpty())) {
            air = air.scale(ground ? 0.95 : 0.988);
        }
        double down = G * (1 - lift);
        air = air.add(0, ground && v.pitch() < 2 ? -0.06 : -down, 0);
        if (ground && s < 0.01 && thrust == 0) {
            air = new Vec3(0, -0.06, 0);
        }
        v.air = air;
    }
}
