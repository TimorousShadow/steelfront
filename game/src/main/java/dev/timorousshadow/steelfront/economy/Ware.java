package dev.timorousshadow.steelfront.economy;

import com.google.gson.reflect.TypeToken;
import dev.timorousshadow.steelfront.Specs;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class Ware {
    public String item;
    public int count = 1;
    public long buy, sell;

    public static final Map<String, List<Ware>> SHOP = Specs.read("shop.json", new TypeToken<LinkedHashMap<String, List<Ware>>>() {}.getType());

    public ItemStack stack() {
        int cut = item.indexOf('{');
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(cut < 0 ? item : item.substring(0, cut))), count);
        if (cut >= 0 && !stack.isEmpty()) {
            try {
                stack.setTag(net.minecraft.nbt.TagParser.parseTag(item.substring(cut)));
            } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
                throw new IllegalStateException(item, e);
            }
        }
        return stack;
    }

    public static Ware of(String item) {
        return SHOP.values().stream().flatMap(List::stream).filter(w -> w.item.equals(item)).findFirst().orElse(null);
    }
}
