package dev.timorousshadow.steelfront.nuclear;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.net.DosePacket;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Radiation {
    private static final String DOSE = "SteelfrontDose";
    private static final String SENT = "SteelfrontDoseSent";

    private Radiation() {
    }

    public static float dose(Player player) {
        return player.getPersistentData().getFloat(DOSE);
    }

    public static void dose(Player player, float value) {
        player.getPersistentData().putFloat(DOSE, Math.max(0, value));
    }

    @SubscribeEvent
    public static void level(TickEvent.LevelTickEvent event) {
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        Nuke.clear();
    }

    @SubscribeEvent
    public static void player(TickEvent.PlayerTickEvent event) {
    }

    private static final java.util.Map<String, Double> HOT = java.util.Map.of("spent_fuel_rod", 6.0, "spent_breeder_rod", 6.0, "nuclear_waste", 1.2, "plutonium", 0.5, "highly_enriched_uranium", 0.2, "nuclear_core", 1.5, "refined_core", 1.5, "pure_core", 1.5);

    public static boolean hot(net.minecraft.world.item.ItemStack stack) {
        return HOT.containsKey(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem()).getPath());
    }

    private static double carried(Player player) {
        return 0;
    }

    public static double through(net.minecraft.world.level.Level level, net.minecraft.world.phys.Vec3 from, net.minecraft.world.phys.Vec3 to) {
        return 0;
    }

    public static double at(ServerLevel level, net.minecraft.world.phys.Vec3 point) {
        return 0;
    }

    private static double near(ServerLevel level, net.minecraft.world.phys.Vec3 point) {
        return 0;
    }

    private static void sicken(ServerPlayer player, float dose) {
    }

    private static void effect(ServerPlayer player, MobEffect effect, int level) {
    }
}
