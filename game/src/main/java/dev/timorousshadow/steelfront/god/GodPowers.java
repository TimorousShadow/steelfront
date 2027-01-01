package dev.timorousshadow.steelfront.god;

import com.mojang.logging.LogUtils;
import dev.timorousshadow.steelfront.body.Body;
import dev.timorousshadow.steelfront.essentials.Staff;
import dev.timorousshadow.steelfront.faction.Faction.Relation;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.net.GodPackets.Act;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.relic.DragonEntity;
import dev.timorousshadow.steelfront.relic.RelicState;
import dev.timorousshadow.steelfront.robot.RobotEntity;
import dev.timorousshadow.steelfront.robot.Robots;
import dev.timorousshadow.steelfront.world.Build;
import dev.timorousshadow.steelfront.world.NpcEntity;
import dev.timorousshadow.steelfront.world.SafeZone;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class GodPowers {
    private static final int CROOK = 240, FLAIL = 120, FEATHER = 400, SCARAB = 600, SEEN = 100, ORES = 6, NEAR = 7;
    private static final long REST = 600_000;
    private static final double FAR = 18, SWEEP = 5;
    private static final String RESTING = "SteelfrontAnkh";

    private GodPowers() {
    }

    private static void say(ServerPlayer p, String text) {
    }

    private static void sound(ServerPlayer p, Vec3 at, SoundEvent sound, float volume, float pitch) {
    }

    private static void show(ServerLevel level, Act act) {
    }

    private static void push(Entity e, Vec3 way) {
    }

    private static Relation relation(ServerPlayer p, ServerPlayer other) {
        return null;
    }

    private static boolean friend(ServerPlayer p, LivingEntity e) {
        return false;
    }

    private static boolean reaches(ServerPlayer p, LivingEntity e) {
        return false;
    }

    private static double weight(LivingEntity e) {
        return 0;
    }

    public static void use(ServerPlayer p, ItemStack stack, String id, boolean sneak) {
    }

    private static boolean crook(ServerPlayer p) {
        return false;
    }

    private static void flail(ServerPlayer p) {
    }

    private static void feather(ServerPlayer p) {
    }

    private static void sleep(ServerPlayer p, ItemStack stack) {
    }

    public static void carry(ServerPlayer p, ItemStack stack) {
    }

    private static CompoundTag kept(ServerPlayer p) {
        return null;
    }

    private static long rest(ServerPlayer p) {
        return 0;
    }

    private static void resume(ServerPlayer p) {
    }

    private static ItemStack ankh(ServerPlayer p) {
        return null;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void death(LivingDeathEvent event) {
    }

    private static boolean desert(ServerPlayer p, DamageSource source) {
        return false;
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent event) {
    }

    @SubscribeEvent
    public static void join(PlayerEvent.PlayerLoggedInEvent event) {
    }

    @SubscribeEvent
    public static void back(PlayerEvent.PlayerRespawnEvent event) {
    }
}
