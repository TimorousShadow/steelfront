package dev.timorousshadow.steelfront.music;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.essentials.Commands;
import dev.timorousshadow.steelfront.essentials.Panel;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.net.MusicPackets;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.world.SafeZone;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Music {
    public record Track(String id, String title, String artist, String style, float length, UUID by, String name, boolean cover) {
    }

    public static final class Deck {
        final GlobalPos at;
        public String song = "";
        public final List<String> queue = new ArrayList<>();
        public final List<String> past = new ArrayList<>();
        public int mode, volume = 60, face = -1;
        public List<Integer> tone = Equalizer.FLAT;
        long start, held = -1;
        public List<BlockPos> speakers = List.of();
        final Set<UUID> told = new HashSet<>();
        int alone;

        Deck(GlobalPos at) {
            this.at = at;
        }

        public long elapsed() {
            return held >= 0 ? held : System.currentTimeMillis() - start;
        }

        public void jump(long to) {
            start = System.currentTimeMillis() - to;
        }
    }

    private static final int HEAR = 96, WIRE = 48, QUEUE = 50;
    private static final String FROM = System.getProperty("steelfront.library", "http://127.0.0.1:8974"), PAGE = System.getProperty("steelfront.musicpage", "https://songs.steelfront.xyz/music/");
    private static final Map<GlobalPos, Deck> DECKS = new HashMap<>();
    private static final Map<UUID, Integer> LINKS = new HashMap<>();
    private static final SecureRandom RANDOM = new SecureRandom();
    public static volatile Map<String, Track> library = Map.of();
    private static volatile boolean asking;
    private static HttpClient client;

    private Music() {
    }

    private static CompletableFuture<HttpResponse<String>> send(String path, String body) {
        return null;
    }

    public static void refresh() {
    }

    private static String cut(JsonObject o, String key, int most) {
        return null;
    }

    public static Deck deck(Level level, BlockPos pos) {
        return null;
    }

    public static boolean may(ServerPlayer p, BlockPos pos) {
        return false;
    }

    public static void open(ServerPlayer p, BlockPos pos) {
    }

    private static void shelf(ServerPlayer p, BlockPos pos, boolean show) {
    }

    private static void show(ServerPlayer p, Deck d) {
    }

    private static List<ServerPlayer> near(MinecraftServer server, Deck d) {
        return null;
    }

    private static void tell(MinecraftServer server, Deck d) {
    }

    public static void start(Deck d, String id) {
    }

    public static void next(Deck d, boolean skipped) {
    }

    private static void say(ServerPlayer p, String text) {
    }

    public static void pocket(ServerPlayer p) {
    }

    private static boolean reaches(ServerPlayer p, BlockPos pos) {
        return false;
    }

    public static void batch(ServerPlayer p, MusicPackets.Batch b) {
    }

    public static void order(ServerPlayer p, MusicPackets.Order o) {
    }

    private static void wire(ServerLevel level, Deck d) {
    }

    private static boolean carries(ServerPlayer p) {
        return false;
    }

    @SubscribeEvent
    public static void watched(net.minecraftforge.event.level.ChunkWatchEvent.Watch event) {
    }

    public static boolean step(MinecraftServer server, Deck d) {
        return false;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    @SubscribeEvent
    public static void joined(PlayerEvent.PlayerLoggedInEvent event) {
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
    }

    private static int link(CommandSourceStack source) throws CommandSyntaxException {
        return 0;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }
}
