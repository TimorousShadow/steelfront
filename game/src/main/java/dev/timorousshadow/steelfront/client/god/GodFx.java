package dev.timorousshadow.steelfront.client.god;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.client.Quality;
import dev.timorousshadow.steelfront.client.fx.Puff;
import dev.timorousshadow.steelfront.god.GodView;
import dev.timorousshadow.steelfront.net.GodPackets.Act;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

import static dev.timorousshadow.steelfront.client.god.FxGeo.BLOOD;
import static dev.timorousshadow.steelfront.client.god.FxGeo.GOLD;
import static dev.timorousshadow.steelfront.client.god.FxGeo.NILE;
import static dev.timorousshadow.steelfront.client.god.FxGeo.SAND;
import static dev.timorousshadow.steelfront.client.god.FxGeo.SUN;
import static dev.timorousshadow.steelfront.client.god.FxGeo.TAU;
import static dev.timorousshadow.steelfront.client.god.FxSand.R;

@Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.CLIENT)
public final class GodFx {
    private static final Vec3 X = new Vec3(1, 0, 0), Y = new Vec3(0, 1, 0), Z = new Vec3(0, 0, 1);
    private static final String[] HEART = {" ## ## ", "#######", "#######", " ##### ", "  ###  ", "   #   "};
    private static final String[] FEATHER = {"    ## ", "   ####", "  ####+", "  ###+#", " ###+# ", " ##+#  ", "  +    ", " +     "};

    private static final class Live {
        final Act.Kind kind;
        Vec3 a, aO, b, bO, goalA, goalB;
        double size, r, rO;
        int age, life;
        Player who;
        float lean, leanO;
        List<Vec3> fan = List.of();
        boolean grows;

        Live(Act act) {
            kind = act.kind();
            a = aO = goalA = act.from();
            b = bO = goalB = act.to();
            size = act.size() <= 0 ? 4 : act.size();
            life = span(act);
            grows = kind == Act.Kind.TRANSFORM && act.life() > 60;
            r = rO = kind == Act.Kind.TRANSFORM && !grows ? Math.max(0, size - 1.5) : 0;
        }

        Vec3 from(float partial) {
            return aO.lerp(a, partial);
        }

        Vec3 to(float partial) {
            return bO.lerp(b, partial);
        }

        float fade(float t, float in, float out) {
            return Mth.clamp(Math.min(t / in, (life - t) / out), 0, 1);
        }
    }

    private static final List<Live> LIVE = new ArrayList<>();
    private static ClientLevel world;
    private static int age;

    private GodFx() {
    }

    public static void start() {
        Act.listener = GodFx::play;
    }

    private static void clear() {
        LIVE.clear();
        FxSand.clear();
        FxMarks.clear();
        FxGeo.forget();
        GodSky.clear();
    }

    private static int span(Act act) {
        int given = act.life();
        return switch (act.kind()) {
            case WARN_CIRCLE, WARN_LINE, JUDGE, DEATH, REWARD, SUMMON, PILLAR_RISE, SCARAB -> given > 0 ? given : 40;
            case BEAM -> Math.max(4, given) + 6;
            case SLAM -> 26;
            case SWEEP -> 16;
            case STILL -> Math.max(40, given);
            case PILLAR_BREAK -> 50;
            case FURY -> Math.max(70, given);
            case ERUPT -> 24;
            case TRANSFORM -> Math.max(10, given);
            case CROOK -> 16;
            case FLAIL -> 12;
            case FEATHER -> Math.max(24, given);
            case ANKH -> 50;
        };
    }

    private static boolean follows(Live l, Act act) {
        if (l.kind != act.kind() || l.age >= l.life) {
            return false;
        }
        return switch (act.kind()) {
            case WARN_LINE -> l.age < 2 && l.fan.size() < 8 && l.life == span(act) && l.a.distanceToSqr(act.from()) < 0.04;
            case BEAM -> l.goalA.distanceTo(act.from()) < 12;
            case JUDGE -> l.goalA.distanceTo(act.from()) < 10;
            case TRANSFORM -> l.goalA.distanceTo(act.from()) < 4;
            case DEATH -> true;
            default -> false;
        };
    }

    private static dev.timorousshadow.steelfront.god.Stage seen = dev.timorousshadow.steelfront.god.Stage.NONE;

    private static Player marked(Act act) {
        return FxGeo.level() != null && FxGeo.level().getEntity((int) act.to().x) instanceof Player p ? p : null;
    }

    private static void calm() {
        LIVE.removeIf(l -> l.kind == Act.Kind.WARN_CIRCLE || l.kind == Act.Kind.WARN_LINE || l.kind == Act.Kind.BEAM || l.kind == Act.Kind.JUDGE || l.kind == Act.Kind.SUMMON || l.kind == Act.Kind.STILL);
    }

