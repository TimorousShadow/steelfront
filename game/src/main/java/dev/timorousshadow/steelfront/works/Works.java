package dev.timorousshadow.steelfront.works;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.body.BodyItem;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.industry.MachineBlock;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.industry.MachineEntity.Status;
import dev.timorousshadow.steelfront.world.Blueprint;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;

public final class Works {
    public static final int TIRED = 360_000, SPENT = 720_000;

    private Works() {
    }

    private static boolean ours(ServerLevel level, BlockPos machine, BlockPos target) {
        return false;
    }

    private static IItemHandler box(ServerLevel level, MachineEntity m, Direction side) {
        return null;
    }

    private static boolean wanted(MachineEntity m, ItemStack stack) {
        return false;
    }

    private static int move(IItemHandler from, IItemHandler to, int most, Predicate<ItemStack> take) {
        return 0;
    }

    public static Status work(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static Status pass(ServerLevel level, MachineEntity m, Direction front) {
        return null;
    }

    private static Status sort(ServerLevel level, MachineEntity m, Direction front) {
        return null;
    }

    private static ItemStackHandler shelf(MachineEntity m) {
        return null;
    }

    private static boolean keep(MachineEntity m, List<ItemStack> made) {
        return false;
    }

    private static boolean reserve(IItemHandler from, int[] used, Predicate<ItemStack> need, int count, List<ItemStack> taken) {
        return false;
    }

    private static void spend(IItemHandler from, int[] used) {
    }

    public static Status craft(ServerLevel level, MachineEntity m, IItemHandler from) {
        return null;
    }

    private static String name(ItemStack stack) {
        return null;
    }

    public static Status assemble(MachineEntity m, IItemHandler from) {
        return null;
    }

    private static Status vacuum(ServerLevel level, MachineEntity m) {
        return null;
    }

    private static Status press(MachineEntity m) {
        return null;
    }

    public static Status recycle(MachineEntity m) {
        return null;
    }

    private static Status treat(MachineEntity m) {
        return null;
    }

    public static float pace(MachineEntity m) {
        return 0;
    }

    public static int cost(MachineEntity m) {
        return 0;
    }

    public static boolean touch(ServerPlayer player, MachineEntity m, ItemStack held) {
        return false;
    }

    private static void give(ServerPlayer player, String id, int count) {
    }

    public static void drop(MachineEntity m) {
    }

    public static void noise(ServerLevel level, MachineEntity m) {
    }
}
