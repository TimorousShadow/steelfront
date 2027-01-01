package dev.timorousshadow.steelfront.faction;

import dev.timorousshadow.steelfront.faction.Faction.Relation;
import dev.timorousshadow.steelfront.faction.Faction.Role;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

public class Factions extends SavedData {
    private static final int[] COLOURS = {0xF0563C, 0x4F8FE8, 0x3CC47C, 0xE8B23C, 0xA06CF0, 0x2FB8B0, 0xE070A8, 0xB0C04A, 0xE88848, 0x7C90A8};
    public final Map<UUID, Faction> all = new LinkedHashMap<>();
    private final Map<String, Map<Long, UUID>> claims = new HashMap<>();

    public static Factions of(MinecraftServer server) {
        return null;
    }

    public static Factions load(CompoundTag tag) {
        Factions factions = new Factions();
        for (Tag each : tag.getList("Factions", Tag.TAG_COMPOUND)) {
            Faction f = Faction.load((CompoundTag) each);
            factions.all.put(f.id, f);
        }
        for (Tag each : tag.getList("Claims", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) each;
            for (long chunk : c.getLongArray("Chunks")) {
                factions.world(c.getString("World")).put(chunk, c.getUUID("Owner"));
            }
        }
        return factions;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        all.values().forEach(f -> list.add(f.save()));
        tag.put("Factions", list);
        ListTag land = new ListTag();
        claims.forEach((world, chunks) -> all.keySet().forEach(owner -> {
            long[] own = chunks.entrySet().stream().filter(e -> e.getValue().equals(owner)).mapToLong(Map.Entry::getKey).toArray();
            if (own.length > 0) {
                CompoundTag c = new CompoundTag();
                c.putString("World", world);
                c.putUUID("Owner", owner);
                c.putLongArray("Chunks", own);
                land.add(c);
            }
        }));
        tag.put("Claims", land);
        return tag;
    }

    Map<Long, UUID> world(String id) {
        return claims.computeIfAbsent(id, key -> new HashMap<>());
    }

    public static String world(Level level) {
        return level.dimension().location().toString();
    }

    public Faction by(UUID player) {
        return all.values().stream().filter(f -> f.members.containsKey(player)).findFirst().orElse(null);
    }

    public Faction named(String text) {
        return all.values().stream().filter(f -> f.name.equalsIgnoreCase(text) || f.tag.equalsIgnoreCase(text)).findFirst().orElse(null);
    }

    public Faction at(Level level, BlockPos pos) {
        return at(level, new ChunkPos(pos));
    }

    public Faction at(Level level, ChunkPos chunk) {
        UUID owner = world(world(level)).get(chunk.toLong());
        return owner == null ? null : all.get(owner);
    }

    public long land(Faction f) {
        return claims.values().stream().flatMap(m -> m.values().stream()).filter(f.id::equals).count();
    }

    public record Spot(String world, int x, int z) {
    }

    public Spot heart(Faction f) {
        if (f.home != null && f.id.equals(world(f.homeWorld).get(new ChunkPos(f.home).toLong()))) {
            return new Spot(f.homeWorld, f.home.getX(), f.home.getZ());
        }
        for (Map.Entry<String, Map<Long, UUID>> each : claims.entrySet()) {
            for (Map.Entry<Long, UUID> chunk : each.getValue().entrySet()) {
                if (chunk.getValue().equals(f.id)) {
                    ChunkPos at = new ChunkPos(chunk.getKey());
                    return new Spot(each.getKey(), at.getMiddleBlockX(), at.getMiddleBlockZ());
                }
            }
        }
        return null;
    }

    public Faction create(String name, String tag, UUID leader, String leaderName) {
        return null;
    }

    public void disband(Faction f) {
    }

    public String claim(Faction f, Level level, ChunkPos chunk) {
        return null;
    }

    public UUID holder(String at) {
        String[] p = at.split(" ");
        return world(p[0]).get(ChunkPos.asLong(Integer.parseInt(p[1]), Integer.parseInt(p[2])));
    }

    public String give(Faction f, Level level, ChunkPos chunk) {
        if (dev.timorousshadow.steelfront.world.SafeZone.guards(level, chunk.x, chunk.z)) {
            return "Land in the safe zone can't be claimed";
        }
        if (dev.timorousshadow.steelfront.god.God.lies(level, chunk.x, chunk.z)) {
            return "Nobody can claim land around the signal right now";
        }
        if (dev.timorousshadow.steelfront.world.Events.near(level, chunk.x, chunk.z)) {
            return "Land around an outpost can't be claimed";
        }
        Faction owner = at(level, chunk);
        if (owner != null) {
            return owner == f ? f.name + " already owns this chunk" : owner.name + " owns this chunk. Unclaim it first";
        }
        world(world(level)).put(chunk.toLong(), f.id);
        setDirty();
        return null;
    }

    public long release(Faction f) {
        long n = land(f);
        claims.values().forEach(m -> m.values().removeIf(f.id::equals));
        setDirty();
        return n;
    }

    public boolean unclaim(Faction f, Level level, ChunkPos chunk) {
        return false;
    }

    public static Relation relation(Faction a, Faction b) {
        if (a == null || b == null) {
            return Relation.NEUTRAL;
        }
        if (a == b) {
            return Relation.OWN;
        }
        Relation mine = a.stance.getOrDefault(b.id, Relation.NEUTRAL);
        Relation theirs = b.stance.getOrDefault(a.id, Relation.NEUTRAL);
        return mine == Relation.ENEMY || theirs == Relation.ENEMY ? Relation.ENEMY : mine == Relation.ALLY && theirs == Relation.ALLY ? Relation.ALLY : Relation.NEUTRAL;
    }

    public boolean mayBuild(UUID player, Level level, BlockPos pos) {
        return false;
    }
}
