package dev.timorousshadow.steelfront.body;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.gear.Gear;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.medical.Medical;
import dev.timorousshadow.steelfront.net.BodyPacket;
import dev.timorousshadow.steelfront.net.MarkPackets;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.nuclear.Radiation;
import dev.timorousshadow.steelfront.tool.Tools;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import dev.timorousshadow.steelfront.world.SafeZone;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Body {
    public static final int DOWN = 1200, REVIVE = 25;
    private static final String KEY = "SteelfrontBody";
    private static final UUID MEALS = UUID.fromString("5d3a1c40-7e53-4d0e-9b1c-0d9f0a6b1101"), CRUTCH = UUID.fromString("5d3a1c40-7e53-4d0e-9b1c-0d9f0a6b1102"), CARRY = UUID.fromString("5d3a1c40-7e53-4d0e-9b1c-0d9f0a6b1103");
    private static final Set<String> EARS = Set.of("helmet_crew", "helmet_pilot", "helmet_special", "helmet_eod", "cap_headset");
    private static final Set<String> TYPES = Set.of("O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+");
    private static final String[] BLOOD = {"O+", "O+", "O+", "O+", "A+", "A+", "A+", "A+", "B+", "B+", "O-", "A-", "B-", "AB+", "AB+", "AB-"};

    private Body() {
    }

    public static CompoundTag of(Player player) {
        return null;
    }

    private static CompoundTag kept(Player player) {
        return null;
    }

    public static String blood(UUID id) {
        return null;
    }

    public static boolean matches(String from, String to) {
        return false;
    }

    public static boolean down(Player player) {
        return false;
    }

    private static boolean immune(ServerPlayer p) {
        return false;
    }

    private static void tell(ServerPlayer p, String text) {
    }

    private static void sound(ServerPlayer p, SoundEvent sound, float volume, float pitch) {
    }

    private static void effect(ServerPlayer p, MobEffect effect, int ticks, int level) {
    }

    private static boolean until(ServerPlayer p, String key) {
        return false;
    }

    private static void lasting(ServerPlayer p, String key, int ticks) {
    }

    private static void modify(ServerPlayer p, Attribute attribute, UUID id, double amount, AttributeModifier.Operation how) {
    }

    public static void soothe(ServerPlayer p, float amount) {
    }

    public static void drink(Player p, float amount) {
    }

    public static boolean water(Level level, Player p) {
        return false;
    }

    private static boolean on(ServerPlayer p, String block) {
        return false;
    }

    private static boolean breathe(ServerPlayer p) {
        return false;
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
    }

    private static void send(ServerPlayer p, boolean thin, boolean loud) {
    }

    private static float climate(ServerPlayer p, List<String> worn) {
        return 0;
    }

    private static void thirst(ServerPlayer p, float warmth) {
    }

    private static void wounds(ServerPlayer p) {
    }

    private static boolean altitude(ServerPlayer p, List<String> worn) {
        return false;
    }

    private static void dust(ServerPlayer p) {
    }

    private static void train(ServerPlayer p) {
    }

    private static void meals(ServerPlayer p) {
    }

    @SubscribeEvent
    public static void ate(LivingEntityUseItemEvent.Finish event) {
    }

    @SubscribeEvent
    public static void woke(PlayerWakeUpEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void death(LivingDeathEvent event) {
    }

    private static void fading(ServerPlayer p) {
    }

    private static void finish(ServerPlayer p) {
    }

    private static void stand(ServerPlayer p) {
    }

    public static void revive(ServerPlayer p, ServerPlayer medic, float health) {
    }

    public static void help(ServerPlayer p, ServerPlayer medic) {
    }

    private static void lift(ServerPlayer medic, ServerPlayer patient) {
    }

    private static void drop(ServerPlayer medic, ServerPlayer patient) {
    }

    @SubscribeEvent
    public static void touch(PlayerInteractEvent.EntityInteract event) {
    }

    private static boolean stuck(Player player) {
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void act(PlayerInteractEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void attack(AttackEntityEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hurt(LivingHurtEvent event) {
    }

    @SubscribeEvent
    public static void mount(EntityMountEvent event) {
    }

    @SubscribeEvent
    public static void left(PlayerEvent.PlayerLoggedOutEvent event) {
    }

    private static void spend(ServerPlayer p, ItemStack stack) {
    }

    static boolean useOn(BodyItem item, ServerPlayer p, UseOnContext context) {
        return false;
    }

    static void use(BodyItem item, ServerPlayer medic, ServerPlayer patient, ItemStack stack) {
    }

    public static void donate(ServerPlayer p, ItemStack bag) {
    }

    public static boolean transfuse(ServerPlayer medic, ServerPlayer patient, ItemStack bag) {
        return false;
    }

    public static float shield(ServerPlayer p) {
        return 0;
    }

    private static void scan(ServerPlayer medic, ServerPlayer patient) {
    }
}
