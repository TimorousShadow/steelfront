package dev.timorousshadow.steelfront.nuclear;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.net.FxPacket;
import dev.timorousshadow.steelfront.vehicle.Blast;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Nuke {
    private static final List<Nuke> ACTIVE = new ArrayList<>();
    private static final int QUIET = 2 | 16 | 32;
    private static final double SPEED = 3.2;
    private final ServerLevel level;
    private final Vec3 at;
    private final float yield;
    private final LivingEntity owner;
    private Crater crater;
    private final java.util.ArrayDeque<int[]> rings = new java.util.ArrayDeque<>();
    private int[] ring;
    private int next;
    private long slowest;
    private int age;

    private Nuke(ServerLevel level, Vec3 at, float yield, LivingEntity owner) {
        this.level = level;
        this.at = at;
        this.yield = yield * 125;
        this.owner = owner;
    }

    public static void start(ServerLevel level, Vec3 at, float yield, LivingEntity owner) {
    }

    public static void tick(ServerLevel level) {
    }

    public static void clear() {
    }

    public static double overpressure(double distance, double yield) {
        return 0;
    }

    public static double heat(double distance, double yield) {
        return 0;
    }

    private double reach() {
        return 0;
    }

    private boolean step() {
        return false;
    }

    private void flash() {
    }

    private void pulse() {
    }

    private boolean digs() {
        return false;
    }

    private void wave(double from, double to) {
    }

    private void sweep() {
    }

    private boolean ready(int x, int z) {
        return false;
    }

    private void column(BlockPos.MutableBlockPos pos, int x, int z, double d) {
    }

    private void scorch(BlockPos pos, BlockState state, double d) {
    }
}
