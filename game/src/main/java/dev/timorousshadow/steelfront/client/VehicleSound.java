package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class VehicleSound extends AbstractTickableSoundInstance {
    private static final Map<VehicleEntity, VehicleSound> PLAYING = new WeakHashMap<>();
    private final VehicleEntity vehicle;

    private VehicleSound(VehicleEntity vehicle, String id) {
        super(Content.sound(id), SoundSource.PLAYERS, RandomSource.create());
        this.vehicle = vehicle;
        looping = true;
        delay = 0;
        volume = 0.02f;
        tick();
    }

    public static void update(Minecraft mc) {
        for (var entity : mc.level.entitiesForRendering()) {
            if (entity instanceof VehicleEntity vehicle && loud(vehicle) > 0.02f) {
                VehicleSound sound = PLAYING.get(vehicle);
                if (sound == null || sound.isStopped() || !mc.getSoundManager().isActive(sound)) {
                    String id = vehicle.spec.flight != null && vehicle.spec.flight.heli() ? "rotor_loop" : "engine_loop";
                    sound = new VehicleSound(vehicle, id);
                    PLAYING.put(vehicle, sound);
                    mc.getSoundManager().play(sound);
                }
            }
        }
    }

    private static float loud(VehicleEntity vehicle) {
        if (vehicle.wrecked()) {
            return 0;
        }
        if (vehicle.spec.flight == null) {
            return vehicle.engineOn() ? 0.75f + Math.min(0.45f, Math.abs(vehicle.speed()) * 0.8f) : 0;
        }
        if (vehicle.spec.flight.balloon() || vehicle.spec.flight.glide) {
            return 0;
        }
        return vehicle.spec.flight.heli() ? vehicle.throttle() * 1.6f : vehicle.engineOn() ? 0.5f + vehicle.throttle() * 1.5f : 0;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (vehicle.isRemoved()) {
            stop();
            return;
        }
        float goal = loud(vehicle);
        volume += (goal - volume) * 0.18f;
        if (goal <= 0.02f && volume < 0.03f) {
            stop();
            return;
        }
        boolean inside = VehicleControl.riding() == vehicle && Minecraft.getInstance().options.getCameraType().isFirstPerson();
        if (inside) {
            volume = Math.min(volume, 0.7f);
        }
        float load = vehicle.spec.flight == null ? Math.abs(vehicle.speed()) / (vehicle.spec.maxSpeed / 72) : vehicle.throttle();
        float want = vehicle.spec.flight != null && vehicle.spec.flight.heli() ? 0.45f + 0.55f * load : 0.8f + 0.5f * load;
        pitch += (Mth.clamp(want, 0.5f, 1.6f) - pitch) * 0.15f;
        x = vehicle.getX();
        y = vehicle.getY() + 1.5;
        z = vehicle.getZ();
    }
}
