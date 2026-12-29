package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.faction.FactionEvents.Channel;
import dev.timorousshadow.steelfront.net.ChatPacket;
import dev.timorousshadow.steelfront.net.Net;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;

public final class Typing {
    private static final long STAY = 6000, AGAIN = 2500, STILL = 5000;
    private static final Map<UUID, Who> NOW = new LinkedHashMap<>();
    private static String last = "";
    private static long changed, sent;
    private static boolean on;

    private record Who(String name, Channel channel, long until) {
    }

    private Typing() {
    }

    public static void take(ChatPacket.Typist p) {
        Minecraft mc = Minecraft.getInstance();
        if (!p.on() || mc.isBlocked(p.who())) {
            NOW.remove(p.who());
        } else {
            NOW.put(p.who(), new Who(p.name(), p.channel(), Util.getMillis() + STAY));
        }
    }

    static void stop(UUID who) {
        NOW.remove(who);
    }

    static void clear() {
        NOW.clear();
        on = false;
        last = "";
    }

    static Channel channel(UUID who) {
        Who w = NOW.get(who);
        return w == null || w.until < Util.getMillis() ? null : w.channel;
    }

    static String line(Channel only) {
        long now = Util.getMillis();
        List<String> names = NOW.values().stream().filter(w -> w.until >= now && (only == null || w.channel == only)).map(Who::name).toList();
        return switch (names.size()) {
            case 0 -> "";
            case 1 -> names.get(0) + " is typing";
            case 2 -> names.get(0) + " and " + names.get(1) + " are typing";
            default -> names.size() + " people are typing";
        };
    }

    static float dot(int i) {
        double wave = Math.sin(Util.getMillis() / 180.0 - i * 0.9);
        return (float) Math.max(0, wave);
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            if (on || !NOW.isEmpty()) {
                clear();
            }
            return;
        }
        long now = Util.getMillis();
        NOW.values().removeIf(w -> w.until < now);
        String text = mc.screen instanceof ChatScreen ? Chat.typed(mc) : "";
        if (!text.equals(last)) {
            last = text;
            changed = now;
        }
        boolean writes = !text.isBlank() && !text.startsWith("/") && now - changed < STILL;
        if (writes && (!on || now - sent > AGAIN)) {
            Net.toServer(new ChatPacket.Typing(true));
            sent = now;
        } else if (!writes && on) {
            Net.toServer(new ChatPacket.Typing(false));
        }
        on = writes;
    }
}
