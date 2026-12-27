package dev.timorousshadow.steelfront.launch;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.industry.Links;
import dev.timorousshadow.steelfront.launch.LaunchEntity.Step;
import dev.timorousshadow.steelfront.net.FxPacket;
import dev.timorousshadow.steelfront.net.LaunchPackets;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.nuclear.Strikes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

public final class LaunchControl {
    private static final int LIFT = 200, PUMP = 100, START = 60_000, HEIGHT = 6;

    private LaunchControl() {
    }

    public static LaunchEntity site(ServerLevel level, BlockPos desk) {
        return null;
    }

    public static int plates(ServerLevel level, BlockPos ramp) {
        return 0;
    }

    public static boolean clear(ServerLevel level, LaunchEntity ramp) {
        return false;
    }

    private static List<LaunchPackets.Check> checks(ServerLevel level, LaunchEntity ramp) {
        return null;
    }

    private static String barred(ServerPlayer player, BlockPos desk, LaunchEntity ramp) {
        return null;
    }

    public static void show(ServerPlayer player, BlockPos desk, boolean open, String note) {
    }

    public static void order(ServerPlayer player, LaunchPackets.Order order) {
    }

    public static String raise(ServerLevel level, LaunchEntity ramp) {
        return null;
    }

    private static String launch(ServerPlayer player, LaunchEntity ramp, LaunchPackets.Order order) {
        return null;
    }

    public static boolean lands(net.minecraft.server.MinecraftServer server, Faction target, int x, int z) {
        return false;
    }

    public static void begin(LaunchEntity ramp, Faction mine, Faction target) {
    }

    public static String abort(LaunchEntity ramp) {
        return null;
    }

    private static void sound(ServerLevel level, LaunchEntity ramp, String id, float volume, float pitch) {
    }

    private static boolean pay(LaunchEntity ramp, int cost) {
        return false;
    }

    public static void tick(ServerLevel level, LaunchEntity ramp) {
    }

    private static void lift(ServerLevel level, LaunchEntity ramp) {
    }
}
