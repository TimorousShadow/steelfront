package dev.timorousshadow.steelfront.essentials;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.essentials.Records.Place;
import dev.timorousshadow.steelfront.faction.FactionEvents;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Watch {
    public static final int WAIT = 60, FIGHT = 300, IDLE = 6000;

    private record Trip(Supplier<Place> to, String label, Vec3 from, int due) {
    }

    private static final Map<UUID, Trip> TRIPS = new HashMap<>();
    private static final Map<UUID, Integer> FOUGHT = new HashMap<>();
    private static final Map<UUID, float[]> LOOK = new HashMap<>();
    private static final Map<UUID, Integer> MOVED = new HashMap<>();
    static final Map<UUID, Vec3> FROZEN = new HashMap<>();
    static final Map<UUID, UUID> REPLY = new HashMap<>();
    static final Set<UUID> AWAY = new HashSet<>();
    private static final Map<UUID, Integer> HIT = new HashMap<>(), LEFT = new HashMap<>(), CRIED = new HashMap<>();
    private static final Map<UUID, String> REASON = new HashMap<>();

    private Watch() {
    }

    public static boolean fighting(ServerPlayer player) {
        return false;
    }

    public static boolean busy(ServerPlayer player) {
        return false;
    }

    public static String leave(ServerPlayer player, String reason) {
        return null;
    }

    private static void notice(ServerPlayer from, ServerPlayer to) {
    }

    public static boolean mentions(String text, String name) {
        return false;
    }

    public static void mentioned(ServerPlayer from, String text) {
    }

    public static String travel(ServerPlayer player, Supplier<Place> to, String label) {
        return null;
    }

    private static boolean open(ServerLevel level, BlockPos pos) {
        return false;
    }

    static String arrive(ServerPlayer player, Place to, String label) {
        return null;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
    }

    public static boolean isAway(UUID player) {
        return false;
    }

    static void away(ServerPlayer player, boolean away) {
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void tab(PlayerEvent.TabListNameFormat event) {
    }

    @SubscribeEvent
    public static void damage(LivingDamageEvent event) {
    }

    @SubscribeEvent
    public static void death(LivingDeathEvent event) {
    }

    @SubscribeEvent
    public static void join(PlayerEvent.PlayerLoggedInEvent event) {
    }

    @SubscribeEvent
    public static void leave(PlayerEvent.PlayerLoggedOutEvent event) {
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
    }

    static String muted(ServerPlayer player) {
        return null;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void chat(ServerChatEvent event) {
    }

    @SubscribeEvent
    public static void command(CommandEvent event) {
    }
}
