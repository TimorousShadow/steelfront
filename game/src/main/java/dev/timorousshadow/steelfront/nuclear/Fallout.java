package dev.timorousshadow.steelfront.nuclear;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

public class Fallout extends SavedData {
    public record Zone(double x, double z, double radius, double strength, long start, double y, long end) {
        double now(long time) {
            return end == 0 ? strength * decay(time - start) : time >= end ? 0 : strength * Math.min(1, 4.0 * (end - time) / Math.max(1, end - start));
        }

        double drift(long time) {
            return end == 0 ? Math.min(40, (time - start) / 60.0) * 0.6 : 0;
        }
    }

    private final List<Zone> zones = new ArrayList<>();

    public static Fallout of(ServerLevel level) {
        return null;
    }

    public static Fallout load(CompoundTag tag) {
        Fallout fallout = new Fallout();
        for (Tag each : tag.getList("Zones", Tag.TAG_COMPOUND)) {
            CompoundTag z = (CompoundTag) each;
            fallout.zones.add(new Zone(z.getDouble("X"), z.getDouble("Z"), z.getDouble("R"), z.getDouble("S"), z.getLong("T"), z.getDouble("Y"), z.getLong("E")));
        }
        return fallout;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Zone zone : zones) {
            CompoundTag z = new CompoundTag();
            z.putDouble("X", zone.x);
            z.putDouble("Z", zone.z);
            z.putDouble("R", zone.radius);
            z.putDouble("S", zone.strength);
            z.putLong("T", zone.start);
            z.putDouble("Y", zone.y);
            z.putLong("E", zone.end);
            list.add(z);
        }
        tag.put("Zones", list);
        return tag;
    }

    public void add(double x, double z, double radius, double strength, long now) {
    }

    public void place(net.minecraft.world.phys.Vec3 at, double radius, double strength, long now, long ticks) {
        zones.add(new Zone(at.x, at.z, radius, strength, now, at.y, now + ticks));
        setDirty();
    }

    public boolean scrub(double x, double z, double range, double part, long now) {
        boolean any = false;
        for (int i = 0; i < zones.size(); i++) {
            Zone o = zones.get(i);
            if (o.end == 0 && Math.hypot(o.x + o.drift(now) - x, o.z - z) < range + o.radius * 0.5) {
                zones.set(i, new Zone(o.x, o.z, o.radius, o.strength * (1 - part), o.start, o.y, 0));
                any = true;
            }
        }
        if (any) {
            setDirty();
        }
        return any;
    }

    public int lift() {
        int before = zones.size();
        zones.removeIf(z -> z.end != 0);
        setDirty();
        return before - zones.size();
    }

    public void clear() {
        zones.clear();
        setDirty();
    }

    public List<dev.timorousshadow.steelfront.net.DevPackets.Zone> now(long time) {
        return null;
    }

    public static double decay(long ticks) {
        return 0;
    }

    public double rate(Level level, BlockPos pos, long now) {
        return 0;
    }

    public static int cover(Level level, BlockPos pos) {
        int solid = 0;
        BlockPos.MutableBlockPos p = pos.mutable().move(0, 2, 0);
        int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ());
        while (p.getY() < top && solid < 10) {
            if (level.getBlockState(p).isSolidRender(level, p)) {
                solid++;
            }
            p.move(0, 1, 0);
        }
        return solid;
    }
}
