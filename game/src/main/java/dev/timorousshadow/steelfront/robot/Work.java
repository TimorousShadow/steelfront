package dev.timorousshadow.steelfront.robot;

import dev.timorousshadow.steelfront.economy.Bourse;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.medical.Medical;
import dev.timorousshadow.steelfront.net.MarkPackets;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.nuclear.Fallout;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import dev.timorousshadow.steelfront.world.SafeZone;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

public final class Work {
    private static final Map<UUID, Map<UUID, Long>> TOLD = new HashMap<>();

    private Work() {
    }

    public static boolean may(RobotEntity r, BlockPos pos) {
        return false;
    }

    public static void step(RobotEntity r) {
    }

    static double pace(RobotEntity r) {
        return 0;
    }

    static List<Animal> animals(RobotEntity r) {
        return null;
    }

    static void shear(RobotEntity r, Sheep sheep) {
    }

    static String doing(Trade t) {
        return null;
    }

    static String idle(RobotEntity r, Trade t) {
        return null;
    }

    static int free(RobotEntity r) {
        return 0;
    }

    private static boolean has(RobotEntity r, net.minecraft.world.item.Item item) {
        return false;
    }

    static void keep(RobotEntity r, ItemStack stack) {
    }

    private static AABB area(RobotEntity r, int more) {
        return null;
    }

    public static List<Container> chests(RobotEntity r) {
        return null;
    }

    static ItemStack put(RobotEntity r, List<Container> chests, ItemStack stack, boolean sort) {
        return null;
    }

    static boolean store(RobotEntity r) {
        return false;
    }

    static BlockPos look(RobotEntity r, int down, int up, java.util.function.Predicate<BlockPos> good) {
        return null;
    }

    private static int seed(RobotEntity r) {
        return 0;
    }

    private static boolean shore(ServerLevel level, BlockPos p) {
        return false;
    }

    private static int hunger(MachineEntity m) {
        return 0;
    }

    private static BlockPos furnace(RobotEntity r) {
        return null;
    }

    private static boolean smelts(ServerLevel level, AbstractFurnaceBlockEntity f, ItemStack s) {
        return false;
    }

    private static boolean tend(RobotEntity r, AbstractFurnaceBlockEntity f, List<Container> chests, boolean test) {
        return false;
    }

    public static boolean ore(BlockState s) {
        return false;
    }

    public static BlockPos find(RobotEntity r, Trade t) {
        return null;
    }

    private static boolean tree(ServerLevel level, BlockPos p) {
        return false;
    }

    private static boolean dark(RobotEntity r, ServerLevel level, BlockPos p) {
        return false;
    }

    private static boolean hole(RobotEntity r, ServerLevel level, BlockPos p) {
        return false;
    }

    private static boolean ill(ServerPlayer p) {
        return false;
    }

    private static BlockPos herd(RobotEntity r, ServerLevel level) {
        return null;
    }

    static boolean ready(RobotEntity r, Animal a, List<Animal> all) {
        return false;
    }

    static int meal(RobotEntity r, Animal a) {
        return 0;
    }

    private static BlockPos machine(RobotEntity r, boolean worn) {
        return null;
    }

    public static boolean run(RobotEntity r, MachineEntity m, List<Container> chests, boolean test) {
        return false;
    }

    private static void keepIfLost(MachineEntity m, int slot, ItemStack left, RobotEntity r) {
    }

    public static boolean act(RobotEntity r, Trade t, BlockPos p) {
        return false;
    }

    private static boolean mend(ServerLevel level, BlockPos p, int amount) {
        return false;
    }

    static boolean hostile(RobotEntity r, LivingEntity e) {
        return false;
    }

    private static boolean pressed(RobotEntity r, LivingEntity e) {
        return false;
    }

    private static boolean chased(RobotEntity r, LivingEntity e) {
        return false;
    }

    public static void protect(RobotEntity r, BlockPos centre) {
    }

    private static void patrol(RobotEntity r, BlockPos centre, int reach, Faction f) {
    }

    private static boolean fresh(RobotEntity r, UUID who) {
        return false;
    }

    private static void scout(RobotEntity r) {
    }
}
