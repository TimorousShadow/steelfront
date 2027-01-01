package dev.timorousshadow.steelfront.god;

import dev.timorousshadow.steelfront.Content;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GodItems {
    public static final List<String> IDS = List.of("osiris_crook", "osiris_flail", "maat_feather", "ankh_of_return", "scarab_charm", "atef_crown");
    private static final Map<String, RegistryObject<Item>> ITEM = new LinkedHashMap<>();

    private GodItems() {
    }

    public static void register() {
        add("osiris_crook", "Use: pull whoever you look at toward you.", "Reaches 18 blocks. Ready again after 12 seconds.");
        add("osiris_flail", "Use: a wide sweep that throws enemies back.", "Ready again after 6 seconds.");
        add("maat_feather", "Use: leap, then fall slowly for 8 seconds.", "Ready again after 20 seconds.");
        add("ankh_of_return", "Carry it: saves you from death once, with 8 hearts.", "Breaks when it saves you. Works once every 10 minutes.");
        add("scarab_charm", "Carry it: shows nearby ores every 30 seconds.", "Use: put the scarab to sleep or wake it.");
        add("atef_crown", "Wear it on your head.", "25% less damage from falls and from the desert.");
        MinecraftForge.EVENT_BUS.register(GodPowers.class);
    }

    private static void add(String id, String... lines) {
        Content.relic(id, () -> id.equals("atef_crown") ? new GodItem.Crown(id, lines) : new GodItem(id, lines));
        ITEM.put(id, Content.RELIC.remove(id));
    }

    public static Item item(String id) {
        return ITEM.get(id).get();
    }

    public static ItemStack stack(String id) {
        return ITEM.containsKey(id) ? new ItemStack(item(id)) : ItemStack.EMPTY;
    }
}
