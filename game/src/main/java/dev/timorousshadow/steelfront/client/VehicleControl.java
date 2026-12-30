package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.ballistics.Armor;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.VehicleActionPacket;
import dev.timorousshadow.steelfront.net.VehicleInputPacket;
import dev.timorousshadow.steelfront.vehicle.VehicleAction;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import dev.timorousshadow.steelfront.vehicle.VehicleInput;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class VehicleControl {
    public static VehicleEntity looking;
    private static VehicleEntity boarded;
    private static int greet;
    private static float zoom, zoomO;
    public static VehicleInput override;
    public static boolean forceSight;
    public static boolean direct = true;
    private static int seq;

    private VehicleControl() {
    }

    public static VehicleEntity riding() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.getVehicle() instanceof VehicleEntity vehicle ? vehicle : null;
    }

    public static boolean sighted() {
        Minecraft mc = Minecraft.getInstance();
        VehicleEntity vehicle = riding();
        return vehicle != null && vehicle.controlsGun(mc.player) && (forceSight || mc.screen == null && mc.options.keyUse.isDown());
    }

    private static boolean held(net.minecraft.client.KeyMapping key) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof WheelScreen && key.getKey().getType() == com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM) {
            return com.mojang.blaze3d.platform.InputConstants.isKeyDown(mc.getWindow().getWindow(), key.getKey().getValue());
        }
        return key.isDown();
    }

    public static float zoom(float partial) {
        return Mth.lerp(partial, zoomO, zoom);
    }

    public static void tick(Minecraft mc, LocalPlayer player) {
        zoomO = zoom;
        zoom = Mth.clamp(zoom + (sighted() ? 0.34f : -0.34f), 0, 1);
        VehicleEntity vehicle = riding();
        looking = vehicle == null && mc.screen == null ? find(player) : null;
        if (vehicle != boarded) {
            if (boarded != null) {
                boarded.letGo();
            }
            boarded = vehicle;
            greet = 10;
        }
        if (vehicle != null && greet-- > 0) {
            mc.gui.setOverlayMessage(net.minecraft.network.chat.Component.empty(), false);
        }
        if (vehicle == null) {
            return;
        }
        Options o = mc.options;
        boolean live = mc.screen == null || mc.screen instanceof WheelScreen;
        float throttle = live ? (held(o.keyUp) ? 1 : 0) - (held(o.keyDown) ? 1 : 0) : 0;
        float steer = live ? (held(o.keyRight) ? 1 : 0) - (held(o.keyLeft) ? 1 : 0) : 0;
        VehicleInput input = new VehicleInput(throttle, steer, live && held(o.keyJump), live && o.keyAttack.isDown(), live && ClientSetup.COAX.isDown(), target(mc, vehicle), live ? (held(o.keyJump) ? 1 : 0) - (held(o.keySprint) ? 1 : 0) : 0);
        if (override != null) {
            input = new VehicleInput(override.throttle(), override.steer(), override.brake(), override.fire(), override.coax(), override.target() != null ? override.target() : input.target(), override.lift());
        }
        seq++;
        if (!pilots(vehicle, player)) {
            vehicle.letGo();
        }
        vehicle.steer(seq, input);
        Net.toServer(new VehicleInputPacket(seq, input));
    }

    private static boolean pilots(VehicleEntity vehicle, LocalPlayer player) {
        return direct && vehicle.spec.flight != null && !vehicle.wrecked() && vehicle.seatOf(player) == vehicle.seat("driver");
    }

    public static void hear(dev.timorousshadow.steelfront.net.PilotPacket packet) {
        LocalPlayer player = Minecraft.getInstance().player;
        VehicleEntity vehicle = riding();
        if (vehicle != null && vehicle.getId() == packet.vehicle() && pilots(vehicle, player)) {
            vehicle.hear(packet.seq(), packet.state());
        }
    }

    public static Vec3 target(Minecraft mc, VehicleEntity vehicle) {
        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 look = mc.player.getViewVector(1);
        Vec3 from = camera.getPosition().add(look.scale(camera.isDetached() && !sighted() ? vehicle.spec.cameraDistance : 0));
        Vec3 to = from.add(look.scale(400));
        HitResult block = mc.level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
        Vec3 end = block.getType() == HitResult.Type.MISS ? to : block.getLocation();
        double reach = from.distanceTo(end);
        for (var entity : mc.level.entitiesForRendering()) {
            if (entity instanceof VehicleEntity other && other != vehicle) {
                reach = Math.min(reach, Armor.distance(other.spec, other.frame(1), from, look, reach));
            }
        }
        EntityHitResult hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(mc.level, mc.player, from, from.add(look.scale(reach)), new net.minecraft.world.phys.AABB(from, end).inflate(1), e -> !(e instanceof VehicleEntity) && e.isPickable() && e.getVehicle() != vehicle, 0.2f);
        if (hit != null) {
            reach = from.distanceTo(hit.getLocation());
        }
        return from.add(look.scale(Math.max(reach, 6)));
    }

    private static VehicleEntity find(LocalPlayer player) {
        Vec3 from = player.getEyePosition();
        Vec3 look = player.getViewVector(1);
        HitResult block = player.level().clip(new ClipContext(from, from.add(look.scale(5)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        double reach = block.getType() == HitResult.Type.MISS ? 5 : from.distanceTo(block.getLocation());
        VehicleEntity best = null;
        for (VehicleEntity vehicle : player.level().getEntitiesOfClass(VehicleEntity.class, player.getBoundingBox().inflate(9))) {
            double distance = Armor.distance(vehicle.spec, vehicle.frame(1), from, look, reach);
            if (distance <= reach) {
                reach = distance;
                best = vehicle;
            }
        }
        return best;
    }

    public static void send(VehicleEntity vehicle, VehicleAction action, int arg) {
        Net.toServer(new VehicleActionPacket(vehicle.getId(), action, arg));
    }

    public static void measure(VehicleEntity vehicle) {
        Minecraft mc = Minecraft.getInstance();
        Vec3 target = target(mc, vehicle);
        double distance = vehicle.frame(1).gunToWorld(vehicle.spec.turret.sight).distanceTo(target);
        send(vehicle, VehicleAction.RANGE, distance > 395 ? 0 : (int) Math.round(distance));
    }

    public static void camera(Camera camera, float partial) {
        VehicleEntity vehicle = riding();
        if (vehicle == null || camera.getEntity() != Minecraft.getInstance().player) {
            return;
        }
        if (sighted()) {
            camera.setPosition(vehicle.frame(partial).gunToWorld(vehicle.spec.turret.sight));
        } else if (camera.isDetached()) {
            camera.setPosition(vehicle.getPosition(partial).add(0, vehicle.getBbHeight() + 1.1, 0));
            camera.move(-camera.getMaxZoom(vehicle.spec.cameraDistance), vehicle.spec.flight != null ? 1.2 : 0, 0);
        } else {
            int seat = Math.max(0, vehicle.seatOf(camera.getEntity()));
            camera.setPosition(vehicle.eye(vehicle.spec.seats.get(seat), partial));
        }
    }
}
