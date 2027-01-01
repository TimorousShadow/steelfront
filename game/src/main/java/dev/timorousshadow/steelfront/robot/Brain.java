package dev.timorousshadow.steelfront.robot;

import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IGun;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.registries.ForgeRegistries;

public final class Brain {
    private static final int GIVE_UP = 9, AVOID = 3600, TEAM = 64, LOAD = 32;

    private Brain() {
    }

    static boolean avoided(RobotEntity r, BlockPos at) {
        return false;
    }

    static void avoid(RobotEntity r, BlockPos at) {
    }

    static void fresh(RobotEntity r) {
    }

    static boolean go(RobotEntity r, BlockPos to, double near, boolean flat) {
        return false;
    }

    static List<RobotEntity> team(RobotEntity r, Trade t) {
        return null;
    }

    static boolean wants(RobotEntity r, ItemStack s) {
        return false;
    }

    private static List<ItemStack> guns(RobotEntity r) {
        return null;
    }

    static boolean spare(RobotEntity r, ItemStack s, Set<Item> kept) {
        return false;
    }

    private static ItemStack loot(RobotEntity r) {
        return null;
    }

    private static int supplies(RobotEntity r) {
        return 0;
    }

    static boolean room(Container c, ItemStack s) {
        return false;
    }

    private static BlockPos at(Container c) {
        return null;
    }

    private static List<MachineEntity> machines(RobotEntity r) {
        return null;
    }

    static Container shelf(RobotEntity r, ItemStack s) {
        return null;
    }

    private static boolean deposit(RobotEntity r) {
        return false;
    }

    private static int find(RobotEntity r, Container c) {
        return 0;
    }

    static boolean restock(RobotEntity r) {
        return false;
    }

    private static boolean needs(RobotEntity o, ItemStack s) {
        return false;
    }

    private static boolean empty(MachineEntity m) {
        return false;
    }

    static boolean errand(RobotEntity r) {
        return false;
    }

    private static void drop(RobotEntity r) {
    }

    static boolean danger(RobotEntity r) {
        return false;
    }

    static void call(RobotEntity r, LivingEntity foe) {
    }

    private static boolean tidy(RobotEntity r) {
        return false;
    }

    private static void rest(RobotEntity r) {
    }

    static void step(RobotEntity r, Trade t) {
    }

    private static int scraps(RobotEntity r) {
        return 0;
    }

    private static boolean compost(RobotEntity r) {
        return false;
    }

    static int worth(BlockState s) {
        return 0;
    }

    static int range(RobotEntity r) {
        return 0;
    }

    private static boolean good(RobotEntity r, BlockPos p) {
        return false;
    }

    static final int NEAR = 625, FAR = 48;
    private static final net.minecraft.server.level.TicketType<net.minecraft.world.level.ChunkPos> HOLD =
        net.minecraft.server.level.TicketType.create("steelfront_robot", Comparator.comparingLong(net.minecraft.world.level.ChunkPos::toLong), 600);

    public static int[] spiral(int n) {
        return null;
    }

    static boolean away(RobotEntity r, int far) {
        return false;
    }

    public static void hold(RobotEntity r) {
    }

    public static String walk(RobotEntity r) {
        return null;
    }

    public static void recall(RobotEntity r) {
    }

    static void toward(RobotEntity r, Vec3 at, double speed) {
    }

    static BlockPos vein(RobotEntity r) {
        return null;
    }

    private static BlockPos best(RobotEntity r) {
        return null;
    }
}
