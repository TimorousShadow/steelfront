package dev.timorousshadow.steelfront.god;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.economy.Bank;
import dev.timorousshadow.steelfront.essentials.Staff;
import dev.timorousshadow.steelfront.net.GodPackets;
import dev.timorousshadow.steelfront.net.GodPackets.Act;
import dev.timorousshadow.steelfront.net.GodPackets.Act.Kind;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.NoticePacket;
import dev.timorousshadow.steelfront.robot.RobotEntity;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import dev.timorousshadow.steelfront.world.NpcEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class God extends SavedData {
    public static final int GRACE = 12000, WAKE = 800, LIMIT = 18000, AFTER = 1400, CROWD = 14;
    public static final float BASE = 3000, EACH = 1800, CAP = 0.025f, PACED = 0.01f;
    private static final int DEALT = 0, BROKEN = 1, KILLED = 2, SECONDS = 3, MARGIN = 16, LEASH = Desert.RADIUS - 24;
    private static final long SLOW = 600_000;
    private static final double PACE = 0.6;
    private static final TicketType<ChunkPos> TICKET = TicketType.create("steelfront_osiris", Comparator.comparingLong(ChunkPos::toLong), 60);
    private static final Map<String, Integer> LINES = new HashMap<>();
    private static final TreeMap<Long, List<Runnable>> JOBS = new TreeMap<>();
    private static final List<PillarEntity> PILLARS = new ArrayList<>();
    private static final List<GuardEntity> GUARDS = new ArrayList<>();
    private static final long[] READY = new long[Pose.values().length];
    public static boolean dry;
    private static volatile God me;
    private static volatile boolean hush;
    private static GodEntity god;
    private static ServerPlayer prey;
    private static long clock, speech, waited, filler, mourned, flinch, safe, raise, hunt, burst, rising;
    private static int busy, empty;
    private static String waiting = "";
    private static boolean fear, broke, closing;
    private static double floor, beam;

    public Stage stage = Stage.NONE;
    public BlockPos pos = BlockPos.ZERO;
    public int left, total = 1, late, phase = 1, grown = 1, quiet;
    public float health, most = 1, taken;
    public boolean paid;
    public long slow;
    public final Map<UUID, float[]> people = new LinkedHashMap<>();
    public final Map<UUID, Set<String>> had = new HashMap<>();
    public final Map<UUID, List<ItemStack>> owed = new HashMap<>();

    public God() {
    }

    public static God of(MinecraftServer server) {
        return null;
    }

    public static God load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public static String act(MinecraftServer server, ServerPlayer by, String what, int value) {
        return null;
    }

    public static JsonObject look(MinecraftServer server) {
        return null;
    }

    private static double paces;
    private static float spent;
    private static long span;

    public static GodEntity body() {
        return null;
    }

    public static List<PillarEntity> temples() {
        return null;
    }

    public static String note(MinecraftServer server) {
        return null;
    }

    public static boolean still(Level level, BlockPos at) {
        return false;
    }

    public static double speed(Level level) {
        return 0;
    }

    public static boolean holds(ServerLevel level, BlockPos at) {
        return false;
    }

    public static void tick(GodEntity each) {
    }

    public static boolean lies(Level level, int cx, int cz) {
        return false;
    }

    private boolean within(double x, double z, double range) {
        return false;
    }

    private Vec3 middle() {
        return null;
    }

    public void begin(ServerLevel level, BlockPos at, int ticks) {
    }

    private void turn(MinecraftServer server, Stage next, int ticks) {
    }

    private static void clear() {
    }

    private void finish(MinecraftServer server) {
    }

    private void view(MinecraftServer server) {
    }

    private void fx(ServerLevel level, Kind kind, Vec3 from, Vec3 to, double size, int life) {
    }

    private static void sound(ServerLevel level, Vec3 at, SoundEvent what, float volume, float pitch) {
    }

    private static int length(String line) {
        return 0;
    }

    private void speak(ServerLevel level, String line) {
    }

    private void say(ServerLevel level, String line) {
    }

    private void chatter(ServerLevel level) {
    }

    private static void later(int ticks, Runnable run) {
    }

    private static boolean stands(ServerPlayer p) {
        return false;
    }

    private boolean fighter(ServerPlayer p) {
        return false;
    }

    private List<ServerPlayer> fighters(ServerLevel level) {
        return null;
    }

    public static void step(MinecraftServer server) {
    }

    private void signal(ServerLevel level) {
    }

    private static boolean stray(Entity e) {
        return false;
    }

    private void sweep(ServerLevel level) {
    }

    @SubscribeEvent
    public static void spawn(MobSpawnEvent.FinalizeSpawn event) {
    }

    private void wave(ServerLevel level) {
    }

    private void wake(ServerLevel level) {
    }

    private double ground(ServerLevel level, double x, double z) {
        return 0;
    }

    private void arrive(ServerLevel level, Vec3 at, Pose pose) {
    }

    private void fight(ServerLevel level) {
    }

    private void census(ServerLevel level, List<ServerPlayer> all) {
    }

    private float[] score(UUID who) {
        return null;
    }

    private void face(Vec3 at, float most) {
    }

    private static void look(float yaw) {
    }

    private static Vec3 ahead() {
        return null;
    }

    private void walk(ServerLevel level, List<ServerPlayer> all) {
    }

    private void choose(ServerLevel level, List<ServerPlayer> all) {
    }

    public void strike(ServerLevel level, Pose what) {
    }

    private void wound(ServerPlayer p, double amount, Vec3 push) {
    }

    private static Vec3 away(ServerPlayer p, Vec3 from, double force, double up) {
        return null;
    }

    private static double flat(ServerPlayer p, Vec3 at) {
        return 0;
    }

    private void slam(ServerLevel level, ServerPlayer at) {
    }

    private void sweep(ServerLevel level, ServerPlayer at) {
    }

    private void beam(ServerLevel level, ServerPlayer at) {
    }

    private void hold(ServerLevel level) {
    }

    private void summon(ServerLevel level, int players) {
    }

    private void judge(ServerLevel level, ServerPlayer marked, int players) {
    }

    public void pillars(ServerLevel level) {
    }

    private void erupt(ServerLevel level, Vec3 at) {
    }

    private void rage(ServerLevel level) {
    }

    private static ServerPlayer hand(DamageSource source) {
        return null;
    }

    static void note(net.minecraft.world.entity.player.Player p, String text) {
    }

    private static void far(ServerPlayer p) {
    }

    public static boolean hurt(GodEntity each, DamageSource source, float amount) {
        return false;
    }

    public static boolean chip(PillarEntity pillar, DamageSource source, float amount) {
        return false;
    }

    public static void fell(PillarEntity pillar) {
    }

    private void still() {
    }

    private void win(ServerLevel level) {
    }

    private void lose(ServerLevel level) {
    }

    private void after(ServerLevel level) {
    }

    private double worth(float[] s) {
        return 0;
    }

    private void reward(MinecraftServer server) {
    }

    private void deliver(MinecraftServer server) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    @SubscribeEvent
    public static void start(ServerAboutToStartEvent event) {
    }

    @SubscribeEvent
    public static void started(ServerStartedEvent event) {
    }

    @SubscribeEvent
    public static void join(PlayerEvent.PlayerLoggedInEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void build(BlockEvent.EntityPlaceEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent event) {
    }
}
