package dev.timorousshadow.steelfront.tool;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.essentials.Records;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.industry.ConduitBlock;
import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.industry.Links;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.net.MarkPackets;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import dev.timorousshadow.steelfront.world.SafeZone;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Tools {
    private static final int SIDE = 24, RUNGS = 12, TREE = 160, BATCH = 256;
    private static final String TEXT = "sf_text";
    private static final Set<String> SHAPES = Set.of("facing", "axis", "half", "shape", "hinge", "type", "rotation", "part", "face", "north", "south", "east", "west", "up", "down", "open", "in_wall", "hanging");
    private static final Set<UUID> FELLING = new HashSet<>();
    private static final Map<UUID, Integer> PULLED = new HashMap<>();
    private static final Map<UUID, double[]> WALKS = new HashMap<>();

    private Tools() {
    }

    private static void tell(ServerPlayer player, String text) {
    }

    private static void say(ServerPlayer player, String text) {
    }

    private static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
    }

    public static boolean allowed(ServerPlayer player, BlockPos pos) {
        return false;
    }

    private static boolean put(ServerPlayer player, BlockPos pos, BlockState state, int flags) {
        return false;
    }

    private static boolean spend(ToolItem tool, ServerPlayer player, ItemStack stack) {
        return false;
    }

    private static void wear(ServerPlayer player, ItemStack stack) {
    }

    private static HitResult look(ServerPlayer player, double reach) {
        return null;
    }

    static void fell(ServerPlayer player, ItemStack stack, BlockState state, BlockPos from) {
    }

    static boolean useOn(ToolItem tool, ServerPlayer player, UseOnContext context) {
        return false;
    }

    static boolean use(ToolItem tool, ServerPlayer player, ItemStack stack) {
        return false;
    }

    static void carry(ToolItem tool, ServerPlayer player, ItemStack stack, boolean held) {
    }

    private static boolean meter(ServerPlayer player, BlockPos pos, BlockState state, BlockEntity be) {
        return false;
    }

    private static boolean pipe(ServerPlayer player, BlockPos pos, BlockState state, BlockEntity be) {
        return false;
    }

    private static boolean flat(ServerPlayer player, BlockPos pos) {
        return false;
    }

    private static boolean ore(net.minecraft.world.level.block.state.BlockState state) {
        return false;
    }

    public static Map<String, Integer> ores(LevelChunk chunk) {
        return null;
    }

    private static boolean core(ServerPlayer player, ItemStack stack, BlockPos pos) {
        return false;
    }

    public static Block recolour(Block block, String colour) {
        return null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockState like(BlockState to, BlockState from, Set<String> only) {
        return null;
    }

    private static boolean paint(ServerPlayer player, ItemStack stack, BlockPos pos, BlockState state) {
        return false;
    }

    private static boolean label(ServerPlayer player, ItemStack stack, UseOnContext context) {
        return false;
    }

    public static void poster(ServerPlayer player, ItemStack stack, UseOnContext context) {
    }

    private static boolean wrote;

    private static ListTag floats(float... values) {
        return null;
    }

    private static boolean write(ServerPlayer player, ItemStack stack, UseOnContext context, String text, float size, int back) {
        return false;
    }

    private static boolean clean(ServerPlayer player, UseOnContext context) {
        return false;
    }

    private static void loose(ServerLevel level, BlockPos pos) {
    }

    private static boolean move(ServerPlayer player, ItemStack stack, UseOnContext context, BlockEntity be) {
        return false;
    }

    private static boolean ladder(ServerPlayer player, ItemStack stack, UseOnContext context, BlockState state) {
        return false;
    }

    private static void belt(ServerPlayer player, ItemStack stack) {
    }

    private static void flare(ServerPlayer player, ItemStack stack) {
    }

    public static ItemStack price(BlockState state) {
        return null;
    }

    private static boolean paired(ServerLevel level, BlockPos at, BlockState state) {
        return false;
    }

    private static boolean tablet(ServerPlayer player, ItemStack stack, UseOnContext context) {
        return false;
    }

    public static boolean copy(ServerPlayer player, CompoundTag tag, BlockPos a, BlockPos b) {
        return false;
    }

    public static int raise(ServerPlayer player, CompoundTag tag) {
        return 0;
    }

    private static ItemStack find(ServerPlayer player, String id) {
        return null;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }

    private static boolean silenced(ServerPlayer player) {
        return false;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void broken(BlockEvent.BreakEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void blown(ExplosionEvent.Detonate event) {
    }

    @SubscribeEvent
    public static void fall(LivingFallEvent event) {
    }

    @SubscribeEvent
    public static void leave(PlayerEvent.PlayerLoggedOutEvent event) {
    }
}
