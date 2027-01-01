package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.industry.Fluids;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.lwjgl.glfw.GLFW;

public class RecipeScreen extends PaperScreen {
    private record Spot(float x, float y, float w, ItemStack stack, String text) {
    }

    private static final int COLS = 8, ROWS = 11, WAYS = 2;
    private static List<ItemStack> all;
    private static int version;
    private final Screen back;
    private final ArrayDeque<ItemStack> before = new ArrayDeque<>();
    private final List<Spot> spots = new ArrayList<>();
    private List<ItemStack> shown = List.of();
    private List<Guide.Way> ways = List.of();
    private ItemStack item;
    private String search = "";
    private boolean typing, uses;
    private int scroll, from;

    public RecipeScreen(Screen back, ItemStack item) {
        super(Component.literal("Recipes"), 548, 326);
        this.back = back;
        this.item = item.copyWithCount(1);
        stock();
        shown = all;
        look();
    }

    public static List<ItemStack> stock() {
        if (all == null || version != Guide.version()) {
            version = Guide.version();
            List<ItemStack> ours = new ArrayList<>();
            List<ItemStack> theirs = new ArrayList<>();
            List<ItemStack> create = new ArrayList<>();
            Map<String, ItemStack> guns = new java.util.TreeMap<>();
            java.util.Set<String> made = new java.util.HashSet<>();
            for (Guide.Way w : Guide.ways()) {
                for (Guide.Part p : w.out()) {
                    if (!p.stack().isEmpty()) {
                        String id = Guide.id(p.stack());
                        made.add(id);
                        if (id.startsWith("tacz:")) {
                            guns.putIfAbsent(id, p.stack().copyWithCount(1));
                        }
                    } else if (p.fluid() != null) {
                        made.add(Guide.id(new ItemStack(dev.timorousshadow.steelfront.industry.Fluids.get(p.fluid()).getBucket())));
                    }
                }
            }
            ForgeRegistries.ITEMS.getEntries().forEach(e -> {
                String space = e.getKey().location().getNamespace();
                if (e.getValue() instanceof dev.timorousshadow.steelfront.relic.RelicItem || e.getValue() instanceof dev.timorousshadow.steelfront.god.GodItem) {
                    return;
                }
                if (space.equals("steelfront")) {
                    ours.add(new ItemStack(e.getValue()));
                } else if (space.startsWith("create") && !e.getKey().location().getPath().startsWith("incomplete_")) {
                    if (made.contains(e.getKey().location().toString())) {
                        create.add(new ItemStack(e.getValue()));
                    }
                } else if (space.equals("minecraft") && e.getValue() != net.minecraft.world.item.Items.AIR) {
                    if (e.getValue() instanceof net.minecraft.world.item.PotionItem || e.getValue() instanceof net.minecraft.world.item.TippedArrowItem) {
                        for (var potion : ForgeRegistries.POTIONS) {
                            if (potion != net.minecraft.world.item.alchemy.Potions.EMPTY) {
                                theirs.add(MoreWays.bottle(e.getValue(), potion));
                            }
                        }
                        return;
                    }
                    theirs.add(new ItemStack(e.getValue()));
                }
            });
            ours.addAll(guns.values());
            ours.addAll(create);
            ours.addAll(theirs);
            all = ours;
        }
        return all;
    }

    public static String told() {
        long with = stock().stream().filter(s -> !Guide.info(s).isEmpty()).count();
        return with + " of " + all.size() + " items have details";
    }

    public void find(String text) {
        search = text;
        filter();
        if (shown.size() > 0 && !text.isEmpty()) {
            open(shown.get(0), false);
        }
    }

    public void uses(boolean on) {
        uses = on;
        look();
    }

    private void look() {
        from = 0;
        ways = item.isEmpty() ? List.of() : uses ? Guide.uses(item) : Guide.makes(item);
    }

    private void open(ItemStack next, boolean remember) {
        if (remember && !item.isEmpty()) {
            before.push(item);
        }
        item = next.copyWithCount(1);
        uses = Guide.makes(item).isEmpty() && !Guide.uses(item).isEmpty();
        look();
    }

    private void filter() {
        String word = search.toLowerCase(Locale.ROOT);
        shown = word.isEmpty() ? all : Guide.search(all, word);
        scroll = 0;
    }

    private int most() {
        return Math.max(0, Mth.positiveCeilDiv(shown.size(), COLS) - ROWS);
    }

