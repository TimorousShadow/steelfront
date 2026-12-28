package dev.timorousshadow.steelfront.lock;

import com.mojang.logging.LogUtils;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.SealPackets;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.DEDICATED_SERVER)
public final class Gate {
    private static final int PATIENCE = 1200, LINKING = 12000;
    private static final Map<UUID, Guest> GUESTS = new ConcurrentHashMap<>();
    private static PrivateKey identity;
    private static byte[] content;

    private static final class Guest {
        final byte[] challenge = Seal.random(32);
        byte[] secret, transcript;
        boolean passed, linked;
        int age, wait;
        boolean refused;
        net.minecraft.world.phys.Vec3 stand;
    }

    private Gate() {
    }

    public static boolean closed(ServerPlayer player) {
        return false;
    }

    @SubscribeEvent
    public static void start(ServerAboutToStartEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
    }

    private static void link(ServerPlayer player, Guest guest) {
    }

    private static void hold(ServerPlayer player, Guest guest) {
    }

    private static boolean waits(net.minecraft.world.entity.Entity entity) {
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void touch(net.minecraftforge.event.entity.player.PlayerInteractEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void dig(net.minecraftforge.event.level.BlockEvent.BreakEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hit(net.minecraftforge.event.entity.player.AttackEntityEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hurt(net.minecraftforge.event.entity.living.LivingAttackEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void drop(net.minecraftforge.event.entity.item.ItemTossEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void take(net.minecraftforge.event.entity.player.EntityItemPickupEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void order(net.minecraftforge.event.CommandEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void talk(net.minecraftforge.event.ServerChatEvent event) {
    }

    private static void refuse(ServerPlayer player, String why) {
    }

    private static void refuse(ServerPlayer player, String why, String message) {
    }

    public static void open(SealPackets.Open packet, ServerPlayer player) {
    }

    public static void proof(SealPackets.Proof packet, ServerPlayer player) {
    }
}
