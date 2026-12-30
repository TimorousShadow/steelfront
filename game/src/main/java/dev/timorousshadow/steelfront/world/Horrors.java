package dev.timorousshadow.steelfront.world;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.timorousshadow.steelfront.Steelfront;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Horrors {
    public static final Set<String> SPACES = Set.of("cave_dweller", "assimilator", "corner_entity", "the_mimic", "nothing_there", "the_starved_stalker");
    private static final Set<String> TIMERS = Set.of("de.cadentem.cave_dweller.CaveDweller", "de.cadentem.assimilator.Assimilator", "com.corner.entity.spawn.DevCounterSpawner", "com.the.mimic.TheMimic", "com.lazykitch.nothingthere.SpawnBypassHandler");
    private static final List<String> LARGE = List.of("the_starved_stalker", "gobelisk", "hungrejaws", "ingurgitator", "gore_spider", "cravine_male");
    private static final String UNTIL = "steelfront_horror";
    private static final int LIFE = 20 * 60 * 5, MOST = 12;
    private static final List<Mob> LIVE = new ArrayList<>();
    private static boolean summoning;
    private static long night;

    private Horrors() {
    }

    @Mod.EventBusSubscriber(modid = Steelfront.ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Ground {
        @SubscribeEvent
        public static void ready(net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent event) {
            if (!net.minecraftforge.fml.ModList.get().isLoaded("the_starved_stalker")) {
                return;
            }
            int found = 0;
            try {
                var field = MinecraftForge.EVENT_BUS.getClass().getDeclaredField("listeners");
                field.setAccessible(true);
                for (Object key : List.copyOf(((Map<?, ?>) field.get(MinecraftForge.EVENT_BUS)).keySet())) {
                    if (key instanceof Class<?> c && c.getName().equals("net.mcreator.the_starved_stalker.init.TheStarvedStalkerModBiomes")) {
                        MinecraftForge.EVENT_BUS.unregister(key);
                        found++;
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                org.slf4j.LoggerFactory.getLogger("steelfront").warn("Event biomes not found: {}", e.toString());
            }
            org.slf4j.LoggerFactory.getLogger("steelfront").info("Event biomes kept out of new land: {}", found == 1);
        }
    }

    public static List<EntityType<?>> kinds() {
        return null;
    }

    private static String name(EntityType<?> type) {
        return null;
    }

    private static String id(EntityType<?> type) {
        return null;
    }

    public static boolean is(Entity e) {
        return false;
    }

    @SubscribeEvent
    public static void start(ServerAboutToStartEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void join(EntityJoinLevelEvent event) {
    }

    @SubscribeEvent
    public static void travel(EntityTravelToDimensionEvent event) {
    }

    private static BlockPos spot(ServerLevel level, ServerPlayer near) {
        return null;
    }

    public static Mob summon(ServerPlayer near, EntityType<?> type, int life) {
        return null;
    }

    public static int clear() {
        return 0;
    }

    public static void night(MinecraftServer server, int minutes) {
    }

    public static long left(MinecraftServer server) {
        return 0;
    }

    public static boolean prey(ServerPlayer p) {
        return false;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    public static JsonObject look(MinecraftServer server) {
        return null;
    }

    public static String act(MinecraftServer server, ServerPlayer near, String what, int value) {
        return null;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }

    private static int say(net.minecraft.commands.CommandSourceStack source, String text) {
        return 0;
    }
}
