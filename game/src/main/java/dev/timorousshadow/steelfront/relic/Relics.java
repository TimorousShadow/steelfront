package dev.timorousshadow.steelfront.relic;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.essentials.Staff;
import dev.timorousshadow.steelfront.net.FxPacket;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.RelicPackets;
import dev.timorousshadow.steelfront.net.RelicPackets.Fx;
import dev.timorousshadow.steelfront.panel.DevOps;
import dev.timorousshadow.steelfront.world.SafeZone;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = "steelfront")
public final class Relics {
    private static final UUID SPEED = UUID.fromString("5b3fb3c2-0d3a-4b0f-9f3c-6f6f0a7be101"), REACH = UUID.fromString("5b3fb3c2-0d3a-4b0f-9f3c-6f6f0a7be102"), HIT = UUID.fromString("5b3fb3c2-0d3a-4b0f-9f3c-6f6f0a7be103");
    private static final String FLY = "SteelfrontRelicFly";
    private static final int SPAN = 600;

    private static final class Stop {
        ServerLevel level;
        Vec3 at;
        UUID owner;
        long until;
        final Map<Entity, Vec3> pinned = new HashMap<>(), speed = new HashMap<>();
    }

    private record Grip(Entity what, double far, long since) {
    }

    private record Gold(ServerLevel level, List<BlockPos> at, long until) {
    }

    private record Broken(ServerLevel level, BlockPos pos, BlockState state, long time) {
    }

    private record Pulse(long time, float health) {
    }

    private record Goal(UUID player, Vec3 at) {
    }

    private static final Map<UUID, Stop> STOPS = new HashMap<>();
    private static final Map<UUID, Grip> GRIPS = new HashMap<>();
    private static final Map<UUID, RelicEntity> OUT = new HashMap<>();
    private static final Map<UUID, DragonEntity> DRAGONS = new HashMap<>();
    private static final Map<UUID, Goal> GOALS = new HashMap<>();
    private static final Map<UUID, Deque<Pulse>> HEALTH = new HashMap<>();
    private static final Map<Integer, Long> STEPPED = new HashMap<>();
    private static final Map<String, Long> LOGGED = new HashMap<>();
    private static final List<Gold> GOLDEN = new ArrayList<>();
    private static final Deque<Broken> BROKEN = new ArrayDeque<>();
    private static boolean breaks;

    private Relics() {
    }

    private static long now(Entity e) {
        return 0;
    }

    static void say(ServerPlayer p, String text) {
    }

    static void sound(Level level, Vec3 at, SoundEvent sound, float volume, float pitch) {
    }

    static void fx(ServerLevel level, Fx fx) {
    }

    private static void show(ServerLevel level, Fx.Kind kind, Vec3 at, double size, int life, int colour) {
    }

    private static void wait(ServerPlayer p, ItemStack stack, int ticks) {
    }

    static List<Entity> near(ServerPlayer p, Level level, Vec3 at, double r) {
        return null;
    }

    static void hurt(ServerPlayer p, Entity e, float amount) {
    }

    static void push(Entity e, Vec3 way) {
    }

    private static EntityHitResult entity(ServerPlayer p, Vec3 from, Vec3 to) {
        return null;
    }

    static Vec3 look(ServerPlayer p, double far) {
        return null;
    }

    static Vec3 palm(ServerPlayer p) {
        return null;
    }

    private static void bolt(ServerPlayer p, ServerLevel level, Vec3 at, float damage) {
    }

    public static void set(ServerPlayer p, int flag, boolean on) {
    }

    private static void flight(ServerPlayer p, float speed) {
    }

    private static void change(ServerPlayer p, Attribute what, UUID id, double by, AttributeModifier.Operation how) {
    }

    private static void strength(ServerPlayer p) {
    }

    public static void clear(ServerPlayer p) {
    }

    private static boolean toggle(ServerPlayer p, int flag, String on, String off) {
        return false;
    }

    public static void carry(ServerPlayer p, RelicItem item, ItemStack stack, boolean selected) {
    }

    static void note(ServerPlayer p, String id) {
    }

    public static void swing(ServerPlayer p) {
    }

    public static void use(ServerPlayer p, String id, ItemStack stack) {
    }

    private static void hammer(ServerPlayer p, ServerLevel level, ItemStack stack, boolean sneak) {
    }

    public static void lift(ServerPlayer p, RelicEntity e) {
    }

    private static void gauntlet(ServerPlayer p, ServerLevel level, ItemStack stack, boolean sneak) {
    }

    private static void aegis(ServerPlayer p, ServerLevel level, ItemStack stack, boolean sneak) {
    }

    private static void portal(ServerPlayer p, ServerLevel level, ItemStack stack, boolean sneak) {
    }

    private static void tell(ServerLevel level, List<BlockPos> at, boolean gold) {
    }

    static void gild(ServerPlayer p, BlockPos mid, int r, int ticks) {
    }

    private static int lend(ServerPlayer from, java.util.Collection<ServerPlayer> to, String id, int minutes) {
        return 0;
    }

    private static int take(net.minecraft.commands.CommandSourceStack source, String name, String id) {
        return 0;
    }

    private static void rewind(ServerPlayer p, ServerLevel level, ItemStack stack) {
    }

    private static void whistle(ServerPlayer p, ServerLevel level, ItemStack stack, boolean sneak) {
    }

    public static void mount(ServerPlayer p, DragonEntity dragon) {
    }

    public static void tick(DragonEntity dragon) {
    }

    public static void tick(RelicEntity e) {
    }

    private static boolean release(UUID owner) {
        return false;
    }

    private static void hold(Stop s, ServerPlayer owner) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    static boolean has(ServerPlayer p, String id) {
        return false;
    }

    private static void worn(ServerPlayer p, int flag, String id) {
    }

    @SubscribeEvent
    public static void still(LivingEvent.LivingTickEvent event) {
    }

    @SubscribeEvent
    public static void act(PlayerInteractEvent event) {
    }

    @SubscribeEvent
    public static void hit(AttackEntityEvent event) {
    }

    @SubscribeEvent
    public static void guard(LivingAttackEvent event) {
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent event) {
    }

    @SubscribeEvent
    public static void fall(LivingFallEvent event) {
    }

    @SubscribeEvent
    public static void blast(ExplosionEvent.Detonate event) {
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
    }

    @SubscribeEvent
    public static void leave(PlayerEvent.PlayerLoggedOutEvent event) {
    }

    @SubscribeEvent
    public static void join(PlayerEvent.PlayerLoggedInEvent event) {
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }
}
