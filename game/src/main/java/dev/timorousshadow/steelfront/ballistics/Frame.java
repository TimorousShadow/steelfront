package dev.timorousshadow.steelfront.ballistics;

import dev.timorousshadow.steelfront.Specs;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class Frame {
    private final Specs.Turret turret;
    private final Vec3 origin;
    private final Quaternionf body;
    private final Quaternionf ring;
    private final Quaternionf cradle;

    public Frame(Specs.Turret turret, Vec3 origin, float yaw, float pitch, float roll, float turretYaw, float gunPitch) {
        this.turret = turret;
        this.origin = origin;
        this.body = body(yaw, pitch, roll);
        this.ring = new Quaternionf().rotationY((float) Math.toRadians(-turretYaw));
        this.cradle = new Quaternionf().rotationX((float) Math.toRadians(-gunPitch));
    }

    public static Quaternionf body(float yaw, float pitch, float roll) {
        return new Quaternionf().rotationY((float) Math.toRadians(180 - yaw)).rotateX((float) Math.toRadians(pitch)).rotateZ((float) Math.toRadians(roll));
    }

    public Vec3 hullToWorld(float[] p) {
        return out(new Vector3f(p[0], p[1], p[2]));
    }

    public Vec3 turretToWorld(float[] p) {
        return out(spin(new Vector3f(p[0], p[1], p[2])));
    }

    public Vec3 gunToWorld(float[] p) {
        float[] g = turret.gunPivot;
        Vector3f v = new Vector3f(p[0] - g[0], p[1] - g[1], p[2] - g[2]).rotate(cradle).add(g[0], g[1], g[2]);
        return out(spin(v));
    }

    public Vec3 gunDirection() {
        Vector3f v = new Vector3f(0, 0, -1).rotate(cradle).rotate(ring).rotate(body);
        return new Vec3(v.x, v.y, v.z);
    }

    public Vector3f toLocal(Vec3 world, boolean inTurret) {
        Vector3f v = new Vector3f((float) (world.x - origin.x), (float) (world.y - origin.y), (float) (world.z - origin.z)).rotate(new Quaternionf(body).conjugate()).mul(16);
        if (inTurret) {
            float[] t = turret.pivot;
            v.sub(t[0], t[1], t[2]).rotate(new Quaternionf(ring).conjugate()).add(t[0], t[1], t[2]);
        }
        return v;
    }

    public Vector3f directionToLocal(Vec3 direction, boolean inTurret) {
        Vector3f v = new Vector3f((float) direction.x, (float) direction.y, (float) direction.z).rotate(new Quaternionf(body).conjugate());
        return inTurret ? v.rotate(new Quaternionf(ring).conjugate()) : v;
    }

    public Vector3f directionToWorld(Vector3f local, boolean inTurret) {
        Vector3f v = new Vector3f(local);
        if (inTurret) {
            v.rotate(ring);
        }
        return v.rotate(body);
    }

    private Vector3f spin(Vector3f v) {
        float[] t = turret.pivot;
        return v.sub(t[0], t[1], t[2]).rotate(ring).add(t[0], t[1], t[2]);
    }

    private Vec3 out(Vector3f v) {
        v.rotate(body).div(16);
        return origin.add(v.x, v.y, v.z);
    }
}
