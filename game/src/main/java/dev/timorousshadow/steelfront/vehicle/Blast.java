package dev.timorousshadow.steelfront.vehicle;

import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.net.FxPacket;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class Blast {
    private Blast() {
    }

    public static void detonate(Level level, Vec3 at, float power, float pen, float shrapnel, Entity direct, LivingEntity owner, boolean breaks) {
    }

    public static boolean open(Level level, Vec3 from, Vec3 to, Entity entity) {
        return false;
    }
}