    private void part(GuiGraphics g, Guide.Part p, float px, float py) {
        boolean hover = over(px, py, 22, 22);
        Theme.box(g, px, py, 22, 22, hover && !p.stack().isEmpty() ? 0xFF4A4959 : Theme.WELL);
        if (p.fluid() != null) {
            var fluid = Fluids.get(p.fluid());
            Draw.rect(g, px + 4, py + 4, 14, 14, 0xFF000000 | Fluids.colour(fluid));
            spots.add(new Spot(px, py, 22, ItemStack.EMPTY, new FluidStack(fluid, 1).getDisplayName().getString() + ", " + p.amount() + " mB" + p.odds()));
        } else {
            Draw.item(g, p.stack().copyWithCount(1), px + 3, py + 3, 16);
            spots.add(new Spot(px, py, 22, p.stack(), p.stack().getHoverName().getString() + (p.amount() > 1 ? " x " + p.amount() : "") + p.odds()));
        }
        if (p.amount() > 1) {
            String count = p.fluid() != null && p.amount() >= 1000 ? p.amount() / 1000f + "k" : String.valueOf(p.amount());
            Draw.lift(g, 220, () -> Draw.right(g, Face.PIXEL, count.replace(".0k", "k"), px + 21, py + 14.6f, 6.4f, Theme.WHITE));
        }
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        spots.clear();
        Theme.title(g, "Recipes", x + 18, y + 13, 18, Theme.RED);
        Theme.button(g, before.isEmpty() ? "Close" : "Back", x + sheetW - 98, y + 13, 64, 18, true, over(x + sheetW - 98, y + 13, 64, 18));
        float sw = COLS * 24;
        Theme.box(g, x + 16, y + 40, sw, 16, typing ? Theme.WHITE : Theme.FRAME);
        Theme.box(g, x + 16.8f, y + 40.8f, sw - 1.6f, 14.4f, Theme.WELL);
        Draw.text(g, Face.TEXT, search.isEmpty() && !typing ? "Search " + all.size() + " items, or @mod" : search + (typing ? "_" : ""), x + 22, y + 48 - Draw.half(Face.TEXT, 6.8f), 6.8f, search.isEmpty() && !typing ? Theme.DIM : Theme.WHITE);
        for (int i = 0; i < COLS * ROWS && scroll * COLS + i < shown.size(); i++) {
            ItemStack stack = shown.get(scroll * COLS + i);
            float cx = x + 16 + i % COLS * 24;
            float cy = y + 60 + i / COLS * 23;
            boolean on = Guide.same(stack, item);
            Theme.box(g, cx, cy, 22, 21, on ? Theme.RED : over(cx, cy, 22, 21) ? 0xFF4A4959 : Theme.BOX);
            Draw.item(g, stack, cx + 3, cy + 2.5f, 16);
            spots.add(new Spot(cx, cy, 22, stack, stack.getHoverName().getString()));
        }
        float rx = x + 28 + sw;
        float rw = sheetW - sw - 46;
        if (item.isEmpty()) {
            Draw.centre(g, Face.TEXT, "Pick an item to see how it is made and what it is for.", rx + rw / 2, y + 160, 7.4f, Theme.MUTED);
            return;
        }
        Theme.box(g, rx, y + 40, rw, 40, Theme.BOX);
        List<String> about = Guide.info(item).isEmpty() ? List.of() : Draw.wrap(Face.TEXT, Guide.info(item), 5.8f, rw - 56);
        Draw.item(g, item, rx + 8, y + 46, 28);
        Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, item.getHoverName().getString(), 10, rw - 56), rx + 46, y + (about.isEmpty() ? 60 : 50) - Draw.half(Face.PIXEL, 10), 10, Theme.WHITE);
        for (int i = 0; i < Math.min(3, about.size()); i++) {
            Draw.text(g, Face.TEXT, about.get(i), rx + 46, y + 58.5f + i * 7, 5.8f, Theme.MUTED);
        }
        spots.add(new Spot(rx, y + 40, rw, ItemStack.EMPTY, Guide.info(item)));
        float half = (rw - 4) / 2;
        Theme.solid(g, "How to make it", rx, y + 85, half, 18, uses ? 0xFF5B5A67 : Theme.RED, true, over(rx, y + 85, half, 18), false);
        Theme.solid(g, "What it is for", rx + half + 4, y + 85, half, 18, uses ? Theme.RED : 0xFF5B5A67, true, over(rx + half + 4, y + 85, half, 18), false);
        if (ways.isEmpty()) {
            Draw.centre(g, Face.TEXT, uses ? "No recipe uses this." : "This isn't made. You find it, mine it, buy it or loot it.", rx + rw / 2, y + 190, 7, Theme.MUTED);
        }
        for (int i = 0; i < WAYS && from + i < ways.size(); i++) {
            Guide.Way w = ways.get(from + i);
            float ry = y + 107 + i * 98;
            Theme.box(g, rx, ry, rw, 95, Theme.BOX);
            List<Guide.Part> grid = w.grid();
            for (int c = 0; c < 9; c++) {
                float px = rx + 12 + c % 3 * 24;
                float py = ry + 12.5f + c / 3 * 24;
                if (grid.get(c) == Guide.NONE) {
                    Theme.box(g, px, py, 22, 22, Theme.WELL);
                } else {
                    part(g, grid.get(c), px, py);
                }
            }
            float mid = rx + 132;
            Draw.item(g, w.icon(), mid - 11, ry + 14, 22);
            Draw.centre(g, Face.PIXEL, Draw.clip(Face.PIXEL, w.place(), 6.4f, 84), mid, ry + 43, 6.4f, Theme.WHITE);
            Draw.rect(g, mid - 22, ry + 59, 34, 3, Theme.RED);
            Draw.convex(g, Theme.RED, mid + 12, ry + 54, mid + 22, ry + 60.5f, mid + 12, ry + 67);
            Draw.centre(g, Face.TEXT, w.time(), mid, ry + 73, 6.6f, Theme.MUTED);
            int made = Math.min(4, w.out().size());
            float ox = rx + 236 - Math.min(2, made) * 12;
            float oy = ry + (w.table() ? 34 : 47.5f) - (made > 2 ? 24 : 12);
            for (int o = 0; o < made; o++) {
                part(g, w.out().get(o), ox + o % 2 * 24, oy + o / 2 * 24);
            }
            if (w.table()) {
                boolean on = Ghost.pinned(w), can = Ghost.can(back, w);
                Theme.solid(g, can ? "Fill the grid" : on ? "Shown in table" : "Show in table", rx + 188, ry + 68, 96, 17, can ? Theme.RED : on ? 0xFF1E8A4C : 0xFF5B5A67, true, over(rx + 188, ry + 68, 96, 17), false);
            }
        }
        if (ways.size() > WAYS) {
            Draw.right(g, Face.TEXT, from + 1 + " to " + Math.min(ways.size(), from + WAYS) + " of " + ways.size() + ". Scroll for more.", rx + rw, y + 306, 6.6f, Theme.MUTED);
        }
    }

    @Override
    protected void tips(GuiGraphics g, int mouseX, int mouseY) {
        spots.stream().filter(s -> !s.text.isEmpty() && over(s.x, s.y, s.w, 22)).findFirst().ifPresent(s -> g.renderTooltip(font, font.split(Component.literal(s.text), 220), mouseX, mouseY));
    }

    @Override
    public void onClose() {
        minecraft.setScreen(back);
    }

    private void leave() {
        if (before.isEmpty()) {
            minecraft.setScreen(back);
        } else {
            open(before.pop(), false);
        }
    }

    @Override
    protected boolean press(int button) {
        typing = over(x + 16, y + 40, COLS * 24, 16);
        if (over(x + sheetW - 98, y + 13, 64, 18)) {
            click(0.9f);
            leave();
            return true;
        }
        float rx = x + 28 + COLS * 24;
        float half = (sheetW - COLS * 24 - 50) / 2;
        if (!item.isEmpty() && (over(rx, y + 85, half, 18) || over(rx + half + 4, y + 85, half, 18))) {
            uses(over(rx + half + 4, y + 85, half, 18));
            click(1.1f);
            return true;
        }
        for (int i = 0; !item.isEmpty() && i < WAYS && from + i < ways.size(); i++) {
            Guide.Way w = ways.get(from + i);
            if (w.table() && over(rx + 188, y + 175 + i * 98, 96, 17)) {
                if (Ghost.can(back, w)) {
                    click(1.1f);
                    Ghost.pin(w);
                    minecraft.setScreen(back);
                    Ghost.fill(back, w);
                    return true;
                }
                Ghost.pin(Ghost.pinned(w) ? null : w);
                click(1.1f);
                if (Ghost.pinned(w) && back instanceof net.minecraft.client.gui.screens.inventory.CraftingScreen) {
                    minecraft.setScreen(back);
                }
                return true;
            }
        }
        for (Spot s : spots) {
            if (!s.stack.isEmpty() && over(s.x, s.y, s.w, 22)) {
                open(s.stack, !Guide.same(s.stack, item));
                click(1);
                return true;
            }
        }
        return typing;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double by) {
        place(mouseX, mouseY);
        if (over(x + 16, y + 40, COLS * 24, 280)) {
            scroll = Mth.clamp(scroll - (int) Math.signum(by) * 2, 0, most());
        } else {
            from = Mth.clamp(from - (int) Math.signum(by), 0, Math.max(0, ways.size() - WAYS));
        }
        return true;
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (typing && c >= ' ' && c != '\u00A7' && search.length() < 40) {
            search += c;
            filter();
            return true;
        }
        return super.charTyped(c, mods);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (typing && key != GLFW.GLFW_KEY_ESCAPE) {
            if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
                search = search.substring(0, search.length() - 1);
                filter();
            }
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
