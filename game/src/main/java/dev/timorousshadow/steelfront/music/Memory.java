package dev.timorousshadow.steelfront.music;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

public class Memory extends SavedData {
    private final Map<String, CompoundTag> all = new HashMap<>();

    static Memory of(MinecraftServer server) {
        return null;
    }

    public static Memory load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    private static String key(GlobalPos at) {
        return null;
    }

    public void keep(Music.Deck d) {
    }

    public void recall(Music.Deck d) {
    }

    List<net.minecraft.core.BlockPos> within(net.minecraft.world.level.Level level, net.minecraft.world.level.ChunkPos chunk) {
        return null;
    }

    void forget(Music.Deck d) {
    }
}
