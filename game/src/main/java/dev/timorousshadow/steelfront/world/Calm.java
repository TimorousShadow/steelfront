package dev.timorousshadow.steelfront.world;

import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = "steelfront")
public final class Calm {
    private static final double FAR = 64 * 64;

    private Calm() {
    }

    public static boolean may(Mob m) {
        return false;
    }

    public static boolean alone(Mob m, Iterable<? extends Player> players) {
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void tick(LivingEvent.LivingTickEvent event) {
    }
}
