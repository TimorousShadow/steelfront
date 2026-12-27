package dev.timorousshadow.steelfront.essentials;

import com.google.gson.reflect.TypeToken;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.quest.Quests;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Reminders {
    public static class Tip {
        public String text, command, when = "";
    }

    public static final List<Tip> ALL = Specs.read("tips.json", new TypeToken<List<Tip>>() {}.getType());
    private static final int EVERY = 20 * 60 * 7;
    private static final Map<UUID, Deque<Integer>> SENT = new HashMap<>();

    private Reminders() {
    }

    private static CompoundTag kept(ServerPlayer player) {
        return null;
    }

    public static MutableComponent line(Tip tip) {
        return null;
    }

    public static Tip next(ServerPlayer player) {
        return null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
    }

    @SubscribeEvent
    public static void leave(PlayerEvent.PlayerLoggedOutEvent event) {
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }
}
