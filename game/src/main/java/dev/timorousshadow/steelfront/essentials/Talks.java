package dev.timorousshadow.steelfront.essentials;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.faction.FactionEvents.Channel;
import dev.timorousshadow.steelfront.net.ChatPacket;
import dev.timorousshadow.steelfront.net.Emotes;
import dev.timorousshadow.steelfront.net.Net;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Talks {
    private static final Pattern MARK = Pattern.compile("(https?://\\S+)|`([^`]+)`|\\*\\*(.+?)\\*\\*(?!\\*)|__(.+?)__|~~(.+?)~~|\\|\\|(.+?)\\|\\||\\*(?=\\S)(.+?)(?<=\\S)\\*");
    private static final int KEEP = 300, EACH = 3, KINDS = 8;
    private static final long GIF = 8000;
    private static final Map<Integer, Said> SAID = new LinkedHashMap<>();
    private static final Map<UUID, Integer> ANSWER = new HashMap<>();
    private static final Map<UUID, long[]> PACE = new HashMap<>();
    private static final Map<UUID, Long> GIFS = new HashMap<>();
    private static final Map<UUID, Long> TYPED = new HashMap<>();
    private static int next;

    private static final class Said {
        String name, text;
        final Set<UUID> heard = new HashSet<>();
        final Map<Integer, Set<UUID>> marks = new TreeMap<>();
    }

    private Talks() {
    }

    public static MutableComponent markdown(String text) {
        return null;
    }

    private static MutableComponent plain(String text, Style style) {
        return null;
    }

    private static MutableComponent markdown(String text, Style style, int deep) {
        return null;
    }

    public static boolean early(ServerPlayer from, String text) {
        return false;
    }

    public static boolean quiet(ServerPlayer from) {
        return false;
    }

    public static void typing(ServerPlayer from, boolean on) {
    }

    public static void send(ServerPlayer from, Channel channel, Component line, String text, List<ServerPlayer> to) {
    }

    public static void answer(ServerPlayer player, int id) {
    }

    public static boolean toggle(Map<Integer, Set<UUID>> marks, UUID who, int emote) {
        return false;
    }

    public static void react(ServerPlayer player, int id, int emote) {
    }

    @SubscribeEvent
    public static void leave(PlayerEvent.PlayerLoggedOutEvent event) {
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
    }
}