    private static void play(Act act) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        if (mc.level != world) {
            world = mc.level;
            clear();
        }
        for (Live l : LIVE) {
            if (follows(l, act)) {
                if (act.kind() == Act.Kind.WARN_LINE) {
                    l.fan = l.fan.isEmpty() ? new ArrayList<>(List.of(l.b)) : l.fan;
                    l.fan.add(act.to());
                    return;
                }
                l.grows = act.kind() == Act.Kind.TRANSFORM && act.life() > 60;
                l.goalA = act.from();
                l.goalB = act.to();
                if (act.kind() == Act.Kind.JUDGE) {
                    l.who = marked(act);
                }
                l.size = act.size() <= 0 ? l.size : act.size();
                if (act.kind() != Act.Kind.DEATH) {
                    l.life = Math.max(l.life, l.age + span(act));
                }
                return;
            }
        }
        if (act.kind() == Act.Kind.FURY || act.kind() == Act.Kind.DEATH) {
            LIVE.removeIf(l -> l.kind == Act.Kind.WARN_CIRCLE || l.kind == Act.Kind.WARN_LINE || l.kind == Act.Kind.BEAM || l.kind == Act.Kind.JUDGE || l.kind == Act.Kind.STILL || l.kind == Act.Kind.SUMMON);
        }
        if (act.kind() == Act.Kind.PILLAR_BREAK && act.life() == 31) {
            calm();
        }
        if (LIVE.size() >= (Quality.now() == Quality.LOW ? 40 : 90)) {
            int spare = 0;
            for (int i = LIVE.size() - 1; i >= 0; i--) {
                spare = LIVE.get(i).kind == Act.Kind.WARN_CIRCLE || LIVE.get(i).kind == Act.Kind.WARN_LINE ? spare : i;
            }
            LIVE.remove(spare);
        }
        Live l = new Live(act);
        if (act.kind() == Act.Kind.JUDGE) {
            l.who = marked(act);
        } else if (act.kind() == Act.Kind.FEATHER) {
            l.who = mc.level.getNearestPlayer(act.from().x, act.from().y, act.from().z, 8, e -> !e.isSpectator());
        }
        LIVE.add(l);
        burst(l);
    }

    private static Vec3 flat(Vec3 from, Vec3 to) {
        Vec3 way = new Vec3(to.x - from.x, 0, to.z - from.z);
        return way.lengthSqr() < 1e-4 ? X : way.normalize();
    }

    private static void burst(Live l) {
        Vec3 at = l.a, on = FxGeo.land(at.x, at.y, at.z);
        double s = l.size;
        switch (l.kind) {
            case SLAM -> {
                FxSand.glare(on.add(0, 1, 0), (float) s * 1.6f, (float) s * 0.8f, 6, 0xFFD890, 0.8f);
                FxSand.spray(on, s * 0.35, (int) (14 + s * 5), 0.16 + 0.03 * s, 0.5 + 0.035 * s, 0.7f);
                FxSand.crumbs(on.add(0, 0.5, 0), (int) (s * 14), s * 0.3, new Vec3(0, 0.45, 0), FxSand.look(on));
                for (int i = FxSand.few(at, 14 + s * 2); i > 0; i--) {
                    FxSand.dust(on.add(FxGeo.round(FxSand.turn()).scale(R.nextDouble() * s * 0.3)), new Vec3(R.nextGaussian() * 0.06, 0.25 + R.nextDouble() * 0.5, R.nextGaussian() * 0.06), 1.4f, 5.5f, 44, 0.7f);
                }
                FxSand.shake(on, 1.6 + s * 0.28, s * 4 + 40);
            }
            case SWEEP -> FxSand.shake(on, 1.6, 50);
            case STILL -> {
                FxSand.glare(at.add(0, 2, 0), 16, 4, 8, NILE, 0.8f);
                FxSand.shake(on, 1.4, l.size + 50);
            }
            case PILLAR_RISE -> FxSand.shake(on, 1.8, 60);
            case PILLAR_BREAK -> {
                FxSand.glare(on.add(0, 4, 0), 14, 5, 8, SUN, 0.9f);
                for (int i = FxSand.few(at, 60); i > 0; i--) {
                    Vec3 p = on.add(R.nextGaussian() * 0.9, R.nextDouble() * s, R.nextGaussian() * 0.9), way = FxGeo.round(FxSand.turn()).scale(0.1 + R.nextDouble() * 0.38);
                    FxSand.fling(FxSand.mix(Blocks.SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.CHISELED_SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.GOLD_BLOCK), p, way.add(0, 0.1 + R.nextDouble() * 0.5, 0), 0.35f + R.nextFloat() * 0.8f, 90);
                }
                for (int i = FxSand.few(at, 46); i > 0; i--) {
                    Vec3 p = on.add(R.nextGaussian(), R.nextDouble() * s, R.nextGaussian());
                    FxSand.dust(p, FxGeo.round(FxSand.turn()).scale(0.05 + R.nextDouble() * 0.2), 1.6f, 5, 60, 0.75f);
                    FxSand.spark(p, FxSand.any(0.35), 0.13f, 24, NILE, 0x0E8F86);
                }
                FxSand.shake(on, 4, 90);
            }
            case FURY -> {
                FxSand.glare(at.add(0, 10, 0), 50, 18, 12, 0xFFB84A, 0.85f);
                FxGeo.level().setSkyFlashTime(2);
                FxSand.spray(on, 7, 60, 0.5, 1, 0.9f);
                FxSand.shake(on, 5, 150);
            }
            case ERUPT -> {
                FxSand.spray(on, s * 0.6, (int) (8 + s * 6), 0.09, 0.85, 0.6f);
                FxSand.crumbs(on.add(0, 0.4, 0), (int) (16 + s * 12), s * 0.3, new Vec3(0, 0.7, 0), FxSand.look(on));
                for (int x = -Mth.ceil(s); x <= s; x++) {
                    for (int z = -Mth.ceil(s); z <= s; z++) {
                        double d = Math.sqrt(x * x + z * z);
                        if (d <= s && R.nextInt(3) > 0) {
                            FxSand.hop(FxGeo.land(on.x + x, on.y, on.z + z), (int) d, 0.34);
                        }
                    }
                }
                FxSand.shake(on, 1.5, 32);
            }
            case DEATH -> FxSand.shake(on, 3, 120);
            case CROOK -> {
                Vec3 to = l.b;
                for (int i = FxSand.few(at, 26); i > 0; i--) {
                    Vec3 p = at.lerp(to, R.nextDouble());
                    FxSand.mote(p, at.subtract(to).normalize().scale(0.25).add(FxSand.any(0.04)), 0.14f, 18, GOLD, 0);
                }
                FxSand.glare(to, 2.6f, 0.8f, 8, GOLD, 0.8f);
            }
            case FLAIL -> {
                Vec3 way = flat(at, l.b);
                for (int i = FxSand.few(at, 34); i > 0; i--) {
                    double a = Math.atan2(way.z, way.x) + (R.nextDouble() - 0.5) * 2.4;
                    Vec3 out = FxGeo.round(a);
                    FxSand.dust(FxGeo.land(at.x + out.x, at.y, at.z + out.z).add(0, 0.3, 0), out.scale(0.25 + R.nextDouble() * 0.25), 0.5f, 2, 20, 0.5f);
                    FxSand.spark(at.add(out).add(0, 0.9, 0), out.scale(0.5).add(FxSand.any(0.06)), 0.1f, 12, GOLD, 0xC87A1A);
                }
                FxSand.shake(at, 0.9, 14);
            }
            case FEATHER -> {
                FxSand.put(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.FEATHER)), at.add(0, 0.8, 0), 22, 0.5, new Vec3(0, 0.16, 0), 0.12);
                for (int i = FxSand.few(at, 26); i > 0; i--) {
                    double a = FxSand.turn();
                    Vec3 out = FxGeo.round(a);
                    FxSand.mote(at.add(out.scale(0.8)).add(0, R.nextDouble() * 0.6, 0), new Vec3(-out.z * 0.14, 0.12 + R.nextDouble() * 0.2, out.x * 0.14), 0.12f, 30, i % 3 == 0 ? NILE : 0xFFF2D0, 0.002f);
                    Puff.at(at.add(0, 0.2, 0), Puff.SMOKE).move(out.scale(0.22)).size(0.5f, 1.8f).life(18).colour(0xFFF8E8).alpha(0.45f, 0.1f).forces(0.86f, 0.001f).spin(0.1f).add();
                }
            }
            case ANKH -> {
                FxSand.glare(at.add(0, 1.2, 0), 9, 3, 10, SUN, 0.9f);
                for (int i = FxSand.few(at, 90); i > 0; i--) {
                    Vec3 out = FxGeo.round(FxSand.turn());
                    FxSand.dust(at.add(0, 0.4, 0), out.scale(0.2 + R.nextDouble() * 0.4).add(0, R.nextDouble() * 0.3, 0), 0.8f, 3.2f, 40, 0.6f);
                    FxSand.mote(at.add(0, 1, 0), out.scale(R.nextDouble() * 0.5).add(0, 0.1 + R.nextDouble() * 0.5, 0), 0.16f, 46, i % 3 == 0 ? NILE : GOLD, -0.008f);
                }
                FxSand.spray(FxGeo.land(at.x, at.y, at.z), 1.5, 16, 0.22, 0.5, 0.35f, Blocks.SAND, Blocks.SANDSTONE);
                FxSand.shake(at, 1.6, 30);
            }
            case SCARAB -> {
                for (int i = FxSand.few(at, 10); i > 0; i--) {
                    FxSand.mote(at.add(FxSand.any(0.4)), FxSand.any(0.06), 0.1f, 24, NILE, 0.002f);
                }
            }
            default -> {
            }
        }
    }

    private static boolean live(Live l) {
        l.aO = l.a;
        l.bO = l.b;
        l.rO = l.r;
        l.leanO = l.lean;
        if (++l.age > l.life) {
            return false;
        }
        float k = l.age / (float) l.life;
        Vec3 at = l.a;
        double s = l.size;
        switch (l.kind) {
            case WARN_CIRCLE -> {
                for (int i = FxSand.few(at, Math.min(6, 1 + s * 0.35 * k)); i > 0; i--) {
                    Vec3 p = at.add(FxGeo.round(FxSand.turn()).scale(s * Math.sqrt(R.nextDouble())));
                    FxSand.mote(FxGeo.land(p.x, p.y, p.z).add(0, 0.15, 0), new Vec3(0, 0.05 + 0.13 * k, 0), 0.13f, 16, s > 30 ? NILE : 0xFFA02A, 0.002f);
                }
            }
            case WARN_LINE -> {
                Vec3 p = at.lerp(l.fan.isEmpty() ? l.b : l.fan.get(R.nextInt(l.fan.size())), R.nextDouble() * k);
                if (FxSand.few(p, 1) > 0) {
                    FxSand.mote(FxGeo.land(p.x + R.nextGaussian() * s * 0.2, p.y, p.z + R.nextGaussian() * s * 0.2).add(0, 0.15, 0), new Vec3(0, 0.1, 0), 0.13f, 16, 0xFFA02A, 0.002f);
                }
            }
            case SLAM -> wave(l, s * 1.25, 15, true);
            case SWEEP -> sweep(l);
            case BEAM -> beam(l);
            case STILL -> still(l);
            case SUMMON -> summon(l, k);
            case JUDGE -> judge(l);
            case PILLAR_RISE -> rise(l, k);
            case PILLAR_BREAK -> {
                if (l.age < 26) {
                    Vec3 on = FxGeo.land(at.x, at.y, at.z), out = FxGeo.round(FxSand.turn());
                    FxSand.dust(on.add(out).add(0, 0.5, 0), out.scale(0.3), 1.4f, 4.5f, 50, 0.6f * (1 - l.age / 30f));
                    FxSand.mote(on.add(0, 1, 0).add(FxSand.any(0.6)), new Vec3(0, 0.5, 0), 0.2f, 30, NILE, 0.01f);
                }
            }
            case FURY -> fury(l, k);
            case ERUPT -> {
                if (l.age < 10) {
                    Vec3 on = FxGeo.land(at.x, at.y, at.z);
                    for (int i = FxSand.few(at, 3 + s); i > 0; i--) {
                        FxSand.dust(on.add(R.nextGaussian() * s * 0.25, 0.3, R.nextGaussian() * s * 0.25), new Vec3(R.nextGaussian() * 0.04, 0.5 + R.nextDouble() * 0.5, R.nextGaussian() * 0.04), 0.8f, 2.8f, 26, 0.7f);
                    }
                }
            }
            case DEATH -> death(l, k);
            case REWARD -> {
                s = Math.max(4, s);
                for (int i = FxSand.few(at, 9); i > 0; i--) {
                    Vec3 p = at.add(FxGeo.round(FxSand.turn()).scale(s * Math.sqrt(R.nextDouble()))).add(0, 9 + R.nextDouble() * 8, 0);
                    FxSand.mote(p, new Vec3(R.nextGaussian() * 0.02, -0.16 - R.nextDouble() * 0.1, R.nextGaussian() * 0.02), 0.16f + R.nextFloat() * 0.12f, 70, i % 5 == 0 ? NILE : GOLD, -0.003f);
                }
                if (l.age % 3 == 0) {
                    Vec3 p = at.add(FxGeo.round(FxSand.turn()).scale(s * Math.sqrt(R.nextDouble()))).add(0, 7, 0);
                    FxSand.put(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.GOLD_NUGGET)), p, 3, 0.8, new Vec3(0, -0.1, 0), 0.03);
                    Vec3 on = FxGeo.land(p.x, at.y, p.z);
                    Puff.at(on.add(0, 0.2, 0), Puff.STAR).size(0.7f, 0.2f).life(7).colour(SUN).bright().add();
                }
            }
            case TRANSFORM -> transform(l);
            case FEATHER -> {
                if (l.age > 5 && l.who != null && (l.who.onGround() || l.who.isRemoved())) {
                    l.life = Math.min(l.life, Math.max(24, l.age));
                } else if (l.who != null && l.age % 2 == 0) {
                    FxSand.mote(l.who.position().add(FxSand.any(0.35)).add(0, 0.3, 0), new Vec3(0, 0.03, 0), 0.11f, 24, l.age % 6 == 0 ? NILE : 0xFFF2D0, 0);
                    if (l.age % 8 == 0) {
                        FxSand.put(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.FEATHER)), l.who.position().add(0, 1, 0), 1, 0.4, Vec3.ZERO, 0.03);
                    }
                }
            }
            case CROOK -> {
                if (l.age < 8) {
                    FxSand.spark(l.b.add(FxSand.any(0.3)), at.subtract(l.b).normalize().scale(0.5), 0.1f, 9, GOLD, 0xC87A1A);
                }
            }
            default -> {
            }
        }
        return true;
    }

    private static void wave(Live l, double reach, int ticks, boolean blocks) {
        if (l.age > ticks) {
            return;
        }
        double p = l.age / (double) ticks;
        l.r = reach * (1 - (1 - p) * (1 - p));
        for (double d = Math.max(1, l.rO); blocks && d <= l.r; d += 1) {
            for (int i = FxSand.few(l.a, d * 2.6); i > 0; i--) {
                Vec3 p2 = l.a.add(FxGeo.round(FxSand.turn()).scale(d));
                FxSand.hop(FxGeo.land(p2.x, p2.y, p2.z), 0, 0.5 - 0.28 * p);
            }
        }
        for (int i = FxSand.few(l.a, 5 + l.r * 1.7); i > 0; i--) {
            Vec3 way = FxGeo.round(FxSand.turn()), p2 = l.a.add(way.scale(l.r)), on = FxGeo.land(p2.x, p2.y, p2.z);
            FxSand.dust(on.add(0, 0.4, 0), way.scale(0.32 * (1.2 - p)).add(0, 0.1 + R.nextDouble() * 0.2, 0), 1.1f, 4.2f, 32, 0.68f);
            if (blocks && i % 4 == 0) {
                FxSand.fling(FxSand.look(on), on.add(0, 0.2, 0), way.scale(0.2 + R.nextDouble() * 0.2).add(0, 0.28 + R.nextDouble() * 0.3, 0), 0.25f + R.nextFloat() * 0.45f, 50);
            }
        }
    }

    private static final double ARC = Math.toRadians(120);

    private static void sweep(Live l) {
        int ticks = 9;
        if (l.age > ticks) {
            return;
        }
        Vec3 way = flat(l.a, l.b);
        double mid = Math.atan2(way.z, way.x), from = mid - ARC / 2 + ARC * (l.age - 1) / ticks;
        for (int i = FxSand.few(l.a, 10 + l.size); i > 0; i--) {
            double a = from + R.nextDouble() * ARC / ticks, d = l.size * (0.25 + 0.75 * Math.sqrt(R.nextDouble()));
            Vec3 out = FxGeo.round(a), side = new Vec3(-out.z, 0, out.x), on = FxGeo.land(l.a.x + out.x * d, l.a.y, l.a.z + out.z * d);
            FxSand.dust(on.add(0, 0.4, 0), side.scale(0.35).add(out.scale(0.12)).add(0, 0.12, 0), 1, 3.8f, 30, 0.6f);
            if (i % 2 == 0) {
                FxSand.spark(on.add(0, 1.4, 0), side.scale(0.7).add(FxSand.any(0.12)), 0.15f, 16, GOLD, 0xD07A18);
            }
            if (i % 3 == 0) {
                FxSand.fling(FxSand.look(on), on.add(0, 0.2, 0), side.scale(0.35).add(out.scale(0.15)).add(0, 0.3 + R.nextDouble() * 0.3, 0), 0.25f + R.nextFloat() * 0.45f, 50);
            } else {
                FxSand.hop(on, 0, 0.3);
            }
        }
    }

    private static void beam(Live l) {
        l.a = l.a.lerp(l.goalA, 0.5);
        l.b = l.b.lerp(l.goalB, 0.5);
        float power = l.fade(l.age, 5, 6);
        Vec3 end = l.b, back = l.a.subtract(end).normalize();
        double s = Math.max(0.6, l.size);
        double far = l.a.distanceTo(end);
        double mark = Math.max(1.5, s * 1.3);
        for (double d = 0; d < Math.min(far, 90); d += mark) {
            Vec3 p = end.add(back.scale(d)), on = FxGeo.land(p.x, p.y, p.z);
            if (p.y - on.y > 7) {
                break;
            }
            FxMarks.scorch(on, s * 1.15);
            if (R.nextInt(5) == 0) {
                sear(on, s, power);
            }
        }
        for (int i = 0; i < 2; i++) {
            sear(FxGeo.land(end.x, end.y, end.z), s, power);
        }
        for (int i = FxSand.few(end, 4 * power); i > 0; i--) {
            Vec3 p = l.a.lerp(end, R.nextDouble());
            FxSand.mote(p.add(FxSand.any(s * 0.5)), new Vec3(0, 0.05, 0).add(FxSand.any(0.03)), 0.16f, 18, SUN, 0.004f);
        }
        FxSand.shake(end, 1.3 * power, 60);
    }

    private static void sear(Vec3 on, double s, float power) {
        for (int i = FxSand.few(on, 4 * power); i > 0; i--) {
            FxSand.spark(on.add(0, 0.2, 0), FxGeo.round(FxSand.turn()).scale(0.1 + R.nextDouble() * 0.35).add(0, 0.2 + R.nextDouble() * 0.45, 0), 0.12f, 20, i % 2 == 0 ? 0xBFFFF4 : 0xFFC850, i % 2 == 0 ? NILE : 0xFF6A18);
        }
        if (R.nextInt(3) == 0) {
            FxSand.crumbs(on.add(0, 0.3, 0), 3, s * 0.3, new Vec3(0, 0.3, 0), FxSand.mix(Blocks.GLASS, Blocks.YELLOW_STAINED_GLASS, Blocks.SAND));
            Puff.at(on.add(0, 0.5, 0), Puff.SMOKE).move(new Vec3(0.02, 0.14, 0.01)).size((float) s * 0.6f, (float) s * 2).life(30).ramp(0xFFE2A8, 0xC8A878, 0x8A7A66).alpha(0.3f, 0.1f).forces(0.97f, 0.001f).spin(0.08f).add();
        }
    }

    private static void still(Live l) {
        int ticks = 18;
        if (l.age <= ticks) {
            l.r = l.size * l.age / ticks;
            for (int i = FxSand.few(l.a, 12 + l.r * 0.5); i > 0; i--) {
                Vec3 way = FxGeo.round(FxSand.turn()), p = l.a.add(way.scale(l.r)), on = FxGeo.land(p.x, p.y, p.z);
                FxSand.mote(on.add(0, 0.3 + R.nextDouble() * 2, 0), way.scale(0.12).add(0, 0.05, 0), 0.18f, 26, NILE, -0.003f);
                if (i % 3 == 0) {
                    FxSand.spark(on.add(0, 1 + R.nextDouble() * 2, 0), FxSand.any(0.16), 0.11f, 24, 0xFFD060, 0x4A4038);
                }
            }
            return;
        }
        float left = 1 - (l.age - ticks) / (float) (l.life - ticks);
        Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        for (int i = FxSand.few(l.a, 3 * left); i > 0; i--) {
            Vec3 p = eye.add(R.nextGaussian() * 11, 0, R.nextGaussian() * 11);
            if (p.subtract(l.a).multiply(1, 0, 1).length() < l.size) {
                Vec3 on = FxGeo.land(p.x, p.y, p.z);
                FxSand.mote(on.add(0, 1 + R.nextDouble() * 4, 0), new Vec3(0, -0.02, 0), 0.11f, 34, NILE, -0.0015f);
                if (i % 2 == 0) {
                    FxSand.spark(on.add(0, 1 + R.nextDouble() * 1.5, 0), FxSand.any(0.07), 0.07f, 16, 0xFFD060, 0x4A4038);
                }
            }
        }
    }

    private static void summon(Live l, float k) {
        Vec3 on = FxGeo.land(l.a.x, l.a.y, l.a.z);
        double s = Math.max(1, l.size);
        if (k > 0.85f) {
            return;
        }
        for (int i = FxSand.few(on, 5 + s); i > 0; i--) {
            double a = l.age * 0.55 + i * 2.1, h = k * 3 * R.nextDouble(), r = s * (1 - 0.55 * k) * (0.7 + 0.3 * R.nextDouble());
            Vec3 out = FxGeo.round(a), side = new Vec3(-out.z, 0, out.x);
            FxSand.dust(on.add(out.scale(r)).add(0, 0.2 + h, 0), side.scale(0.2).subtract(out.scale(0.07)).add(0, 0.09, 0), 0.5f, 1.8f, 20, 0.6f);
        }
        if (l.age % 4 == 1) {
            for (int i = FxSand.few(on, 4); i > 0; i--) {
                Vec3 p = on.add(FxGeo.round(FxSand.turn()).scale(s * R.nextDouble()));
                FxSand.hop(FxGeo.land(p.x, p.y, p.z), 0, 0.22);
            }
            FxSand.spray(on, s * 0.5, 2, 0.05, 0.4, 0.3f);
        }
    }

    private static void judge(Live l) {
        if (l.who != null && !l.who.isRemoved() && l.who.distanceToSqr(l.goalA) < 900) {
            l.goalA = l.a = l.who.position();
        } else {
            l.a = l.a.lerp(l.goalA, 0.4);
        }
        int near = 0;
        for (Player p : FxGeo.level().players()) {
            if (!p.isSpectator() && p.isAlive() && p.position().distanceTo(l.a) <= l.size) {
                near++;
            }
        }
        float want = near > 3 ? 0.03f : 0.55f / Math.max(1, near);
        l.lean += (want + 0.04f * Mth.sin(l.age * 0.23f) - l.lean) * 0.12f;
        for (int i = FxSand.few(l.a, 2); i > 0; i--) {
            Vec3 p = l.a.add(FxGeo.round(FxSand.turn()).scale(l.size));
            FxSand.mote(FxGeo.land(p.x, p.y, p.z).add(0, 0.2, 0), l.a.subtract(p).multiply(0.03, 0, 0.03).add(0, 0.05, 0), 0.13f, 26, i % 2 == 0 ? NILE : GOLD, 0.001f);
        }
    }

    private static void rise(Live l, float k) {
        if (k > 0.9f) {
            return;
        }
        Vec3 on = FxGeo.land(l.a.x + 1.6, l.a.y, l.a.z);
        on = new Vec3(l.a.x, on.y, l.a.z);
        double s = 2.2;
        for (int i = FxSand.few(on, 7); i > 0; i--) {
            Vec3 way = FxGeo.round(FxSand.turn());
            FxSand.dust(on.add(way.scale(s * 0.8)).add(0, 0.3, 0), way.scale(0.16 + R.nextDouble() * 0.1).add(0, 0.06, 0), 0.9f, 3.6f, 34, 0.6f);
            if (i % 3 == 0) {
                FxSand.crumbs(on.add(way.scale(s * 0.7)).add(0, k * l.size * R.nextDouble(), 0), 2, 0.1, new Vec3(0, -0.05, 0), Blocks.SAND.defaultBlockState());
            }
        }
        if (l.age % 3 == 0) {
            FxSand.spray(on, s, 5, 0.16, 0.45, 0.45f);
        }
        FxSand.shake(on, 1, 45);
    }

    private static void fury(Live l, float k) {
        if (l.age < 34) {
            l.r = Math.max(l.size, 10) * l.age / 34;
            for (int i = FxSand.few(l.a, 12 + l.r * 0.7); i > 0; i--) {
                Vec3 out = FxGeo.round(FxSand.turn()), side = new Vec3(-out.z, 0, out.x), p = l.a.add(out.scale(l.r * (0.85 + 0.15 * R.nextDouble())));
                Vec3 on = FxGeo.land(p.x, p.y, p.z);
                double h = R.nextDouble() * R.nextDouble() * 9;
                FxSand.dust(on.add(0, 0.5 + h, 0), side.scale(0.5).add(out.scale(0.3)).add(0, 0.06, 0), 2, 6, 34, 0.5f);
                if (i % 5 == 0) {
                    FxSand.fling(FxSand.look(on), on.add(0, 0.4, 0), side.scale(0.45).add(out.scale(0.2)).add(0, 0.3 + R.nextDouble() * 0.4, 0), 0.3f + R.nextFloat() * 0.5f, 60);
                }
            }
        }
        for (int i = FxSand.few(l.a, 5 * (1 - k)); i > 0; i--) {
            Vec3 p = l.a.add(FxSand.any(2.5));
            FxSand.spark(p.add(0, 6 + R.nextDouble() * 12, 0), FxSand.any(0.5), 0.2f, 26, GOLD, BLOOD);
        }
        FxSand.shake(l.a, 2.6 * (1 - k), 130);
    }

    private static void death(Live l, float k) {
        Vec3 on = FxGeo.land(l.a.x, l.a.y, l.a.z);
        double top = 22 * (1 - 0.9 * k);
        for (int s = 0; s < 6; s++) {
            double a = s * TAU / 6 + l.age * 0.01;
            double h = top * (0.25 + 0.75 * ((s * 0.37 + l.age * 0.013) % 1)), r = 1.2 + 2.2 * Math.sin(Math.min(1, h / 22) * Math.PI);
            Vec3 out = FxGeo.round(a), p = on.add(out.scale(r)).add(0, h, 0);
            for (int i = FxSand.few(on, 2.4); i > 0; i--) {
                FxSand.dust(p.add(FxSand.any(0.25)), out.scale(0.05).add(0.05, -0.18 - R.nextDouble() * 0.22, 0.02), 0.5f, 1.5f, 40, 0.8f);
            }
            if (l.age % 3 == s % 3) {
                FxSand.crumbs(p, 4, 0.3, new Vec3(0, -0.1, 0), Blocks.SAND.defaultBlockState());
            }
        }
        if (l.age % 5 == 0) {
            FxSand.fling(FxSand.mix(Blocks.SAND, Blocks.SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.GOLD_BLOCK, Blocks.CYAN_TERRACOTTA), on.add(R.nextGaussian() * 2, top * R.nextDouble(), R.nextGaussian() * 2), new Vec3(R.nextGaussian() * 0.08, 0.05, R.nextGaussian() * 0.08), 0.3f + R.nextFloat() * 0.6f, 90);
            Vec3 way = FxGeo.round(FxSand.turn());
            FxSand.dust(on.add(way.scale(2)).add(0, 0.4, 0), way.scale(0.2), 1.6f, 5, 55, 0.55f);
        }
        for (int i = FxSand.few(on, 3 + 5 * k); i > 0; i--) {
            FxSand.mote(on.add(R.nextGaussian() * 2, R.nextDouble() * Math.max(3, top), R.nextGaussian() * 2), new Vec3(0, 0.2 + 0.4 * k, 0), 0.18f, 50, i % 4 == 0 ? NILE : GOLD, 0.006f);
        }
        if (l.age == l.life - 8) {
            FxSand.glare(on.add(0, 3, 0), 44, 12, 14, SUN, 0.9f);
            FxGeo.level().setSkyFlashTime(2);
            for (int i = FxSand.few(on, 80); i > 0; i--) {
                Vec3 way = FxGeo.round(FxSand.turn());
                FxSand.dust(on.add(way).add(0, 0.6, 0), way.scale(0.5 + R.nextDouble() * 0.7).add(0, 0.05, 0), 1.6f, 5.5f, 60, 0.65f);
                FxSand.mote(on.add(0, 2, 0), way.scale(0.4 * R.nextDouble()).add(0, 0.4 + R.nextDouble() * 0.8, 0), 0.22f, 80, GOLD, -0.008f);
            }
            FxSand.spray(on, 4, 40, 0.3, 0.7, 0.6f, Blocks.SAND, Blocks.SANDSTONE, Blocks.GOLD_BLOCK);
            FxSand.shake(on, 4, 120);
        } else if (l.age % 20 == 0) {
            FxSand.shake(on, 1.4, 80);
        }
    }

    private static void transform(Live l) {
        l.r = l.grows ? l.size * l.age / l.life : l.r + Mth.clamp((l.size - l.r) * 0.3, -1.6, 1.6);
        Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double to = Math.atan2(eye.z - l.a.z, eye.x - l.a.x), view = l.r < 14 ? Math.PI : Math.max(0.5, Math.min(Math.PI, 46 / l.r));
        int n = (int) ((Quality.now() == Quality.LOW ? 6 : Quality.now() == Quality.MEDIUM ? 14 : 26) * Mth.clamp(l.r / 10, 0.4, 1) * Mth.clamp(l.fade(l.age, 1, 6), 0, 1));
        for (int i = 0; i < n; i++) {
            double a = to + (R.nextDouble() * 2 - 1) * view, h = R.nextDouble() * R.nextDouble() * 6;
            Vec3 out = FxGeo.round(a), side = new Vec3(-out.z, 0, out.x);
            Vec3 on = FxGeo.land(l.a.x + out.x * l.r, l.a.y, l.a.z + out.z * l.r);
            if (on.add(0, h, 0).distanceTo(eye) > 130) {
                continue;
            }
            FxSand.dust(on.add(0, 0.4 + h, 0), side.scale(0.42).add(out.scale(0.1)).add(0, 0.08, 0), 1.3f, 4.6f, 30, 0.55f);
            if (i % 5 == 0) {
                FxSand.mote(on.add(0, 0.5 + h, 0), side.scale(0.4).add(0, 0.1, 0), 0.13f, 26, i % 2 == 0 ? GOLD : SUN, 0.001f);
            }
            if (i % 7 == 0) {
                FxSand.fling(FxSand.mix(Blocks.SAND, Blocks.SAND, Blocks.SANDSTONE), on.add(0, 0.3, 0), side.scale(0.35).add(0, 0.3 + R.nextDouble() * 0.25, 0), 0.25f + R.nextFloat() * 0.45f, 45);
            }
        }
        double gap = Math.abs(eye.subtract(l.a).multiply(1, 0, 1).length() - l.r);
        if (gap < 20) {
            FxSand.shake(eye, 0.9 * (1 - gap / 20), 10);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.isPaused()) {
            return;
        }
        if (mc.level != world) {
            world = mc.level;
            clear();
        }
        if (mc.level == null) {
            return;
        }
        var stage = dev.timorousshadow.steelfront.god.GodView.now.stage();
        if (stage != seen) {
            seen = stage;
            if (stage != dev.timorousshadow.steelfront.god.Stage.FIGHT) {
                calm();
            }
        }
        if (++age % 20 == 0) {
            FxGeo.forget();
        }
        GodSky.tick(mc);
        FxMarks.tick();
        LIVE.removeIf(l -> !live(l));
        FxSand.tick();
    }

    @SubscribeEvent
    public static void leave(ClientPlayerNetworkEvent.LoggingOut event) {
        GodView.now = GodView.NONE;
        world = null;
        clear();
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void render(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level != world) {
            return;
        }
        float partial = event.getPartialTick();
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
            FxSand.render(event.getPoseStack(), event.getCamera().getPosition(), partial);
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || LIVE.isEmpty() && !FxMarks.any() && !GodSky.lit()) {
            return;
        }
        FxGeo.open(event.getPoseStack().last().pose(), event.getCamera().getPosition());
        FxMarks.burns(partial);
        GodSky.column(partial);
        for (Live l : LIVE) {
            if (l.kind != Act.Kind.WARN_CIRCLE && l.kind != Act.Kind.WARN_LINE) {
                draw(l, partial);
            }
        }
        for (Live l : LIVE) {
            float t = l.age + partial, p = Mth.clamp(t / l.life, 0, 1);
            if (l.kind == Act.Kind.WARN_CIRCLE) {
                if (l.size > 30) {
                    FxMarks.gather(l.a, l.size, t, p);
                } else {
                    FxMarks.circle(l.a, l.size, t, p);
                }
            } else if (l.kind == Act.Kind.WARN_LINE && l.fan.size() > 1) {
                FxMarks.fan(l.a, l.fan, t, p);
            } else if (l.kind == Act.Kind.WARN_LINE) {
                FxMarks.line(l.a, l.b, l.size / 2, t, p);
            }
        }
        FxGeo.close();
    }

    private static void pulse(Vec3 at, double r, double thick, int colour, float alpha) {
        FxGeo.ground(FxGeo.paint, at, r - thick, r, 0, TAU, colour, 0, 0.8f * alpha, 0.045);
        FxGeo.ground(FxGeo.glow, at, r - thick * 0.5, r, 0, TAU, colour, 0, 0.7f * alpha, 0.05);
    }

    private static void draw(Live l, float partial) {
        float t = Math.min(l.life, l.age + partial), k = t / l.life, out = 1 - k;
        Vec3 at = l.from(partial), to = l.to(partial);
        double r = Mth.lerp(partial, l.rO, l.r), s = l.size;
        switch (l.kind) {
            case SLAM -> {
                float a = Mth.clamp(1.15f - t / 17, 0, 1);
                pulse(at, r, 2.6, 0xFFE2A0, a);
                FxGeo.wall(FxGeo.paint, at, Math.max(0.3, r), 2.4 * a, SAND, 0.6f * a);
                FxGeo.ground(FxGeo.paint, at, 0, s, 0, TAU, 0x2A1608, 0.5f * out, 0, 0.03);
            }
            case SWEEP -> {
                Vec3 way = flat(l.a, l.b);
                double mid = Math.atan2(way.z, way.x), head = Mth.clamp(t / 9, 0, 1) * ARC, tail = Mth.clamp((t - 4) / 11, 0, 1) * ARC;
                float a = Mth.clamp((l.life - t) / 6, 0, 1);
                FxGeo.ground(FxGeo.paint, at, s * 0.2, s, mid - ARC / 2 + tail, head - tail, 0xE08A20, 0, 0.55f * a, 0.045);
                FxGeo.ground(FxGeo.glow, at, s * 0.55, s, mid - ARC / 2 + tail, head - tail, GOLD, 0, 0.6f * a, 0.05);
                arc(at.add(0, 2.4, 0), s * 0.45, s, mid - ARC / 2, tail, head, GOLD, a);
            }
            case BEAM -> {
                float a = l.fade(t, 5, 6), flick = 0.92f + 0.08f * Mth.sin(t * 2.1f);
                double w = Math.max(0.6, s) * (0.35 + 0.65 * a) * flick;
                FxGeo.ray(FxGeo.paint, at, to, w * 1.5, 0xFFB030, 0.75f * a, 0.85f * a);
                FxGeo.ray(FxGeo.paint, at, to, w * 0.75, 0xFFF3C8, a, a);
                FxGeo.ray(FxGeo.glow, at, to, w * 3.4, 0xFF7A18, 0.28f * a, 0.34f * a);
                FxGeo.ray(FxGeo.glow, at, to, w * 0.6, 0xFFFFFF, a, a);
                Vec3 run = to.subtract(at), side = run.cross(Y);
                side = side.lengthSqr() < 1e-6 ? X : side.normalize();
                Vec3 up = side.cross(run).normalize();
                int n = Quality.now() == Quality.LOW ? 14 : 30;
                for (int i = 0; i < n; i++) {
                    double f = i / (double) n, g = (i + 1) / (double) n, c = f * 22 - t * 0.9, d = g * 22 - t * 0.9;
                    for (int h = 0; h < 2; h++) {
                        double o = h * Math.PI;
                        FxGeo.ray(FxGeo.paint, at.add(run.scale(f)).add(FxGeo.spin(side, up, c + o).scale(w * 1.5)), at.add(run.scale(g)).add(FxGeo.spin(side, up, d + o).scale(w * 1.5)), w * 0.3, 0xFFB428, 0.85f * a, 0.85f * a);
                    }
                }
                Vec3 on = FxGeo.land(to.x, to.y, to.z);
                FxGeo.ground(FxGeo.paint, on, 0, w * 2.6, 0, TAU, 0xFFC040, 0.85f * a, 0, 0.05);
                FxGeo.ground(FxGeo.glow, on, 0, w * 4, 0, TAU, 0xFF9A30, 0.8f * a, 0, 0.055);
                FxGeo.hoop(FxGeo.glow, at, side, up, 0, w * 2.4, SUN, 0.9f * a, 0);
            }
            case STILL -> {
                float a = Mth.clamp(1.3f - t / 20, 0, 1);
                if (a > 0) {
                    pulse(at, r, 7, NILE, a);
                    FxGeo.ground(FxGeo.paint, at, r - 0.5, r, 0, TAU, 0xD8FFF8, a, a, 0.06);
                    FxGeo.wall(FxGeo.paint, at, Math.max(0.5, r), 5, NILE, 0.5f * a);
                    FxGeo.wall(FxGeo.glow, at, Math.max(0.5, r), 9, NILE, 0.4f * a);
                    for (int i = 1; i < 3; i++) {
                        pulse(at, r - i * 5, 1.2, NILE, 0.5f * a);
                    }
                }
                float rest = Mth.clamp(Math.min(t - 18, l.life - t) / 8, 0, 1);
                FxGeo.ground(FxGeo.paint, at, s - 0.5, s, 0, TAU, NILE, 0.7f * rest, 0.7f * rest, 0.05);
            }
            case SUMMON -> {
                float a = l.fade(t, 5, 8);
                double w = Math.max(1, s);
                FxGeo.ground(FxGeo.paint, at, 0, w, 0, TAU, 0x3A2410, 0.6f * a, 0.25f * a, 0.04);
                FxGeo.ground(FxGeo.paint, at, w - 0.25, w, 0, TAU, GOLD, 0.9f * a, 0.9f * a, 0.05);
                for (int i = 0; i < 3; i++) {
                    FxGeo.ground(FxGeo.glow, at, w * 0.35, w * 0.8, t * 0.2 + i * TAU / 3, 0.9, GOLD, 0, 0.6f * a, 0.055);
                }
                FxGeo.shaft(FxGeo.land(at.x, at.y, at.z), w * 0.4, 6, GOLD, 0.35f * a);
            }
            case JUDGE -> {
                float a = l.fade(t, 6, 8);
                Vec3 foot = l.who == null || l.who.isRemoved() ? at : l.who.getPosition(partial);
                FxMarks.share(foot, s, t, k, a);
                scales(foot.add(0, 3.3 + 0.12 * Mth.sin(t * 0.1f), 0), t, Mth.lerp(partial, l.leanO, l.lean), a);
            }
            case PILLAR_RISE -> {
                float a = l.fade(t, 6, 10);
                double w = 3.2;
                Vec3 on = FxGeo.land(at.x + 1.6, at.y, at.z);
                FxGeo.ground(FxGeo.paint, at, 0, w + 1.5, 0, TAU, 0x3A2410, 0.6f * a, 0, 0.04);
                FxGeo.ground(FxGeo.paint, at, w - 0.3, w, 0, TAU, NILE, 0.9f * a, 0.9f * a, 0.05);
                for (int i = 0; i < 4; i++) {
                    Vec3 c = FxGeo.round(t * 0.05 + i * Math.PI / 2).scale(w);
                    FxGeo.shaft(new Vec3(at.x + c.x, on.y, at.z + c.z), 0.3, (0.6 + 0.8 * k) * s, NILE, 0.7f * a);
                }
            }
            case PILLAR_BREAK -> {
                float a = Mth.clamp(1.2f - t / 30, 0, 1);
                Vec3 on = FxGeo.land(at.x, at.y, at.z);
                FxGeo.shaft(on, 1.6 * a + 0.2, 60, NILE, a);
                pulse(at, 14 * (1 - (1 - k) * (1 - k)), 2.5, NILE, out);
            }
            case FURY -> {
                pulse(at, r, 4, 0xFFB040, Mth.clamp(1.2f - t / 40, 0, 1));
                int n = Quality.now() == Quality.LOW ? 5 : 11;
                for (int i = 0; i < n; i++) {
                    double c = i * 2.399, d = 5 + Math.max(10, s) * 0.75 * i / n;
                    float a = Mth.clamp(Math.min((t - i * 2.2f) / 4, (l.life - t) / 16), 0, 1);
                    if (a > 0) {
                        FxGeo.shaft(FxGeo.land(at.x + Math.cos(c) * d, at.y, at.z + Math.sin(c) * d), 1.1 + 0.3 * Mth.sin(t * 0.4f + i), 70, i % 3 == 2 ? 0xFF7A28 : GOLD, 0.8f * a);
                    }
                }
                FxGeo.shaft(at, 4, 90, 0xFF9A30, 0.7f * l.fade(t, 4, 24));
            }
            case ERUPT -> {
                float a = Mth.clamp(1 - t / 16, 0, 1);
                FxGeo.ground(FxGeo.paint, at, 0, s, 0, TAU, 0x2A1608, 0.65f * out, 0, 0.035);
                pulse(at, s * (0.5 + k), 1.2, 0xFFD890, a);
                FxGeo.shaft(FxGeo.land(at.x, at.y, at.z), s * 0.45, 7, SAND, 0.8f * a);
            }
            case DEATH -> {
                float a = l.fade(t, 50, 14);
                Vec3 on = FxGeo.land(at.x, at.y, at.z);
                FxGeo.shaft(on, 2 + 4.5 * k, 150, GOLD, 0.95f * a);
                FxGeo.ground(FxGeo.paint, at, 0, 5 + 7 * k, 0, TAU, 0xFFD37A, 0.7f * a, 0, 0.05);
                for (int i = 0; i < 3; i++) {
                    double f = (t * 0.012 + i / 3.0) % 1;
                    FxGeo.hoop(FxGeo.glow, on.add(0, f * 40, 0), X, Z, 3.5 + 2 * f, 4.4 + 2 * f, i == 1 ? NILE : GOLD, 0, 0.6f * a * (float) Math.sin(f * Math.PI));
                }
            }
            case REWARD -> {
                float a = l.fade(t, 10, 16);
                FxGeo.shaft(FxGeo.land(at.x, at.y, at.z), 1.4, 40, GOLD, 0.55f * a);
                FxGeo.ground(FxGeo.paint, at, 0, Math.max(4, s), 0, TAU, GOLD, 0.35f * a, 0, 0.045);
            }
            case TRANSFORM -> {
                float a = l.fade(t, 4, 6);
                if (r > 0.5) {
                    FxGeo.ground(FxGeo.paint, at, r - 3.5, r, 0, TAU, SAND, 0, 0.55f * a, 0.05);
                    FxGeo.wall(FxGeo.paint, at, r, 4.5 + Mth.sin(t * 0.3f), SAND, 0.5f * a);
                    FxGeo.ground(FxGeo.glow, at, r - 0.7, r, 0, TAU, GOLD, 0, 0.7f * a, 0.055);
                    FxGeo.wall(FxGeo.glow, at, r, 1.6, GOLD, 0.4f * a);
                }
            }
            case CROOK -> {
                float a = Mth.clamp((l.life - t) / 9, 0, 1);
                Vec3 run = to.subtract(at), side = run.cross(Y);
                side = side.lengthSqr() < 1e-6 ? X : side.normalize();
                Vec3 last = at;
                for (int i = 1; i <= 16; i++) {
                    double f = i / 16.0;
                    Vec3 next = at.add(run.scale(f)).add(0, Math.sin(f * Math.PI) * 0.7, 0).add(side.scale(Math.sin(f * 9 + t) * 0.12));
                    FxGeo.ray(FxGeo.paint, last, next, 0.13, 0xFFC030, a, a);
                    FxGeo.ray(FxGeo.glow, last, next, 0.38, GOLD, 0.6f * a, 0.6f * a);
                    last = next;
                }
                Vec3 in = run.lengthSqr() < 1e-6 ? X : run.normalize(), up = side.cross(in);
                for (int i = 0; i < 14; i++) {
                    double c = -0.6 + i * 0.3, d = c + 0.3;
                    FxGeo.ray(FxGeo.paint, to.add(FxGeo.spin(up, in, c).scale(0.7)), to.add(FxGeo.spin(up, in, d).scale(0.7)), 0.13, 0xF0A820, a, a);
                    FxGeo.ray(FxGeo.glow, to.add(FxGeo.spin(up, in, c).scale(0.7)), to.add(FxGeo.spin(up, in, d).scale(0.7)), 0.24, GOLD, 0.35f * a, 0.35f * a);
                }
            }
            case FLAIL -> {
                Vec3 way = flat(l.a, l.b);
                double mid = Math.atan2(way.z, way.x), wide = 2.4, head = Mth.clamp(t / 5, 0, 1) * wide, tail = Mth.clamp((t - 2) / 8, 0, 1) * wide;
                float a = Mth.clamp((l.life - t) / 5, 0, 1);
                for (int i = 0; i < 3; i++) {
                    arc(at.add(0, i * 0.35 - 0.35, 0), s * (0.72 + 0.1 * i), s * (0.9 + 0.05 * i), mid - wide / 2, tail, head, i == 1 ? NILE : GOLD, a);
                }
            }
            case FEATHER -> {
                for (int i = 0; i < 3; i++) {
                    float f = Mth.clamp(t / 16 - i * 0.18f, 0, 1);
                    double w = 0.5 + f * 1.5;
                    FxGeo.hoop(FxGeo.paint, at.add(0, 0.1 + i * 0.5 + f, 0), X, Z, w, w + 0.16, 0xFFF4D8, 0.8f * (1 - f), 0);
                }
            }
            case ANKH -> ankh(at.add(0, 2.6 + k * 1.2, 0), t, l.fade(t, 6, 14));
            case SCARAB -> {
                float a = l.fade(t, 5, 14), beat = 0.7f + 0.3f * Mth.sin(t * 0.25f);
                if (at.distanceToSqr(to) > 0.6) {
                    FxGeo.frame(FxGeo.xray, new Vec3(Math.floor(to.x), Math.floor(to.y), Math.floor(to.z)), 0.02, 0.022, NILE, 0.85f * a * beat);
                    if (t < 14) {
                        FxGeo.ray(FxGeo.glow, at, to, 0.05, NILE, 0.5f * (1 - t / 14), 0);
                    }
                } else {
                    double w = Math.max(3, s) * Math.min(1, t / 16);
                    pulse(at, w, 1.4, NILE, Mth.clamp(1.2f - t / 18, 0, 1));
                }
            }
            default -> {
            }
        }
    }

    private static void arc(Vec3 at, double in, double to, double start, double tail, double head, int colour, float alpha) {
        int n = 26;
        for (int i = 0; i < n && head > tail; i++) {
            double f = i / (double) n, g = (i + 1) / (double) n;
            Vec3 p = FxGeo.round(start + Mth.lerp(f, tail, head)), q = FxGeo.round(start + Mth.lerp(g, tail, head));
            for (int pass = 0; pass < 2; pass++) {
                var out = pass == 0 ? FxGeo.paint : FxGeo.glow;
                float u = alpha * (float) f * (pass == 0 ? 0.7f : 0.6f), v = alpha * (float) g * (pass == 0 ? 0.7f : 0.6f);
                FxGeo.dot(out, at.add(p.scale(in)), colour, 0);
                FxGeo.dot(out, at.add(q.scale(in)), colour, 0);
                FxGeo.dot(out, at.add(q.scale(to)), colour, v);
                FxGeo.dot(out, at.add(p.scale(to)), colour, u);
            }
        }
    }

    private static void rod(Vec3 a, Vec3 b, Vec3 face, double thick, int colour, float alpha) {
        Vec3 half = b.subtract(a).scale(0.5), side = half.cross(face).normalize().scale(thick);
        FxGeo.box(FxGeo.solid, a.add(half), side, half, face.scale(thick), colour, alpha);
    }

    private static void art(String[] rows, Vec3 at, Vec3 x, Vec3 z, double cell, int a, int b, float alpha) {
        for (int i = 0; i < rows.length; i++) {
            for (int j = 0; j < rows[i].length(); j++) {
                char c = rows[i].charAt(j);
                if (c != ' ') {
                    Vec3 p = at.add(x.scale((j - (rows[i].length() - 1) / 2.0) * cell)).add(0, (rows.length - 1 - i) * cell, 0);
                    FxGeo.box(FxGeo.solid, p, x.scale(cell / 2), Y.scale(cell / 2), z.scale(cell * (c == '#' ? 0.6 : 0.8)), c == '#' ? a : b, alpha);
                }
            }
        }
    }

    private static void scales(Vec3 at, float t, float lean, float alpha) {
        double turn = Math.atan2(at.z - FxGeo.eye.z, at.x - FxGeo.eye.x) + Math.PI / 2 + 0.25 * Math.sin(t * 0.04);
        Vec3 x = FxGeo.round(turn), z = new Vec3(-x.z, 0, x.x), top = at.add(0, 2.5, 0);
        rod(at.add(0, 0.1, 0), top, z, 0.07, 0xE0A32C, alpha);
        FxGeo.box(FxGeo.solid, at.add(0, 0.06, 0), x.scale(0.5), Y.scale(0.06), z.scale(0.3), 0xC88A20, alpha);
        FxGeo.box(FxGeo.solid, at.add(0, 0.17, 0), x.scale(0.3), Y.scale(0.05), z.scale(0.2), 0x2AA99A, alpha);
        FxGeo.box(FxGeo.solid, top.add(0, 0.14, 0), x.scale(0.13), Y.scale(0.13), z.scale(0.13), 0xFFDE70, alpha);
        for (int s = -1; s <= 1; s += 2) {
            Vec3 end = top.add(x.scale(s * 1.5 * Math.cos(lean))).add(0, s * 1.5 * Math.sin(lean), 0), pan = end.add(0, -1.25, 0);
            rod(top, end, z, 0.06, 0xF0B83A, alpha);
            rod(end, pan.add(x.scale(0.42)), z, 0.018, 0xC89030, alpha);
            rod(end, pan.subtract(x.scale(0.42)), z, 0.018, 0xC89030, alpha);
            FxGeo.box(FxGeo.solid, pan, x.scale(0.5), Y.scale(0.045), z.scale(0.34), 0xF0B83A, alpha);
            if (s < 0) {
                double beat = 0.105 * (1 + 0.1 * Math.max(0, Math.sin(t * 0.42)));
                art(HEART, pan.add(0, 0.11, 0), x, z, beat, 0xD8262E, 0xD8262E, alpha);
            } else {
                art(FEATHER, pan.add(0, 0.1, 0), x, z, 0.1, 0xFFF6E0, 0x2FC4B2, alpha);
            }
        }
        Vec3 mid = top.add(z.scale(0.35)).add(0, -0.4, 0);
        FxGeo.hoop(FxGeo.glow, mid, x, Y, 0, 2.5, GOLD, 0.3f * alpha, 0);
    }

    private static void ankh(Vec3 at, float t, float alpha) {
        double turn = t * 0.09;
        Vec3 x = FxGeo.round(turn), z = new Vec3(-x.z, 0, x.x);
        rod(at.add(0, -1.1, 0), at, z, 0.13, GOLD, alpha);
        rod(at.subtract(x.scale(0.62)), at.add(x.scale(0.62)), z, 0.13, GOLD, alpha);
        int n = 14;
        for (int i = 0; i < n; i++) {
            double a = -Math.PI / 2 + TAU * i / n, b = -Math.PI / 2 + TAU * (i + 1) / n;
            Vec3 p = at.add(x.scale(Math.cos(a) * 0.42)).add(0, 0.62 + Math.sin(a) * 0.58, 0), q = at.add(x.scale(Math.cos(b) * 0.42)).add(0, 0.62 + Math.sin(b) * 0.58, 0);
            rod(p, q, z, 0.1, i % 2 == 0 ? GOLD : 0xFFE08A, alpha);
        }
        FxGeo.hoop(FxGeo.glow, at.add(0, 0.2, 0), x, Y, 0, 2.2, GOLD, 0.5f * alpha, 0);
        FxGeo.shaft(at.add(0, -2.6, 0), 0.7, 12, NILE, 0.5f * alpha);
    }
}
