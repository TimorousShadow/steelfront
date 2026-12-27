package dev.timorousshadow.steelfront.client.fx;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.net.FxPacket;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class Fx {
    private record Later(long at, Runnable run) {
    }

    private static final double SOUND_SPEED = 17;
    private static final RandomSource R = RandomSource.create();
    private static final List<Later> QUEUE = new ArrayList<>();
    private static final List<Cloud> CLOUDS = new ArrayList<>();
    private static final List<Ember> EMBERS = new ArrayList<>();
    private static long time;
    private static float shake, shakeO, flash, flashO;

    private Fx() {
    }

    public static void clear() {
        Puff.clear();
        QUEUE.clear();
        CLOUDS.clear();
        EMBERS.clear();
        shake = shakeO = flash = flashO = 0;
    }

    public static void tick() {
        time++;
        shakeO = shake;
        shake *= 0.88f;
        flashO = flash;
        flash = Math.max(0, flash * 0.95f - 0.004f);
        List<Later> due = QUEUE.stream().filter(l -> l.at <= time).toList();
        QUEUE.removeAll(due);
        due.forEach(l -> l.run.run());
        CLOUDS.removeIf(cloud -> !cloud.tick());
        EMBERS.removeIf(ember -> !ember.tick());
    }

    public static float flash(float partial) {
        return Mth.clamp(Mth.lerp(partial, flashO, flash), 0, 1);
    }

    public static Vec3 shake(float partial) {
        float s = Mth.lerp(partial, shakeO, shake);
        float t = (time + partial) * 1.9f;
        return s < 0.01f ? Vec3.ZERO : new Vec3(Mth.sin(t * 1.7f) * s, Mth.sin(t * 2.3f + 1) * s, Mth.sin(t * 1.3f + 2) * s * 0.7f);
    }

    public static void addShake(float amount) {
        shake = Math.min(9, Math.max(shake, amount));
    }

    private static double away(Vec3 at) {
        return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(at);
    }

    private static void later(int ticks, Runnable run) {
        QUEUE.add(new Later(time + ticks, run));
    }

    private static void sound(String id, Vec3 at, float volume, float pitch) {
        Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(Content.sound(id), SoundSource.PLAYERS, volume, pitch, R, at.x, at.y, at.z));
    }

    public static void boom(Vec3 at, String near, String far, float swap, float volume, float shakeSize) {
        double d = away(at);
        later((int) (d / SOUND_SPEED), () -> {
            float pitch = 0.92f + R.nextFloat() * 0.16f;
            float blend = Mth.clamp((float) (d / swap), 0, 1);
            if (blend < 1) {
                sound(near, at, volume * (1 - blend * 0.6f), pitch);
            }
            if (blend > 0.25f) {
                sound(far, at, volume * blend, pitch);
            }
            addShake((float) (shakeSize / (1 + d / 12)));
        });
    }

    private static Vec3 any(double spread) {
        return new Vec3(R.nextGaussian() * spread, R.nextGaussian() * spread, R.nextGaussian() * spread);
    }

    private static Vec3 dome(double speed) {
        double a = R.nextDouble() * Math.PI * 2;
        double u = R.nextDouble();
        double h = Math.sqrt(1 - u * u);
        return new Vec3(Math.cos(a) * h, u, Math.sin(a) * h).scale(speed);
    }

    private static int ground(Vec3 at) {
        var level = Minecraft.getInstance().level;
        BlockPos pos = BlockPos.containing(at.x, at.y - 0.3, at.z);
        for (int i = 0; i < 3; i++) {
            BlockState state = level.getBlockState(pos);
            if (!state.isAir()) {
                int c = state.getMapColor(level, pos).col;
                int r = c >> 16 & 255;
                int g = c >> 8 & 255;
                int b = c & 255;
                if (g > r && g > b) {
                    return 0x8A7350;
                }
                return mix(r, 128) << 16 | mix(g, 112) << 8 | mix(b, 90);
            }
            pos = pos.below();
        }
        return 0x8C8070;
    }

    private static int mix(int a, int b) {
        return (a * 2 + b * 3) / 5;
    }

    private static boolean dry(Vec3 at) {
        return Minecraft.getInstance().level.getFluidState(BlockPos.containing(at)).isEmpty();
    }

    public static void play(FxPacket p) {
        if (Minecraft.getInstance().level == null) {
            return;
        }
        Vec3 at = p.at();
        Vec3 d = p.dir();
        float s = p.scale();
        switch (p.kind()) {
            case MUZZLE -> muzzle(at, d, s);
            case SMALL_MUZZLE -> {
                Puff.at(at, Puff.STAR).size(0.7f * s, 0.3f * s).life(2).colour(0xFFD890).bright().add();
                Puff.at(at.add(d.scale(0.35 * s)), Puff.GLOW).size(1.1f * s, 0.5f * s).life(2).colour(0xFFB050).bright().add();
                if (s > 1.5f) {
                    Puff.at(at, Puff.STREAK).move(d.scale(7).add(any(0.05))).size(0.2f, 0.12f).life(9).ramp(0xFFFFE0, 0xFFC860, 0xFF7A20).bright().forces(1, 0).streak().add();
                    for (int i = 0; i < 3; i++) {
                        fire(at.add(d.scale(i * 0.3 * s)), d.scale(0.3).add(any(0.04)), 0.3f * s, 0.9f * s, 4);
                    }
                }
                Puff.at(at, Puff.SMOKE).move(d.scale(0.12).add(any(0.01))).size(0.18f * s, 0.6f * s).life(14).colour(0xB8B4AC).alpha(0.35f, 0.1f).forces(0.88f, 0.002f).spin(0.1f).add();
            }
            case EXPLOSION -> explosion(at, s);
            case SPARKS -> sparks(at, d, (int) (10 * s), s);
            case DIRT -> dirt(at, d, s);
            case SMOKE_SCREEN -> {
                for (int i = 0; i < 2; i++) {
                    double a = R.nextDouble() * 6.283;
                    Vec3 v = new Vec3(Math.cos(a), 0.1, Math.sin(a)).scale(0.13 + R.nextDouble() * 0.12);
                    Puff.at(at.add(0, 0.4, 0), Puff.SMOKE).move(v).size(0.9f, 5.2f).life(170).ramp(0xF2F0EA, 0xDDDAD3, 0xC2BFB8).alpha(0.92f, 0.03f).forces(0.965f, 0.0008f).spin(0.03f).add();
                }
            }
            case NAPALM -> napalm(at, d);
            case NUKE -> {
                CLOUDS.add(new Cloud(at, s));
                double away = away(at);
                flash = flashO = (float) Mth.clamp(2.1 - away / 420, 0.4, 2);
                later((int) (away / SOUND_SPEED), () -> {
                    sound("nuke", at, 40, 1);
                    addShake((float) (9 / (1 + away / 420)));
                    if (away < 260) {
                        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(Content.sound("ringing"), 1, 0.35f));
                    }
                });
            }
            case COOK_OFF -> {
                explosion(at, s);
                debris(at, 10, 0.75, 1.1f);
                for (int i = 0; i < 70; i++) {
                    int delay = i;
                    later(delay, () -> {
                        double k = 1 - delay / 85.0;
                        for (int n = 0; n < 4; n++) {
                            Puff.at(at.add(any(0.3)), Puff.FIRE).move(new Vec3(R.nextGaussian() * 0.07, 0.8 + R.nextDouble() * 0.6, R.nextGaussian() * 0.07).scale(k)).size(1.1f, 4f).life(17).ramp(0xFFF3C0, 0xFF8A24, 0x4A2A1A).hot().forces(0.91f, 0).spin(0.2f).add();
                        }
                        Puff.at(at.add(0, 5 * k, 0).add(any(0.8)), Puff.SMOKE).move(new Vec3(0.03, 0.25, 0.01).add(any(0.03))).size(2.2f, 8.5f).life(110).ramp(0x33251C, 0x1F1D1C, 0x4A4744).alpha(0.88f, 0.07f).forces(0.97f, 0.002f).spin(0.05f).add();
                        ember(at, dome(0.75));
                        ember(at, dome(0.5));
                        if (delay % 12 == 5) {
                            burst(at.add(any(1)), 1.6f);
                            sound("explosion_small", at, 1.6f, 1.2f + R.nextFloat() * 0.3f);
                        }
                    });
                }
            }
            case EXHAUST -> Puff.at(at, Puff.SMOKE).move(d.add(any(0.008))).size(0.25f * s, 1.3f * s).life(26).ramp(0x35322E, 0x57534D, 0x807B74).alpha(0.5f, 0.1f).forces(0.94f, 0.003f).spin(0.08f).add();
            case DUST -> {
                if (dry(at)) {
                    int c = ground(at);
                    Puff.at(at.add(any(0.15)), Puff.DUST).move(d.add(any(0.02))).size(0.6f * s, 2.4f * s).life(34).colour(c).alpha(0.6f, 0.1f).forces(0.93f, 0.001f).spin(0.05f).add();
                }
            }
            case WASH -> {
                int c = ground(at);
                boolean wet = !dry(at.add(0, -0.4, 0));
                for (int i = 0; i < 6; i++) {
                    double a = R.nextDouble() * 6.283;
                    double r = 2 + R.nextDouble() * 3;
                    Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a));
                    Puff.at(at.add(out.scale(r)).add(0, 0.2, 0), Puff.DUST).move(out.scale(0.34 * s).add(0, 0.03, 0)).size(0.8f, 3.4f).life(28).colour(wet ? 0xDDE8EE : c).alpha(0.55f * s, 0.12f).forces(0.94f, 0.0015f).spin(0.06f).add();
                }
            }
            case TRAIL -> {
                Puff.at(at, Puff.GLOW).size(2.6f * s, 1.4f * s).life(3).colour(0xFF9A3C).alpha(0.4f, 0.01f).bright().add();
                Puff.at(at, Puff.FIRE).move(d.scale(-0.04)).size(0.9f * s, 0.4f * s).life(4).ramp(0xFFF0B0, 0xFF9030, 0xFF6010).bright().add();
                Puff.at(at, Puff.SMOKE).move(any(0.012)).size(0.7f * s, 3f * s).life(62).ramp(0xEDEAE4, 0xCFCCC6, 0xA8A5A0).alpha(0.7f, 0.05f).forces(0.96f, 0.001f).spin(0.08f).add();
            }
            case BOMB_TRAIL -> Puff.at(at, Puff.SMOKE).size(0.3f, 1.1f).life(20).colour(0xE8E8E8).alpha(0.35f, 0.1f).add();
            case BURN -> {
                Puff.at(at.add(any(0.25)), Puff.FIRE).move(new Vec3(0, 0.07, 0).add(any(0.012))).size(1.5f * s, 0.8f * s).life(16).ramp(0xFFE08A, 0xFF8424, 0x9A3514).hot().spin(0.15f).add();
                Puff.at(at.add(any(0.25)).add(0, 0.7, 0), Puff.SMOKE).move(new Vec3(0.015, 0.12, 0.006).add(any(0.012))).size(1.3f * s, 6.5f * s).life(140).ramp(0x25211E, 0x2A2826, 0x55524F).alpha(0.85f, 0.08f).forces(0.985f, 0.0006f).spin(0.05f).add();
                if (R.nextInt(3) == 0) {
                    ember(at, new Vec3(R.nextGaussian() * 0.05, 0.16, R.nextGaussian() * 0.05));
                }
            }
            case VAPOUR -> Puff.at(at, Puff.SMOKE).size(0.35f * s, 1.1f * s).life(24).colour(0xFFFFFF).alpha(0.4f, 0.1f).forces(0.98f, 0).add();
            case PLUME -> Puff.at(at.add(any(0.45 * s)), Puff.SMOKE).move(new Vec3(0.03, 0.11 + 0.02 * s, 0.012).add(any(0.02))).size(0.7f * s, 2.6f * s).life(60 + (int) (s * 22)).colour(0xF7F8FA).alpha(0.5f, 0.02f).forces(0.985f, 0.0006f).spin(0.02f).add();
            case ROCKET -> {
                Puff.at(at, Puff.GLOW).size(7 * s, 4 * s).life(3).colour(0xFFB860).alpha(0.8f, 0.01f).hot().add();
                for (int i = 0; i < 7; i++) {
                    fire(at.add(any(0.2 * s)).add(d.scale(i * 0.35)), d.scale(0.5 + R.nextDouble() * 0.5).add(any(0.05)), 0.7f * s, 1.7f * s, 8);
                }
                for (int i = 0; i < 2; i++) {
                    Puff.at(at.add(d.scale(2 + i * 1.4)).add(any(0.3)), Puff.SMOKE).move(d.scale(0.08).add(any(0.03))).size(1.2f * s, 4.4f * s).life(130).ramp(0xFFE6C0, 0xE6E3DD, 0xB8B5AF).alpha(0.75f, 0.04f).forces(0.95f, 0.0005f).spin(0.05f).add();
                }
                addShake((float) (0.5 * s / (1 + away(at) / 14)));
            }
            case LAUNCH -> {
                for (int i = 0; i < 9; i++) {
                    double a = R.nextDouble() * Math.PI * 2;
                    Vec3 out = new Vec3(Math.cos(a), 0.03 + R.nextDouble() * 0.05, Math.sin(a));
                    Puff.at(at.add(out.scale(0.8)), Puff.SMOKE).move(out.scale((0.28 + R.nextDouble() * 0.3) * s)).size(1.1f * s, 5 * s).life(80).ramp(0xFFDDB0, 0xDAD6CE, 0xA6A29B).alpha(0.72f, 0.05f).forces(0.93f, 0.0014f).spin(0.07f).add();
                }
                for (int i = 0; i < 3; i++) {
                    ember(at, dome(0.45 * s));
                }
                addShake((float) (0.6 * s / (1 + away(at) / 14)));
            }
            case STEAM -> Puff.at(at.add(any(0.2)), Puff.SMOKE).move(new Vec3(0, 0.09, 0).add(any(0.01))).size(0.4f * s, 1.9f * s).life(34).colour(0xF4F4F0).alpha(0.55f, 0.1f).forces(0.97f, 0.001f).spin(0.06f).add();
        }
    }

    private static void ember(Vec3 at, Vec3 v) {
        Puff.at(at, Puff.SQUARE).move(v).size(0.13f, 0.03f).life(44).ramp(0xFFF0A8, 0xFF9A30, 0xC23A10).bright().forces(0.96f, -0.012f).add();
    }

    private static void sparks(Vec3 at, Vec3 n, int count, float s) {
        for (int i = 0; i < count; i++) {
            Vec3 v = n.scale(0.25).add(any(0.2)).scale(0.7 + R.nextDouble());
            Puff.at(at, Puff.STREAK).move(v).size(0.07f, 0.03f).life(11).ramp(0xFFFAD8, 0xFFC050, 0xFF6A1E).bright().forces(0.9f, -0.018f).streak().add();
        }
        Puff.at(at, Puff.STAR).size(0.6f * s, 0.2f * s).life(3).colour(0xFFE6A8).bright().add();
        Puff.at(at, Puff.SMOKE).move(n.scale(0.05)).size(0.2f * s, 0.9f * s).life(16).colour(0x9C9890).alpha(0.4f, 0.1f).forces(0.9f, 0.002f).add();
    }

    private static void dirt(Vec3 at, Vec3 n, float s) {
        int c = ground(at.subtract(n.scale(0.4)));
        for (int i = 0; i < 5 + s * 6; i++) {
            Puff.at(at, Puff.CHUNK).move(n.scale(0.16 + R.nextDouble() * 0.16 * s).add(any(0.06 * s))).size(0.12f * s, 0.09f * s).life(24).colour(c).forces(0.97f, -0.03f).spin(0.6f).add();
        }
        for (int i = 0; i < 2 + s * 2; i++) {
            Puff.at(at, Puff.DUST).move(n.scale(0.09 * s).add(any(0.03))).size(0.3f * s, 1.5f * s).life(24).colour(c).alpha(0.7f, 0.05f).forces(0.88f, 0.001f).spin(0.1f).add();
        }
    }

    private static void fire(Vec3 at, Vec3 v, float from, float to, int life) {
        Puff.at(at, Puff.FIRE).move(v).size(from, to).life(life).ramp(0xFFF2B8, 0xFF8A26, 0x3A2A22).hot().forces(0.88f, 0.005f).spin(0.2f).add();
    }

    private static void burst(Vec3 at, float s) {
        Puff.at(at, Puff.GLOW).size(s * 4, s * 2.4f).life(4).colour(0xFFB050).alpha(0.7f, 0.01f).hot().add();
        for (int i = 0; i < 9; i++) {
            fire(at.add(any(s * 0.15)), dome(s * (0.05 + R.nextDouble() * 0.12)), s * 0.5f, s * 1.6f, 15);
        }
        for (int i = 0; i < 5; i++) {
            Vec3 v = dome(s * 0.07);
            later(4, () -> Puff.at(at.add(v.scale(4)), Puff.SMOKE).move(v).size(s * 0.6f, s * 2.4f).life(60).ramp(0x4B4038, 0x3F3B37, 0x77736E).alpha(0.8f, 0.08f).forces(0.92f, 0.003f).spin(0.07f).add());
        }
        for (int i = 0; i < 6; i++) {
            ember(at, dome(s * 0.2));
        }
    }

    private static void debris(Vec3 at, int count, double speed, float size) {
        for (int i = 0; i < count && EMBERS.size() < 160; i++) {
            Vec3 v = dome(speed * (0.55 + R.nextDouble() * 0.6));
            EMBERS.add(new Ember(at, new Vec3(v.x, v.y * 0.8 + speed * 0.4, v.z), size * (0.6f + R.nextFloat() * 0.7f)));
        }
    }

    private static void column(Vec3 at, float s, int ticks) {
        for (int i = 0; i < ticks; i += 3) {
            double k = 1 - i / (double) ticks;
            later(8 + i, () -> {
                Puff.at(at.add(any(s * 0.14)).add(0, s * 0.2, 0), Puff.SMOKE).move(new Vec3(0.03, 0.12 + 0.05 * s * k, 0.012).add(any(0.015))).size(s * 0.5f, s * 1.9f).life(150).ramp(0x2C2622, 0x3A3633, 0x7C7873).alpha((float) (0.4 + 0.45 * k), 0.08f).forces(0.988f, 0.0004f).spin(0.04f).add();
                if (R.nextDouble() < k) {
                    fire(at.add(any(s * 0.16)), new Vec3(0, 0.08, 0), s * 0.18f, s * 0.4f, 14);
                }
            });
        }
    }

    private static void sky(int ticks) {
        Minecraft.getInstance().level.setSkyFlashTime(ticks);
    }

    private static void napalm(Vec3 at, Vec3 d) {
        Vec3 side = new Vec3(-d.z, 0, d.x);
        int steps = d.lengthSqr() < 0.01 ? 5 : 19;
        sky(3);
        Puff.at(at.add(0, 2, 0), Puff.GLOW).size(34, 46).life(18).colour(0xFF8A30).alpha(0.55f, 0.05f).hot().add();
        for (int i = 0; i < steps; i++) {
            Vec3 spot = at.add(d.scale(i * 1.7));
            float grow = 0.75f + 0.45f * Mth.sin(i / (float) steps * 3.1f);
            later(i * 2 / 3, () -> {
                Puff.at(spot.add(0, 1.5, 0), Puff.GLOW).size(13, 8).life(20).colour(0xFF8A30).alpha(0.45f, 0.05f).hot().add();
                for (int k = 0; k < 13; k++) {
                    Vec3 v = d.scale(0.2 + R.nextDouble() * 0.5).add(side.scale(R.nextGaussian() * 0.2)).add(any(0.05)).add(0, 0.12 + R.nextDouble() * 0.42 * grow, 0);
                    Puff.at(spot.add(side.scale(R.nextGaussian() * 1.6)).add(any(0.5)), Puff.FIRE).move(v).size(2.4f, 8f * grow).life(38).ramp(0xFFEDA8, 0xFF7A1E, 0x38281F).hot().forces(0.92f, 0.012f).spin(0.12f).add();
                }
                for (int k = 0; k < 5; k++) {
                    ember(spot, dome(0.6));
                }
            });
            for (int k = 0; k < 7; k++) {
                Vec3 v = d.scale(0.06).add(any(0.05)).add(0, 0.16 + R.nextDouble() * 0.16, 0);
                Vec3 from = spot.add(any(1.8)).add(0, 5 * grow, 0);
                later(12 + i + R.nextInt(26), () -> Puff.at(from, Puff.SMOKE).move(v).size(4.5f, 15f).life(190).ramp(0x53301C, 0x1D1B1A, 0x3A3735).alpha(0.92f, 0.08f).forces(0.975f, 0.003f).spin(0.04f).add());
            }
            for (int k = 0; k < 26; k++) {
                int wait = 26 + i + k * 6 + R.nextInt(5);
                Vec3 from = spot.add(side.scale(R.nextGaussian() * 2)).add(any(0.5)).subtract(0, 0.6, 0);
                float size = (float) (1 - k / 32.0);
                later(wait, () -> {
                    Puff.at(from, Puff.FIRE).move(new Vec3(0, 0.1 + R.nextDouble() * 0.08, 0).add(any(0.015))).size(2.6f * size, 1.4f * size).life(22).ramp(0xFFE08A, 0xFF8424, 0x7A2A12).hot().spin(0.12f).add();
                    if (R.nextInt(3) == 0) {
                        Puff.at(from.add(0, 2, 0), Puff.SMOKE).move(new Vec3(0.03, 0.17, 0.01)).size(1.8f, 7.5f).life(130).ramp(0x25211E, 0x2A2826, 0x55524F).alpha(0.7f, 0.1f).forces(0.985f, 0).spin(0.05f).add();
                    }
                });
            }
        }
        debris(at, 12, 0.9, 1);
        boom(at, "explosion", "explosion_far", 120, 5, 6);
        later((int) (away(at) / SOUND_SPEED) + 4, () -> sound("rumble", at, 3, 1.15f));
    }

    private static void muzzle(Vec3 at, Vec3 d, float s) {
        s *= 1.4f;
        float q = s;
        Puff.at(at.add(d.scale(0.5)), Puff.STAR).size(5.4f * s, 2.4f * s).life(3).colour(0xFFE2A0).bright().add();
        Puff.at(at.add(d.scale(0.8)), Puff.GLOW).size(9f * s, 5 * s).life(5).colour(0xFFA848).alpha(0.8f, 0.01f).hot().add();
        later(2, () -> {
            Puff.at(at.add(d.scale(3.2 * q)), Puff.GLOW).size(6.5f * q, 3 * q).life(4).colour(0xFFB050).alpha(0.7f, 0.01f).hot().add();
            for (int i = 0; i < 14; i++) {
                fire(at.add(d.scale(2.4 * q)).add(any(0.4)), d.scale(0.2).add(any(0.13)), 0.8f * q, 2.6f * q, 9);
            }
        });
        Vec3 side = d.cross(new Vec3(0, 1, 0)).normalize();
        for (int i = 0; i < 34; i++) {
            double k = R.nextDouble();
            Vec3 v = i % 4 == 0 ? side.scale((i % 8 == 0 ? 1 : -1) * (0.3 + k * 0.45)) : d.scale(1.2 * k + 0.1);
            Puff.at(at.add(d.scale(k * 1.4)), Puff.FIRE).move(v.add(any(0.06))).size(0.6f * s, 2.3f * s).life(9).ramp(0xFFF6D0, 0xFFA030, 0x5A3520).hot().forces(0.83f, 0).spin(0.3f).add();
        }
        for (int i = 0; i < 48; i++) {
            double k = R.nextDouble();
            Vec3 v = i % 3 == 0 ? side.scale((i % 2 * 2 - 1) * (0.3 + k * 0.5)) : d.scale(0.1 + k * 1.05);
            Puff.at(at.add(d.scale(k)), Puff.SMOKE).move(v.add(any(0.045))).size(0.8f * s, 4 * s).life(74).ramp(0xE9DFCB, 0xBDB7AB, 0x918D86).alpha(0.74f, 0.04f).forces(0.88f, 0.0016f).spin(0.12f).add();
        }
        for (int i = 0; i < 26; i++) {
            Puff.at(at, Puff.STREAK).move(d.scale(0.8 + R.nextDouble() * 1.2).add(any(0.22))).size(0.1f, 0.03f).life(16).ramp(0xFFF8D0, 0xFFB040, 0xFF6010).bright().forces(0.91f, -0.012f).streak().add();
        }
        var level = Minecraft.getInstance().level;
        for (int drop = 0; drop < 5; drop++) {
            Vec3 floor = at.add(0, -drop, 0);
            if (!level.getBlockState(BlockPos.containing(floor)).isAir()) {
                int c = ground(floor.add(0, 0.8, 0));
                for (int i = 0; i < 64; i++) {
                    double a = i / 32.0 * 6.283;
                    Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a));
                    Vec3 from = new Vec3(at.x, Math.floor(floor.y) + 1.15, at.z).add(d.scale(i < 32 ? 0 : -4)).add(out.scale(0.8));
                    Puff.at(from, Puff.DUST).move(out.scale(0.5 + R.nextDouble() * 0.2).add(0, 0.03, 0)).size(0.9f, 4.8f).life(58).colour(c).alpha(0.7f, 0.05f).forces(0.88f, 0.0012f).spin(0.08f).add();
                }
                break;
            }
        }
        boom(at, "cannon", "cannon_far", 110, 5, 3.2f * s);
    }

    private static void explosion(Vec3 at, float power) {
        float s = power * 1.5f;
        float q = Math.min(2.4f, s / 3.5f);
        if (power >= 4) {
            sky(2);
        }
        Puff.at(at.add(0, s * 0.2, 0), Puff.GLOW).size(s * 5f, s * 3.2f).life(6).colour(0xFFB860).alpha(0.85f, 0.01f).hot().add();
        Puff.at(at.add(0, s * 0.2, 0), Puff.STAR).size(s * 2.8f, s * 1.6f).life(3).colour(0xFFF4D0).bright().add();
        Puff.at(at.add(0, 0.25, 0), Puff.RING).size(s * 0.6f, s * 4.6f).life(8).colour(0xFFF6E8).alpha(0.24f, 0.01f).flat().bright().add();
        int c = ground(at);
        int count = (int) Math.min(90, 14 + s * 6);
        for (int i = 0; i < count; i++) {
            Puff.at(at.add(any(s * 0.12)), Puff.FIRE).move(dome(s * (0.03 + R.nextDouble() * 0.11)).add(0, s * 0.012, 0)).size(s * 0.32f, s * 0.95f).life((int) Math.min(48, 12 + s * 2.4)).ramp(0xFFF2B8, 0xFF8A26, 0x3A2A22).hot().forces(0.87f, 0.005f).spin(0.2f).add();
        }
        for (int i = 0; i < count; i++) {
            Vec3 v = dome(s * (0.03 + R.nextDouble() * 0.09));
            Vec3 from = at.add(any(s * 0.16)).add(0, s * 0.12, 0);
            later(2 + R.nextInt(6), () -> Puff.at(from.add(v.scale(2)), Puff.SMOKE).move(v).size(s * 0.4f, s * 1.4f).life((int) Math.min(210, 50 + s * 11)).ramp(0x4B4038, 0x4F4A45, 0x8B8781).alpha(0.86f, 0.07f).forces(0.91f, 0.0026f).spin(0.07f).add());
        }
        for (int i = 0; i < Math.min(90, 10 + s * 6); i++) {
            Vec3 v = dome(Math.min(1.9, s * 0.12) * (0.6 + R.nextDouble()));
            Puff.at(at.add(0, 0.3, 0), Puff.CHUNK).move(v.add(0, 0.16, 0)).size(0.18f + q * 0.16f, 0.1f + q * 0.1f).life(80).colour(c).forces(0.98f, -0.035f).spin(0.7f).bounce().add();
        }
        for (int i = 0; i < Math.min(80, 8 + s * 5); i++) {
            Puff.at(at, Puff.STREAK).move(dome(Math.min(2.4, s * 0.15) * (0.7 + R.nextDouble()))).size(0.13f, 0.03f).life(24).ramp(0xFFFAD0, 0xFFB444, 0xFF5A14).bright().forces(0.93f, -0.02f).streak().add();
            ember(at.add(0, 0.3, 0), dome(Math.min(1.2, s * 0.1)));
        }
        for (int i = 0; i < Math.min(110, 18 + s * 7); i++) {
            double a = R.nextDouble() * 6.283;
            Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a));
            Puff.at(at.add(out.scale(0.5)).add(0, 0.2, 0), Puff.DUST).move(out.scale(s * (0.1 + R.nextDouble() * 0.07)).add(0, 0.02, 0)).size(s * 0.25f, s * 1.05f).life(54).colour(c).alpha(0.68f, 0.06f).forces(0.88f, 0.001f).spin(0.08f).add();
        }
        if (power >= 2.2f) {
            debris(at.add(0, 0.5, 0), (int) Math.min(22, 2 + power * 1.8), Math.min(1.5, 0.42 + power * 0.1), 0.35f + power * 0.09f);
        }
        if (power >= 4) {
            for (int i = 0; i < 3 + power * 0.6; i++) {
                Vec3 spot = at.add(dome(s * 0.42));
                later(3 + i * 2 + R.nextInt(3), () -> burst(spot, s * 0.34f));
            }
            column(at, s, (int) (50 + power * 12));
            later((int) (away(at) / SOUND_SPEED) + 6, () -> {
                sound("rumble", at, 1 + power * 0.3f, 1.1f - power * 0.02f);
                sound("debris", at, 1 + power * 0.15f, 1);
            });
        }
        boom(at, power < 2.8f ? "explosion_small" : "explosion", "explosion_far", 60 + power * 20, 2f + power * 0.7f, power * 1.4f);
    }

    private static final class Ember {
        private Vec3 at, v;
        private final float size;
        private int age, rest;

        private Ember(Vec3 at, Vec3 v, float size) {
            this.at = at;
            this.v = v;
            this.size = size;
        }

        private boolean tick() {
            var level = Minecraft.getInstance().level;
            if (level == null || ++age > 140) {
                return false;
            }
            if (rest > 0) {
                if (rest % 3 == 0) {
                    Puff.at(at.add(any(0.08)), Puff.FIRE).move(new Vec3(0, 0.05, 0)).size(size * 0.8f, size * 0.4f).life(11).ramp(0xFFE08A, 0xFF8424, 0x9A3514).hot().spin(0.15f).add();
                    Puff.at(at.add(0, 0.4, 0), Puff.SMOKE).move(new Vec3(0.01, 0.08, 0.004)).size(size * 0.6f, size * 2.6f).life(44).ramp(0x35302C, 0x4A4642, 0x7A7672).alpha(0.5f, 0.1f).forces(0.98f, 0).spin(0.06f).add();
                }
                return --rest > 0;
            }
            Vec3 next = at.add(v);
            for (int i = 0; i < 2; i++) {
                Vec3 p = at.lerp(next, i / 2.0);
                float fade = Math.max(0.25f, 1 - age / 60f);
                Puff.at(p, Puff.FIRE).size(size * 0.9f * fade, size * 0.3f).life(6).ramp(0xFFF0B0, 0xFF9030, 0xC04010).hot().spin(0.2f).add();
                Puff.at(p, Puff.SMOKE).move(any(0.01)).size(size * 0.55f, size * 1.9f).life(46).ramp(0x5A4A40, 0x5A5550, 0x8B8781).alpha(0.7f * fade, 0.05f).forces(0.96f, 0.001f).spin(0.08f).add();
            }
            v = v.scale(0.985).add(0, -0.042, 0);
            BlockPos pos = BlockPos.containing(next);
            if (v.y < 0 && !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
                at = new Vec3(next.x, pos.getY() + 1.1, next.z);
                dirt(at, new Vec3(0, 1, 0), size);
                rest = 26 + R.nextInt(40);
            } else {
                at = next;
            }
            return true;
        }
    }

    private static final class Cloud {
        private final Vec3 at;
        private final float s;
        private int age;

        private Cloud(Vec3 at, float s) {
            this.at = at;
            this.s = s * 1.9f;
        }

        private boolean tick() {
            int t = age++;
            extras(t);
            double height = (12 + 58 * (1 - Math.exp(-t / 85.0))) * s;
            double ring = (9 + 29 * (1 - Math.exp(-t / 95.0))) * s;
            double rise = 58 / 85.0 * Math.exp(-t / 85.0) * s;
            double swell = 29 / 95.0 * Math.exp(-t / 95.0) * s;
            if (t == 0) {
                for (int i = 0; i < 4; i++) {
                    Puff.at(at.add(0, 6 * s, 0), Puff.GLOW).size((190 - i * 34) * s, (110 - i * 20) * s).life(52).colour(0xFFF4D6).alpha(1, 0.01f).hot().add();
                }
                Puff.at(at.add(0, 6 * s, 0), Puff.GLOW).size(300 * s, 210 * s).life(70).colour(0xFFB765).alpha(0.45f, 0.01f).hot().add();
                for (int i = 0; i < 90; i++) {
                    Puff.at(at.add(any(3 * s)), Puff.FIRE).move(dome(0.35 + R.nextDouble() * 0.75).scale(s)).size(8 * s, 17 * s).life(64).ramp(0xFFFBE6, 0xFFC052, 0xB34A1A).hot().forces(0.91f, 0.012f).spin(0.05f).add();
                }
            }
            if (t < 34) {
                double r = (4 + t * 3.2) / s;
                int n = (int) Math.min(120, 26 + r * 2.4);
                for (int i = 0; i < n; i++) {
                    double a = (i + R.nextDouble()) / n * 6.283;
                    Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a));
                    Vec3 p = at.add(out.scale(r * s));
                    double y = Minecraft.getInstance().level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Mth.floor(p.x), Mth.floor(p.z));
                    Puff.at(new Vec3(p.x, y + 0.8, p.z), Puff.DUST).move(out.scale(0.9).add(0, 0.05, 0)).size(3 * s, 8.5f * s).life(74).ramp(0xE2D3B4, 0xB9A88A, 0x8F8471).alpha(0.75f, 0.06f).forces(0.9f, 0.002f).spin(0.05f).add();
                }
            }
            if (t > 5 && t < 24) {
                double r = (10 + t * 2.1) * s;
                for (int i = 0; i < 26; i++) {
                    double a = (i + R.nextDouble()) / 26 * 6.283;
                    Puff.at(at.add(Math.cos(a) * r, (22 + t * 0.7) * s, Math.sin(a) * r), Puff.SMOKE).size(4 * s, 7 * s).life(22).colour(0xFFFFFF).alpha(0.4f, 0.2f).add();
                }
            }
            if (t < 260) {
                double heat = Math.max(0, 1 - t / 130.0);
                int hot = heat > 0.55 ? 0xFFD07A : heat > 0.2 ? 0xE87A34 : 0x8A6A52;
                for (int i = 0; i < 6; i++) {
                    double a = R.nextDouble() * 6.283;
                    double r = (2.5 + R.nextDouble() * 2.5) * s;
                    double y = R.nextDouble() * height * 0.9;
                    double pinch = 0.8 + 1.7 * Math.pow(1 - y / height, 3);
                    Puff puff = Puff.at(at.add(Math.cos(a) * r * pinch, y, Math.sin(a) * r * pinch), Puff.SMOKE).move(new Vec3(0, rise * y / height + 0.04, 0)).size(5.5f * s, 9.5f * s).life(210).ramp(hot, 0x86715F, 0x9A928A).alpha(0.94f, 0.06f).forces(0.988f, 0).spin(0.03f);
                    (heat > 0.2 ? puff.hot() : puff).add();
                }
                for (int i = 0; i < 15; i++) {
                    double a = R.nextDouble() * 6.283;
                    double phi = R.nextDouble() * 6.283;
                    double tube = ring * 0.46;
                    Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a));
                    Vec3 p = at.add(out.scale(ring * 0.62 + Math.cos(phi) * tube)).add(0, height + Math.sin(phi) * tube * 0.82, 0);
                    Vec3 roll = out.scale(Math.sin(phi) * 0.09 * s + swell * (0.62 + Math.cos(phi) * 0.46)).add(0, -Math.cos(phi) * 0.09 * s + rise, 0);
                    boolean under = Math.sin(phi) < -0.1;
                    Puff puff = Puff.at(p, Puff.SMOKE).move(roll).size(9 * s, 16 * s).life(230).ramp(under || heat > 0.5 ? hot : 0xC2A78C, 0xA8988A, 0xBDB7B0).alpha(0.96f, 0.05f).forces(0.988f, 0).spin(0.025f);
                    (heat > 0.25 && (under || heat > 0.6) ? puff.hot() : puff).add();
                }
            }
            if (t > 120 && t < 1500) {
                Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
                if (eye.distanceTo(at) < 110 * s) {
                    for (int i = 0; i < 4; i++) {
                        Puff.at(eye.add(any(9)).add(0, 6, 0), Puff.SQUARE).move(new Vec3(0.02, -0.07, 0.01)).size(0.09f, 0.07f).life(110).colour(0xA5A09A).alpha(0.85f, 0.1f).forces(1, 0).spin(0.1f).add();
                    }
                }
            }
            return t < 1500;
        }

        private void extras(int t) {
            if (t < 8) {
                sky(4);
            }
            if (t == 0) {
                for (int i = 0; i < 6; i++) {
                    debris(at.add(any(4)), 7, 1.5 + i * 0.28, 2.4f);
                }
            }
            for (int ring = 0; ring < 3; ring++) {
                int from = 14 + ring * 24;
                if (t > from && t < from + 26) {
                    double r = (9 + ring * 3 + (t - from) * 1.25) * s;
                    double y = (26 + ring * 13 + (t - from) * 0.45) * s;
                    for (int i = 0; i < 22; i++) {
                        double a = (i + R.nextDouble()) / 22 * 6.283;
                        Puff.at(at.add(Math.cos(a) * r, y, Math.sin(a) * r), Puff.SMOKE).move(new Vec3(Math.cos(a) * 0.5, 0.1, Math.sin(a) * 0.5)).size(3.4f * s, 6.5f * s).life(26).colour(0xFFFFFF).alpha(0.34f, 0.25f).add();
                    }
                }
            }
            if (t > 20 && t < 220) {
                double height = (12 + 58 * (1 - Math.exp(-t / 85.0))) * s;
                for (int i = 0; i < 4; i++) {
                    double a = R.nextDouble() * 6.283;
                    Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a));
                    double r = (7 + 9 * Math.min(1, t / 140.0)) * s;
                    Puff.at(at.add(out.scale(r * (0.6 + R.nextDouble() * 0.4))).add(0, height * 0.3 + R.nextGaussian() * s, 0), Puff.SMOKE).move(out.scale(0.05).add(0, -0.03, 0)).size(5 * s, 8.5f * s).life(120).ramp(0xB59A7C, 0xA3927F, 0xB3ADA6).alpha(0.8f, 0.12f).forces(0.985f, 0).spin(0.03f).add();
                }
            }
            if (t > 10 && t < 200) {
                for (int i = 0; i < 7; i++) {
                    double a = R.nextDouble() * 6.283;
                    double r = (4 + R.nextDouble() * (12 + t * 0.12)) * s;
                    Puff.at(at.add(Math.cos(a) * r, 1.5, Math.sin(a) * r), Puff.DUST).move(new Vec3(-Math.cos(a) * 0.16, 0.12, -Math.sin(a) * 0.16)).size(4 * s, 8 * s).life(90).ramp(0xA08A6C, 0x8F8471, 0x9A938A).alpha(0.72f, 0.1f).forces(0.98f, 0.0006f).spin(0.03f).add();
                }
            }
            if (t > 45 && t < 900 && t % 2 == 0) {
                double a = R.nextDouble() * 6.283;
                double r = (14 + R.nextDouble() * 38) * s;
                double x = at.x + Math.cos(a) * r;
                double z = at.z + Math.sin(a) * r;
                double y = Minecraft.getInstance().level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
                Vec3 spot = new Vec3(x, y + 0.6, z);
                for (int i = 0; i < 10; i++) {
                    later(i * 5, () -> {
                        fire(spot.add(any(0.8)), new Vec3(-Math.cos(a) * 0.04, 0.16, -Math.sin(a) * 0.04), 2.2f, 1.4f, 26);
                        Puff.at(spot.add(0, 2, 0), Puff.SMOKE).move(new Vec3(-Math.cos(a) * 0.08, 0.2, -Math.sin(a) * 0.08)).size(2, 9).life(130).ramp(0x2A2420, 0x35302D, 0x66625E).alpha(0.7f, 0.1f).forces(0.99f, 0).spin(0.04f).add();
                    });
                }
            }
            double d = away(at);
            if (t > d / SOUND_SPEED && t < 220) {
                addShake((float) (2.2 * (1 - t / 220.0) / (1 + d / 300)));
            }
        }
    }
}
