package dev.timorousshadow.steelfront.tech;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.TechPackets;
import dev.timorousshadow.steelfront.nuclear.Radiation;
import dev.timorousshadow.steelfront.nuclear.ReactorEntity;
import dev.timorousshadow.steelfront.world.Build;
import dev.timorousshadow.steelfront.world.SafeZone;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fluids.capability.templates.FluidTank;

public final class Computing {
    private static final int MOST = 60;

    private Computing() {
    }

    private static boolean linked(ComputerEntity be, BlockEntity other) {
        return false;
    }

    private static <T extends BlockEntity> List<T> near(ComputerEntity be, Stream<T> all) {
        return null;
    }

    public static List<MachineEntity> machines(ComputerEntity be) {
        return null;
    }

    public static List<ReactorEntity> reactors(ComputerEntity be) {
        return null;
    }

    public static boolean switchable(MachineEntity m) {
        return false;
    }

    private static int[] add(int[] list, int value) {
        return null;
    }

    public static void tick(Level level, BlockPos pos, ComputerEntity be) {
    }

    public static void update(ServerLevel level, BlockPos pos, ComputerEntity be) {
    }

    private static boolean mayUse(ServerPlayer player, BlockPos pos) {
        return false;
    }

    private static boolean here(ServerPlayer player, BlockPos pos) {
        return false;
    }

    public static void write(ServerPlayer player, TechPackets.Write packet) {
    }

    public static void order(ServerPlayer player, TechPackets.Order o) {
    }

    private static void act(ComputerEntity be, TechPackets.Order o) {
    }

    public static CompoundTag view(ComputerEntity be, boolean allowed) {
        return null;
    }
}
