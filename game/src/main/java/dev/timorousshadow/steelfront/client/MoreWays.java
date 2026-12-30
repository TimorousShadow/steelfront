package dev.timorousshadow.steelfront.client;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.builder.BlockItemBuilder;
import com.tacz.guns.config.sync.SyncConfig;
import com.tacz.guns.crafting.GunSmithTableRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.brewing.BrewingRecipe;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

final class MoreWays {
    record Found(Guide.Way way, List<Predicate<ItemStack>> accepts) {
    }

    private static final Item[] BOTTLES = {Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION};
    private static final String[] METALS = {"aluminium", "chromium", "cobalt", "lead", "lithium", "manganese", "molybdenum", "nickel", "silver", "thorium", "tin", "titanium", "tungsten", "uranium", "zinc", "zirconium"};

    private MoreWays() {
    }

    private static Item item(String id) {
        Item found = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return found == null ? Items.AIR : found;
    }

    private static Item ours(String id) {
        return item("steelfront:" + id);
    }

    private static Guide.Part part(ItemStack stack) {
        return new Guide.Part(stack, null, stack.getCount());
    }

    private static Guide.Part part(ItemLike item, int count) {
        return part(new ItemStack(item, count));
    }

    private static void add(List<Guide.Way> to, String place, ItemStack icon, String time, ItemStack out, Guide.Part... in) {
        if (out.isEmpty()) {
            return;
        }
        for (Guide.Part p : in) {
            if (p.stack().isEmpty()) {
                return;
            }
        }
        to.add(new Guide.Way(place, icon, time, List.of(in), List.of(part(out))));
    }

    static ItemStack bottle(Item item, Potion potion) {
        return PotionUtils.setPotion(new ItemStack(item), potion);
    }

    private static void brewing(List<Guide.Way> to) {
        ItemStack stand = new ItemStack(Items.BREWING_STAND);
        String place = stand.getHoverName().getString();
        List<ItemStack> powders = new ArrayList<>();
        for (Item item : ForgeRegistries.ITEMS) {
            if (PotionBrewing.isIngredient(new ItemStack(item))) {
                powders.add(new ItemStack(item));
            }
        }
        for (Item bottle : BOTTLES) {
            for (Potion potion : ForgeRegistries.POTIONS) {
                if (potion == Potions.EMPTY) {
                    continue;
                }
                ItemStack from = bottle(bottle, potion);
                for (ItemStack powder : powders) {
                    ItemStack made = PotionBrewing.mix(powder, from);
                    if (!made.isEmpty() && !ItemStack.isSameItemSameTags(made, from)) {
                        add(to, place, stand, "20 s", made.copyWithCount(3), part(from.copyWithCount(3)), part(powder.copyWithCount(1)));
                    }
                }
            }
        }
        for (var recipe : BrewingRecipeRegistry.getRecipes()) {
            if (recipe instanceof BrewingRecipe b && b.getInput().getItems().length > 0 && b.getIngredient().getItems().length > 0) {
                add(to, place, stand, "20 s", b.getOutput(), part(b.getInput().getItems()[0].copyWithCount(1)), part(b.getIngredient().getItems()[0].copyWithCount(1)));
            }
        }
    }

    private static void special(List<Guide.Way> to) {
        ItemStack table = new ItemStack(Items.CRAFTING_TABLE);
        String place = table.getHoverName().getString();
        for (DyeColor colour : DyeColor.values()) {
            Item dye = DyeItem.byColor(colour);
            add(to, place, table, "", new ItemStack(item("minecraft:" + colour.getName() + "_shulker_box")), part(Items.SHULKER_BOX, 1), part(dye, 1));
            if (colour != DyeColor.BROWN) {
                add(to, place, table, "", new ItemStack(item("create:" + colour.getName() + "_toolbox")), part(item("create:brown_toolbox"), 1), part(dye, 1));
            }
        }
        for (Potion potion : ForgeRegistries.POTIONS) {
            if (potion != Potions.EMPTY) {
                add(to, place, table, "", bottle(Items.TIPPED_ARROW, potion).copyWithCount(8), part(Items.ARROW, 8), part(bottle(Items.LINGERING_POTION, potion)));
            }
        }
        add(to, place, table, "", new ItemStack(Items.FIREWORK_STAR), part(Items.GUNPOWDER, 1), part(Items.WHITE_DYE, 1));
        add(to, place, table, "", new ItemStack(Items.SUSPICIOUS_STEW), part(Items.BOWL, 1), part(Items.RED_MUSHROOM, 1), part(Items.BROWN_MUSHROOM, 1), part(Items.POPPY, 1));
        add(to, place, table, "", new ItemStack(Items.DECORATED_POT), part(Items.BRICK, 4));
        add(to, place, table, "", new ItemStack(Items.FILLED_MAP, 2), part(Items.FILLED_MAP, 1), part(Items.MAP, 1));
        add(to, place, table, "", new ItemStack(Items.WRITTEN_BOOK, 2), part(Items.WRITTEN_BOOK, 1), part(Items.WRITABLE_BOOK, 1));
        ItemStack burner = new ItemStack(item("create:blaze_burner"));
        add(to, "Use it on a blaze", new ItemStack(Items.BLAZE_POWDER), "", burner, part(item("create:empty_blaze_burner"), 1));
    }

