package dev.timorousshadow.steelfront.gear;

import com.google.gson.reflect.TypeToken;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.net.GearPackets;
import dev.timorousshadow.steelfront.net.Net;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Gear {
    public enum Slot {
        HEAD("Head"), FACE("Face"), VEST("Vest"), BACK("Back"), UNIFORM("Uniform");

        public final String label;

        Slot(String label) {
            this.label = label;
        }
    }

    public static class Spec {
        public String name, info;
        public Slot slot;
        public float protect, weight, rad, fire;
    }

    public static class Kit {
        public String name, info;
        public List<String> items;
    }

    public record Stats(float protect, float weight, float rad, float fire) {
        public float slow() {
            return Math.min(0.32f, Math.max(0, weight - 5) * 0.0075f);
        }
    }

    public static final Map<String, Spec> SPECS = Specs.read("gear.json", new TypeToken<LinkedHashMap<String, Spec>>() {}.getType());
    public static final List<Kit> KITS = Specs.read("kits.json", new TypeToken<List<Kit>>() {}.getType());
    private static final String[] BARE = {"", "", "", "", ""};
    private static final Map<UUID, String[]> WORN = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> STATE = new ConcurrentHashMap<>();
    private static final UUID MOD = UUID.fromString("0d9f7c1e-6a52-4a53-9ac0-6a4b0a5d7f11");
    private static final String TAG = "SteelfrontGear";
    public static final int NVG = 1, CHUTE = 2, MUSIC = 4, PLAIN = 8, ARMOUR = 16;
    private static final java.util.Set<UUID> LOANED = new java.util.HashSet<>();

    private Gear() {
    }

    public static void lend(net.minecraft.server.level.ServerPlayer player) {
    }

    public static void hide(ServerPlayer player, int what) {
    }

    private static void hidden(ServerPlayer player) {
    }

    public static void mark(ServerPlayer player, int flag, boolean on) {
    }

    public static void listen(ServerPlayer player, boolean on) {
    }

    public static String[] worn(Player player) {
        return WORN.getOrDefault(player.getUUID(), BARE);
    }

    public static boolean wears(Player player, String id) {
        return Arrays.asList(worn(player)).contains(id);
    }

    public static boolean state(Player player, int flag) {
        return (STATE.getOrDefault(player.getUUID(), 0) & flag) != 0;
    }

    public static Stats stats(String[] ids) {
        float protect = 0;
        float weight = 0;
        float rad = 1;
        float fire = 1;
        for (String id : ids) {
            Spec spec = SPECS.get(id);
            if (spec != null) {
                protect += spec.protect;
                weight += spec.weight;
                rad *= 1 - spec.rad;
                fire *= 1 - spec.fire;
            }
        }
        return new Stats(Math.min(70, protect), weight, 1 - rad, 1 - fire);
    }

    public static void show(UUID player, List<String> ids, int state) {
        WORN.put(player, ids.toArray(String[]::new));
        STATE.put(player, state);
    }

    public static void clear() {
        WORN.clear();
        STATE.clear();
    }

    static CompoundTag store(Player player) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(Player.PERSISTED_NBT_TAG)) {
            data.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        }
        return data.getCompound(Player.PERSISTED_NBT_TAG);
    }

    private static void save(ServerPlayer player, String[] ids) {
    }

    private static void send(ServerPlayer player) {
    }

    private static GearPackets.Worn packet(ServerPlayer player) {
        return null;
    }

    private static void flag(ServerPlayer player, int flag, boolean on) {
    }

    private static ItemStack take(ServerPlayer player, String id) {
        return null;
    }

    private static ItemStack off(ServerPlayer player, String[] ids, int slot) {
        return null;
    }

    private static void on(ServerPlayer player, String[] ids, int slot, String id, ItemStack stack) {
    }

    private static void give(ServerPlayer player, ItemStack stack) {
    }

    public static boolean wear(ServerPlayer player, String id) {
        return false;
    }

    public static void remove(ServerPlayer player, int slot) {
    }

    public static boolean ready(Player player, Kit kit) {
        String[] ids = worn(player);
        for (int i = 0; i < ids.length; i++) {
            String id = kit.items.get(i);
            if (!id.isEmpty() && !ids[i].equals(id) && !player.getAbilities().instabuild && player.getInventory().countItem(Content.item(id)) == 0) {
                return false;
            }
        }
        return true;
    }

    public static boolean kit(ServerPlayer player, int index) {
        return false;
    }

    public static void toggle(ServerPlayer player) {
    }

    private static void rustle(ServerPlayer player, float weight) {
    }

    private static void restore(Player entity) {
        if (entity instanceof ServerPlayer player) {
            String[] ids = BARE.clone();
            ListTag list = store(player).getList(TAG, Tag.TAG_STRING);
            for (int i = 0; i < Math.min(ids.length, list.size()); i++) {
                ids[i] = SPECS.containsKey(list.getString(i)) ? list.getString(i) : "";
            }
            STATE.remove(player.getUUID());
            save(player, ids);
        }
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        restore(event.getEntity());
        if (event.getEntity() instanceof ServerPlayer player) {
            hidden(player);
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        restore(event.getEntity());
        if (event.getEntity() instanceof ServerPlayer player) {
            hidden(player);
        }
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        restore(event.getEntity());
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        WORN.remove(event.getEntity().getUUID());
        STATE.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void track(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer other && event.getEntity() instanceof ServerPlayer viewer) {
            Net.toPlayer(viewer, packet(other));
        }
    }

    @SubscribeEvent
    public static void drops(LivingDropsEvent event) {
    }

    public static float reduce(Stats stats, boolean bypass, boolean fire, float amount) {
        return 0;
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent event) {
    }

    @SubscribeEvent
    public static void seen(LivingEvent.LivingVisibilityEvent event) {
        if (event.getEntity() instanceof Player player && wears(player, "uniform_ghillie")) {
            event.modifyVisibility(0.5);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (state(player, NVG) && player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, false, false));
        }
        boolean open = state(player, CHUTE);
        boolean pack = wears(player, "pack_parachute") || dev.timorousshadow.steelfront.world.SafeZone.jumps(player) || open && LOANED.contains(player.getUUID());
        if (!open && pack && player.fallDistance > 7 && !player.getAbilities().flying && !player.isPassenger() && !player.isFallFlying()) {
            flag(player, CHUTE, true);
            if (!wears(player, "pack_parachute")) {
                LOANED.add(player.getUUID());
            }
            player.level().playSound(null, player.blockPosition(), Content.sound("chute"), SoundSource.PLAYERS, 2, 1);
        } else if (open && (!pack || player.onGround() || player.isInWater() || player.isPassenger() || player.getAbilities().flying)) {
            flag(player, CHUTE, false);
            LOANED.remove(player.getUUID());
            player.removeEffect(MobEffects.SLOW_FALLING);
        } else if (open) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 12, 0, false, false));
            player.fallDistance = 0;
        }
    }
}
