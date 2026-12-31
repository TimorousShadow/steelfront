package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.world.Blueprint;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class RecipeHints {
    private RecipeHints() {
    }

    public static List<Component> of(ItemStack stack) {
        List<Component> lines = new ArrayList<>();
        Blueprint mine = Blueprint.of(Guide.id(stack).replaceFirst("^steelfront:", ""));
        for (Guide.Way way : Guide.makes(stack)) {
            if (way.time().isEmpty() || lines.size() >= 4) {
                continue;
            }
            float made = (float) way.out().stream().filter(p -> Guide.same(p.stack(), stack)).mapToDouble(p -> p.amount() * p.chance()).sum();
            if (made <= 0) {
                continue;
            }
            boolean less = false, more = mine == null;
            for (Guide.Part p : way.in()) {
                Integer here = p.stack().isEmpty() || mine == null ? null : mine.ingredients.entrySet().stream().filter(e -> Blueprint.resolve(e.getKey()) == p.stack().getItem()).map(Map.Entry::getValue).findFirst().orElse(null);
                if (here != null) {
                    less |= p.amount() / made < here / (float) mine.count - 0.001f;
                    more |= p.amount() / made > here / (float) mine.count + 0.001f;
                }
            }
            String from = way.in().stream().filter(p -> !p.stack().isEmpty()).map(p -> p.amount() + " " + p.stack().getHoverName().getString().toLowerCase()).collect(Collectors.joining(", "));
            boolean cheap = less && !more;
            lines.add(Component.literal((cheap ? "Cheaper in: " : "Also made in: ") + way.place()).withStyle(cheap ? net.minecraft.ChatFormatting.GREEN : net.minecraft.ChatFormatting.AQUA));
            if (!from.isEmpty()) {
                lines.add(Component.literal("  " + from + " gives " + (made % 1 == 0 ? String.valueOf((int) made) : String.format("%.1f", made))).withStyle(net.minecraft.ChatFormatting.GRAY));
            }
        }
        return lines;
    }
}
