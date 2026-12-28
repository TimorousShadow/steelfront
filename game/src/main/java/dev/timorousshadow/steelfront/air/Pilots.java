package dev.timorousshadow.steelfront.air;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Pilots extends SavedData {
    public static final Set<String> BIG = Set.of("cargo_plane", "rescue_helicopter");
    public static final int HIGH = 18, WIDE = 9, MOST = 24;

    public static class Course {
        public String world = "";
        public final List<Long> gates = new ArrayList<>();
        public final Map<String, Integer> best = new HashMap<>();
    }

    private static class Flying {
        double far;
        boolean high;
        Vec3 last;
        UUID course;
        int next, began;
    }

    public final Set<UUID> licensed = new HashSet<>();
    public final Map<UUID, Course> courses = new HashMap<>();
    private final Map<UUID, Flying> now = new HashMap<>();

    public static Pilots of(MinecraftServer server) {
        return null;
    }

    private static Pilots load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public boolean may(ServerPlayer p, VehicleEntity v) {
        return false;
    }

    public void gate(ServerPlayer p, BlockPos pos) {
    }

    public void lift(ServerLevel level, BlockPos pos) {
    }

    static Vec3 ring(long gate) {
        return null;
    }

    public void step(ServerPlayer p) {
    }

    private void exam(ServerPlayer p, VehicleEntity v, Flying f) {
    }

    private void race(ServerPlayer p, Flying f, Vec3 from, Vec3 to) {
    }

    static boolean through(Vec3 ring, Vec3 from, Vec3 to) {
        return false;
    }

    private static void draw(ServerPlayer p, Vec3 ring, boolean first) {
    }

    static String time(int ticks) {
        return null;
    }

    public static MachineEntity.Status tower(ServerLevel level, MachineEntity m) {
        return null;
    }

    public static ItemStack picture(ServerLevel level, BlockPos mid) {
        return null;
    }

    public static boolean use(ServerPlayer p, String id, ItemStack stack) {
        return false;
    }

    public static ItemStack report(VehicleEntity v, String why) {
        return null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }

    private static void tell(ServerPlayer p, String text) {
    }
}
