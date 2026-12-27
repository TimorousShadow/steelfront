package dev.timorousshadow.steelfront.scout;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.economy.Bank;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.net.MarkPackets;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.nuclear.Fallout;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import dev.timorousshadow.steelfront.world.SafeZone;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class Scouting {
    public static final int RADAR = 160;
    private static final Map<UUID, Long> WARNED = new HashMap<>();

    private Scouting() {
    }

    public static boolean launch(ServerPlayer pilot) {
        return false;
    }

    public static void back(MinecraftServer server, UUID owner) {
    }

    public static void lost(DroneEntity drone, Entity by) {
    }

    private static boolean friend(Factions factions, Faction mine, UUID other) {
        return false;
    }

    private static void mark(ServerLevel level, Faction mine, ServerPlayer single, MarkPackets.Seen seen) {
    }

    public static int look(ServerLevel level, DroneEntity drone) {
        return 0;
    }

    public static int sweep(ServerLevel level, BlockPos pos) {
        return 0;
    }
}
