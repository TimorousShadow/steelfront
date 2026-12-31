package dev.timorousshadow.steelfront.world;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = "steelfront")
public final class Current {
    public static final double RIVER = 0.1, RAPID = 0.25, FAN = 0.3, TIDE = 0.015;
    public static final int REACH = 16;
    private static final int LOOK = 24;
    private static final Map<Level, Long2ObjectOpenHashMap<Vec3>> CELLS = new WeakHashMap<>();
    private static final Map<Level, Set<BlockPos>> FANS = new WeakHashMap<>();

    public interface Where {
        boolean at(int x, int z);
    }

    private Current() {
    }

    public static synchronized Set<BlockPos> fans(Level level) {
        return FANS.computeIfAbsent(level, l -> ConcurrentHashMap.newKeySet());
    }

    public static Vec3 slope(double x, double z) {
        double both = Math.cos((x + z) / 830) / 830, cross = Math.cos((x - z) / 970 + 2.1) / 970;
        Vec3 fall = new Vec3(-(Math.cos(x / 610 + 1.3) / 610 + both + cross), 0, -(Math.cos(z / 530 + 0.7) / 530 + both - cross));
        return fall.scale(1 / (fall.length() + 0.0005));
    }

    public static Vec3 course(Where river, int x, int z) {
        double core = 0, n = 0, mx = 0, mz = 0, xx = 0, zz = 0, xz = 0;
        for (int dx = -LOOK; dx <= LOOK; dx += 4) {
            for (int dz = -LOOK; dz <= LOOK; dz += 4) {
                if (dx * dx + dz * dz <= LOOK * LOOK && river.at(x + dx, z + dz)) {
                    n++;
                    core += dx * dx + dz * dz <= 100 ? 1 / 21.0 : 0;
                    mx += dx;
                    mz += dz;
                    xx += dx * dx;
                    zz += dz * dz;
                    xz += dx * dz;
                }
            }
        }
        if (n < 6) {
            return Vec3.ZERO;
        }
        xx = xx / n - mx / n * mx / n;
        zz = zz / n - mz / n * mz / n;
        xz = xz / n - mx / n * mz / n;
        double half = (xx + zz) / 2, off = Math.hypot((xx - zz) / 2, xz);
        double shape = half + off <= 0 ? 0 : Mth.clamp((1 - (half - off) / (half + off)) * 1.4 - 0.2, 0, 1);
        double turn = 0.5 * Math.atan2(2 * xz, xx - zz);
        Vec3 along = new Vec3(Math.cos(turn), 0, Math.sin(turn));
        double down = along.dot(slope(x, z));
        double pull = Mth.clamp((Math.abs(down) - 0.03) / 0.3, 0, 1);
        return along.scale(Math.signum(down) * shape * Math.min(1, core * 1.7) * pull * pull * (3 - 2 * pull));
    }

