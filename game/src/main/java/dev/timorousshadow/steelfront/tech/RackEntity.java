package dev.timorousshadow.steelfront.tech;

import dev.timorousshadow.steelfront.industry.Industry;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class RackEntity extends BlockEntity {
    public enum Kind { MACHINE, POWER, ACCESS, SECURITY }

    public record Entry(long when, Kind kind, String text) {
    }

    public static final int KEEP = 160;
    public static final Set<RackEntity> LIVE = Collections.newSetFromMap(new WeakHashMap<>());
    public final ArrayDeque<Entry> log = new ArrayDeque<>();
    public final Map<BlockPos, Integer> states = new HashMap<>();
    public final Map<BlockPos, Long> told = new HashMap<>();
    public final Map<String, Long> visitors = new HashMap<>();
    public int ticks, charge = -1;
    public boolean hot;

    public RackEntity(BlockPos pos, BlockState state) {
        super(Industry.RACK.get(), pos, state);
    }

    public void add(Kind kind, String text) {
        log.addFirst(new Entry(System.currentTimeMillis(), kind, text));
        while (log.size() > KEEP) {
            log.removeLast();
        }
        setChanged();
    }

    public ListTag entries() {
        ListTag list = new ListTag();
        for (Entry e : log) {
            CompoundTag t = new CompoundTag();
            t.putLong("When", e.when);
            t.putInt("Kind", e.kind.ordinal());
            t.putString("Text", e.text);
            list.add(t);
        }
        return list;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.put("Log", entries());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        log.clear();
        for (Tag each : tag.getList("Log", Tag.TAG_COMPOUND)) {
            CompoundTag t = (CompoundTag) each;
            if (log.size() < KEEP) {
                log.addLast(new Entry(t.getLong("When"), Kind.values()[Math.floorMod(t.getInt("Kind"), Kind.values().length)], t.getString("Text")));
            }
        }
    }
}
