package dev.timorousshadow.steelfront.vehicle;

import net.minecraft.world.phys.Vec3;

public record VehicleInput(float throttle, float steer, boolean brake, boolean fire, boolean coax, Vec3 target, float lift) {
    public VehicleInput(float throttle, float steer, boolean brake, boolean fire, boolean coax, Vec3 target) {
        this(throttle, steer, brake, fire, coax, target, 0);
    }

    public static final VehicleInput NONE = new VehicleInput(0, 0, false, false, false, null);
}