    private static boolean near(Level level, int x, int z) {
        for (int a = x - LOOK >> 4; a <= x + LOOK >> 4; a++) {
            for (int c = z - LOOK >> 4; c <= z + LOOK >> 4; c++) {
                if (!level.getChunkSource().hasChunk(a, c)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static Vec3 cell(Level level, int x, int z) {
        int cx = x >> 2, cz = z >> 2, y = level.getSeaLevel() >> 2;
        long key = (long) cx << 32 | cz & 0xFFFFFFFFL;
        Long2ObjectOpenHashMap<Vec3> cells;
        synchronized (Current.class) {
            cells = CELLS.computeIfAbsent(level, l -> new Long2ObjectOpenHashMap<>());
        }
        Vec3 known = cells.get(key);
        if (known != null) {
            return known;
        }
        if (level.isClientSide && !near(level, cx * 4 + 2, cz * 4 + 2)) {
            return Vec3.ZERO;
        }
        if (cells.size() > 8192) {
            cells.clear();
        }
        Vec3 found = course((a, b) -> level.getNoiseBiome(a >> 2, y, b >> 2).is(BiomeTags.IS_RIVER), cx * 4 + 2, cz * 4 + 2);
        cells.put(key, found);
        return found;
    }

    private static boolean wet(Level level, BlockPos at) {
        return level.getFluidState(at).is(FluidTags.WATER);
    }

    private static Vec3 still(Level level, BlockPos at) {
        int top = level.getSeaLevel() - 1;
        if (level.dimension() != Level.OVERWORLD || at.getY() > top || at.getY() < top - 14 || !wet(level, new BlockPos(at.getX(), Math.max(at.getY(), top - 1), at.getZ()))) {
            return Vec3.ZERO;
        }
        var biome = level.getNoiseBiome(at.getX() >> 2, level.getSeaLevel() >> 2, at.getZ() >> 2);
        Vec3 tide = biome.is(BiomeTags.IS_OCEAN) ? slope(at.getX(), at.getZ()).scale(TIDE * Mth.sin(level.getDayTime() % 24000 * Mth.TWO_PI / 12000)) : Vec3.ZERO;
        Vec3 run = cell(level, at.getX(), at.getZ());
        if (run.lengthSqr() < 1.0E-6) {
            return tide;
        }
        int open = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            open += wet(level, at.relative(side, 2)) ? 1 : 0;
        }
        return run.scale(RIVER * (0.4 + 0.15 * open)).add(tide);
    }

    private static Vec3 rapid(Level level, BlockPos at, FluidState water) {
        if (water.isSource()) {
            return Vec3.ZERO;
        }
        Vec3 flow = water.getFlow(level, at).multiply(1, 0, 1);
        if (flow.lengthSqr() < 1.0E-4) {
            return Vec3.ZERO;
        }
        flow = flow.normalize();
        int drop = 0;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int way = -1; way <= 1; way += 2) {
            int y = at.getY();
            for (int i = 1; i <= 5; i++) {
                p.set(Mth.floor(at.getX() + 0.5 + flow.x * i * way), y, Mth.floor(at.getZ() + 0.5 + flow.z * i * way));
                if (wet(level, p) && (way > 0 || !wet(level, p.above()))) {
                    continue;
                }
                int step = 1;
                while (step <= 4 && !wet(level, p.setY(y - way * step))) {
                    step++;
                }
                if (step > 4) {
                    break;
                }
                while (way < 0 && step < 4 && wet(level, p.setY(y + step + 1))) {
                    step++;
                }
                drop += step;
                y -= way * step;
            }
        }
        return drop == 0 ? Vec3.ZERO : flow.scale(RAPID * (0.3 + 0.7 * Math.min(1, drop / 5.0)));
    }

    public static Vec3 natural(Level level, BlockPos at) {
        FluidState water = level.getFluidState(at);
        return !water.is(FluidTags.WATER) ? Vec3.ZERO : water.isSource() ? still(level, at) : rapid(level, at, water);
    }

    public static int open(Level level, BlockPos fan, Direction to) {
        int n = 0;
        while (n < REACH && level.isLoaded(fan.relative(to, n + 1)) && wet(level, fan.relative(to, n + 1))) {
            n++;
        }
        return n;
    }

    public static Vec3 made(Level level, Vec3 at) {
        Vec3 sum = Vec3.ZERO;
        for (BlockPos fan : fans(level)) {
            if (fan.distToCenterSqr(at) > (REACH + 2) * (REACH + 2)) {
                continue;
            }
            var state = level.getBlockState(fan);
            if (!(state.getBlock() instanceof dev.timorousshadow.steelfront.industry.SeaMachineBlock) || !state.getValue(dev.timorousshadow.steelfront.industry.MachineBlock.LIT)) {
                continue;
            }
            Direction to = state.getValue(dev.timorousshadow.steelfront.industry.MachineBlock.FACING);
            Vec3 way = Vec3.atLowerCornerOf(to.getNormal()), off = at.subtract(Vec3.atCenterOf(fan));
            double along = off.dot(way), side = off.subtract(way.scale(along)).length();
            if (side > 2.2 || along < -3 || along > open(level, fan, to) + 0.5) {
                continue;
            }
            double edge = Mth.clamp((2.2 - side) / 0.8, 0, 1);
            sum = sum.add(way.scale(FAN * edge * (along < 0 ? 0.4 * (1 + along / 3) : 1 - along / (REACH + 4))));
        }
        return sum;
    }

    public static Vec3 at(Level level, Vec3 at) {
        BlockPos p = BlockPos.containing(at);
        return !level.isLoaded(p) || !wet(level, p) ? Vec3.ZERO : natural(level, p).add(made(level, at));
    }

    public static void carry(Entity e, double drag) {
        Vec3 flow = at(e.level(), e.position().add(0, 0.1, 0));
        if (flow.lengthSqr() > 1.0E-7) {
            e.setDeltaMovement(e.getDeltaMovement().add(flow.scale(drag * (e.onGround() ? 0.4 : 1))));
        }
    }

    public static void items(Level level, Player near) {
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, near.getBoundingBox().inflate(24), Entity::isInWater)) {
            BlockPos p = BlockPos.containing(item.getX(), item.getY() + 0.1, item.getZ());
            FluidState water = level.getFluidState(p);
            if (!water.is(FluidTags.WATER) || !water.isSource()) {
                continue;
            }
            Vec3 flow = at(level, item.position().add(0, 0.1, 0)), v = item.getDeltaMovement();
            if (flow.lengthSqr() > 1.0E-7) {
                item.setDeltaMovement(v.add((flow.x - v.x) * 0.1, 0, (flow.z - v.z) * 0.1));
            }
        }
    }

    @SubscribeEvent
    public static void mobs(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level() instanceof ServerLevel && e.isInWater() && !(e instanceof Player) && !(e instanceof WaterAnimal) && !e.isPassenger()) {
            carry(e, 0.2);
        }
    }

    @SubscribeEvent
    public static void floating(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player.level() instanceof ServerLevel level && event.player.tickCount % 2 == 0) {
            items(level, event.player);
        }
    }
}
