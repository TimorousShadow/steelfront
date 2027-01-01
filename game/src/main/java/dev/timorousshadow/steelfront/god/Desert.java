package dev.timorousshadow.steelfront.god;

import com.mojang.logging.LogUtils;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.world.Events;
import dev.timorousshadow.steelfront.world.GraveEntity;
import dev.timorousshadow.steelfront.world.Graves;
import dev.timorousshadow.steelfront.world.SafeZone;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.event.entity.living.LivingDestroyBlockEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.level.PistonEvent;
import net.minecraftforge.event.level.SaplingGrowTreeEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Desert extends SavedData {
    public static final int RADIUS = 80;
    private static final int LOAD = 1, SURVEY = 2, SHAPE = 3, DRESS = 4, SNAP = 5, SAVE = 6, WAVE = 7, HOLD = 8, RESTORE = 9, SETTLE = 10, CLEAR = 11;
    private static final int OUT = 680, BACK = 480, RIM = 3, DEEP = 4, NONE = Integer.MIN_VALUE;
    private static final long BUDGET = 3_000_000;
    private static final String NAME = "steelfront_desert";
    private static final TicketType<ChunkPos> TICKET = TicketType.create("steelfront_desert", Comparator.comparingLong(ChunkPos::toLong));
    private static final Heightmap.Types[] MAPS = {Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Heightmap.Types.OCEAN_FLOOR, Heightmap.Types.WORLD_SURFACE};
    private static final Set<String> BURIED = Set.of("minecraft:mob_spawner", "minecraft:chest", "minecraft:sculk_sensor", "minecraft:sculk_catalyst", "minecraft:sculk_shrieker", "minecraft:brushable_block");
    private static final Set<String> CREATE = Set.of("asurine", "crimsite", "limestone", "ochrum", "scorchia", "scoria", "veridium");
    private static final Set<Block> MINE = Set.of(Blocks.OAK_PLANKS, Blocks.OAK_FENCE, Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_FENCE, Blocks.RAIL, Blocks.COBWEB, Blocks.TORCH, Blocks.WALL_TORCH, Blocks.CHAIN, Blocks.COBBLESTONE);
    private static final Set<Block> WILD = Set.of(Blocks.GRAVEL, Blocks.CLAY, Blocks.SANDSTONE, Blocks.RED_SANDSTONE, Blocks.WATER, Blocks.LAVA, Blocks.SEAGRASS, Blocks.TALL_SEAGRASS, Blocks.KELP, Blocks.KELP_PLANT, Blocks.CACTUS, Blocks.SUGAR_CANE,
        Blocks.BAMBOO, Blocks.BAMBOO_SAPLING, Blocks.PUMPKIN, Blocks.MELON, Blocks.SWEET_BERRY_BUSH, Blocks.BROWN_MUSHROOM, Blocks.RED_MUSHROOM, Blocks.BROWN_MUSHROOM_BLOCK, Blocks.RED_MUSHROOM_BLOCK, Blocks.MUSHROOM_STEM, Blocks.DRIPSTONE_BLOCK,
        Blocks.POINTED_DRIPSTONE, Blocks.OBSIDIAN, Blocks.MAGMA_BLOCK, Blocks.CALCITE, Blocks.AMETHYST_BLOCK, Blocks.BUDDING_AMETHYST, Blocks.MOSSY_COBBLESTONE, Blocks.LILY_PAD, Blocks.COCOA, Blocks.SMOOTH_BASALT, Blocks.BIG_DRIPLEAF,
        Blocks.BIG_DRIPLEAF_STEM, Blocks.SMALL_DRIPLEAF, Blocks.SPORE_BLOSSOM, Blocks.CAVE_VINES, Blocks.CAVE_VINES_PLANT, Blocks.MOSS_CARPET, Blocks.POWDER_SNOW, Blocks.BEDROCK, Blocks.INFESTED_STONE, Blocks.INFESTED_DEEPSLATE, Blocks.SNOW_BLOCK);
    private static Desert now;
    private static boolean read;

    private BlockPos middle = BlockPos.ZERO;
    private int wind;
    private int reach, phase, flat, low = NONE;
    private int grid, ox, oz;
    private final List<ChunkPos> chunks = new ArrayList<>();
    private BitSet mask = new BitSet();
    private byte[][] data;
    private int sections;
    private final List<BlockState> palette = new ArrayList<>();

    private final IdentityHashMap<BlockState, Integer> ids = new IdentityHashMap<>();
    private Map<Integer, short[]> open = new HashMap<>();
    private final BitSet written = new BitSet(), stored = new BitSet();
    private final List<int[]> kept = new ArrayList<>();
    private int[] surf, bed, height, floor, peak;
    private BitSet wet, shun;
    private final Long2ObjectOpenHashMap<BlockState> dress = new Long2ObjectOpenHashMap<>();
    private Direction way = Direction.EAST;
    private Rotation turn = Rotation.NONE;
    private long[] order;
    private int cursor, clock, span, chunk, mend, wait;
    private boolean held;
    private CompletableFuture<Boolean> writing;
    private CompletableFuture<Void> shaping;
    private long cells, worst, spent, begun;
    private int ticks, bytes;

    private Desert() {
    }

    private Desert(BlockPos middle, int reach) {
        lay(middle, reach);
    }

    private void lay(BlockPos at, int wide) {
    }

    public static Desert load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    private static Desert on(MinecraftServer server) {
        return null;
    }

    private static CompletableFuture<Boolean> write(MinecraftServer server, CompoundTag inner) {
        return null;
    }

    public static BlockPos site(ServerLevel level, BlockPos wish) {
        return null;
    }

    private static BlockPos site(ServerLevel level, BlockPos wish, int least, int most) {
        return null;
    }

    private static boolean taken(ServerLevel level, ChunkPos c) {
        return false;
    }

    private static boolean free(ServerLevel level, int x, int z) {
        return false;
    }

    private static int base(ServerLevel level, int x, int z) {
        return 0;
    }

    private static double rough(ServerLevel level, int x, int z) {
        return 0;
    }

    private static boolean wild(BlockState s) {
        return false;
    }

    private static boolean wild(BlockState s, boolean buried) {
        return false;
    }

    private static boolean hive(String id) {
        return false;
    }

    private static boolean untouched(ServerLevel level, int x, int z) {
        return false;
    }

    public static boolean start(ServerLevel level, BlockPos middle) {
        return false;
    }

    public static boolean start(ServerLevel level, BlockPos middle, int reach) {
        return false;
    }

    public static float done(MinecraftServer server) {
        return 0;
    }

    public static void restore(MinecraftServer server) {
    }

    public static boolean busy(MinecraftServer server) {
        return false;
    }

    public static boolean covers(ServerLevel level, BlockPos pos) {
        return false;
    }

    public static boolean whole(MinecraftServer server) {
        return false;
    }

    public static int ground(MinecraftServer server) {
        return 0;
    }

    public static boolean clear(MinecraftServer server, int x, int z, int wide) {
        return false;
    }

    public static String report(MinecraftServer server) {
        return null;
    }

    public static void reload(MinecraftServer server) {
    }

    public static void seal(MinecraftServer server) {
    }

    private boolean near(int x, int z, int more) {
        return false;
    }

    private int index(int x, int z) {
        return 0;
    }

    private double far(int i) {
        return 0;
    }

    private static boolean guards(LevelAccessor level, BlockPos pos) {
        return false;
    }

    private static boolean changed(LevelAccessor level, BlockPos pos) {
        return false;
    }

    private void hold(ServerLevel level) {
    }

    private void release(ServerLevel level) {
    }

    private static LevelChunk chunk(ServerLevel level, int x, int z) {
        return null;
    }

    private static double wave(double x, double z) {
        return 0;
    }

    private static double roll(int x, int z, int salt) {
        return 0;
    }

    private static boolean soft(BlockState s) {
        return false;
    }

    private void survey(ServerLevel level, LevelChunk c) {
    }

    private void things(ServerLevel level) {
    }

    private void shape(int bottom) {
    }

    private int at(int u, int v) {
        return 0;
    }

    private void set(int u, int v, int y, BlockState s) {
    }

    private int room(int u0, int v0, int u1, int v1) {
        return 0;
    }

    private void fill(int u, int v, int top, BlockState s) {
    }

    private static BlockState stone(int u, int v, int y) {
        return null;
    }

    private void column(int u, int v, int tall) {
    }

    private void brazier(int u, int v) {
    }

    private void obelisk(int u, int v, int tall) {
    }

    private void wall(int u, int v, boolean along, int length, int tall) {
    }

    private void drum(int u, int v, boolean along) {
    }

    private void tower(int u, int v) {
    }

    private void dress() {
    }

    private BlockState want(int i, int y) {
        return null;
    }

    private void line(boolean inward, int ticks) {
    }

    private void back(int ticks) {
    }

    private byte[] pack(LevelChunkSection s) {
        return null;
    }

    private short[] unpack(int at) {
        return null;
    }

    private void snap(ServerLevel level, LevelChunk c, int k) {
    }

    private void put(ServerLevel level, LevelChunk c, BlockPos.MutableBlockPos at, BlockState state) {
    }

    private void raise(ServerLevel level, LevelChunk c, int i) {
    }

    private void heal(ServerLevel level, LevelChunk c, int i, int k) {
    }

    private void mend(ServerLevel level, long until) {
    }

    private boolean march(ServerLevel level, long until) {
        return false;
    }

    private int spot(int cx, int cz) {
        return 0;
    }

    private boolean calm(ServerLevel level, int x, int z) {
        return false;
    }

    private Vec3 safe(ServerLevel level, double px, double pz, float wide, float tall, Entity who) {
        return null;
    }

    private static boolean solid(ServerLevel level, double x, double y, double z) {
        return false;
    }

    private void lift(ServerLevel level) {
    }

    private void graves(ServerLevel level) {
    }

    private void next(int to) {
    }

    private void roar(ServerLevel level) {
    }

    private void step(ServerLevel level) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    @SubscribeEvent
    public static void begin(ServerStartedEvent event) {
    }

    @SubscribeEvent
    public static void stop(ServerStoppingEvent event) {
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent event) {
    }

    @SubscribeEvent
    public static void leave(PlayerEvent.PlayerLoggedOutEvent event) {
    }

    @SubscribeEvent
    public static void arrive(PlayerEvent.PlayerLoggedInEvent event) {
    }

    private static void refuse(Entity who) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void dig(BlockEvent.BreakEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void build(BlockEvent.EntityPlaceEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void form(BlockEvent.FluidPlaceBlockEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void source(BlockEvent.CreateFluidSourceEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void notify(BlockEvent.NeighborNotifyEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void trample(BlockEvent.FarmlandTrampleEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void tool(BlockEvent.BlockToolModificationEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void grow(BlockEvent.CropGrowEvent.Pre event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void tree(SaplingGrowTreeEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void feed(BonemealEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void push(PistonEvent.Pre event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void pour(FillBucketEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void touch(PlayerInteractEvent.RightClickBlock event) {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void explode(ExplosionEvent.Detonate event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void gnaw(LivingDestroyBlockEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void grief(EntityMobGriefingEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void drop(EntityJoinLevelEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void fall(LivingFallEvent event) {
    }
}
