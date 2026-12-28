package dev.timorousshadow.steelfront.essentials;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.net.FeedPacket;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Feed {
    private static final int NEAR = 96, MEMORY = 1300;
    private static final Map<UUID, Blow> DOWNED = new HashMap<>();
    private static final Map<UUID, Integer> HEADS = new HashMap<>();

    private record Blow(FeedPacket packet, int tick) {
    }

    private Feed() {
    }

    public static void head(LivingEntity victim) {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void death(LivingDeathEvent event) {
    }

    public static FeedPacket describe(LivingEntity victim, DamageSource source) {
        return null;
    }

    private static String cause(DamageSource source, String other) {
        return null;
    }

    private static String name(Entity entity) {
        return null;
    }

    private static String cut(String text) {
        return null;
    }
}
