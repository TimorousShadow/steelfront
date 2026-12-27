package dev.timorousshadow.steelfront.panel;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.ballistics.RoundEntity;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.industry.OilField;
import dev.timorousshadow.steelfront.net.DevPackets;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.nuclear.Fallout;
import dev.timorousshadow.steelfront.nuclear.ReactorEntity;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class DevServer {
    public static final int REACH = 5;
    private static final Set<UUID> WATCHING = new HashSet<>();

    private DevServer() {
    }

    public static boolean allowed(ServerPlayer player) {
        return false;
    }

    public static void order(ServerPlayer player, DevPackets.Order order) {
    }

    private static List<MachineEntity> near(ServerLevel level, ChunkPos at, int reach) {
        return null;
    }

    private static void send(ServerPlayer player) {
    }

    private static List<String> look(ServerPlayer player, ServerLevel level) {
        return null;
    }

    public static void trace(RoundEntity shot, Vec3 from, Vec3 to, float blast, String label) {
    }

    public static void blast(Level level, Vec3 at, float radius) {
    }

    private static void tell(Level level, DevPackets.Trace trace, Vec3 at) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
    }

    @SubscribeEvent
    public static void leave(PlayerEvent.PlayerLoggedOutEvent event) {
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent event) {
    }
}
