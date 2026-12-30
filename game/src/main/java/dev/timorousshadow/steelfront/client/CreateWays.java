package dev.timorousshadow.steelfront.client;

import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

final class CreateWays {
    private record Place(String name, String icon) {
    }

    private static final Map<String, Place> PLACES = Map.ofEntries(
        Map.entry("milling", new Place("Millstone", "create:millstone")), Map.entry("crushing", new Place("Crushing Wheels", "create:crushing_wheel")),
        Map.entry("deploying", new Place("Deployer", "create:deployer")), Map.entry("splashing", new Place("Fan and water", "create:encased_fan")),
        Map.entry("haunting", new Place("Fan and soul fire", "create:encased_fan")), Map.entry("pressing", new Place("Mechanical Press", "create:mechanical_press")),
        Map.entry("compacting", new Place("Press and Basin", "create:mechanical_press")), Map.entry("mixing", new Place("Mixer and Basin", "create:mechanical_mixer")),
        Map.entry("cutting", new Place("Mechanical Saw", "create:mechanical_saw")), Map.entry("filling", new Place("Spout", "create:spout")),
        Map.entry("emptying", new Place("Item Drain", "create:item_drain")), Map.entry("item_application", new Place("Use on the block", "create:brass_hand")),
        Map.entry("sandpaper_polishing", new Place("Sand Paper", "create:sand_paper")), Map.entry("rolling", new Place("Rolling Mill", "createaddition:rolling_mill")),
        Map.entry("charging", new Place("Tesla Coil", "createaddition:tesla_coil")));

    private CreateWays() {
    }

    private static ItemStack icon(String id) {
        return new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(id)));
    }

    private static void add(Map<String, Guide.Part> to, Ingredient each, int count) {
        ItemStack[] choice = each.getItems();
        if (choice.length > 0) {
            to.merge(Guide.id(choice[0]), new Guide.Part(choice[0].copyWithCount(count), null, count), (a, b) -> new Guide.Part(a.stack().copyWithCount(a.amount() + count), null, a.amount() + count));
        }
    }

    private static Guide.Part fluid(FluidStack fluid, int amount) {
        return new Guide.Part(ItemStack.EMPTY, String.valueOf(ForgeRegistries.FLUIDS.getKey(fluid.getFluid())), amount);
    }

    private static void fluids(Map<String, Guide.Part> to, ProcessingRecipe<?> recipe) {
        for (FluidIngredient each : recipe.getFluidIngredients()) {
            var choice = each.getMatchingFluidStacks();
            if (!choice.isEmpty()) {
                Guide.Part part = fluid(choice.get(0), each.getRequiredAmount());
                to.put("fluid " + part.fluid(), part);
            }
        }
    }

    private static Object field(Recipe<?> recipe, String name) {
        for (Class<?> c = recipe.getClass(); c != null; c = c.getSuperclass()) {
            try {
                var f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(recipe);
            } catch (NoSuchFieldException e) {
                continue;
            } catch (ReflectiveOperationException | RuntimeException e) {
                return null;
            }
        }
        return null;
    }

    static Guide.Way read(Recipe<?> recipe) {
        var key = ForgeRegistries.RECIPE_SERIALIZERS.getKey(recipe.getSerializer());
        if (key == null || !key.getNamespace().startsWith("create")) {
            return null;
        }
        Map<String, Guide.Part> in = new LinkedHashMap<>();
        List<Guide.Part> out = new ArrayList<>();
        if (recipe instanceof SequencedAssemblyRecipe line) {
            add(in, line.getIngredient(), 1);
            List<String> steps = new ArrayList<>();
            for (var step : line.getSequence()) {
                ProcessingRecipe<?> each = step.getRecipe();
                var name = ForgeRegistries.RECIPE_SERIALIZERS.getKey(each.getSerializer());
                steps.add(name == null ? "" : name.getPath());
                for (int i = 1; i < each.getIngredients().size(); i++) {
                    add(in, each.getIngredients().get(i), line.getLoops());
                }
                fluids(in, each);
            }
            float total = (float) line.resultPool.stream().mapToDouble(ProcessingOutput::getChance).sum();
            line.resultPool.stream().limit(4).forEach(o -> out.add(new Guide.Part(o.getStack(), null, o.getStack().getCount(), o.getChance() / total)));
            return new Guide.Way("Assembly line", icon("create:precision_mechanism"), steps.size() + (steps.size() == 1 ? " step, " : " steps, ") + line.getLoops() + " rounds", List.copyOf(in.values()), out);
        }
        Place place = PLACES.get(key.getPath());
        if (place == null) {
            return null;
        }
        String time = "";
        if (field(recipe, "output") instanceof ItemStack made && field(recipe, "ingredient") instanceof Ingredient from) {
            add(in, from, 1);
            out.add(new Guide.Part(made, null, made.getCount()));
            time = field(recipe, "energy") instanceof Integer energy ? energy + " FE" : "";
        } else if (recipe instanceof ProcessingRecipe<?> work) {
            work.getIngredients().forEach(i -> add(in, i, 1));
            fluids(in, work);
            work.getRollableResults().forEach(o -> out.add(new Guide.Part(o.getStack(), null, o.getStack().getCount(), o.getChance())));
            work.getFluidResults().forEach(f -> out.add(fluid(f, f.getAmount())));
            time = work.getRequiredHeat() == HeatCondition.HEATED ? "Heated" : work.getRequiredHeat() == HeatCondition.SUPERHEATED ? "Superheated" : "";
        }
        out.removeIf(p -> p.fluid() == null && p.stack().isEmpty());
        return in.isEmpty() || out.isEmpty() ? null : new Guide.Way(place.name, icon(place.icon), time, List.copyOf(in.values()), out);
    }
}
