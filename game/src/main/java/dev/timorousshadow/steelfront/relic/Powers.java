package dev.timorousshadow.steelfront.relic;

import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.RelicPackets;
import dev.timorousshadow.steelfront.net.RelicPackets.Fx;
import dev.timorousshadow.steelfront.net.RelicPackets.Fx.Kind;
import dev.timorousshadow.steelfront.world.SafeZone;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Powers {
    private static final int BLUE = 0x8CC8FF, GOLD = 0xFFD23C, LIGHT = 0xFFF2B0, SEA = 0x4FA8FF, VIOLET = 0xB07CFF, FIRE = 0xFF7A30, RED = 0xFF4436, TEAL = 0x66F0E0, WHITE = 0xFFFFFF, SOUL = 0x7A5CC8, TIME = 0x9FE8FF, GREEN = 0x8CF07A;
    private static final int FEATHERS = 0, GUST = 1, SOULS = 2, TOTEM = 3, BREATH = 4, STARS = 5;

    private static final class Job {
        ServerPlayer p;
        ServerLevel level;
        String id;
        int every, left, count;
        long next;
        IntConsumer run;
    }

    private record Step(Vec3 at, float health) {
    }

    private record Mark(ServerLevel level, Vec3 at) {
    }

    private static final List<Job> JOBS = new ArrayList<>();
    private static final Map<String, Long> READY = new HashMap<>();
    private static final Map<UUID, Long> SOFT = new HashMap<>();
    private static final Map<UUID, Deque<Step>> PATH = new HashMap<>();
    private static final Map<String, Mark> MARKS = new HashMap<>();
    private static final Map<String, List<Consumer<Cast>>> ALL = new HashMap<>();

    private Powers() {
    }

    private static final class Cast {
        final ServerPlayer p;
        final ServerLevel level;
        final String id;
        final Vec3 me, way, flat, aim;
        final RandomSource r;
        boolean failed;

        Cast(ServerPlayer p, String id) {
            this.p = p;
            this.id = id;
            level = p.serverLevel();
            me = p.position();
            way = p.getLookAngle();
            flat = Vec3.directionFromRotation(0, p.getYRot());
            aim = Relics.look(p, 60);
            r = p.getRandom();
        }

        void sound(Vec3 at, SoundEvent s, double volume, double pitch) {
            Relics.sound(level, at, s, (float) volume, (float) pitch);
        }

        void fx(Kind kind, Vec3 from, Vec3 to, double size, int life, int colour) {
            Relics.fx(level, new Fx(kind, from, to, (float) size, life, colour));
        }

        void fail(String why) {
            failed = true;
            Relics.say(p, why);
        }

        List<LivingEntity> foes(Vec3 at, double range) {
            List<LivingEntity> out = new ArrayList<>();
            for (Entity e : Relics.near(p, level, at, range)) {
                if (e instanceof LivingEntity l && !(e instanceof ArmorStand) && !(e instanceof net.minecraft.world.entity.OwnableEntity pet && p.getUUID().equals(pet.getOwnerUUID()))) {
                    out.add(l);
                }
            }
            return out;
        }

        List<LivingEntity> foes(double range) {
            return foes(p.position(), range);
        }

        List<ServerPlayer> friends(double range) {
            return level.getPlayers(o -> !o.isSpectator() && o.isAlive() && o.distanceToSqr(p) < range * range);
        }

        LivingEntity target(double far) {
            Vec3 eye = p.getEyePosition();
            return foes(far).stream().filter(e -> e.getBoundingBox().getCenter().subtract(eye).normalize().dot(way) > 0.93 && p.hasLineOfSight(e))
                .max(Comparator.comparingDouble(e -> e.getBoundingBox().getCenter().subtract(eye).normalize().dot(way))).orElse(null);
        }

        void on(double far, Consumer<LivingEntity> act) {
            LivingEntity e = target(far);
            if (e == null) {
                fail("Look at a mob or a player");
            } else {
                act.accept(e);
            }
        }

        void hit(Entity e, double damage) {
            Relics.hurt(p, e, (float) damage);
        }

        void push(Entity e, Vec3 by) {
            Relics.push(e, by);
        }

        void give(LivingEntity e, double seconds, int level, MobEffect... what) {
            for (MobEffect each : what) {
                e.addEffect(new MobEffectInstance(each, (int) (seconds * 20), level, false, false, true), p);
            }
        }

        void root(LivingEntity e, double seconds) {
            give(e, seconds, 6, MobEffects.MOVEMENT_SLOWDOWN);
            give(e, seconds, 200, MobEffects.JUMP);
        }

        void ring(Vec3 at, double size, int colour) {
            fx(Kind.RING, at.add(0, 0.2, 0), at, size, 600, colour);
        }

        void puff(Vec3 at, double size, int style) {
            fx(Kind.PUFF, at, at, size, 0, style);
        }

        void beam(Vec3 from, Vec3 to, double wide, int colour) {
            fx(Kind.BEAM, from, to, wide, 400, colour);
        }

        void column(Vec3 at, int colour) {
            fx(Kind.BEAM, at, at.add(0, 50, 0), 1.1, 800, colour);
        }

        void strike(Vec3 at, double size, double damage) {
            fx(Kind.STRIKE, at, at, size, 0, 0);
            sound(at, SoundEvents.LIGHTNING_BOLT_IMPACT, 2, 1);
            for (LivingEntity e : foes(at, Math.max(2.5, size * 0.6))) {
                hit(e, damage);
                push(e, e.getDeltaMovement().add(0, 0.35, 0));
            }
        }

        void quake(Vec3 at, double size, double damage, double up, int colour) {
            fx(Kind.ERUPT, at, at, size, 0, colour);
            sound(at, SoundEvents.GENERIC_EXPLODE, 2, 0.6);
            for (LivingEntity e : foes(at, size)) {
                hit(e, damage);
                push(e, away(e, at).scale(0.3).add(0, up, 0));
            }
        }

        void nova(Vec3 at, double size, double damage, int burn) {
            fx(Kind.NOVA, at, at, size, 0, 0);
            sound(at, SoundEvents.GENERIC_EXPLODE, 3, 0.8);
            for (LivingEntity e : foes(at, size)) {
                hit(e, damage);
                push(e, away(e, at).scale(0.9).add(0, 0.5, 0));
                if (burn > 0) {
                    e.setSecondsOnFire(burn);
                }
            }
        }

        Vec3 away(Entity e, Vec3 at) {
            Vec3 off = e.position().subtract(at).multiply(1, 0, 1);
            return off.lengthSqr() < 0.01 ? flat : off.normalize();
        }

        void shove(Vec3 at, double range, double force, double up, double damage) {
            for (Entity e : Relics.near(p, level, at, range)) {
                push(e, away(e, at).scale(force).add(0, up, 0));
                hit(e, damage);
            }
        }

        void pull(Vec3 at, double range, double force) {
            for (Entity e : Relics.near(p, level, at, range)) {
                Vec3 in = at.subtract(e.position());
                push(e, in.length() < 1.5 ? Vec3.ZERO : in.normalize().scale(force).add(0, 0.08, 0));
                e.fallDistance = 0;
            }
        }

        void cone(double far, double force, double up, double damage, Consumer<LivingEntity> more) {
            for (LivingEntity e : foes(far)) {
                if (e.position().subtract(p.position()).multiply(1, 0, 1).normalize().dot(flat) > 0.5) {
                    hit(e, damage);
                    push(e, flat.scale(force).add(0, up, 0));
                    more.accept(e);
                }
            }
        }

        void line(Vec3 dir, double far, double damage, double force, int colour) {
            Vec3 from = Relics.palm(p), to = level.clip(new ClipContext(p.getEyePosition(), p.getEyePosition().add(dir.scale(far)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
            beam(from, to, 0.3, colour);
            fx(Kind.PIERCE, from, to, 1, 0, 0);
            double length = to.distanceTo(from);
            for (LivingEntity e : foes(far)) {
                Vec3 mid = e.getBoundingBox().getCenter().subtract(from);
                double along = mid.dot(dir);
                if (along > 0 && along < length + 1 && mid.subtract(dir.scale(along)).length() < 1.4 + e.getBbWidth() / 2) {
                    hit(e, damage);
                    push(e, dir.scale(force).add(0, 0.2, 0));
                }
            }
        }

        void chain(Vec3 from, int most, double damage, int colour) {
            Set<Entity> done = new HashSet<>();
            Vec3 at = from;
            for (int i = 0; i < most; i++) {
                Vec3 here = at;
                LivingEntity next = foes(at, 14).stream().filter(e -> !done.contains(e)).min(Comparator.comparingDouble(e -> e.distanceToSqr(here))).orElse(null);
                if (next == null) {
                    break;
                }
                done.add(next);
                Vec3 to = next.getBoundingBox().getCenter();
                fx(Kind.BOLT, at, to, 0.7, 500, colour);
                sound(to, SoundEvents.LIGHTNING_BOLT_IMPACT, 1, 1.5);
                hit(next, damage);
                at = to;
            }
            if (done.isEmpty()) {
                fail("Nothing close enough");
            }
        }

        Vec3 floor(Vec3 at) {
            return level.clip(new ClipContext(at.add(0, 6, 0), at.add(0, -14, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, p)).getLocation();
        }

        Vec3 about(Vec3 at, double range) {
            double a = r.nextDouble() * Math.PI * 2, d = Math.sqrt(r.nextDouble()) * range;
            return floor(at.add(Math.cos(a) * d, 0, Math.sin(a) * d));
        }

        void every(int gap, int times, IntConsumer run) {
            Job j = new Job();
            j.p = p;
            j.level = level;
            j.id = id;
            j.every = gap;
            j.left = times;
            j.next = p.server.getTickCount();
            j.run = run;
            JOBS.add(j);
        }

        void later(int ticks, Runnable run) {
            every(ticks, 2, i -> {
                if (i == 1) {
                    run.run();
                }
            });
        }

        void rain(Vec3 at, double range, int count, int gap, Consumer<Vec3> drop) {
            every(gap, count, i -> drop.accept(about(at, range)));
        }

        void road(int count, double step, int gap, Consumer<Vec3> mark) {
            every(gap, count, i -> mark.accept(floor(me.add(flat.scale(3 + i * step)))));
        }

        void circle(Vec3 at, double range, int count, Consumer<Vec3> mark) {
            for (int i = 0; i < count; i++) {
                mark.accept(floor(at.add(Vec3.directionFromRotation(0, 360f * i / count).scale(range))));
            }
        }

        void aura(int seconds, int gap, IntConsumer run) {
            every(gap, seconds * 20 / gap, run);
        }

        void soft(int seconds) {
            SOFT.put(p.getUUID(), p.server.getTickCount() + seconds * 20L);
        }

        void dash(double speed, double up) {
            push(p, way.scale(speed).add(0, up, 0));
            soft(6);
        }

        void slam(double up, double ahead, Consumer<Vec3> land) {
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
            push(p, flat.scale(ahead).add(0, up, 0));
            soft(12);
            boolean[] done = new boolean[1];
            every(1, 200, i -> {
                if (!done[0] && i > 8 && p.onGround()) {
                    done[0] = true;
                    land.accept(p.position());
                } else if (!done[0] && i > up * 11) {
                    push(p, new Vec3(p.getDeltaMovement().x, -1.8, p.getDeltaMovement().z));
                }
            });
        }

        boolean go(Entity e, Vec3 to) {
            for (double y = 0; y <= 2.5; y += 0.5) {
                Vec3 at = to.add(0, y, 0);
                if (level.noCollision(e, e.getType().getDimensions().makeBoundingBox(at)) && level.getWorldBorder().isWithinBounds(at.x, at.z)) {
                    puff(e.position(), 3, STARS);
                    e.fallDistance = 0;
                    e.teleportTo(at.x, at.y, at.z);
                    puff(at, 3, STARS);
                    sound(at, SoundEvents.ENDERMAN_TELEPORT, 1, 1);
                    return true;
                }
            }
            return false;
        }

        void blink(double far) {
            Vec3 to = Relics.look(p, far);
            if (!go(p, to.subtract(way.scale(0.8)).add(0, to.distanceTo(p.getEyePosition()) > far - 0.1 ? -1 : 0, 0))) {
                fail("There's no room there");
            }
            soft(5);
        }

        void mark() {
            String key = p.getUUID() + id;
            Mark m = MARKS.remove(key);
            if (m == null || m.level != level) {
                MARKS.put(key, new Mark(level, p.position()));
                column(p.position(), TIME);
                Relics.say(p, "Point set. Press again to come back here");
            } else if (!go(p, m.at)) {
                fail("There's no room there any more");
            }
        }

        void heal(double range, double amount) {
            for (ServerPlayer o : friends(range)) {
                o.heal((float) amount);
                give(o, 8, 1, MobEffects.REGENERATION);
                o.clearFire();
                puff(o.position(), 4, TOTEM);
            }
            sound(me, SoundEvents.PLAYER_LEVELUP, 1, 1.4);
        }

        void cleanse(double range) {
            for (ServerPlayer o : friends(range)) {
                List.copyOf(o.getActiveEffects()).forEach(e -> {
                    if (e.getEffect().getCategory() == MobEffectCategory.HARMFUL) {
                        o.removeEffect(e.getEffect());
                    }
                });
                o.clearFire();
                puff(o.position(), 5, STARS);
            }
        }

        void buff(double range, double seconds, int level, MobEffect... what) {
            for (ServerPlayer o : friends(range)) {
                give(o, seconds, level, what);
                puff(o.position(), 4, TOTEM);
            }
            sound(me, SoundEvents.BEACON_POWER_SELECT, 1.5, 1.2);
        }

        void curse(Vec3 at, double range, double seconds, int level, MobEffect... what) {
            foes(at, range).forEach(e -> give(e, seconds, level, what));
        }

        void shots(int seconds, double range, int colour) {
            fx(Kind.DOME, p.position(), p.position(), range, 900, colour);
            aura(seconds, 2, i -> {
                for (Projectile shot : level.getEntitiesOfClass(Projectile.class, p.getBoundingBox().inflate(range), s -> s.getOwner() != p && !s.onGround())) {
                    Vec3 at = shot.position();
                    fx(Kind.SHIELD, at, p.getBoundingBox().getCenter(), 1, 300, colour);
                    shot.discard();
                }
                if (i % 10 == 0) {
                    ring(p.position(), range, colour);
                }
            });
        }

        void lights(int count, double spread, double speed) {
            for (int i = 0; i < count; i++) {
                float yaw = p.getYRot() + (float) (spread * (i - (count - 1) / 2.0));
                Vec3 dir = spread * count >= 360 ? Vec3.directionFromRotation(0, yaw) : Vec3.directionFromRotation(p.getXRot(), yaw);
                RelicEntity e = RelicEntity.spawn(p, level, RelicEntity.Kind.LIGHT, p.getEyePosition().add(0, -0.3, 0).add(dir), yaw, p.getXRot(), 2.4f);
                e.way = dir.scale(speed);
            }
            sound(me, SoundEvents.TRIDENT_RIPTIDE_1, 1.5, 1.4);
        }

        void wave(float turn) {
            Vec3 dir = Vec3.directionFromRotation(0, p.getYRot() + turn);
            RelicEntity e = RelicEntity.spawn(p, level, RelicEntity.Kind.TIDE, p.position().add(dir.scale(5)), p.getYRot() + turn, 0, 2);
            e.way = dir;
            sound(me, SoundEvents.TRIDENT_RIPTIDE_3, 2, 0.7);
        }

        void spear(Vec3 from, Vec3 to, double damage) {
            RelicEntity e = RelicEntity.spawn(p, level, RelicEntity.Kind.SPEAR, from, p.getYRot(), p.getXRot(), 1);
            e.to = to;
            e.hit.add(-1);
            fx(Kind.PIERCE, from, to, 1, 0, 0);
            beam(from, to, 0.12, GOLD);
            fx(Kind.ERUPT, to, to, 3, 0, 0);
            sound(to, SoundEvents.TRIDENT_HIT, 1.5, 0.8);
            foes(to, 2.5).forEach(x -> hit(x, damage));
        }

        void hole(Vec3 at) {
            RelicEntity.spawn(p, level, RelicEntity.Kind.HOLE, at.add(0, 2.5, 0), 0, 0, 0.2f);
            sound(at, SoundEvents.WARDEN_SONIC_CHARGE, 3, 0.5);
        }

        void meteor(Vec3 to, double size) {
            Vec3 side = Vec3.directionFromRotation(0, r.nextFloat() * 360).scale(20 + r.nextDouble() * 20);
            RelicEntity e = RelicEntity.spawn(p, level, RelicEntity.Kind.METEOR, to.add(side.x, 48, side.z), 0, 0, (float) size);
            e.to = to;
            ring(to, 8, FIRE);
        }

        void anvil(Vec3 at, double damage) {
            fx(Kind.ANVIL, at, at, 5, 0, 0);
            later(11, () -> {
                sound(at, SoundEvents.ANVIL_LAND, 3, 0.5);
                for (LivingEntity e : foes(at, 4)) {
                    hit(e, damage);
                    push(e, away(e, at).scale(0.5).add(0, 0.5, 0));
                }
            });
        }

        void glow(double range, int colour) {
            for (Entity e : Relics.near(p, level, p.position(), range)) {
                if (e instanceof LivingEntity l) {
                    give(l, 15, 0, MobEffects.GLOWING);
                }
            }
            give(p, 20, 0, MobEffects.NIGHT_VISION);
            ring(me, range / 2, colour);
            ring(me, range, colour);
            sound(me, SoundEvents.BEACON_ACTIVATE, 2, 1.6);
        }

        void spin(Vec3 at, double range, double turn, double lift) {
            for (Entity e : Relics.near(p, level, at, range)) {
                Vec3 off = at.subtract(e.position()).multiply(1, 0, 1);
                double far = off.length();
                Vec3 in = far < 0.1 ? flat : off.normalize();
                push(e, in.scale(far > range * 0.5 ? 0.35 : 0.02).add(-in.z * turn, e.getY() - at.y > 9 ? -0.1 : lift, in.x * turn));
                e.fallDistance = 0;
            }
        }
    }

    @SafeVarargs
    private static void set(String id, Consumer<Cast>... what) {
    }

    private static void load() {
    }

    private static void swap(Cast c) {
    }

    private static void hail(Cast c) {
    }

    private static void tornado(Cast c, Vec3 at, double range, int damage) {
    }

    private static void sky(Cast c, int clear, boolean rain, boolean thunder, int colour) {
    }

    private static void day(Cast c, long to) {
    }

    private static void mend(Cast c, double range, int amount) {
    }

    public static int count(String id) {
        return 0;
    }

    public static void cast(ServerPlayer p, int index) {
    }

    static void tick(MinecraftServer server) {
    }

    static boolean soft(ServerPlayer p) {
        return false;
    }

    public static int jobs(ServerPlayer p) {
        return 0;
    }

    static void stop(ServerPlayer p) {
    }

    static void clear() {
    }
}
