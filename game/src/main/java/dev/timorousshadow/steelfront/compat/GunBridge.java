package dev.timorousshadow.steelfront.compat;

import java.util.List;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.event.common.GunFireEvent;
import com.tacz.guns.api.event.common.GunMeleeEvent;
import com.tacz.guns.api.event.common.GunShootEvent;
import com.tacz.guns.config.common.AmmoConfig;
import dev.timorousshadow.steelfront.god.God;
import dev.timorousshadow.steelfront.god.GodView;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import dev.timorousshadow.steelfront.world.SafeZone;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class GunBridge {
    private GunBridge() {
    }

    private static boolean still(LivingEntity shooter) {
        if (shooter.level().isClientSide) {
            GodView now = GodView.now;
            return now.quiet() * 50L > System.currentTimeMillis() - GodView.at && now.inside(shooter.getX(), shooter.getZ());
        }
        if (!God.still(shooter.level(), shooter.blockPosition())) {
            return false;
        }
        if (shooter instanceof ServerPlayer player) {
            player.displayClientMessage(Component.literal("Your gun does not answer").withStyle(ChatFormatting.GOLD), true);
        }
        return true;
    }

    private static boolean held(LivingEntity shooter) {
        if (shooter.getVehicle() instanceof VehicleEntity) {
            return true;
        }
        if (!SafeZone.guards(shooter)) {
            return false;
        }
        if (shooter instanceof ServerPlayer player) {
            player.displayClientMessage(Component.literal("Weapons are locked in the safe zone").withStyle(ChatFormatting.GREEN), true);
        }
        return true;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void shoot(GunShootEvent event) {
        if (still(event.getShooter()) || held(event.getShooter())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void fire(GunFireEvent event) {
        if (still(event.getShooter()) || held(event.getShooter())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void melee(GunMeleeEvent event) {
        if (held(event.getShooter())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hit(EntityHurtByGunEvent.Pre event) {
        var target = event.getHurtEntity();
        if (target != null && (SafeZone.guards(target) || SafeZone.guards(event.getAttacker()) || target.getVehicle() instanceof VehicleEntity)) {
            event.setCanceled(true);
        }
        if (event.isHeadShot() && !event.isCanceled() && target instanceof LivingEntity living && living.level().getServer() != null) {
            dev.timorousshadow.steelfront.essentials.Feed.head(living);
        }
    }

    @SubscribeEvent
    public static void rules(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.getServer().getTickCount() % 100 != 0) {
            return;
        }
        for (var rule : List.of(AmmoConfig.DESTROY_GLASS, AmmoConfig.IGNITE_BLOCK, AmmoConfig.EXPLOSIVE_AMMO_FIRE)) {
            if (rule.get()) {
                rule.set(false);
                return;
            }
        }
    }
}
