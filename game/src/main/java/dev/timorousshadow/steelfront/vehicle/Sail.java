package dev.timorousshadow.steelfront.vehicle;

import dev.timorousshadow.steelfront.Specs;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class Sail {
    private Sail() {
    }

    public static double surface(Level level, Vec3 at) {
        return 0;
    }

    public static void tick(VehicleEntity v, VehicleInput in) {
    }
}
