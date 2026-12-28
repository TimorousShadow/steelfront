package dev.timorousshadow.steelfront.essentials;

import dev.timorousshadow.steelfront.net.Emotes;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class Media {
    private static final long WAIT = 4000;
    private static final Map<UUID, Long> LAST = new HashMap<>();
    private static HttpClient client;

    private Media() {
    }

    public static void posted(ServerPlayer from, String text) {
    }

    private static void tell(ServerPlayer to, String text) {
    }
}
