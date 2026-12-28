package dev.timorousshadow.steelfront.essentials;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.saveddata.SavedData;

public class Records extends SavedData {
    public record Place(String world, double x, double y, double z, float yaw, float pitch) {
        public static Place of(Entity e) {
            return new Place(e.level().dimension().location().toString(), e.getX(), e.getY(), e.getZ(), e.getYRot(), e.getXRot());
        }

        public ServerLevel level(MinecraftServer server) {
        return null;
    }

        CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putString("World", world);
            tag.putDouble("X", x);
            tag.putDouble("Y", y);
            tag.putDouble("Z", z);
            tag.putFloat("Yaw", yaw);
            tag.putFloat("Pitch", pitch);
            return tag;
        }

        static Place load(CompoundTag tag) {
            return new Place(tag.getString("World"), tag.getDouble("X"), tag.getDouble("Y"), tag.getDouble("Z"), tag.getFloat("Yaw"), tag.getFloat("Pitch"));
        }
    }

    public static class Person {
        public String name = "";
        public long seen, muted;
        public final Map<String, Place> homes = new TreeMap<>();
        public final Map<String, Long> kits = new HashMap<>();
        public final List<String> warnings = new ArrayList<>();
        public Place back;
    }

    public final Map<UUID, Person> people = new HashMap<>();
    public final Map<String, Place> warps = new TreeMap<>();
    public final List<String> reports = new ArrayList<>();
    public final List<String> log = new ArrayList<>();
    public final List<String> plans = new ArrayList<>();
    public final Map<String, Long> boosts = new HashMap<>();
    public Place spawn;

    public static Records of(MinecraftServer server) {
        return null;
    }

    public Person person(UUID id) {
        return null;
    }

    private static ListTag strings(List<String> list) {
        return null;
    }

    private static CompoundTag places(Map<String, Place> map) {
        return null;
    }

    private static void places(CompoundTag from, Map<String, Place> to) {
    }

    public static Records load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }
}
