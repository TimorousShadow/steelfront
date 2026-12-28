package dev.timorousshadow.steelfront.vehicle;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.industry.Links;
import dev.timorousshadow.steelfront.sea.SignalBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

public final class Rail {
    private static final int LONGEST = 8, LITRE = 1000;

    private Rail() {
    }

    public static void tick(VehicleEntity v, VehicleInput in) {
    }

    private static void set(VehicleEntity v, ServerLevel level, Track track) {
    }

    private static List<VehicleEntity> cars(VehicleEntity v, ServerLevel level) {
        return null;
    }

    private static double look(VehicleEntity v, ServerLevel level, List<VehicleEntity> own, boolean back) {
        return 0;
    }

    private static void strike(VehicleEntity v, float speed) {
    }

    private static void charge(VehicleEntity v, ServerLevel level) {
    }

    public static void couple(VehicleEntity v, ServerLevel level, ServerPlayer p) {
    }
}
