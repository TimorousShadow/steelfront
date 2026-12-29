package dev.timorousshadow.steelfront.faction;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.economy.Wardrobe;
import dev.timorousshadow.steelfront.faction.Faction.Relation;
import dev.timorousshadow.steelfront.net.CardPacket;
import dev.timorousshadow.steelfront.net.ChatPacket;
import dev.timorousshadow.steelfront.net.FactionPacket;
import dev.timorousshadow.steelfront.net.Net;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class FactionEvents {
    public enum Channel { GLOBAL, LOCAL, FACTION, ALLY }

    private static final String CHANNEL = "SteelfrontChannel", LAND = "SteelfrontLand";

    private FactionEvents() {
    }

    public static Channel channel(Player player) {
        return Channel.values()[Math.floorMod(player.getPersistentData().getInt(CHANNEL), Channel.values().length)];
    }

    public static Channel voice(ServerPlayer from) {
        return null;
    }

    public static boolean hears(ServerPlayer from, ServerPlayer to, Channel channel) {
        return false;
    }

    public static void channel(Player player, Channel channel) {
        player.getPersistentData().putInt(CHANNEL, channel.ordinal());
    }

    public static MutableComponent title(ServerPlayer player) {
        return null;
    }

    public static void cards(MinecraftServer server) {
    }

    @SubscribeEvent
    public static void fresh(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.getServer().getTickCount() % 300 == 150) {
            cards(event.getServer());
        }
    }

    public static String symbols(String text) {
        return dev.timorousshadow.steelfront.net.Emotes.signs(text);
    }

    public static MutableComponent said(ServerPlayer from, Component message) {
        return null;
    }

    public static void sync(MinecraftServer server) {
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
        FactionCommands.register(event.getDispatcher());
        FactionAdmin.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void join(PlayerEvent.PlayerLoggedInEvent event) {
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.Clone event) {
        for (String key : List.of(CHANNEL, LAND)) {
            if (event.getOriginal().getPersistentData().contains(key)) {
                event.getEntity().getPersistentData().put(key, event.getOriginal().getPersistentData().get(key).copy());
            }
        }
    }

    @SubscribeEvent
    public static void tab(PlayerEvent.TabListNameFormat event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            event.setDisplayName(title(player));
        }
    }

    @SubscribeEvent
    public static void chat(ServerChatEvent event) {
    }

    private static boolean barred(Player player, BlockPos pos) {
        return false;
    }

    @SubscribeEvent
    public static void dig(BlockEvent.BreakEvent event) {
    }

    @SubscribeEvent
    public static void build(BlockEvent.EntityPlaceEvent event) {
    }

    @SubscribeEvent
    public static void open(PlayerInteractEvent.RightClickBlock event) {
    }

    @SubscribeEvent
    public static void explode(ExplosionEvent.Detonate event) {
    }

    @SubscribeEvent
    public static void hurt(LivingAttackEvent event) {
    }

    @SubscribeEvent
    public static void death(LivingDeathEvent event) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
    }
}
