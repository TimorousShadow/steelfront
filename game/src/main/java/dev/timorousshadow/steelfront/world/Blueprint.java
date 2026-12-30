package dev.timorousshadow.steelfront.world;

import com.google.gson.reflect.TypeToken;
import dev.timorousshadow.steelfront.Specs;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

public class Blueprint {
    public static final List<Blueprint> ALL = Specs.read("blueprints.json", new TypeToken<List<Blueprint>>() {}.getType());

    private static final Map<String, Blueprint> BY_RESULT = new HashMap<>();

    static {
        ALL.forEach(b -> BY_RESULT.putIfAbsent(b.result, b));
    }

    public String result, category;
    public int count = 1;
    public Map<String, Integer> ingredients;

    public ItemStack stack() {
        return new ItemStack(resolve(result), count);
    }

    public int most() {
        return Math.max(64, Math.min(256, 64 * stack().getMaxStackSize() / count));
    }

    public static Item resolve(String id) {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation(id.contains(":") ? id : "steelfront:" + id));
    }

    public static Blueprint of(String id) {
        return BY_RESULT.get(id);
    }

    public static Map<String, Integer> stock(Inventory inventory) {
        Map<String, Integer> stock = new HashMap<>();
        for (Blueprint blueprint : ALL) {
            stock.putIfAbsent(blueprint.result, inventory.countItem(resolve(blueprint.result)));
            blueprint.ingredients.keySet().forEach(id -> stock.computeIfAbsent(id, key -> inventory.countItem(resolve(key))));
        }
        return stock;
    }

    public Map<String, Integer> plan(Map<String, Integer> stock, int times, boolean chain) {
        Map<String, Integer> left = new HashMap<>(stock);
        Map<String, Integer> missing = new TreeMap<>();
        make(left, missing, times, chain, 0);
        if (!missing.isEmpty()) {
            return null;
        }
        Map<String, Integer> change = new TreeMap<>();
        left.forEach((id, count) -> {
            int delta = count - stock.getOrDefault(id, 0);
            if (delta != 0) {
                change.put(id, delta);
            }
        });
        return change;
    }

    public Map<String, Integer> shortage(Map<String, Integer> stock, int times) {
        Map<String, Integer> missing = new TreeMap<>();
        make(new HashMap<>(stock), missing, times, true, 0);
        return missing;
    }

    private void make(Map<String, Integer> left, Map<String, Integer> missing, int times, boolean chain, int depth) {
        ingredients.forEach((id, each) -> {
            int need = each * times;
            int short_ = need - left.getOrDefault(id, 0);
            Blueprint part = of(id);
            if (short_ > 0 && chain && part != null && depth < 8) {
                part.make(left, missing, (short_ + part.count - 1) / part.count, true, depth + 1);
                short_ = need - left.getOrDefault(id, 0);
            }
            if (short_ > 0) {
                missing.merge(id, short_, Integer::sum);
                left.merge(id, short_, Integer::sum);
            }
            left.merge(id, -need, Integer::sum);
        });
        left.merge(result, count * times, Integer::sum);
    }
}
