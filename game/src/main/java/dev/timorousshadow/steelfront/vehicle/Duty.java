package dev.timorousshadow.steelfront.vehicle;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.industry.Fluids;
import dev.timorousshadow.steelfront.industry.MachineBlock;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.tool.Tools;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;

public final class Duty {
    private static final int SPAN = 16;

    private Duty() {
    }

    private static Vec3 forward(VehicleEntity v) {
        return null;
    }

    private static Vec3 side(VehicleEntity v) {
        return null;
    }

    private static BlockPos ahead(VehicleEntity v, double far, double across, int up) {
        return null;
    }

    private static void tell(ServerPlayer p, String text) {
    }

    private static double floor(VehicleEntity v, Vec3 at) {
        return 0;
    }

    public static void tick(VehicleEntity v, VehicleInput in) {
    }

    private static VehicleEntity find(ServerLevel level, java.util.UUID id) {
        return null;
    }

    private static void follow(VehicleEntity v, ServerLevel level) {
    }

    public static void tow(VehicleEntity v) {
    }

    public static void release(VehicleEntity v, VehicleEntity trailer) {
    }

    public static void act(VehicleEntity v, ServerPlayer p, VehicleAction action) {
    }

    public static void act(VehicleEntity v, ServerPlayer p, VehicleAction action, int page) {
    }

    private static void hitch(VehicleEntity v, ServerLevel level, ServerPlayer p) {
    }

    public static boolean pulls(VehicleEntity front, VehicleEntity back) {
        return false;
    }

    private static void douse(VehicleEntity v, ServerLevel level, ServerPlayer driver, boolean on, int t) {
    }

    private static boolean take(VehicleEntity v, ServerLevel level, ServerPlayer p, BlockPos at, float limit) {
        return false;
    }

    private static void flatten(VehicleEntity v, ServerLevel level, ServerPlayer p) {
    }

    private static void dig(VehicleEntity v, ServerLevel level, ServerPlayer p) {
    }

    private static boolean movable(ServerLevel level, BlockPos at) {
        return false;
    }

    private record Crate(VehicleEntity v, int from) implements net.minecraft.world.Container {
        @Override
        public int getContainerSize() {
            return 54;
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < 54; i++) {
                if (!getItem(i).isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int i) {
            return v.hold.getItem(from + i);
        }

        @Override
        public ItemStack removeItem(int i, int count) {
            return v.hold.removeItem(from + i, count);
        }

        @Override
        public ItemStack removeItemNoUpdate(int i) {
            return v.hold.removeItemNoUpdate(from + i);
        }

        @Override
        public void setItem(int i, ItemStack stack) {
            v.hold.setItem(from + i, stack);
        }

        @Override
        public void setChanged() {
            v.hold.setChanged();
        }

        @Override
        public boolean stillValid(net.minecraft.world.entity.player.Player player) {
            return v.hold.stillValid(player);
        }

        @Override
        public void clearContent() {
            for (int i = 0; i < 54; i++) {
                setItem(i, ItemStack.EMPTY);
            }
        }
    }

    private static void dust(VehicleEntity v, ServerLevel level, ServerPlayer p) {
    }

    private static void drop(VehicleEntity v, ServerLevel level, ServerPlayer p) {
    }

    private static void hoist(VehicleEntity v, ServerLevel level, ServerPlayer p) {
    }

    private static void ramp(VehicleEntity v, ServerLevel level, ServerPlayer p) {
    }

    public static MachineEntity.Status crane(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static void lift(VehicleEntity v, ServerLevel level, ServerPlayer p) {
    }

    private static void set(VehicleEntity v, ServerLevel level, BlockPos at) {
    }

    private static void bridge(VehicleEntity v, ServerLevel level, ServerPlayer p) {
    }

    private static void harvest(VehicleEntity v, ServerLevel level, ServerPlayer p) {
    }

    private static void plough(VehicleEntity v, ServerLevel level, ServerPlayer p) {
    }

    private static void mend(VehicleEntity v, ServerLevel level) {
    }

    private static void command(VehicleEntity v, ServerLevel level) {
    }

    private static String compass(Vec3 from, Vec3 to) {
        return null;
    }

    private static void stock(VehicleEntity v, ServerLevel level, ServerPlayer p) {
    }

    private static void pump(VehicleEntity v, ServerLevel level, ServerPlayer p, boolean fill) {
    }

    public static void spill(VehicleEntity v) {
    }
}
