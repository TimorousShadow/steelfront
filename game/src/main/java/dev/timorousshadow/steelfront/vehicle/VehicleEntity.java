package dev.timorousshadow.steelfront.vehicle;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.ballistics.Armor;
import dev.timorousshadow.steelfront.ballistics.Frame;
import dev.timorousshadow.steelfront.ballistics.RoundEntity;
import dev.timorousshadow.steelfront.bomb.BombEntity;
import dev.timorousshadow.steelfront.net.FxPacket;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

public class VehicleEntity extends Entity {
    private static final EntityDataAccessor<CompoundTag> STATE = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Float> HEADING = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> SPEED = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> TURRET = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ELEVATION = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> FUEL = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> RELOAD = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SHELL = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RANGE = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BURNING = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SHOTS = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ENGINE = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> WRECK = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Float> THROTTLE = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> PITCH = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> COAX = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> ROLL = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);

    private static final EntityDataAccessor<Integer> PAINT = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);

    public final Specs.Vehicle spec;
    public final net.minecraft.world.SimpleContainer hold;
    public final net.minecraftforge.fluids.capability.templates.FluidTank tank;
    public net.minecraft.nbt.ListTag animals = new net.minecraft.nbt.ListTag();
    public final List<Long> span = new ArrayList<>();
    public int sections = 48;
    public java.util.UUID trailer, lifted;
    public VehicleEntity puller, near;
    public CompoundTag crate;
    boolean held, rested;
    public final List<java.util.UUID> fleet = new ArrayList<>();
    public Track track;
    double clear = 1000;
    int winch;
    public boolean recorder;
    String why = "Hit by weapons";
    Vec3 air = Vec3.ZERO;
    private boolean stalled;
    private int coaxShots;
    public float spin, spinO, gear = 1, gearO = 1;
    private final VehicleInput[] inputs;
    float turnSpeed;
    private int coaxDelay;
    private int lerpSteps;
    private double lerpX, lerpY, lerpZ;
    public Flown flown;
    private final java.util.ArrayDeque<Order> orders = new java.util.ArrayDeque<>();
    private int heard, slack = 99, watched;

    private record Order(int seq, VehicleInput input) {
    }
    public static java.util.function.Predicate<VehicleEntity> obscured = vehicle -> false;
    private int blasts = -1;
    private int lastShots;
    public float bodyPitch, bodyPitchO, bodyRoll, bodyRollO;
    public float turretYaw, turretYawO, gunPitch, gunPitchO;
    public float leftTrack, leftTrackO, rightTrack, rightTrackO;
    public float recoil, recoilO;

    public VehicleEntity(EntityType<?> type, Level level) {
        super(type, level);
        spec = Specs.VEHICLES.get(ForgeRegistries.ENTITY_TYPES.getKey(type).getPath());
        inputs = new VehicleInput[spec.seats.size()];
        hold = new net.minecraft.world.SimpleContainer(spec.cargo) {
            @Override
            public boolean stillValid(Player player) {
                return !isRemoved() && !wrecked() && player.distanceToSqr(VehicleEntity.this) < 100;
            }
        };
        tank = new net.minecraftforge.fluids.capability.templates.FluidTank(spec.tank);
        if (spec.job.equals("douse")) {
            tank.setValidator(f -> f.getFluid() == dev.timorousshadow.steelfront.industry.Fluids.get("water"));
        }
        java.util.Arrays.fill(inputs, VehicleInput.NONE);
        setMaxUpStep(spec.boat && !spec.hover ? 0 : 1.1f);
        noCulling = false;
        CompoundTag state = new CompoundTag();
        for (Specs.Zone module : spec.modules) {
            state.putFloat(module.name, module.hp);
        }
        for (String shell : shells()) {
            state.putInt(shell, 0);
        }
        for (int i = 0; i < inputs.length; i++) {
            state.putInt("seat" + i, -1);
        }
        state.putInt("crate", 0);
        state.putFloat("tread", 1);
        state.putString("plate", "");
        entityData.set(STATE, state);
        entityData.set(FUEL, spec.fuel * 0.25f);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(STATE, new CompoundTag());
        entityData.define(HEADING, 0f);
        entityData.define(THROTTLE, 0f);
        entityData.define(PITCH, 0f);
        entityData.define(ROLL, 0f);
        entityData.define(COAX, 0);
        entityData.define(SPEED, 0f);
        entityData.define(TURRET, 0f);
        entityData.define(ELEVATION, 0f);
        entityData.define(FUEL, 0f);
        entityData.define(RELOAD, 0);
        entityData.define(SHELL, 0);
        entityData.define(RANGE, 0);
        entityData.define(BURNING, 0);
        entityData.define(SHOTS, 0);
        entityData.define(ENGINE, false);
        entityData.define(WRECK, false);
        entityData.define(PAINT, -1);
    }

    private void edit(java.util.function.Consumer<CompoundTag> change) {
        CompoundTag copy = entityData.get(STATE).copy();
        change.accept(copy);
        entityData.set(STATE, copy);
    }

    public void crate(CompoundTag tag, BlockState state) {
        crate = tag;
        edit(t -> t.putInt("crate", state == null ? 0 : net.minecraft.world.level.block.Block.getId(state)));
    }

    public BlockState carried() {
        return net.minecraft.world.level.block.Block.stateById(entityData.get(STATE).getInt("crate"));
    }

    public void turn(float yaw, float speed) {
        yRotO = getYRot();
        setYRot(yaw);
        entityData.set(HEADING, yaw);
        entityData.set(SPEED, speed);
    }

    public void quench() {
        if (!wrecked()) {
            entityData.set(BURNING, 0);
        }
    }

    public CompoundTag care = new CompoundTag();
    private float worn;

    public float tread() {
        return Math.max(0, entityData.get(STATE).getFloat("tread") - worn);
    }

    public void tread(float value) {
        worn = entityData.get(STATE).getFloat("tread") - value;
        if (worn < 0 || worn > 0.01f || value == 0 && worn > 0) {
            worn = 0;
            edit(t -> t.putFloat("tread", value));
        }
    }

    public String plate() {
        return entityData.get(STATE).getString("plate");
    }

    public void plate(String text) {
        edit(t -> t.putString("plate", text));
    }

    public int colour() {
        return entityData.get(PAINT);
    }

    public void paint(int rgb) {
    }

    public void wear(String part, float amount) {
        edit(t -> t.putFloat(part, Math.max(Math.min(t.getFloat(part), spec.moduleHp(part) * 0.6f), t.getFloat(part) - amount)));
    }

    public void weld(float amount) {
    }

    public float throttle() {
        return flown != null ? flown.throttle : entityData.get(THROTTLE);
    }

    void throttle(float value) {
        if (flown != null) {
            flown.throttle = value;
            return;
        }
        entityData.set(THROTTLE, value);
    }

    public float pitch() {
        return flown != null ? flown.pitch : entityData.get(PITCH);
    }

    public float roll() {
        return flown != null ? flown.roll : entityData.get(ROLL);
    }

    void attitude(float pitch, float roll, float turn) {
        if (flown != null) {
            flown.pitch = pitch;
            flown.roll = Math.abs(roll) < 0.01f ? 0 : roll;
            setYRot(getYRot() + turn);
            return;
        }
        entityData.set(PITCH, pitch);
        entityData.set(ROLL, Math.abs(roll) < 0.01f ? 0 : roll);
        yRotO = getYRot();
        setYRot(getYRot() + turn);
        entityData.set(HEADING, getYRot());
    }

    void speedNow(float speed) {
        if (flown != null) {
            flown.speed = speed;
            return;
        }
        entityData.set(SPEED, speed);
    }

    void stopEngine() {
        entityData.set(ENGINE, false);
    }

    public void launchAt(Vec3 velocity, float throttle) {
        air = velocity;
        entityData.set(THROTTLE, throttle);
        entityData.set(ENGINE, true);
        entityData.set(SPEED, (float) velocity.horizontalDistance());
    }

    public double airspeed() {
        return air.length();
    }

    public double height() {
        return getY() - level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ());
    }

    public double gap(Vec3 at) {
        double best = 99;
        for (Specs.Zone zone : spec.armor) {
            Vector3f p = frame(1).toLocal(at, zone.turret);
            double sum = 0;
            for (int i = 0; i < 3; i++) {
                double d = Math.max(0, Math.max(zone.from[i] - p.get(i), p.get(i) - zone.to[i])) / 16;
                sum += d * d;
            }
            best = Math.min(best, Math.sqrt(sum));
        }
        return best;
    }

    public float health(String module) {
        CompoundTag state = entityData.get(STATE);
        return state.contains(module) ? state.getFloat(module) : 100;
    }

    public float condition(String module) {
        return Mth.clamp(health(module) / spec.moduleHp(module), 0, 1);
    }

    public int ammo(String round) {
        return entityData.get(STATE).getInt(round);
    }

    public void setAmmo(String round, int count) {
        edit(t -> t.putInt(round, count));
    }

    public float speed() {
        return flown != null ? flown.speed : entityData.get(SPEED);
    }

    public float kmh() {
        return speed() * 72;
    }

    public double airSpeed() {
        return spec.flight == null ? 0 : air.length();
    }

    public float fuel() {
        return entityData.get(FUEL);
    }

    public void setFuel(float litres) {
        entityData.set(FUEL, Mth.clamp(litres, 0, spec.fuel));
    }

    public int reload() {
        return entityData.get(RELOAD);
    }

    public int range() {
        return entityData.get(RANGE);
    }

    public boolean engineOn() {
        return entityData.get(ENGINE);
    }

    public boolean wrecked() {
        return entityData.get(WRECK);
    }

    private int wreckSeen = -1;

    public float blown(float partial) {
        if (!wrecked() || spec.flight != null || health("ammo_rack") > 0) {
            wreckSeen = -1;
            return 0;
        }
        if (wreckSeen < 0) {
            wreckSeen = entityData.get(BURNING) > 1150 ? tickCount : tickCount - 100;
        }
        return Math.max(0.01f, tickCount - wreckSeen + partial);
    }

    public boolean burning() {
        return entityData.get(BURNING) > 0;
    }

    public List<String> shells() {
        return spec.armed() ? spec.gun.shells : List.of();
    }

    public String shell() {
        return !spec.armed() ? "" : spec.gun.shells.get(entityData.get(SHELL));
    }

    public int reloadTime() {
        if (!spec.armed()) {
            return 1;
        }
        int interval = Specs.ROUNDS.get(shell()).interval;
        if (interval > 0) {
            return interval;
        }
        boolean loader = occupant(seat("loader")) != null;
        return Math.round(spec.gun.reload * 20 * (loader ? 1 : 1.4f) * (2 - condition("gun")));
    }

    public void aim(float yaw, float pitch) {
        entityData.set(TURRET, yaw);
        entityData.set(ELEVATION, pitch);
    }

    public void place(float yaw) {
        entityData.set(HEADING, yaw);
        setYRot(yaw);
        yRotO = yaw;
    }

    public int seat(String role) {
        for (int i = 0; i < spec.seats.size(); i++) {
            String name = spec.seats.get(i).role;
            if (name.equals(role) || role.equals("driver") && name.equals("pilot")) {
                return i;
            }
        }
        return -1;
    }

    public int seatOf(Entity entity) {
        CompoundTag state = entityData.get(STATE);
        for (int i = 0; i < inputs.length; i++) {
            if (state.getInt("seat" + i) == entity.getId()) {
                return i;
            }
        }
        return -1;
    }

    public Entity occupant(int seat) {
        if (seat < 0) {
            return null;
        }
        int id = entityData.get(STATE).getInt("seat" + seat);
        for (Entity passenger : getPassengers()) {
            if (passenger.getId() == id) {
                return passenger;
            }
        }
        return null;
    }

    public int gunnerSeat() {
        for (String role : new String[]{"gunner", "commander", "driver"}) {
            int seat = seat(role);
            if (occupant(seat) != null) {
                return seat;
            }
        }
        return -1;
    }

    public boolean controlsGun(Entity entity) {
        int seat = seatOf(entity);
        return spec.armed() && seat >= 0 && (seat == gunnerSeat() || spec.flight != null && seat == seat("driver"));
    }

    public void input(Entity from, VehicleInput input) {
        int seat = seatOf(from);
        if (seat >= 0) {
            inputs[seat] = input;
        }
    }

    public void input(net.minecraft.server.level.ServerPlayer from, int seq, VehicleInput input) {
    }

    private void listen(int seat) {
    }

    public int waiting() {
        return orders.size();
    }

    public Flown.State state() {
        return new Flown.State(position(), getYRot(), pitch(), roll(), air, turnSpeed, throttle(), winch);
    }

    private void report(int seat) {
    }

    public void steer(int seq, VehicleInput input) {
        if (flown != null) {
            flown.seq = seq;
            flown.input = input;
        }
    }

    public void hear(int seq, Flown.State state) {
        if (flown == null) {
            flown = new Flown(state);
            air = state.air();
            turnSpeed = state.turn();
            winch = state.winch();
        } else {
            flown.heard(seq, state);
        }
    }

    public void letGo() {
        if (flown != null) {
            Vec3 at = flown.server.at();
            flown = null;
            lerpTo(at.x, at.y, at.z, 0, 0, 4, false);
        }
    }

    private void put(Flown.State s) {
        setYRot(s.yaw());
        flown.pitch = s.pitch();
        flown.roll = s.roll();
        flown.throttle = s.throttle();
        air = s.air();
        turnSpeed = s.turn();
        winch = s.winch();
    }

    private void predict() {
        yRotO = getYRot();
        Flown.State wrong = flown.wrong();
        if (wrong != null && flown.lost()) {
            setPos(flown.server.at());
            put(flown.server);
            flown.forget();
        } else if (wrong != null) {
            Flown.State step = wrong.part();
            Vec3 from = position();
            boolean ground = onGround();
            move(net.minecraft.world.entity.MoverType.SELF, step.at());
            setOnGround(ground);
            step = step.moved(position().subtract(from));
            put(state().moved(from).plus(step));
            flown.shift(step);
        }
        if (flown.seq != flown.done) {
            flown.done = flown.seq;
            Flight.tick(this, flown.input);
            flown.keep(state());
        }
    }

    public Frame frame(float partial) {
        return new Frame(spec.turret, getPosition(partial), Mth.rotLerp(partial, yRotO, getYRot()), Mth.lerp(partial, bodyPitchO, bodyPitch), Mth.lerp(partial, bodyRollO, bodyRoll), Mth.rotLerp(partial, turretYawO, turretYaw), Mth.lerp(partial, gunPitchO, gunPitch));
    }

    @Override
    public void tick() {
        super.tick();
        bodyPitchO = bodyPitch;
        bodyRollO = bodyRoll;
        turretYawO = turretYaw;
        gunPitchO = gunPitch;
        leftTrackO = leftTrack;
        rightTrackO = rightTrack;
        recoilO = recoil;
        if (level().isClientSide) {
            tickClient();
        } else {
            for (int i = 0; i < inputs.length; i++) {
                if (occupant(i) == null) {
                    inputs[i] = VehicleInput.NONE;
                }
            }
            stall();
            if (spec.flight != null) {
                listen(seat("driver"));
                Flight.tick(this, inputs[seat("driver")]);
                report(seat("driver"));
                if (!spec.armed()) {
                    Duty.tick(this, inputs[seat("driver")]);
                }
            } else {
                if (puller != null && (puller.isRemoved() || !getUUID().equals(puller.trailer) && !getUUID().equals(puller.lifted) && !puller.fleet.contains(getUUID()))) {
                    puller = null;
                }
                if (spec.rail) {
                    Rail.tick(this, seat("driver") < 0 ? VehicleInput.NONE : inputs[seat("driver")]);
                } else if (puller == null && spec.boat) {
                    Sail.tick(this, inputs[seat("driver")]);
                } else if (puller == null) {
                    drive();
                }
                if (!spec.armed()) {
                    Duty.tick(this, seat("driver") < 0 ? VehicleInput.NONE : inputs[seat("driver")]);
                }
            }
            if (spec.armed()) {
                if (trailer != null) {
                    Duty.tow(this);
                }
                traverse();
                weapons();
            }
            hazards();
            Care.tick(this);
        }
        if (spec.flight != null || spec.boat || spec.rail) {
            float ease = level().isClientSide && flown == null ? 0.45f : 1;
            bodyPitch += (pitch() - bodyPitch) * ease;
            bodyRoll += (roll() - bodyRoll) * ease;
        } else {
            settle();
        }
        turretYaw = entityData.get(TURRET);
        gunPitch = entityData.get(ELEVATION);
        recoil *= 0.72f;
        int fired = entityData.get(COAX);
        if (spec.armed() && fired != coaxShots) {
            coaxShots = fired;
            float[][] points = spec.coax.points;
            Frame frame = frame(1);
            Vec3 at = points == null ? frame.gunToWorld(spec.turret.coax) : frame.hullToWorld(points[(fired - 1 + points.length) % points.length]);
            fx(FxPacket.Kind.SMALL_MUZZLE, at.subtract(getX() - xo, getY() - yo, getZ() - zo), frame.gunDirection(), Specs.ROUNDS.get(spec.coax.round).calibre > 25 ? 2.6f : Specs.ROUNDS.get(spec.coax.round).calibre > 10 ? 1.7f : 1);
        }
        if (entityData.get(SHOTS) != lastShots) {
            lastShots = entityData.get(SHOTS);
            recoil = 1;
        }
    }

    private void stall() {
        if (dev.timorousshadow.steelfront.god.God.still(level(), blockPosition())) {
            if (engineOn()) {
                stalled = true;
                entityData.set(ENGINE, false);
            }
            if (spec.flight != null && !wrecked() && air.y < -0.4) {
                air = new Vec3(air.x, -0.4, air.z);
            }
        } else if (stalled) {
            stalled = false;
            if (!wrecked() && fuel() > 0 && health("engine") > 0 && !getPassengers().isEmpty()) {
                entityData.set(ENGINE, true);
            }
        }
    }

    private void tickClient() {
        if (blasts >= 0 && entityData.get(SHOTS) > blasts) {
            blast();
        }
        blasts = entityData.get(SHOTS);
        if (flown != null && wrecked()) {
            letGo();
        }
        if (flown != null) {
            predict();
            spinO = spin;
            gearO = gear;
            fly();
            return;
        }
        if (lerpSteps > 0) {
            setPos(getX() + (lerpX - getX()) / lerpSteps, getY() + (lerpY - getY()) / lerpSteps, getZ() + (lerpZ - getZ()) / lerpSteps);
            lerpSteps--;
        }
        float turn = Mth.wrapDegrees(entityData.get(HEADING) - getYRot());
        yRotO = getYRot();
        setYRot(getYRot() + turn * 0.5f);
        float slip = (float) Math.toRadians(turn * 0.5f) * spec.track / 2;
        spinO = spin;
        gearO = gear;
        if (spec.flight != null) {
            fly();
            return;
        }
        leftTrack += (speed() + slip) * 16;
        rightTrack += (speed() - slip) * 16;
        if (engineOn() && !wrecked()) {
            if (tickCount % 3 == 0) {
                Vec3 exhaust = frame(1).hullToWorld(spec.wheeled ? new float[]{6, 7, spec.hitch * 16} : new float[]{tickCount % 2 == 0 ? 5 : -5, 21, 73});
                fx(FxPacket.Kind.EXHAUST, exhaust, new Vec3(0, 0.05, 0), 1);
            }
            if (spec.boat && Math.abs(speed()) > 0.05f) {
                for (int side = -1; side <= 1; side += 2) {
                    Vec3 wake = frame(1).hullToWorld(new float[]{spec.track * 8 * side, spec.draft * 16 + 1, spec.hitch * 12});
                    level().addParticle(net.minecraft.core.particles.ParticleTypes.SPLASH, wake.x, wake.y, wake.z, 0, 0.1, 0);
                }
            } else if (!spec.rail && Math.abs(speed()) > 0.08f && tickCount % 2 == 0) {
                for (int side = -1; side <= 1; side += 2) {
                    fx(FxPacket.Kind.DUST, frame(1).hullToWorld(spec.wheeled ? new float[]{spec.track * 8 * side, 2, spec.wheelbase * 8} : new float[]{20 * side, 2, speed() > 0 ? 62 : -17}), new Vec3(0, 0.05, 0), 0.7f + Math.abs(speed()));
                }
            }
        }
        smoulder();
    }

    private void smoulder() {
        if ((burning() || wrecked()) && tickCount % 2 == 0) {
            boolean air = spec.flight != null;
            Vec3 p = frame(1).hullToWorld(new float[]{random.nextInt(14) - 7, air ? 30 : 24, air ? 20 : spec.wheeled ? -spec.nose * 16 + 10 : wrecked() ? 20 : 54});
            fx(FxPacket.Kind.BURN, p, Vec3.ZERO, wrecked() ? 1.5f : 1.1f);
        }
    }

    private void fly() {
        float rotor = throttle();
        spin += spec.flight.heli() ? rotor * 62 : engineOn() ? 24 + rotor * 40 : 0;
        double height = height();
        if (!spec.flight.heli()) {
            boolean down = onGround() || height < 9 && speed() < spec.flight.stall * 2.2f;
            gear = Mth.clamp(gear + (down ? 0.06f : -0.06f), 0, 1);
            if (spec.armed() && speed() > 1.4f && Math.abs(turnOf()) > 1.2f && tickCount % 2 == 0) {
                for (int side = -1; side <= 1; side += 2) {
                    fx(FxPacket.Kind.VAPOUR, frame(1).hullToWorld(new float[]{107 * side, 28, 5}), Vec3.ZERO, 1);
                }
            }
            if (spec.armed() && engineOn() && rotor > 0.2f) {
                for (int i = 0; i < 6; i++) {
                    fx(FxPacket.Kind.EXHAUST, frame(i / 2 / 3f).hullToWorld(new float[]{i % 2 * 34 - 17, 43, 70}), Vec3.ZERO, 0.3f + rotor * 0.3f);
                }
            }
        } else if (spec.flight.balloon()) {
            if (rotor > 0.6f && tickCount % 2 == 0) {
                level().addParticle(net.minecraft.core.particles.ParticleTypes.FLAME, getX(), getY() + 2.8, getZ(), 0, 0.12, 0);
            }
        } else if (rotor > 0.5f && height < 9) {
            fx(FxPacket.Kind.WASH, new Vec3(getX(), getY() - height, getZ()), Vec3.ZERO, rotor * (float) (1 - height / 11));
        }
        smoulder();
    }

    private float turnOf() {
        return Mth.wrapDegrees(getYRot() - yRotO);
    }

    private void fx(FxPacket.Kind kind, Vec3 at, Vec3 dir, float scale) {
        if (level().isClientSide) {
            FxPacket.play(level(), kind, at, dir, scale);
        }
    }

    private void blast() {
        if (spec.flight != null) {
            return;
        }
        Frame frame = frame(1);
        Vec3 muzzle = frame.gunToWorld(spec.turret.muzzle);
        if (obscured.test(this)) {
            muzzle = muzzle.add(frame.gunDirection().scale(1.5));
        }
        fx(FxPacket.Kind.MUZZLE, muzzle, frame.gunDirection(), obscured.test(this) ? 0.35f : 1);
    }

    private void drive() {
    }

    private float grip() {
        if (!spec.wheeled) {
            return 1;
        }
        BlockState below = level().getBlockState(BlockPos.containing(getX(), getY() - 0.2, getZ()));
        boolean soft = below.is(net.minecraft.tags.BlockTags.DIRT) || below.is(net.minecraft.tags.BlockTags.SAND) || below.is(net.minecraft.tags.BlockTags.SNOW);
        boolean rough = spec.type.startsWith("Farm") || spec.type.startsWith("Construction") || spec.id.equals("dirt_buggy") || spec.id.equals("quad_bike") || spec.id.equals("bridge_layer");
        return soft && !rough ? 0.6f : soft ? 1 : spec.road;
    }

    private void crush() {
    }

    private void settle() {
        double r = Math.toRadians(getYRot());
        Vec3 forward = new Vec3(-Math.sin(r), 0, Math.cos(r)).scale(spec.wheelbase / 2);
        Vec3 side = new Vec3(-Math.cos(r), 0, -Math.sin(r)).scale(spec.track / 2);
        double fl = ground(position().add(forward).subtract(side));
        double fr = ground(position().add(forward).add(side));
        double bl = ground(position().subtract(forward).subtract(side));
        double br = ground(position().subtract(forward).add(side));
        float pitch = (float) Math.toDegrees(Math.atan2((fl + fr - bl - br) / 2, spec.wheelbase));
        float roll = (float) Math.toDegrees(Math.atan2((fr + br - fl - bl) / 2, spec.track));
        bodyPitch += (Mth.clamp(pitch, -35, 35) - bodyPitch) * 0.2f;
        bodyRoll += (Mth.clamp(roll, -25, 25) - bodyRoll) * 0.2f;
    }

    private double ground(Vec3 at) {
        BlockHitResult hit = level().clip(new ClipContext(at.add(0, 1.3, 0), at.add(0, -1.3, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        return hit.getType() == HitResult.Type.MISS || hit.isInside() ? at.y : hit.getLocation().y;
    }

    private void traverse() {
    }

    private void weapons() {
    }

    public boolean release(LivingEntity shooter) {
        return false;
    }

    public boolean fireGun(LivingEntity shooter) {
        return false;
    }

    private void launch(String id, Vec3 from, LivingEntity shooter, float spread) {
    }

    private void hazards() {
    }

    public void mend(String module, float amount) {
        edit(t -> t.putFloat(module, Math.min(spec.moduleHp(module), t.getFloat(module) + amount)));
    }

    public void damageModule(String module, float amount) {
    }

    public int totalShells() {
        return shells().stream().mapToInt(this::ammo).sum();
    }

    public void ignite() {
    }

    public void destroy() {
    }

    public List<String> absorb(Specs.Round round, Armor.Result result) {
        return null;
    }

    public VehicleAction primary(Player player) {
        ItemStack held = player.getMainHandItem();
        if (wrecked()) {
            return held.is(Content.item("wrench")) ? VehicleAction.SALVAGE : null;
        }
        if (burning() && held.is(Content.item("fire_extinguisher"))) {
            return VehicleAction.EXTINGUISH;
        }
        if (held.is(Content.item("jerrycan")) && !spec.electric && fuel() < spec.fuel - 1) {
            return VehicleAction.REFUEL;
        }
        if (held.is(Content.item("repair_kit")) && worst() != null) {
            return VehicleAction.REPAIR;
        }
        if (roundFor(held) != null && ammo(roundFor(held)) < capacity(roundFor(held))) {
            return VehicleAction.LOAD;
        }
        if (spec.towed && spec.seats.isEmpty()) {
            return spec.tank > 0 ? VehicleAction.FILL : spec.cargo > 0 || spec.stock > 0 || spec.deck > 0 ? VehicleAction.CARGO : VehicleAction.HITCH;
        }
        return freeSeat() >= 0 ? VehicleAction.ENTER : null;
    }

    public String roundFor(ItemStack stack) {
        if (!spec.armed()) {
            return null;
        }
        for (String id : spec.gun.shells) {
            if (stack.is(Content.item(Specs.ROUNDS.get(id).item))) {
                return id;
            }
        }
        return stack.is(Content.item(Specs.ROUNDS.get(spec.coax.round).item)) ? spec.coax.round : null;
    }

    public int capacity(String round) {
        int i = spec.gun.shells.indexOf(round);
        return i >= 0 ? spec.gun.stowage[i] : spec.coax.stowage;
    }

    public String worst() {
        String worst = null;
        float low = 0.999f;
        for (Specs.Zone module : spec.modules) {
            if (condition(module.name) < low) {
                low = condition(module.name);
                worst = module.name;
            }
        }
        return worst;
    }

    public int freeSeat() {
        for (int i = 0; i < inputs.length; i++) {
            if (occupant(i) == null) {
                return i;
            }
        }
        return -1;
    }

    public void act(Player player, VehicleAction action, int arg) {
    }

    public List<String> rounds() {
        List<String> all = new ArrayList<>(shells());
        if (spec.armed()) {
            all.add(spec.coax.round);
        }
        return all;
    }

    private static ItemStack find(Player player, net.minecraft.world.item.Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private void use(Player player, ItemStack stack, int cooldown) {
    }

    private void sound(SoundEvent event, float volume, float pitch) {
        level().playSound(null, getX(), getY() + 1, getZ(), event, SoundSource.PLAYERS, volume, pitch);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack box = player.getItemInHand(hand);
        if (box.is(Content.item("clean_fuel")) || box.is(Content.item("used_wheel")) || box.is(Content.item("used_parts"))) {
            if (!level().isClientSide) {
                Care.apply(this, player, box);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (box.is(Content.item("tow_rope"))) {
            if (!level().isClientSide) {
                Care.rope(this, player, box);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (spec.wheeled && !wrecked() && box.is(Content.item("road_wheel"))) {
            if (!level().isClientSide) {
                Care.wheel(this, player, box);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (box.is(Content.item("flight_recorder")) && spec.flight != null && !recorder && !wrecked() && !box.hasTag()) {
            if (!level().isClientSide) {
                recorder = true;
                if (!player.getAbilities().instabuild) {
                    box.shrink(1);
                }
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("Flight recorder fitted"), true);
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && source.getDirectEntity() instanceof Player player && player.getAbilities().instabuild && player.isShiftKeyDown()) {
            discard();
            return true;
        }
        if (!level().isClientSide && source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) && amount > 8) {
            if (spec.modules.isEmpty()) {
                return false;
            }
            damageModule(spec.flight != null || !spec.armed() ? spec.modules.get(random.nextInt(spec.modules.size())).name : random.nextBoolean() ? "left_track" : "right_track", amount * 0.4f);
        }
        return false;
    }

    @Override
    protected void removePassenger(Entity passenger) {
        int seat = seatOf(passenger);
        super.removePassenger(passenger);
        if (seat >= 0 && !level().isClientSide) {
            edit(t -> t.putInt("seat" + seat, -1));
        }
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().size() < inputs.length;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        int seat = seatOf(passenger);
        Specs.Seat place = spec.seats.get(Math.max(0, seat));
        Vec3 eye = eye(place, 1);
        move.accept(passenger, eye.x, eye.y - passenger.getEyeHeight(), eye.z);
    }

    public Vec3 eye(Specs.Seat seat, float partial) {
        Frame frame = frame(partial);
        return seat.turret ? frame.turretToWorld(seat.eye) : frame.hullToWorld(seat.eye);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        double r = Math.toRadians(getYRot());
        for (int side = 1; side >= -1; side -= 2) {
            Vec3 at = position().add(Math.cos(r) * 2.6 * side, 0.1, Math.sin(r) * 2.6 * side);
            if (level().noCollision(passenger, passenger.getDimensions(passenger.getPose()).makeBoundingBox(at))) {
                return at;
            }
        }
        return position().add(0, getBbHeight() + 0.1, 0);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpSteps = 4;
    }

    @Override
    public void recreateFromPacket(net.minecraft.network.protocol.game.ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        yRotO = getYRot();
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean canCollideWith(Entity other) {
        return other instanceof VehicleEntity v && v != this && v.puller != this && puller != v && !v.getUUID().equals(trailer) && !v.getUUID().equals(lifted) && !fleet.contains(v.getUUID()) && !spec.rail && !v.spec.rail;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean canBeRiddenUnderFluidType(net.minecraftforge.fluids.FluidType type, Entity rider) {
        return spec.sub || super.canBeRiddenUnderFluidType(type, rider);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 256 * 256;
    }

    @Override
    public net.minecraft.world.phys.AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(spec.flight != null ? 9 : 4);
    }

    @Override
    public Component getTypeName() {
        return Component.literal(spec.name);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        CompoundTag state = entityData.get(STATE).copy();
        for (int i = 0; i < inputs.length; i++) {
            state.remove("seat" + i);
        }
        if (!spec.armed()) {
            tag.put("Hold", net.minecraft.world.ContainerHelper.saveAllItems(new CompoundTag(), items()));
            tag.put("Tank", tank.writeToNBT(new CompoundTag()));
            tag.put("Animals", animals);
            tag.putLongArray("Span", span);
            tag.putInt("Sections", sections);
            net.minecraft.nbt.ListTag ids = new net.minecraft.nbt.ListTag();
            fleet.forEach(id -> ids.add(net.minecraft.nbt.NbtUtils.createUUID(id)));
            tag.put("Fleet", ids);
            tag.putBoolean("Recorder", recorder);
            if (trailer != null) {
                tag.putUUID("Trailer", trailer);
            }
            if (lifted != null) {
                tag.putUUID("Lifted", lifted);
            }
            if (crate != null) {
                tag.put("Crate", crate);
            }
        }
        state.putFloat("tread", tread());
        tag.put("State", state);
        tag.put("Care", care);
        tag.putFloat("Fuel", fuel());
        tag.putFloat("Turret", entityData.get(TURRET));
        tag.putFloat("Elevation", entityData.get(ELEVATION));
        tag.putInt("Shell", entityData.get(SHELL));
        tag.putInt("Reload", reload());
        tag.putInt("Burning", entityData.get(BURNING));
        tag.putBoolean("Wreck", wrecked());
        tag.putInt("Paint", colour());
    }

    private net.minecraft.core.NonNullList<ItemStack> items() {
        net.minecraft.core.NonNullList<ItemStack> all = net.minecraft.core.NonNullList.withSize(spec.cargo, ItemStack.EMPTY);
        for (int i = 0; i < spec.cargo; i++) {
            all.set(i, hold.getItem(i));
        }
        return all;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide && reason.shouldDestroy() && !spec.armed() && !isRemoved()) {
            Duty.spill(this);
        }
        super.remove(reason);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (!spec.armed() && tag.contains("Hold")) {
            net.minecraft.core.NonNullList<ItemStack> all = net.minecraft.core.NonNullList.withSize(spec.cargo, ItemStack.EMPTY);
            net.minecraft.world.ContainerHelper.loadAllItems(tag.getCompound("Hold"), all);
            for (int i = 0; i < spec.cargo; i++) {
                hold.setItem(i, all.get(i));
            }
            tank.readFromNBT(tag.getCompound("Tank"));
            animals = tag.getList("Animals", 10);
            span.clear();
            for (long at : tag.getLongArray("Span")) {
                span.add(at);
            }
            sections = tag.getInt("Sections");
            recorder = tag.getBoolean("Recorder");
            fleet.clear();
            tag.getList("Fleet", 11).forEach(id -> fleet.add(net.minecraft.nbt.NbtUtils.loadUUID(id)));
            trailer = tag.hasUUID("Trailer") ? tag.getUUID("Trailer") : null;
            lifted = tag.hasUUID("Lifted") ? tag.getUUID("Lifted") : null;
            crate = tag.contains("Crate") ? tag.getCompound("Crate") : null;
        }
        care = tag.getCompound("Care").copy();
        if (tag.contains("State")) {
            CompoundTag saved = tag.getCompound("State");
            edit(t -> saved.getAllKeys().stream().filter(t::contains).forEach(k -> t.put(k, saved.get(k).copy())));
            setFuel(tag.getFloat("Fuel"));
            aim(tag.getFloat("Turret"), tag.getFloat("Elevation"));
            entityData.set(SHELL, Mth.clamp(tag.getInt("Shell"), 0, Math.max(0, shells().size() - 1)));
            entityData.set(RELOAD, tag.getInt("Reload"));
            entityData.set(BURNING, tag.getInt("Burning"));
            entityData.set(WRECK, tag.getBoolean("Wreck"));
            entityData.set(PAINT, tag.contains("Paint") ? tag.getInt("Paint") : -1);
        }
        entityData.set(HEADING, getYRot());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
