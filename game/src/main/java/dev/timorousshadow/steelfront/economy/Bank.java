package dev.timorousshadow.steelfront.economy;

import dev.timorousshadow.steelfront.essentials.Records;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.fml.loading.FMLPaths;

public class Bank extends SavedData {
    public static final String CENTRAL = "bank", HOLD = "hold";
    public static final long START = 500, DAY = 86_400_000L, MOST = 1_000_000_000_000L, SOLD = 5000;
    private static final int KEEP = 4000;
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static final ExecutorService DISK = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Steelfront ledger");
        t.setDaemon(true);
        return t;
    });

    public record Entry(long time, String from, String to, long amount, String kind, String note) {
    }

    public enum State { OFFER, OPEN, LATE, PAID }

    public static class Loan {
        public int id, days;
        public String lender, borrower;
        public long amount, owed, taken, due, grown;
        public double rate;
        public State state = State.OFFER;
    }

    public static class Lot {
        public int id;
        public UUID seller, bidder;
        public String sellerName = "", bidderName = "";
        public ItemStack item = ItemStack.EMPTY;
        public long start, buyout, bid, ends;
    }

    public final Map<String, Long> accounts = new HashMap<>();
    public final Deque<Entry> ledger = new ArrayDeque<>();
    public final Map<Integer, Loan> loans = new java.util.TreeMap<>();
    public final Map<Integer, Lot> lots = new java.util.TreeMap<>();
    public final Map<UUID, List<ItemStack>> mail = new HashMap<>();
    public final Map<UUID, long[]> sold = new HashMap<>();
    public double loanRate = 4, savingRate = 0.5;
    private long paid;
    private int next = 1;

    public static Bank of(MinecraftServer server) {
        return null;
    }

    public static String key(UUID player) {
        return null;
    }

    public static String key(Faction faction) {
        return null;
    }

    private static UUID id(String key) {
        return null;
    }

    public static String name(MinecraftServer server, String key) {
        return null;
    }

    public long balance(String key) {
        return 0;
    }

    private void shift(String from, String to, long amount, String kind, String note) {
    }

    public String move(String from, String to, long amount, String kind, String note) {
        return null;
    }

    public boolean late(String key) {
        return false;
    }

    public long limit(MinecraftServer server, String key) {
        return 0;
    }

    public String borrow(MinecraftServer server, String borrower, long amount, int days) {
        return null;
    }

    private Loan write(String lender, String borrower, long amount, double rate, int days) {
        return null;
    }

    public String offer(String lender, String borrower, long amount, double rate, int days) {
        return null;
    }

    public String open(Loan loan) {
        return null;
    }

    public String repay(Loan loan, long amount) {
        return null;
    }

    public void day(MinecraftServer server, long now) {
    }

    public void closed(MinecraftServer server, Faction faction, UUID leader) {
    }

    public String list(ServerPlayer player, ItemStack stack, long start, long buyout, int hours) {
        return null;
    }

    public static long least(Lot lot) {
        return 0;
    }

    public String bid(MinecraftServer server, ServerPlayer player, Lot lot, long amount) {
        return null;
    }

    public String withdraw(ServerPlayer player, Lot lot, boolean staff) {
        return null;
    }

    private void post(UUID to, ItemStack stack) {
    }

    public void settle(MinecraftServer server, long now) {
    }

    public int collect(ServerPlayer player) {
        return 0;
    }

    static void tell(MinecraftServer server, String key, String text) {
    }

    public static String cash(long amount) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public static Bank load(CompoundTag tag) {
        return null;
    }
}
