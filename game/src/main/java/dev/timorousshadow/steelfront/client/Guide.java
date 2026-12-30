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

    public record Part(ItemStack stack, String fluid, int amount, float chance) {
        public Part(ItemStack stack, String fluid, int amount) {
            this(stack, fluid, amount, 1);
        }

        public String odds() {
            return chance >= 0.9995f ? "" : ", " + (chance < 0.1f ? String.format("%.1f", chance * 100) : String.valueOf(Math.round(chance * 100))) + "% chance";
        }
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
    private static final Map<Way, List<? extends java.util.function.Predicate<ItemStack>>> TAKES = new java.util.IdentityHashMap<>();
    private static int version;

    private Guide() {
    }

    public static String id(ItemStack stack) {
        var key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return key == null ? "" : (key.getNamespace().equals("steelfront") ? key.getPath() : key.toString()) + kind(stack);
    }

    private static final String[] KINDS = {"GunId", "AttachmentId", "AmmoId", "BlockId", "Potion", "Trim"};

    private static String kind(ItemStack stack) {
        var tag = stack.getTag();
        if (tag == null) {
            return "";
        }
        for (String name : KINDS) {
            if (tag.contains(name)) {
                return "#" + tag.get(name).getAsString();
            }
        }
        return "";
    }

    public static boolean same(ItemStack a, ItemStack b) {
        return a.is(b.getItem()) && kind(a).equals(kind(b));
    }

    private static Map<String, List<String>> mods;

    private static List<String> names(ItemStack stack) {
        if (mods == null) {
            mods = new java.util.HashMap<>();
            net.minecraftforge.fml.ModList.get().getMods().forEach(m -> mods.put(m.getModId(), List.of(m.getModId().toLowerCase(java.util.Locale.ROOT), m.getDisplayName().toLowerCase(java.util.Locale.ROOT))));
        }
        var key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return key == null ? List.of() : mods.getOrDefault(key.getNamespace(), List.of(key.getNamespace()));
    }

    private static List<ItemStack> from(List<ItemStack> all, String mod) {
        return all.stream().filter(s -> names(s).stream().anyMatch(n -> n.contains(mod))).toList();
    }

    private static final Map<net.minecraft.world.item.Item, String> TOLD = new java.util.IdentityHashMap<>();

    public static String info(ItemStack stack) {
        return stack.isEmpty() ? "" : TOLD.computeIfAbsent(stack.getItem(), item -> {
            String about = stack.getDescriptionId() + ".tooltip.summary";
            if (net.minecraft.client.resources.language.I18n.exists(about)) {
                return net.minecraft.client.resources.language.I18n.get(about).replace("_", "");
            }
            var key = ForgeRegistries.ITEMS.getKey(item);
            var player = Minecraft.getInstance().player;
            if (key == null || !key.getNamespace().equals("steelfront") || player == null) {
                return "";
            }
            var machine = Industry.MACHINES.get(key.getPath());
            if (machine != null) {
                return machine.info + (machine.use > 0 ? " Uses " + machine.use + " FE/t." : "") + (machine.make > 0 && !machine.info.contains("FE/t") ? " Makes " + machine.make + " FE/t." : "") + (machine.buffer > 0 ? " Stores " + String.format("%,d", machine.buffer) + " FE." : "");
            }
            List<String> lines = new ArrayList<>();
            var all = new ItemStack(item).getTooltipLines(player, net.minecraft.world.item.TooltipFlag.NORMAL);
            for (int i = 1; i < all.size(); i++) {
                String line = net.minecraft.ChatFormatting.stripFormatting(all.get(i).getString()).strip();
                if (line.startsWith("When ") || line.startsWith("Air left") || line.isEmpty()) {
                    break;
                }
                lines.add(line.endsWith(".") ? line : line + ".");
            }
            return String.join(" ", lines);
        });
    }

    public static boolean finds(ItemStack stack, String word) {
        return stack.getHoverName().getString().toLowerCase(java.util.Locale.ROOT).contains(word) || word.length() > 2 && info(stack).toLowerCase(java.util.Locale.ROOT).contains(word);
    }

    public static List<ItemStack> search(List<ItemStack> from, String word) {
        int at = word.indexOf('@');
        if (at >= 0) {
            String mod = word.substring(at + 1).strip(), rest = word.substring(0, at).strip();
            List<ItemStack> left = from(from, mod);
            for (int cut = mod.lastIndexOf(' '); left.isEmpty() && cut > 0; cut = mod.lastIndexOf(' ', cut - 1)) {
                left = from(from, mod.substring(0, cut));
                if (!left.isEmpty()) {
                    rest = (rest + " " + mod.substring(cut + 1)).strip();
                }
            }
            return rest.isEmpty() ? left : search(left, rest);
        }
        List<ItemStack> named = new ArrayList<>(), told = new ArrayList<>();
        for (ItemStack stack : from) {
            if (finds(stack, word)) {
                (stack.getHoverName().getString().toLowerCase(java.util.Locale.ROOT).contains(word) ? named : told).add(stack);
            }
        }
        named.addAll(told);
        return named;
    }

    public static Page page(String id) {
        return PAGES.stream().filter(p -> p.id.equals(id)).findFirst().orElse(null);
    }

    public static boolean accepts(Way way, int cell, ItemStack stack) {
        Ingredient[] all = CHOICES.get(way);
        return all != null && all[cell] != null ? all[cell].test(stack) : !stack.isEmpty() && stack.is(way.grid().get(cell).stack().getItem());
    }

    public static int version() {
        return version;
    }

    public static void forget() {
        ways = null;
        version++;
        CHOICES.clear();
        TAKES.clear();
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
        boolean create = net.minecraftforge.fml.ModList.get().isLoaded("create");
        for (Recipe<?> recipe : level.getRecipeManager().getRecipes()) {
            if (create) {
                Way way = null;
                try {
                    way = CreateWays.read(recipe);
                } catch (RuntimeException | LinkageError e) {
                    com.mojang.logging.LogUtils.getLogger().warn("Recipe {} cannot be shown: {}", recipe.getId(), e.toString());
                }
                if (way != null) {
                    all.add(way);
                    TAKES.put(way, recipe.getIngredients());
                    continue;
                }
            }
            ItemStack made = recipe.getResultItem(level.registryAccess());
            MoreWays.Found found = null;
            try {
                found = made.isEmpty() ? MoreWays.gun(recipe) : MoreWays.smithing(recipe, made);
                found = found == null ? MoreWays.gun(recipe) : found;
            } catch (RuntimeException | LinkageError e) {
                com.mojang.logging.LogUtils.getLogger().warn("Recipe {} cannot be shown: {}", recipe.getId(), e.toString());
            }
            if (found != null) {
                all.add(found.way());
                TAKES.put(found.way(), found.accepts());
                continue;
            }
            boolean cook = recipe instanceof AbstractCookingRecipe;
            if (made.isEmpty() || !cook && !(recipe instanceof CraftingRecipe) && !(recipe instanceof net.minecraft.world.item.crafting.StonecutterRecipe)) {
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
                if (!cook && !table && recipe instanceof CraftingRecipe && crafter != null && crafter != net.minecraft.world.item.Items.AIR) {
                    at = new ItemStack(crafter);
                }
                Way way = new Way(at.getHoverName().getString(), at, cook ? ((AbstractCookingRecipe) recipe).getCookingTime() / 20 + " s" : "", List.copyOf(in.values()), List.of(new Part(made.copy(), null, made.getCount())), shape);
                all.add(way);
                TAKES.put(way, recipe.getIngredients());
                if (table) {
                    CHOICES.put(way, each);
                }
            }
        }
        all.addAll(MoreWays.all());
        return ways = all;
    }

    private static boolean has(List<Part> parts, ItemStack stack) {
        var fluid = stack.getItem() instanceof net.minecraft.world.item.BucketItem b ? b.getFluid() : null;
        return parts.stream().anyMatch(p -> p.fluid != null ? fluid != null && fluid != net.minecraft.world.level.material.Fluids.EMPTY && dev.timorousshadow.steelfront.industry.Fluids.get(p.fluid) == fluid : !p.stack.isEmpty() && same(p.stack, stack));
    }

    public static List<Way> makes(ItemStack stack) {
        return ways().stream().filter(w -> has(w.out, stack)).toList();
    }

    public static List<Way> uses(ItemStack stack) {
        return ways().stream().filter(w -> has(w.in, stack) || TAKES.getOrDefault(w, List.of()).stream().anyMatch(t -> t.test(stack))).toList();
    }
}
