package dev.timorousshadow.steelfront.essentials;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.economy.Bank;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.FactionEvents;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.faction.Ranks;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.StaffPacket;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Staff {
    private static final String KEY = "SteelfrontDuty";
    private static final Set<UUID> HIDDEN = new HashSet<>();
    private static final Map<UUID, UUID> WATCHING = new HashMap<>();
    private static final Map<UUID, Long> SPOKE = new HashMap<>();
    private static boolean locked;
    private static int slow;

    private Staff() {
    }

    public static boolean duty(Player player) {
        return false;
    }

    public static boolean hidden(UUID player) {
        return false;
    }

    public static boolean sees(ServerPlayer viewer, UUID target) {
        return false;
    }

    public static ServerPlayer watching(ServerPlayer player) {
        return null;
    }

    public static void log(MinecraftServer server, String text) {
    }

    public static void tell(MinecraftServer server, String text) {
    }

    private static String name(ServerPlayer player) {
        return null;
    }

    private static void sync(ServerPlayer player) {
    }

    public static void hide(ServerPlayer player, boolean hide) {
    }

    private static void powers(ServerPlayer player, boolean on) {
    }

    public static String toggle(ServerPlayer player) {
        return null;
    }

    public static String watch(ServerPlayer player, ServerPlayer target) {
        return null;
    }

    public static void stop(ServerPlayer player) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
    }

    @SubscribeEvent
    public static void track(PlayerEvent.StartTracking event) {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void join(PlayerEvent.PlayerLoggedInEvent event) {
    }

    @SubscribeEvent
    public static void leave(PlayerEvent.PlayerLoggedOutEvent event) {
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.Clone event) {
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
    }

    private static boolean idle(Player player) {
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void dig(BlockEvent.BreakEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void use(PlayerInteractEvent.RightClickBlock event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void use(PlayerInteractEvent.RightClickItem event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void use(PlayerInteractEvent.EntityInteract event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hit(AttackEntityEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void harm(LivingAttackEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void grab(EntityItemPickupEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void toss(ItemTossEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void chat(ServerChatEvent event) {
    }

    public static String chatLock(MinecraftServer server, String by) {
        return null;
    }

    public static String slow(MinecraftServer server, String by, int seconds) {
        return null;
    }

    public static boolean chatLocked() {
        return false;
    }

    public static int slowed() {
        return 0;
    }

    public static String inventory(ServerPlayer player, ServerPlayer to, boolean ender) {
        return null;
    }

    private static void line(ServerPlayer to, String name, String value) {
    }

    private static void about(ServerPlayer player, ServerPlayer to) {
    }

    private static boolean outranks(ServerPlayer player, ServerPlayer to) {
        return false;
    }

    private interface Do {
        String run(ServerPlayer player, com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException;
    }

    private static com.mojang.brigadier.Command<CommandSourceStack> act(Do act) {
        return null;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> word(String name) {
        return null;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }
}
