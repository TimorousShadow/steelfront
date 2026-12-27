package dev.timorousshadow.steelfront.launch;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.net.FxPacket;
import dev.timorousshadow.steelfront.nuclear.Strikes;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class AirDefense {
    public static final int RANGE = 160, GRACE = 6, PAUSE = 3, LOW = 12;

    private static final class Shot {
        ServerLevel level;
        MachineEntity from;
        MissileEntity body;
        Vec3 start, bend, last;
        Supplier<Vec3> to;
        int delay, waited, age, time, tube;
        boolean hit;
        Runnable boom;
    }

    private static final List<Shot> SHOTS = new ArrayList<>();

    private AirDefense() {
    }

    public static boolean foreign(Faction owner, Faction pilot, int planes) {
        return false;
    }

    private static ServerPlayer pilot(VehicleEntity v) {
        return null;
    }

    private static boolean wanted(ServerLevel level, Factions factions, Faction owner, int planes, VehicleEntity v, Vec3 at) {
        return false;
    }

    public static void watch(ServerLevel level, MachineEntity m) {
    }

    public static void follow(ServerLevel level, MachineEntity m) {
    }

    public static double odds(double distance) {
        return 0;
    }

    private static void tell(VehicleEntity v, Component text, float pitch) {
    }

    public static void fire(ServerLevel level, BlockPos from, VehicleEntity to, boolean hit) {
    }

    public static void fire(ServerLevel level, MachineEntity from, Supplier<Vec3> to, boolean hit, int delay, Runnable boom) {
    }

    private static Vec3 way(double yaw, double pitch) {
        return null;
    }

    private static void leave(Shot s, Vec3 aim) {
    }

    private static boolean step(Shot s) {
        return false;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    @SubscribeEvent
    public static void stop(net.minecraftforge.event.server.ServerStoppedEvent event) {
    }
}
