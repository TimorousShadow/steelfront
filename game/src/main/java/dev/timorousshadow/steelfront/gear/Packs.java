package dev.timorousshadow.steelfront.gear;

import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAmmoBox;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Specs;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;

public final class Packs {
    private static final Map<String, Integer> SIZES = Map.of("pack_field", 27, "pack_assault", 18, "pack_ammo", 18, "pack_radio", 9, "vest_rig", 9);
    private static final String INSIDE = "SteelfrontPack", WORN = "SteelfrontPacks";

    private Packs() {
    }

    public static int size(String id) {
        return SIZES.getOrDefault(id, 0);
    }

    public static boolean fits(String id, ItemStack stack) {
        if (!stack.getItem().canFitInsideContainerItems()) {
            return false;
        }
        if (!id.equals("pack_ammo")) {
            return true;
        }
        var key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return stack.getItem() instanceof IAmmo || stack.getItem() instanceof IAmmoBox || key != null && Specs.ROUNDS.containsKey(key.getPath());
    }

    public static ListTag inside(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getList(INSIDE, Tag.TAG_COMPOUND) : new ListTag();
    }

    static ItemStack filled(String id, ListTag items) {
        ItemStack stack = new ItemStack(Content.item(id));
        if (!items.isEmpty()) {
            stack.getOrCreateTag().put(INSIDE, items);
        }
        return stack;
    }

    private static CompoundTag worn(ServerPlayer player) {
        return null;
    }

    static void put(ServerPlayer player, Gear.Slot slot, ListTag items) {
    }

    static ListTag pull(ServerPlayer player, Gear.Slot slot) {
        return null;
    }

    static void close(ServerPlayer player) {
    }

    private static SimpleContainer load(ServerPlayer player, Gear.Slot slot, int size) {
        return null;
    }

    public static PackMenu menu(int id, ServerPlayer player) {
        return null;
    }

    public static boolean open(ServerPlayer player) {
        return false;
    }
}
