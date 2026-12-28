package dev.timorousshadow.steelfront.vehicle;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

public record Track(BlockPos at, Direction in, Direction out, double along) {
    private static final Map<RailShape, Direction[]> ENDS = Map.of(
        RailShape.NORTH_SOUTH, new Direction[]{Direction.NORTH, Direction.SOUTH}, RailShape.EAST_WEST, new Direction[]{Direction.EAST, Direction.WEST},
        RailShape.ASCENDING_EAST, new Direction[]{Direction.EAST, Direction.WEST}, RailShape.ASCENDING_WEST, new Direction[]{Direction.WEST, Direction.EAST},
        RailShape.ASCENDING_NORTH, new Direction[]{Direction.NORTH, Direction.SOUTH}, RailShape.ASCENDING_SOUTH, new Direction[]{Direction.SOUTH, Direction.NORTH},
        RailShape.SOUTH_EAST, new Direction[]{Direction.SOUTH, Direction.EAST}, RailShape.SOUTH_WEST, new Direction[]{Direction.SOUTH, Direction.WEST},
        RailShape.NORTH_WEST, new Direction[]{Direction.NORTH, Direction.WEST}, RailShape.NORTH_EAST, new Direction[]{Direction.NORTH, Direction.EAST});

    private static RailShape shape(Level level, BlockPos at) {
        BlockState s = level.isLoaded(at) ? level.getBlockState(at) : null;
        return s != null && s.getBlock() instanceof BaseRailBlock rail ? rail.getRailDirection(s, level, at, null) : null;
    }

    private static double rise(RailShape shape, Direction side) {
        return shape.isAscending() && ENDS.get(shape)[0] == side ? 1 : 0;
    }

    private static Vec3 edge(BlockPos at, RailShape shape, Direction side) {
        return new Vec3(at.getX() + 0.5 + side.getStepX() * 0.5, at.getY() + 0.07 + rise(shape, side), at.getZ() + 0.5 + side.getStepZ() * 0.5);
    }

    public static Track near(Level level, Vec3 pos, float yaw) {
        BlockPos mid = BlockPos.containing(pos.x, pos.y + 0.3, pos.z);
        for (BlockPos at : new BlockPos[]{mid, mid.below(), mid.above()}) {
            RailShape shape = shape(level, at);
            if (shape == null) {
                continue;
            }
            Direction[] ends = ENDS.get(shape);
            Vec3 a = edge(at, shape, ends[0]);
            Vec3 b = edge(at, shape, ends[1]);
            double r = Math.toRadians(yaw);
            boolean ahead = (b.x - a.x) * -Math.sin(r) + (b.z - a.z) * Math.cos(r) >= 0;
            Vec3 from = ahead ? a : b;
            Vec3 way = (ahead ? b : a).subtract(from);
            double t = Mth.clamp(pos.subtract(from).dot(way) / way.lengthSqr(), 0, 1);
            return new Track(at, ahead ? ends[0] : ends[1], ahead ? ends[1] : ends[0], t * way.length());
        }
        return null;
    }

    public Vec3 spot(Level level) {
        RailShape shape = shape(level, at);
        if (shape == null) {
            return Vec3.atBottomCenterOf(at);
        }
        Vec3 a = edge(at, shape, in);
        Vec3 way = edge(at, shape, out).subtract(a);
        return a.add(way.scale(Mth.clamp(along / way.length(), 0, 1)));
    }

    public Track turned(Level level) {
        RailShape shape = shape(level, at);
        double size = shape == null ? 1 : edge(at, shape, in).distanceTo(edge(at, shape, out));
        return new Track(at, out, in, size - along);
    }

    public Track walk(Level level, double far) {
        if (far < 0) {
            Track back = turned(level).walk(level, -far);
            return back == null ? null : back.turned(level);
        }
        Track now = this;
        double left = far;
        for (int i = 0; i < 400; i++) {
            RailShape shape = shape(level, now.at);
            if (shape == null || now.in == now.out) {
                return null;
            }
            Direction[] ends = ENDS.get(shape);
            if (!(ends[0] == now.in && ends[1] == now.out || ends[0] == now.out && ends[1] == now.in)) {
                Direction exit = ends[0] == now.in ? ends[1] : ends[1] == now.in ? ends[0] : null;
                if (exit == null) {
                    return null;
                }
                now = new Track(now.at, now.in, exit, now.along);
            }
            double size = edge(now.at, shape, now.in).distanceTo(edge(now.at, shape, now.out));
            if (now.along + left <= size) {
                return new Track(now.at, now.in, now.out, now.along + left);
            }
            left -= size - now.along;
            BlockPos next = now.at.relative(now.out).above((int) rise(shape, now.out));
            Direction entry = now.out.getOpposite();
            Track found = null;
            for (BlockPos p : new BlockPos[]{next, next.below()}) {
                RailShape s = shape(level, p);
                if (s == null || p != next && rise(s, entry) == 0) {
                    continue;
                }
                Direction[] e = ENDS.get(s);
                if (e[0] == entry || e[1] == entry) {
                    found = new Track(p, entry, e[0] == entry ? e[1] : e[0], 0);
                    break;
                }
            }
            if (found == null) {
                return null;
            }
            now = found;
        }
        return null;
    }
}
