package dev.timorousshadow.steelfront.lock;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import dev.timorousshadow.steelfront.Steelfront;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.DEDICATED_SERVER)
public final class Link {
    private static final String FROM = System.getProperty("steelfront.link", "http://127.0.0.1:8975");
    private static HttpClient client;

    private Link() {
    }

    private static CompletableFuture<JsonObject> send(String path, UUID id, String name, boolean fresh) {
        return null;
    }

    static void ask(ServerPlayer player, boolean fresh, Consumer<String> then) {
    }

    private static int look(CommandSourceStack source, GameProfile who, boolean drop) {
        return 0;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }
}
