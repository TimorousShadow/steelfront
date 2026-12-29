package dev.timorousshadow.steelfront.screen;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.essentials.Commands;
import dev.timorousshadow.steelfront.music.Music;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.ScreenPackets;
import dev.timorousshadow.steelfront.essentials.Panel;
import dev.timorousshadow.steelfront.tech.BigScreenBlock;
import dev.timorousshadow.steelfront.tech.BigScreenEntity;
import dev.timorousshadow.steelfront.tech.ComputerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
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
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Screens {
    public record Clip(String id, String title, float length, boolean sound, String by, String name, String state, float part) {
        public boolean ready() {
            return state.equals("ready");
        }
    }

    public static final class Deck {
        public final GlobalPos at;
        public int wide, high, volume = 70;
        public String video = "";
        public final List<String> queue = new ArrayList<>();
        long start, held = -1;
        final Set<UUID> told = new HashSet<>();
        int alone;

        Deck(GlobalPos at) {
            this.at = at;
        }

        public long elapsed() {
            return held >= 0 ? held : System.currentTimeMillis() - start;
        }

        public boolean paused() {
            return held >= 0;
        }

        public void jump(long to) {
            start = System.currentTimeMillis() - to;
            held = held >= 0 ? to : -1;
        }
    }

    private static final int SEE = 128, REACH = 64, QUEUE = 30;
    private static final String FROM = System.getProperty("steelfront.videos", "http://127.0.0.1:8976");
    private static final Map<GlobalPos, Deck> DECKS = new HashMap<>();
    private static final Map<UUID, Integer> LINKS = new HashMap<>();
    private static final SecureRandom RANDOM = new SecureRandom();
    public static volatile Map<String, Clip> library = Map.of();
    public static volatile JsonObject log = new JsonObject();
    private static volatile boolean asking;
    private static HttpClient client;

    private Screens() {
    }

    private static CompletableFuture<HttpResponse<String>> send(String path, String body) {
        return null;
    }

    private static JsonObject by(ServerPlayer p) {
        return null;
    }

    private static String cut(JsonObject o, String key, int most) {
        return null;
    }

    public static CompletableFuture<Void> refresh() {
        return null;
    }

    public static void history() {
    }

    public static void rule(ServerPlayer p, String act, String site, Consumer<String> done) {
    }

    public static BigScreenEntity.Wall wall(ServerLevel level, BlockPos pos) {
        return null;
    }

    public static Deck deck(ServerLevel level, BigScreenEntity.Wall wall) {
        return null;
    }

    private static List<ScreenPackets.Place> places(ServerPlayer p, BlockPos from) {
        return null;
    }

    private static void shelf(ServerPlayer p, BlockPos from, boolean show) {
    }

    public static void open(ServerPlayer p, BlockPos from) {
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

    public static void next(Deck d) {
    }

    private static void say(ServerPlayer p, String text) {
    }

    private static void played(ServerPlayer p, Deck d) {
    }

    private static boolean reaches(ServerPlayer p, BlockPos from) {
        return false;
    }

    public static void order(ServerPlayer p, ScreenPackets.Order o) {
    }

    private static void door(ServerPlayer p) {
    }

    public static boolean step(MinecraftServer server, Deck d) {
        return false;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    @SubscribeEvent
    public static void joined(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
    }
}
