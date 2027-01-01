package dev.timorousshadow.steelfront.tech;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.NoticePacket;
import dev.timorousshadow.steelfront.net.TechPackets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

public class Cyber extends SavedData {
    public static final int LENGTH = 4, SYMBOLS = 6;
    public static final long RETRY = 15 * 60_000L, SHIELD = 30 * 60_000L;
    public static final int HALT = 3 * 60 * 20, DARK = 60 * 20;

    public static class Session {
        public UUID from, target;
        public BlockPos desk;
        public Level level;
        public int[] code;
        public int tries, wall;
        public long until;
        public boolean warned, open, drive;
        public final List<int[]> guesses = new ArrayList<>();
    }

    public static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private final Map<String, Long> waits = new HashMap<>();

    public static Cyber of(MinecraftServer server) {
        return null;
    }

    public static Cyber load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    private long left(String key) {
        return 0;
    }

    public void hold(String key, long time) {
    }

    public static List<RackEntity> racks(MinecraftServer server, Faction f) {
        return null;
    }

    public static void note(MinecraftServer server, Faction f, RackEntity.Kind kind, String text) {
    }

    public static void visit(ServerPlayer player, BlockPos at, String text, boolean often) {
    }

    private static String name(MachineEntity m) {
        return null;
    }

    public static void tick(Level level, BlockPos pos, RackEntity rack) {
    }

    private static List<ServerPlayer> online(MinecraftServer server, Faction f) {
        return null;
    }

    private static void warn(MinecraftServer server, Faction f, String title, String text) {
    }

    public static String refuse(ServerPlayer player, Faction mine, Faction target) {
        return null;
    }

    private static void fail(MinecraftServer server, UUID who, Session s, String why) {
    }

    public static void sweep(MinecraftServer server) {
    }

    private static String start(ServerPlayer player, BlockPos desk, Faction mine, Faction target) {
        return null;
    }

    static void boost(Session s) {
    }

    public static int[] marks(int[] code, int[] guess) {
        return null;
    }

    private static String guess(ServerPlayer player, int packed) {
        return null;
    }

    private static String span(int ticks) {
        return null;
    }

    private static String payload(ServerPlayer player, int which, CompoundTag out) {
        return null;
    }

    private static void purge(ServerPlayer player, Faction land, RackEntity rack) {
    }

    public static void order(ServerPlayer player, TechPackets.Hack o) {
    }
}
