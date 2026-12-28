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
        return null;
    }

    static void tick(VehicleEntity v, VehicleInput in) {
    }

    private static void crash(VehicleEntity v, double lost, Vec3 before) {
    }

    static Vec3 wind(VehicleEntity v) {
        return null;
    }

    private static void balloon(VehicleEntity v, VehicleInput in, boolean power, boolean ground) {
    }

    static boolean warm(VehicleEntity v) {
        return false;
    }

    private static void heli(VehicleEntity v, VehicleInput in, boolean power, boolean ground) {
    }

    private static void strike(VehicleEntity v, float rotor) {
    }

    private static void plane(VehicleEntity v, VehicleInput in, boolean power, boolean ground) {
    }
}
