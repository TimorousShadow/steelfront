package dev.timorousshadow.steelfront.essentials;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.net.MovePacket;
import dev.timorousshadow.steelfront.net.Net;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class DevServer {
    private static final String SHARED = System.getProperty("steelfront.shared");
    private static final boolean DEV = "dev".equals(System.getProperty("steelfront.role"));
    private static final int OTHER = Integer.getInteger("steelfront.other", DEV ? 25565 : 25566);
    private static final long PASS = 12 * 3_600_000L, INVITE = 5 * 60_000L;
    private static final Map<UUID, Long> INVITED = new HashMap<>();

    private static final Map<UUID, Integer> REFUSED = new HashMap<>();

    private DevServer() {
    }

    private static Path pass(UUID id) {
        return null;
    }

    public static String write(boolean op, long now) {
        return null;
    }

    public static String write(String kind, long now) {
        return null;
    }

    private static Path badge(UUID id) {
        return null;
    }

    private static boolean tester(UUID id) {
        return false;
    }

    private static int testers(CommandSourceStack source, Collection<com.mojang.authlib.GameProfile> who, boolean add) {
        return 0;
    }

    public static String read(String text, long now) {
        return null;
    }

    private static boolean open() {
        return false;
    }

    private static int move(CommandSourceStack source, Collection<ServerPlayer> players) {
        return 0;
    }

    private static void go(CommandSourceStack source, ServerPlayer player) {
    }

    private static int bring(CommandSourceStack source, Collection<ServerPlayer> targets) {
        return 0;
    }

    private static int invite(CommandSourceStack source, Collection<ServerPlayer> targets) {
        return 0;
    }

    private static int accept(CommandSourceStack source) throws CommandSyntaxException {
        return 0;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }
}