    private static void mining(List<Guide.Way> to) {
        ItemStack pick = new ItemStack(Items.IRON_PICKAXE);
        Map<Item, Item> raw = new LinkedHashMap<>();
        for (String metal : METALS) {
            raw.put(ours(metal + "_ore"), ours("raw_" + metal));
            raw.put(ours("deepslate_" + metal + "_ore"), ours("raw_" + metal));
        }
        for (String dust : new String[]{"niter", "sulfur"}) {
            raw.put(ours(dust + "_ore"), ours(dust));
            raw.put(ours("deepslate_" + dust + "_ore"), ours(dust));
        }
        for (String metal : new String[]{"iron", "gold", "copper"}) {
            raw.put(item("minecraft:" + metal + "_ore"), item("minecraft:raw_" + metal));
            raw.put(item("minecraft:deepslate_" + metal + "_ore"), item("minecraft:raw_" + metal));
        }
        raw.forEach((ore, drop) -> {
            if (ore != Items.AIR && drop != Items.AIR && ore != null && drop != null) {
                add(to, "Mining", pick, "", new ItemStack(drop), part(ore, 1));
            }
        });
    }

    static List<Guide.Way> all() {
        List<Guide.Way> to = new ArrayList<>();
        mining(to);
        special(to);
        brewing(to);
        return to;
    }

    private static Item first(Predicate<ItemStack> test) {
        for (Item item : ForgeRegistries.ITEMS) {
            if (item != Items.AIR && test.test(new ItemStack(item))) {
                return item;
            }
        }
        return Items.AIR;
    }

    static Found smithing(Recipe<?> recipe, ItemStack made) {
        Predicate<ItemStack> template, base, metal;
        if (recipe instanceof SmithingTransformRecipe r) {
            template = r::isTemplateIngredient;
            base = r::isBaseIngredient;
            metal = r::isAdditionIngredient;
        } else if (recipe instanceof SmithingTrimRecipe r) {
            template = r::isTemplateIngredient;
            base = r::isBaseIngredient;
            metal = r::isAdditionIngredient;
        } else {
            return null;
        }
        Item with = first(template), from = first(base), and = first(metal);
        List<Guide.Part> in = new ArrayList<>();
        for (Item item : new Item[]{with, from, and}) {
            if (item != Items.AIR) {
                in.add(part(item, 1));
            }
        }
        ItemStack at = new ItemStack(Items.SMITHING_TABLE);
        return in.isEmpty() || made.isEmpty() ? null : new Found(new Guide.Way(at.getHoverName().getString(), at, "", in, List.of(part(made.copy()))), List.of(template, base, metal));
    }

    static Found gun(Recipe<?> recipe) {
        if (!(recipe instanceof GunSmithTableRecipe r) || r.getOutput().isEmpty()) {
            return null;
        }
        ResourceLocation bench = null;
        for (var entry : TimelessAPI.getAllCommonBlockIndex()) {
            boolean open = DefaultAssets.DEFAULT_BLOCK_ID.equals(entry.getKey()) && !SyncConfig.ENABLE_TABLE_FILTER.get();
            var filter = entry.getValue().getFilter();
            if (open || filter == null || filter.contains(r.getId())) {
                bench = entry.getKey();
                if (open) {
                    break;
                }
            }
        }
        if (bench == null) {
            return null;
        }
        List<Guide.Part> in = new ArrayList<>();
        List<Predicate<ItemStack>> accepts = new ArrayList<>();
        for (var each : r.getInputs()) {
            Ingredient from = each.getIngredient();
            if (from.getItems().length > 0) {
                in.add(part(from.getItems()[0].copyWithCount(each.getCount())));
                accepts.add(from);
            }
        }
        ItemStack at = BlockItemBuilder.create(item("tacz:gun_smith_table")).setId(bench).build();
        return new Found(new Guide.Way("Gun bench", at, "", in, List.of(part(r.getOutput().copy()))), accepts);
    }
}
