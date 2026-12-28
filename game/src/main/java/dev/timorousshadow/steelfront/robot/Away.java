package dev.timorousshadow.steelfront.robot;

import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.world.Blueprint;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class Away {
    public static final int MOST = 8 * 3600, GAP = 60_000;
    private static final int CROP = 1800, TREE = 1200, HERD = 300, GROWN = 1200, RATE = 12;
    private static final long BUDGET = 3_000_000;
    private static long tick, spent;

    private Away() {
    }

    public static void rest() {
    }

    public static boolean useful(Trade t) {
        return false;
    }

    public static void begin(RobotEntity r, long seconds) {
    }

    private static int powered(RobotEntity r, int wanted) {
        return 0;
    }

    private static int count(RobotEntity r, java.util.function.Predicate<BlockState> good) {
        return 0;
    }

    public static boolean step(RobotEntity r) {
        return false;
    }

    private static boolean once(RobotEntity r) {
        return false;
    }

    private static boolean ripen(RobotEntity r) {
        return false;
    }

    private static void herd(RobotEntity r, ServerLevel level, int time) {
    }

    private static int stock(List<Container> chests, Item item) {
        return 0;
    }

    private static void factory(RobotEntity r, int time) {
    }

    private static void report(RobotEntity r) {
    }
}
