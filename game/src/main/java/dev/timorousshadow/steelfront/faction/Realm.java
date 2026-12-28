package dev.timorousshadow.steelfront.faction;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.economy.Bank;
import dev.timorousshadow.steelfront.faction.Faction.Relation;
import dev.timorousshadow.steelfront.faction.Faction.Role;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.NoticePacket;
import dev.timorousshadow.steelfront.trade.Treaties;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Realm extends SavedData {
    public enum Kind { SHARED, EMBASSY, RENT }

    public static final int SMALL = 3, LEAGUE = 3, LOG = 200;
    public static final Map<String, Role> RULES = new LinkedHashMap<>(Map.of("build", Role.MEMBER, "vault", Role.MEMBER, "claim", Role.OFFICER, "invite", Role.OFFICER, "visit", Role.OFFICER));
    private static final Map<UUID, Long> WARNED = new HashMap<>();

    public static class Deal {
        public Kind kind;
        public UUID owner, guest;
        public long price, paid;
        public boolean ending;
    }

    public static class State {
        public String capital = "";
        public long moved, risen;
        public UUID lord;
        public final Set<UUID> offered = new LinkedHashSet<>();
        public int name = 100;
        public final Map<String, Role> rules = new HashMap<>();
        public boolean closed;
        public final SimpleContainer vault = new SimpleContainer(54);
        public final List<String> log = new ArrayList<>();
        public final Set<String> posts = new LinkedHashSet<>();
    }

    public static class League {
        public String name = "";
        public final Set<UUID> in = new LinkedHashSet<>(), asked = new LinkedHashSet<>();
    }

    public static class Terms {
        public UUID from, to;
        public long money, when;
        public int days;
        public String text = "";
        public boolean signed;
    }

    public final Map<String, Deal> deals = new HashMap<>();
    public final Map<UUID, State> states = new HashMap<>();
    public final List<League> leagues = new ArrayList<>();
    public final List<Terms> terms = new ArrayList<>();

    public static Realm of(MinecraftServer server) {
        return null;
    }

    public State state(Faction f) {
        return null;
    }

    public static String key(Level level, ChunkPos chunk) {
        return null;
    }

    private static ListTag ids(Set<UUID> all) {
        return null;
    }

    private static void read(CompoundTag tag, String key, Set<UUID> into) {
    }

    public static Realm load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public String visit(Faction mine, Faction ally, UUID who) {
        return null;
    }

    public Role rule(Faction f, String what) {
        return null;
    }

    public Boolean rights(Factions all, UUID player, Faction own, Faction owner, String at) {
        return null;
    }

    public String shield(Factions factions, Faction owner, String at) {
        return null;
    }

    public League league(Faction f) {
        return null;
    }

    public String mayFight(Faction a, Faction b) {
        return null;
    }

    public void broke(MinecraftServer server, Faction f, int cost, String what) {
    }

    public void closed(MinecraftServer server, Faction f, UUID leader) {
    }

    public void settle(MinecraftServer server, long now) {
    }

    public static String place(String at) {
        return null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    private static void say(ServerPlayer p, String text) {
    }

    public static void tell(MinecraftServer server, Faction f, String text) {
    }

    public static void crossed(ServerPlayer p, Faction land, Relation relation) {
    }

    public static class Vault extends ChestMenu {
        private final Realm realm;
        private final UUID faction;
        private final BlockPos at;

        public Vault(int id, Inventory inventory, Realm realm, Faction f, BlockPos at) {
            super(MenuType.GENERIC_9x6, id, inventory, realm.state(f).vault, 6);
            this.realm = realm;
            this.faction = f.id;
            this.at = at;
        }

        private Map<String, Integer> count() {
        return null;
    }

        @Override
        public void clicked(int slot, int button, ClickType type, Player player) {
    }

        @Override
        public boolean stillValid(Player player) {
        return false;
    }
    }

    public static void vault(ServerPlayer p, BlockPos at) {
    }

    private static final com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> TAGS = (c, b) -> null;

    private static RequiredArgumentBuilder<CommandSourceStack, String> tag() {
        return null;
    }

    private interface Act {
        String run(ServerPlayer p, Factions all, Faction f, Realm r, CommandContext<CommandSourceStack> c);
    }

    private static com.mojang.brigadier.Command<CommandSourceStack> act(Role least, Act act) {
        return null;
    }

    private static Faction other(Factions all, Faction mine, CommandContext<CommandSourceStack> c) {
        return null;
    }

    public static String lend(Factions all, Realm r, Faction f, Level level, ChunkPos chunk, Kind kind, Faction guest, long price) {
        return null;
    }

    public static String hire(MinecraftServer server, Factions all, Realm r, Faction f, String at, long now) {
        return null;
    }

    public static String protect(Factions all, Realm r, Faction lord, Faction small) {
        return null;
    }

    public static String enter(Factions all, Realm r, Faction f, League l) {
        return null;
    }

    public static String sign(MinecraftServer server, Factions all, Realm r, Faction f, Faction from, long now) {
        return null;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }

    public int standing(Faction f) {
        return 0;
    }

    private static String lent(ServerPlayer p, Factions all, Faction f, Realm r, CommandContext<CommandSourceStack> c, Kind kind) {
        return null;
    }
}
