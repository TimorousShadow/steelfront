package dev.timorousshadow.steelfront.world;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.item.InfoItem;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.level.PistonEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class SafeZone extends SavedData {
    public static final int REACH = 6, WIDE = 8, SKY = 150, COLOUR = 0x2EE06F;
    public static final String SHOW = "steelfront_display";
    private static final int DECK = 215, STEP = 32, AREA = 1024;
    private static final Set<String> OPEN = Set.of("steelfront:fabricator", "minecraft:crafting_table", "minecraft:ender_chest");
    private static final Set<Item> FINE = Set.of(Items.POTION, Items.MILK_BUCKET, Items.WRITTEN_BOOK, Items.WRITABLE_BOOK, Items.MAP, Items.FILLED_MAP, Items.SPYGLASS, Items.SHIELD);
    public ChunkPos centre;

    public static SafeZone of(MinecraftServer server) {
        return null;
    }

    private static SafeZone load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public void set(ChunkPos at) {
    }

    public ChunkPos centre() {
        return null;
    }

    public static boolean guards(Level level, int cx, int cz) {
        return false;
    }

    private static boolean within(ServerLevel server, int cx, int cz, int far) {
        return false;
    }

    public static boolean covers(Level level, int cx, int cz) {
        return false;
    }

    public static boolean guards(Level level, BlockPos pos) {
        return false;
    }

    public static boolean guards(Entity entity) {
        return false;
    }

    private static boolean master(Player player) {
        return false;
    }

    private static void refuse(Player player) {
    }

    private static boolean harmless(ItemStack stack) {
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hurt(LivingAttackEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void strike(AttackEntityEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void dig(BlockEvent.BreakEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void build(BlockEvent.EntityPlaceEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void trample(BlockEvent.FarmlandTrampleEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void push(PistonEvent.Pre event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void touch(PlayerInteractEvent.RightClickBlock event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void use(PlayerInteractEvent.RightClickItem event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void pour(FillBucketEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void handle(PlayerInteractEvent.EntityInteractSpecific event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void handle(PlayerInteractEvent.EntityInteract event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void land(ProjectileImpactEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void ignite(ExplosionEvent.Start event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void explode(ExplosionEvent.Detonate event) {
    }

    private record Site(int x, int y, int z, double score) {
    }

    private static Site rate(ServerLevel level, int x, int z, int step, java.util.function.IntBinaryOperator height) {
        return null;
    }

    public static BlockPos site(ServerLevel level) {
        return null;
    }

    @SubscribeEvent
    public static void enter(net.minecraftforge.event.entity.EntityJoinLevelEvent event) {
    }

    public static boolean jumps(Player player) {
        return false;
    }

    private static int people(net.minecraft.commands.CommandSourceStack source, String role) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return 0;
    }

    static void show(ServerLevel level, BlockPos origin, Plant.Thing thing) {
    }

    public static Raise raise(ServerLevel level, BlockPos middle, java.util.function.Consumer<BlockPos> then) {
        return null;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }

    private static void face(Player who) {
    }

    @SubscribeEvent
    public static void arrive(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    }

    @SubscribeEvent
    public static void again(net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent event) {
    }
}
