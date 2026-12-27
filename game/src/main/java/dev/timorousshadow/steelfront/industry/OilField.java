package dev.timorousshadow.steelfront.industry;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

public class OilField extends SavedData {
    private static final int CELL = 6;
    private final Map<Long, Long> taken = new HashMap<>();

    public static OilField of(ServerLevel level) {
        return null;
    }

    private static OilField load(CompoundTag tag) {
        OilField field = new OilField();
        tag.getAllKeys().forEach(key -> field.taken.put(Long.parseLong(key), tag.getLong(key)));
        return field;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        taken.forEach((chunk, amount) -> tag.putLong(Long.toString(chunk), amount));
        return tag;
    }

    public static float richness(long seed, ChunkPos chunk) {
        return 0;
    }

    public float yield(ServerLevel level, BlockPos pos) {
        return 0;
    }

    public void take(BlockPos pos, int amount) {
    }
}
