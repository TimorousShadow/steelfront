package dev.timorousshadow.steelfront.robot;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.net.DeskPackets;
import dev.timorousshadow.steelfront.net.Net;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

public class Fleet extends SavedData {
    private final Map<UUID, Spot> spots = new HashMap<>();

    public record Spot(String name, int trade, int level, int x, int y, int z, String world, int power, String status, long at) {
    }

    public static Fleet of(MinecraftServer server) {
        return null;
    }

    public static Fleet load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    static void note(RobotEntity r) {
    }

    static void drop(RobotEntity r) {
    }

    public static JsonObject list(ServerPlayer player) {
        return null;
    }

    public static JsonObject list(ServerPlayer player, Faction mine) {
        return null;
    }

    static void send(ServerPlayer player) {
    }
}
