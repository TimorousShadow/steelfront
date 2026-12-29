package dev.timorousshadow.steelfront.client;

import com.google.gson.JsonArray;
import com.google.gson.reflect.TypeToken;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.world.Blueprint;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.registries.ForgeRegistries;

public final class Guide {
    public static class Page {
        public String id, title;
        public JsonArray body;
    }

    public record Part(ItemStack stack, String fluid, int amount) {
    }

    public static final Part NONE = new Part(ItemStack.EMPTY, null, 0);

    public record Way(String place, ItemStack icon, String time, List<Part> in, List<Part> out, List<Part> shape) {
        public Way(String place, ItemStack icon, String time, List<Part> in, List<Part> out) {
            this(place, icon, time, in, out, null);
        }

        public boolean table() {
            return shape != null;
        }

        public List<Part> grid() {
            if (shape != null) {
                return shape;
            }
            List<Part> cells = new ArrayList<>(in.subList(0, Math.min(9, in.size())));
            while (cells.size() < 9) {
                cells.add(NONE);
            }
            return cells;
        }
    }

    public static final List<Page> PAGES = Specs.read("wiki.json", new TypeToken<List<Page>>() {}.getType());
    private static List<Way> ways;
    private static final Map<Way, Ingredient[]> CHOICES = new java.util.IdentityHashMap<>();

    private Guide() {
    }

    public static String id(ItemStack stack) {
        var key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return key == null ? "" : key.getNamespace().equals("steelfront") ? key.getPath() : key.toString();
    }

    public static Page page(String id) {
        return PAGES.stream().filter(p -> p.id.equals(id)).findFirst().orElse(null);
    }

    public static boolean accepts(Way way, int cell, ItemStack stack) {
        Ingredient[] all = CHOICES.get(way);
        return all != null && all[cell] != null ? all[cell].test(stack) : !stack.isEmpty() && stack.is(way.grid().get(cell).stack().getItem());
    }

    public static void forget() {
        ways = null;
    }

    private static void items(List<Part> to, Map<String, Integer> from) {
        from.forEach((id, count) -> to.add(new Part(new ItemStack(Blueprint.resolve(id), count), null, count)));
    }

    private static void fluids(List<Part> to, Map<String, Integer> from) {
        from.forEach((id, count) -> to.add(new Part(ItemStack.EMPTY, id, count)));
    }

    public static List<Way> ways() {
        if (ways != null) {
            return ways;
        }
        List<Way> all = new ArrayList<>();
        for (Blueprint b : Blueprint.ALL) {
            List<Part> in = new ArrayList<>();
            items(in, b.ingredients);
            all.add(new Way("Fabricator", new ItemStack(Blueprint.resolve("fabricator")), "", in, List.of(new Part(b.stack(), null, b.count))));
        }
        for (Industry.Process p : Industry.PROCESSES) {
            List<Part> in = new ArrayList<>();
            List<Part> out = new ArrayList<>();
            items(in, p.in);
            fluids(in, p.fluidIn);
            items(out, p.out);
            fluids(out, p.fluidOut);
            ItemStack machine = new ItemStack(Blueprint.resolve(p.machine));
            all.add(new Way(machine.getHoverName().getString(), machine, String.format("%.1f s", p.time / 20f), in, out));
        }
        var level = Minecraft.getInstance().level;
        if (level == null) {
            return all;
        }
        for (Recipe<?> recipe : level.getRecipeManager().getRecipes()) {
            ItemStack made = recipe.getResultItem(level.registryAccess());
            boolean cook = recipe instanceof AbstractCookingRecipe;
            if (made.isEmpty() || !cook && !(recipe instanceof CraftingRecipe)) {
                continue;
            }
            Map<String, Part> in = new LinkedHashMap<>();
            for (Ingredient each : recipe.getIngredients()) {
                ItemStack[] choice = each.getItems();
                if (choice.length > 0) {
                    in.merge(id(choice[0]), new Part(choice[0].copyWithCount(1), null, 1), (a, b) -> new Part(a.stack.copyWithCount(a.amount + 1), null, a.amount + 1));
                }
            }
            boolean table = !cook && recipe.getType() == net.minecraft.world.item.crafting.RecipeType.CRAFTING && recipe.canCraftInDimensions(3, 3) && recipe.getIngredients().size() <= 9;
            if (!in.isEmpty()) {
                List<Part> shape = null;
                Ingredient[] each = new Ingredient[9];
                if (table) {
                    int across = recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe s ? s.getWidth() : recipe.getIngredients().size() <= 4 ? 2 : 3;
                    Part[] cells = new Part[9];
                    java.util.Arrays.fill(cells, NONE);
                    for (int i = 0; i < recipe.getIngredients().size() && i / across < 3; i++) {
                        ItemStack[] choice = recipe.getIngredients().get(i).getItems();
                        if (choice.length > 0) {
                            each[i / across * 3 + i % across] = recipe.getIngredients().get(i);
                            cells[i / across * 3 + i % across] = new Part(choice[0].copyWithCount(1), null, 1);
                        }
                    }
                    shape = List.of(cells);
                }
                ItemStack at = recipe.getToastSymbol();
                var crafter = ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("create:mechanical_crafter"));
                if (!cook && !table && crafter != null && crafter != net.minecraft.world.item.Items.AIR) {
                    at = new ItemStack(crafter);
                }
                Way way = new Way(at.getHoverName().getString(), at, cook ? ((AbstractCookingRecipe) recipe).getCookingTime() / 20 + " s" : "", List.copyOf(in.values()), List.of(new Part(made.copy(), null, made.getCount())), shape);
                all.add(way);
                if (table) {
                    CHOICES.put(way, each);
                }
            }
        }
        return ways = all;
    }

    private static boolean has(List<Part> parts, ItemStack stack) {
        return parts.stream().anyMatch(p -> !p.stack.isEmpty() && p.stack.is(stack.getItem()));
    }

    public static List<Way> makes(ItemStack stack) {
        return ways().stream().filter(w -> has(w.out, stack)).toList();
    }

    public static List<Way> uses(ItemStack stack) {
        return ways().stream().filter(w -> has(w.in, stack)).toList();
    }
}
