package dev.timorousshadow.steelfront.arcade;

import dev.timorousshadow.steelfront.net.ArcadePackets.Act;
import dev.timorousshadow.steelfront.net.ArcadePackets.Order;
import dev.timorousshadow.steelfront.net.ArcadePackets.View;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.tech.ComputerEntity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "steelfront")
public class Arcade {
    public static final int GAMES = 6, DUEL = 5, KEPT = 10, TURN = 45 * 20;
    private static final Random RANDOM = new Random();
    private static final Map<UUID, Long> LAST = new HashMap<>();
    private static final List<Match> MATCHES = new ArrayList<>();
    private static UUID waiting;

    public static final class Match {
        final UUID[] who = new UUID[2];
        final String[] name = new String[2];
        final Fleet[] fleet = {new Fleet(RANDOM), new Fleet(RANDOM)};
        final boolean[] ready = new boolean[2];
        int turn = RANDOM.nextInt(2), left = TURN, winner = -1;
        String note = "";
    }

    public static class Scores extends SavedData {
        final Map<Integer, List<CompoundTag>> all = new HashMap<>();

        static Scores of(MinecraftServer server) {
        return null;
    }

        static Scores load(CompoundTag tag) {
            Scores s = new Scores();
            for (int i = 0; i < GAMES; i++) {
                List<CompoundTag> rows = new ArrayList<>();
                tag.getList("G" + i, Tag.TAG_COMPOUND).forEach(t -> rows.add((CompoundTag) t));
                s.all.put(i, rows);
            }
            return s;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            all.forEach((i, rows) -> {
                ListTag list = new ListTag();
                list.addAll(rows);
                tag.put("G" + i, list);
            });
            return tag;
        }

        boolean add(int game, UUID id, String name, int score, boolean sum) {
            List<CompoundTag> rows = all.computeIfAbsent(game, k -> new ArrayList<>());
            CompoundTag mine = rows.stream().filter(t -> t.getUUID("Id").equals(id)).findFirst().orElse(null);
            if (mine != null && !sum && mine.getInt("Score") >= score) {
                return false;
            }
            int total = sum && mine != null ? mine.getInt("Score") + score : score;
            rows.remove(mine);
            CompoundTag t = new CompoundTag();
            t.putUUID("Id", id);
            t.putString("Name", name);
            t.putInt("Score", total);
            rows.add(t);
            rows.sort(Comparator.comparingInt((CompoundTag x) -> x.getInt("Score")).reversed());
            while (rows.size() > (sum ? 200 : KEPT)) {
                rows.remove(rows.size() - 1);
            }
            setDirty();
            return true;
        }
    }

    private static void scores(ServerPlayer p) {
    }

    public static Match match(UUID id) {
        return null;
    }

    public static void order(ServerPlayer p, Order o) {
    }

    private static void seek(ServerPlayer p, Match m) {
    }

    private static void act(ServerPlayer p, Match m, Order o) {
    }

    private static void win(Match m, int side, MinecraftServer server, String note) {
    }

    private static void leave(UUID id, MinecraftServer server) {
    }

    public static CompoundTag view(Match m, int me) {
        return null;
    }

    private static void send(Match m, MinecraftServer server) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }
}
