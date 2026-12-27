package dev.timorousshadow.steelfront.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.world.Blueprint;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class WikiScreen extends PaperScreen {
    private interface Paint {
        void at(GuiGraphics g, float top);
    }

    private record Bit(float high, Paint paint) {
    }

    private record Spot(float x, float y, float w, float h, ItemStack stack, String text) {
    }

    private static final float SIDE = 112, WIDE = 382, HIGH = 268, ROW = 12.6f;
    private static final int[] LINES = {0xFFF2C53D, 0xFF4F8FE8, 0xFF35B86B, 0xFFE070A8};
    private static String last = "start";
    private static float kept;
    private final List<Bit> bits = new ArrayList<>();
    private final List<Spot> spots = new ArrayList<>();
    private List<Guide.Page> shown = Guide.PAGES;
    private String search = "";
    private boolean typing;
    private float total, scroll, goal, side;

    public WikiScreen(String id) {
        super(Component.literal("Wiki"), 548, 326);
        boolean same = id == null || id.equals(last);
        if (id != null && Guide.page(id) != null) {
            last = id;
        }
        lay();
        scroll = goal = same ? Math.min(kept, most()) : 0;
    }

    private float most() {
        return Math.max(0, total - HIGH);
    }

    public void to(float at) {
        scroll = goal = Mth.clamp(at, 0, most());
    }

    private void add(float high, Paint paint) {
        bits.add(new Bit(high, paint));
        total += high;
    }

    private void words(String text, Face face, float size, int colour, float gap, float indent, String mark) {
        List<String> lines = Draw.wrap(face, text, size, WIDE - 14 - indent);
        float step = size * 1.42f;
        add(lines.size() * step + gap, (g, top) -> {
            if (mark != null) {
                if (mark.isEmpty()) {
                    Draw.diamond(g, 5, top + size * 0.55f, 2, Theme.RED);
                } else {
                    Draw.right(g, Face.PIXEL, mark, indent - 5, top + 0.4f, size * 0.95f, Theme.RED);
                }
            }
            for (int i = 0; i < lines.size(); i++) {
                Draw.text(g, face, lines.get(i), indent, top + i * step, size, colour);
            }
        });
    }

    private void lay() {
        bits.clear();
        total = 0;
        Guide.Page page = Guide.page(last);
        for (JsonElement each : page.body) {
            JsonArray b = each.getAsJsonArray();
            switch (b.get(0).getAsString()) {
                case "h" -> {
                    String text = b.get(1).getAsString();
                    add(26, (g, top) -> Theme.header(g, text, "", 0, top + 6, WIDE - 12));
                }
                case "s" -> words(b.get(1).getAsString(), Face.PIXEL, 8, Theme.WHITE, 4, 0, null);
                case "p" -> words(b.get(1).getAsString(), Face.TEXT, 7.4f, 0xFFD5D4DE, 7, 0, null);
                case "c" -> words(b.get(1).getAsString(), Face.TEXT, 6.6f, Theme.MUTED, 9, 0, null);
                case "l", "o" -> {
                    boolean count = b.get(0).getAsString().equals("o");
                    int n = 1;
                    for (JsonElement row : b.get(1).getAsJsonArray()) {
                        words(row.getAsString(), Face.TEXT, 7.4f, 0xFFD5D4DE, 4, count ? 18 : 13, count ? String.valueOf(n++) : "");
                    }
                    add(5, (g, top) -> {
                    });
                }
                case "i" -> picture(b);
                case "t" -> table(b.get(1).getAsJsonArray());
                case "g" -> plan(b.get(1).getAsInt(), b.get(2).getAsJsonArray());
                case "r" -> recipes(b.get(1).getAsJsonArray());
                default -> {
                }
            }
        }
        add(14, (g, top) -> {
        });
    }

    private void picture(JsonArray b) {
        int tw = b.get(2).getAsInt();
        int th = b.get(3).getAsInt();
        float w = Math.min(WIDE - 12, b.get(6).getAsFloat() * tw / th);
        float h = w * th / tw;
        var file = Steelfront.id("textures/wiki/" + b.get(1).getAsString() + ".png");
        JsonArray pins = b.get(5).getAsJsonArray();
        add(h + 8, (g, top) -> {
            g.flush();
            g.pose().pushPose();
            g.pose().translate(0, top, 0);
            g.pose().scale(w / tw, h / th, 1);
            g.blit(file, 0, 0, 0, 0, tw, th, tw, th);
            g.pose().popPose();
            Draw.frame(g, 0, top, w, h, 0.8f, Theme.FRAME);
            for (JsonElement each : pins) {
                JsonArray p = each.getAsJsonArray();
                float px = w * p.get(0).getAsFloat() / 100;
                float py = top + h * p.get(1).getAsFloat() / 100;
                Draw.disc(g, px, py, 6, 0xFF15161B);
                Draw.disc(g, px, py, 5.1f, Theme.RED);
                Draw.centre(g, Face.PIXEL, p.get(2).getAsString(), px, py - Draw.half(Face.PIXEL, 6.4f), 6.4f, Theme.WHITE);
            }
        });
    }

    private void table(JsonArray rows) {
        int cols = 1;
        for (JsonElement row : rows) {
            cols = Math.max(cols, row.getAsJsonArray().size());
        }
        float[] need = new float[cols];
        for (JsonElement row : rows) {
            JsonArray r = row.getAsJsonArray();
            for (int c = 0; c < r.size(); c++) {
                need[c] = Math.max(need[c], Math.min(210, Draw.width(Face.TEXT, r.get(c).getAsString(), 6.8f)) + 12);
            }
        }
        float sum = 0;
        for (float n : need) {
            sum += n;
        }
        float[] at = new float[cols + 1];
        for (int c = 0; c < cols; c++) {
            at[c + 1] = at[c] + need[c] * (WIDE - 12) / sum;
        }
        for (int i = 0; i < rows.size(); i++) {
            JsonArray r = rows.get(i).getAsJsonArray();
            List<List<String>> cells = new ArrayList<>();
            int most = 1;
            for (int c = 0; c < r.size(); c++) {
                List<String> lines = Draw.wrap(Face.TEXT, r.get(c).getAsString(), 6.8f, at[c + 1] - at[c] - 11);
                cells.add(lines);
                most = Math.max(most, lines.size());
            }
            float high = most * 9.6f + 6;
            int back = i == 0 && rows.size() > 1 ? 0xFF3A3947 : i % 2 == 0 ? 0xFF24252D : 0xFF1C1D24;
            boolean head = i == 0 && rows.size() > 1;
            add(high, (g, top) -> {
                Draw.rect(g, 0, top, WIDE - 12, high, back);
                for (int c = 0; c < cells.size(); c++) {
                    for (int l = 0; l < cells.get(c).size(); l++) {
                        Draw.text(g, Face.TEXT, cells.get(c).get(l), at[c] + 6, top + 4 + l * 9.6f, 6.8f, head || c == 0 ? Theme.WHITE : 0xFFB9B8C4);
                    }
                }
            });
        }
        add(9, (g, top) -> {
        });
    }

    private void plan(int cols, JsonArray cells) {
        float s = Math.min(26, (WIDE - 26) / cols);
        int rows = Mth.positiveCeilDiv(cells.size(), cols);
        add(rows * s + 22, (g, top) -> {
            float gx = 14;
            float gy = top + 12;
            for (int c = 0; c < cols; c++) {
                Draw.centre(g, Face.PIXEL, String.valueOf((char) ('A' + c)), gx + (c + 0.5f) * s, top + 2, 6, Theme.MUTED);
            }
            for (int r = 0; r < rows; r++) {
                Draw.centre(g, Face.PIXEL, String.valueOf(r + 1), 6, gy + (r + 0.5f) * s - Draw.half(Face.PIXEL, 6), 6, Theme.MUTED);
            }
            for (int i = 0; i < cells.size(); i++) {
                float cx = gx + i % cols * s;
                float cy = gy + i / cols * s;
                Draw.rect(g, cx + 0.5f, cy + 0.5f, s - 1, s - 1, 0xFF22232B);
                if (!cells.get(i).isJsonArray()) {
                    continue;
                }
                JsonArray cell = cells.get(i).getAsJsonArray();
                String kind = cell.get(0).getAsString();
                String what = cell.get(1).getAsString();
                ItemStack stack = ItemStack.EMPTY;
                if (kind.equals("i")) {
                    stack = new ItemStack(Blueprint.resolve(what));
                    Draw.item(g, stack, cx + s * 0.12f, cy + s * 0.12f, s * 0.76f);
                } else {
                    int ink = LINES[Math.max(0, List.of("lk", "lp", "lt", "ls").indexOf(kind))];
                    float t = s * 0.2f;
                    float mid = (s - t) / 2;
                    Draw.rect(g, cx + mid, cy + mid, t, t, ink);
                    for (char way : what.toCharArray()) {
                        switch (way) {
                            case 'n' -> Draw.rect(g, cx + mid, cy, t, mid, ink);
                            case 's' -> Draw.rect(g, cx + mid, cy + mid + t, t, mid, ink);
                            case 'w' -> Draw.rect(g, cx, cy + mid, mid, t, ink);
                            default -> Draw.rect(g, cx + mid + t, cy + mid, mid, t, ink);
                        }
                    }
                }
                spots.add(new Spot(cx, cy, s, s, stack, cell.get(2).getAsString()));
            }
        });
    }

    private void slot(GuiGraphics g, Guide.Part p, float px, float py) {
        Theme.box(g, px, py, 20, 20, Theme.WELL);
        if (p == Guide.NONE) {
            return;
        }
        String name;
        if (p.fluid() != null) {
            var fluid = dev.timorousshadow.steelfront.industry.Fluids.get(p.fluid());
            Draw.rect(g, px + 4, py + 4, 12, 12, 0xFF000000 | dev.timorousshadow.steelfront.industry.Fluids.colour(fluid));
            name = new net.minecraftforge.fluids.FluidStack(fluid, 1).getDisplayName().getString() + ", " + p.amount() + " mB";
        } else {
            Draw.item(g, p.stack().copyWithCount(1), px + 2, py + 2, 16);
            name = p.stack().getHoverName().getString() + (p.amount() > 1 ? " x " + p.amount() : "");
            if (p.amount() > 1) {
                Draw.lift(g, 220, () -> Draw.right(g, Face.PIXEL, String.valueOf(p.amount()), px + 19, py + 13, 6, Theme.WHITE));
            }
        }
        spots.add(new Spot(px, py, 20, 20, p.stack(), name));
    }

    private void recipes(JsonArray ids) {
        words("Hover an item for its name, or click it to see how it is made.", Face.TEXT, 6.6f, Theme.MUTED, 3, 0, null);
        List<Guide.Way> cards = new ArrayList<>();
        for (JsonElement id : ids) {
            Guide.makes(new ItemStack(Blueprint.resolve(id.getAsString()))).stream().limit(1).filter(w -> !cards.contains(w)).forEach(cards::add);
        }
        int per = Math.max(1, (int) ((WIDE - 8) / 168));
        float wide = (WIDE - 12f - (per - 1) * 6) / per;
        for (int i = 0; i < cards.size(); i += per) {
            List<Guide.Way> row = cards.subList(i, Math.min(cards.size(), i + per));
            add(82, (g, top) -> {
                for (int c = 0; c < row.size(); c++) {
                    Guide.Way w = row.get(c);
                    float cx = c * (wide + 6);
                    Theme.box(g, cx, top, wide, 76, Theme.BOX);
                    for (int s = 0; s < 9; s++) {
                        slot(g, w.grid().get(s), cx + 6 + s % 3 * 21.5f, top + 6 + s / 3 * 21.5f);
                    }
                    float mid = cx + 72 + (wide - 72 - 30) / 2;
                    Draw.item(g, w.icon(), mid - 8, top + 12, 16);
                    Draw.centre(g, Face.PIXEL, Draw.clip(Face.PIXEL, w.place(), 5.6f, wide - 108), mid, top + 33, 5.6f, Theme.MUTED);
                    Draw.rect(g, mid - 12, top + 46, 18, 2.4f, Theme.RED);
                    Draw.convex(g, Theme.RED, mid + 6, top + 42.6f, mid + 13, top + 47.2f, mid + 6, top + 51.8f);
                    int made = Math.min(3, w.out().size());
                    for (int o = 0; o < made; o++) {
                        slot(g, w.out().get(o), cx + wide - 27, top + 38 - made * 10.75f + o * 21.5f);
                    }
                }
            });
        }
        add(4, (g, top) -> {
        });
    }

    private float left() {
        return x + SIDE + 30;
    }

    private void filter() {
        String word = search.toLowerCase(Locale.ROOT);
        shown = word.isEmpty() ? Guide.PAGES : Guide.PAGES.stream().filter(p -> p.title.toLowerCase(Locale.ROOT).contains(word) || p.body.toString().toLowerCase(Locale.ROOT).contains(word)).toList();
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        scroll += (goal - scroll) * Math.min(1, partial * 0.5f);
        kept = goal;
        Theme.title(g, "Wiki", x + 18, y + 13, 18, Theme.RED);
        Draw.text(g, Face.PIXEL, Guide.page(last).title, left(), y + 19, 10, Theme.WHITE);
        Theme.button(g, "All items", x + sheetW - 118, y + 13, 84, 18, true, over(x + sheetW - 118, y + 13, 84, 18));
        Theme.box(g, x + 16, y + 40, SIDE, 16, typing ? Theme.WHITE : Theme.FRAME);
        Theme.box(g, x + 16.8f, y + 40.8f, SIDE - 1.6f, 14.4f, Theme.WELL);
        Draw.text(g, Face.TEXT, search.isEmpty() && !typing ? "Search every page" : search + (typing ? "_" : ""), x + 22, y + 48 - Draw.half(Face.TEXT, 6.8f), 6.8f, search.isEmpty() && !typing ? Theme.DIM : Theme.WHITE);
        Draw.window(g, x + 16, y + 60, SIDE, HIGH - 14);
        for (int i = 0; i < shown.size(); i++) {
            float ry = y + 60 + i * ROW - side;
            boolean on = shown.get(i).id.equals(last);
            boolean hover = inSide() && over(x + 16, ry, SIDE, ROW - 0.6f);
            if (on || hover) {
                Theme.box(g, x + 16, ry, SIDE, ROW - 0.6f, on ? Theme.RED : 0xFF3A3947);
            }
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, shown.get(i).title, 7, SIDE - 12), x + 22, ry + (ROW - 0.6f) / 2 - Draw.half(Face.TEXT, 7), 7, on || hover ? Theme.WHITE : 0xFFB9B8C4);
        }
        if (shown.isEmpty()) {
            Draw.text(g, Face.TEXT, "No page has that word.", x + 22, y + 66, 6.8f, Theme.MUTED);
        }
        Draw.unwindow(g);
        Draw.window(g, left(), y + 40, WIDE, HIGH);
        g.pose().pushPose();
        g.pose().translate(left(), y + 40, 0);
        spots.clear();
        float at = -scroll;
        for (Bit bit : bits) {
            if (at + bit.high > -20 && at < HIGH + 20) {
                bit.paint.at(g, at);
            }
            at += bit.high;
        }
        g.pose().popPose();
        Draw.unwindow(g);
        if (most() > 0) {
            float size = Math.max(18, HIGH * HIGH / total);
            Draw.rect(g, left() + WIDE - 4, y + 40, 3, HIGH, Theme.WELL);
            Draw.rect(g, left() + WIDE - 4, y + 40 + (HIGH - size) * scroll / most(), 3, size, 0xFF5B5A67);
        }
    }

    private boolean inSide() {
        return over(x + 16, y + 60, SIDE, HIGH - 14);
    }

    private Spot spot() {
        if (!over(left(), y + 40, WIDE, HIGH)) {
            return null;
        }
        return spots.stream().filter(s -> Theme.over(mx - left(), my - y - 40, s.x, s.y, s.w, s.h)).findFirst().orElse(null);
    }

    @Override
    protected void tips(GuiGraphics g, int mouseX, int mouseY) {
        Spot s = spot();
        if (s != null) {
            g.renderTooltip(font, Component.literal(s.text), mouseX, mouseY);
        }
    }

    @Override
    protected boolean press(int button) {
        typing = over(x + 16, y + 40, SIDE, 16);
        if (over(x + sheetW - 118, y + 13, 84, 18)) {
            click(1);
            minecraft.setScreen(new RecipeScreen(this, ItemStack.EMPTY));
            return true;
        }
        for (int i = 0; inSide() && i < shown.size(); i++) {
            if (over(x + 16, y + 60 + i * ROW - side, SIDE, ROW - 0.6f)) {
                last = shown.get(i).id;
                lay();
                scroll = goal = 0;
                click(1.1f);
                return true;
            }
        }
        Spot s = spot();
        if (s != null && !s.stack.isEmpty()) {
            click(1);
            minecraft.setScreen(new RecipeScreen(this, s.stack));
            return true;
        }
        return typing;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double by) {
        place(mouseX, mouseY);
        if (inSide()) {
            side = Mth.clamp(side - (float) by * ROW * 2, 0, Math.max(0, shown.size() * ROW - HIGH + 14));
        } else {
            goal = Mth.clamp(goal - (float) by * 42, 0, most());
        }
        return true;
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (typing && c >= ' ' && c != '\u00A7' && search.length() < 24) {
            search += c;
            side = 0;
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
