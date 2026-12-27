package dev.timorousshadow.steelfront.trade;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.economy.Bank;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.FactionEvents;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.TradePackets;
import dev.timorousshadow.steelfront.net.TradePackets.Act;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Treaties extends SavedData {
    public static class Pact {
        public UUID id = UUID.randomUUID(), from, to, by;
        public boolean peace, active, ending;
        public int days;
        public long money, until, next;
        public ItemStack item = ItemStack.EMPTY;
    }

    private static final int MOST = 6;
    public final List<Pact> all = new ArrayList<>();

    public static Treaties of(MinecraftServer server) {
        return null;
    }

    public static Treaties load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public static boolean peace(MinecraftServer server, Faction a, Faction b) {
        return false;
    }

    private static void tell(MinecraftServer server, Faction f, String text) {
    }

    public static void order(ServerPlayer player, TradePackets.Order o) {
    }

    public static String act(ServerPlayer player, TradePackets.Order o) {
        return null;
    }

    private void drop(MinecraftServer server, Pact p) {
    }

    public void settle(MinecraftServer server, long now) {
    }

    private static String words(Pact p) {
        return null;
    }

    public static void send(ServerPlayer player) {
    }

    @SubscribeEvent
    public static void clock(TickEvent.ServerTickEvent event) {
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }
}
