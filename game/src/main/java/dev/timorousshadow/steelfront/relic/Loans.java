package dev.timorousshadow.steelfront.relic;

import dev.timorousshadow.steelfront.panel.DevOps;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

public class Loans extends SavedData {
    public record Loan(String name, Map<String, Long> items) {
    }

    public final Map<UUID, Loan> all = new HashMap<>();
    public final Map<UUID, java.util.Set<String>> owned = new HashMap<>();

    public static Loans of(MinecraftServer server) {
        return null;
    }

    public static Loans load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public void own(ServerPlayer p, String id) {
    }

    public void lend(ServerPlayer to, String id, int minutes) {
    }

    public int take(String name, String id) {
        return 0;
    }

    public int disown(UUID who, String id) {
        return 0;
    }

    private static boolean live(long until) {
        return false;
    }

    public static boolean may(ServerPlayer p, String id) {
        return false;
    }

    public static boolean any(ServerPlayer p) {
        return false;
    }

    public void tidy() {
    }
}
