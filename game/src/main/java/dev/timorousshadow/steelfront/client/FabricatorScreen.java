package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.CraftPacket;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.world.Blueprint;
import dev.timorousshadow.steelfront.world.FabricatorMenu;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class FabricatorScreen extends CodexScreen implements MenuAccess<FabricatorMenu> {
    private final FabricatorMenu menu;
    private final List<String> tabs = new ArrayList<>(List.of("All", "Can build", "Starter"));
    private static final Set<String> STARTER = Set.of("crowbar", "wrench", "head_torch", "folding_ladder", "canteen", "bandage", "supply_crate", "steel_plate", "steel_pipe", "steel_rod", "copper_wire", "lead_battery", "circuit_board",
        "electric_motor", "coal_generator", "portable_generator", "crusher", "arc_furnace", "rolling_mill", "item_extractor", "field_pack", "refrigerator", "mob_repulsor", "magnet");
    private final Map<String, List<Component>> hints = new HashMap<>();
    private List<Blueprint> shown = List.of();
    private float[][] tabAt;
    private int tab, times = 1;
    private Blueprint selected = Blueprint.ALL.get(0);
    private String search = "";
    private boolean typing, chain = true;
    private boolean counting, fresh;
    private Map<String, Integer> stock = Map.of();
    private final Set<String> can = new HashSet<>();
    private long pressed, turned, checked;
    private ItemStack tip = ItemStack.EMPTY;

    public FabricatorScreen(FabricatorMenu menu, Inventory inventory, Component title) {
        super(title);
        this.menu = menu;
        Blueprint.ALL.stream().map(b -> b.category).distinct().forEach(tabs::add);
        place();
        filter();
    }

    @Override
    public FabricatorMenu getMenu() {
        return menu;
    }

    private void filter() {
        String words = search.toLowerCase();
        shown = Blueprint.ALL.stream().filter(b -> (tab == 0 || tab == 1 && ready(b.result) || tab == 2 && STARTER.contains(b.result) || b.category.equals(tabs.get(tab))) && name(b).toLowerCase().contains(words)).collect(Collectors.toList());
        Map<String, List<String>> groups = new LinkedHashMap<>();
        shown.forEach(b -> groups.computeIfAbsent(b.category, c -> new ArrayList<>()).add(b.result));
        lay(groups);
    }

    private static String name(Blueprint blueprint) {
        return blueprint.stack().getHoverName().getString();
    }

    private static String name(String id) {
        return new ItemStack(Blueprint.resolve(id)).getHoverName().getString();
    }

    private boolean free() {
        return minecraft.player.getAbilities().instabuild;
    }

    public void select(int index) {
        open(Blueprint.ALL.get(index));
    }

    public void search(String text) {
        search = text;
        filter();
    }

    private void open(Blueprint blueprint) {
        if (selected != blueprint) {
            selected = blueprint;
            times = 1;
            turned = Util.getMillis();
        }
    }

    private void place() {
        tabAt = new float[tabs.size()][];
        float at = 0;
        float row = 0;
        for (int i = 0; i < tabs.size(); i++) {
            if (at + tabW(i) > 298) {
                at = 0;
                row += 14;
            }
            tabAt[i] = new float[]{at, row};
            at += tabW(i) + 3;
        }
        gridTop = 43 + row + 18;
        gridH = 325 - gridTop;
    }

    private float tabX(int i) {
        return x + 16 + tabAt[i][0];
    }

    private float tabY(int i) {
        return y + 43 + tabAt[i][1];
    }

    private float tabW(int i) {
        return Draw.width(Face.PIXEL, tabs.get(i), 6) + 7;
    }

    @Override
    protected ItemStack icon(String id) {
        return new ItemStack(Blueprint.resolve(id));
    }

    @Override
    protected boolean chosen(String id) {
        return selected.result.equals(id);
    }

    @Override
    protected boolean ready(String id) {
        return free() || can.contains(id);
    }

    @Override
    protected String tag(String id) {
        int have = stock.getOrDefault(id, 0);
        return have > 0 ? "Have " + have : ready(id) ? "Ready" : "Locked";
    }

    @Override
    protected String count(List<String> ids) {
        return ids.stream().filter(this::ready).count() + "/" + ids.size();
    }

    private void refresh() {
        stock = Blueprint.stock(minecraft.player.getInventory());
        if (Util.getMillis() - checked > 250) {
            checked = Util.getMillis();
            Set<String> before = Set.copyOf(can);
            can.clear();
            Blueprint.ALL.stream().filter(b -> b.plan(stock, 1, chain) != null).forEach(b -> can.add(b.result));
            if (tab == 1 && !before.equals(can)) {
                filter();
            }
        }
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        tip = ItemStack.EMPTY;
        refresh();
        Draw.window(g, x + 3.2f, y + 3.2f, 319, sheetH - 6.4f);
        Theme.grid(g, x + 3, y + 3, 319, sheetH - 6, 34);
        Draw.unwindow(g);
        Theme.title(g, "Fabricator", x + 16, y + 13, 20, Theme.RED);
        search(g);
        for (int i = 0; i < tabs.size(); i++) {
            boolean on = i == tab;
            boolean over = over(tabX(i), tabY(i), tabW(i), 11);
            Draw.rect(g, tabX(i), tabY(i), tabW(i), 10, on ? Theme.RED : over ? 0xFF565564 : Theme.FRAME);
            Draw.rect(g, tabX(i), tabY(i) + 10, tabW(i), 1.4f, on ? Theme.RED_DARK : Theme.LIP);
            Draw.text(g, Face.PIXEL, tabs.get(i), tabX(i) + 3.5f, tabY(i) + 5 - Draw.half(Face.PIXEL, 6), 6, Theme.WHITE);
        }
        if (shown.isEmpty()) {
            Draw.centre(g, Face.TEXT, tab == 1 && search.isEmpty() ? "Nothing can be built from what you carry." : "Nothing matches that search.", x + 160, y + 160, 8, Theme.MUTED);
        }
        grid(g);
        page(g);
    }

    private void search(GuiGraphics g) {
        boolean over = over(x + 190, y + 16, 122, 14);
        Draw.rect(g, x + 190, y + 16, 122, 14, 0xFF131418);
        Draw.frame(g, x + 190, y + 16, 122, 14, 0.8f, typing ? Theme.WHITE : over ? 0xFF8D8C9A : Theme.FRAME);
        if (search.isEmpty() && !typing) {
            Draw.text(g, Face.TEXT, "Search", x + 196, y + 20.4f, 7, Theme.DIM);
        } else {
            float tw = Draw.text(g, Face.TEXT, search, x + 196, y + 20.4f, 7, Theme.WHITE);
            if (typing && Util.getMillis() / 500 % 2 == 0) {
                Draw.rect(g, x + 196.6f + tw, y + 18.6f, 0.8f, 8.6f, Theme.WHITE);
            }
        }
    }

    private void page(GuiGraphics g) {
        float px = x + 330;
        float pw = 232;
        Draw.rect(g, x + 322, y + 3.2f, 248, sheetH - 6.4f, Theme.DEEP);
        stage(g, px, y + 12, pw, 120, Theme.BLUE);
        halo(g, px + pw / 2, y + 113, 52, Theme.BLUE);
        float turn = Math.min(1, (Util.getMillis() - turned) / 260f);
        float grow = 0.85f + 0.15f * (1 - (1 - turn) * (1 - turn) * (1 - turn));
        Specs.Vehicle vehicle = Specs.VEHICLES.get(selected.result);
        Specs.Gun gun = Specs.GUNS.get(selected.result);
        ItemStack stack = selected.stack();
        float spin = Util.getMillis() % 18000 / 50f;
        Draw.window(g, px, y + 12, pw, 120);
        if (vehicle != null) {
            Draw.vehicle(g, vehicle.mesh, px + pw / 2, y + 82, 1.02f * Math.min(1, vehicle.plan * 1.6f) * grow, 20, spin, Mth.sin(Util.getMillis() / 1800f) * 22, 3, 1);
        } else {
            Draw.model(g, stack.copyWithCount(1), px + pw / 2, y + 76, (gun != null ? 128 : 82) * grow, 18, spin, 0);
        }
        Draw.unwindow(g);
        badge(g, name(selected), px + pw / 2, y - 3);
        facts(g, vehicle, gun, px, y + 137, pw);
        parts(g, px, y + 189, pw);
        controls(g, px, y + 302, pw);
    }

    private void facts(GuiGraphics g, Specs.Vehicle vehicle, Specs.Gun gun, float fx, float fy, float fw) {
        List<String[]> rows = new ArrayList<>();
        if (vehicle != null) {
            rows.add(new String[]{"Type", vehicle.type});
            rows.add(new String[]{"Weight", Math.round(vehicle.mass) + " tonnes"});
            rows.add(new String[]{"Speed", Math.round(vehicle.maxSpeed) + " km/h"});
            rows.add(new String[]{"Armour", Math.round(vehicle.armor.get(0).front) + " mm front"});
            rows.add(new String[]{"Crew", String.valueOf(vehicle.seats.size())});
            rows.add(new String[]{"Engine", Math.round(vehicle.power) + " kW"});
        } else if (gun != null) {
            rows.add(new String[]{"Type", gun.type});
            rows.add(new String[]{"Round", Specs.ROUNDS.get(gun.round).name});
            rows.add(new String[]{"Magazine", gun.magazine + " rounds"});
            rows.add(new String[]{"Fire rate", gun.rpm + " rpm"});
            rows.add(new String[]{"Weight", String.format("%.1f kg", gun.weight)});
            rows.add(new String[]{"Damage", String.valueOf(Math.round(Specs.ROUNDS.get(gun.round).damage))});
        }
        if (!rows.isEmpty()) {
            float cell = (fw - 6) / 3;
            for (int i = 0; i < rows.size(); i++) {
                fact(g, rows.get(i)[0], rows.get(i)[1], fx + i % 3 * (cell + 3), fy + i / 3 * 25, cell, 22);
            }
            return;
        }
        dev.timorousshadow.steelfront.Content.ItemSpec spec = dev.timorousshadow.steelfront.Content.ITEM_SPECS.get(selected.result);
        List<String> used = Blueprint.ALL.stream().filter(b -> b.ingredients.containsKey(selected.result)).map(FabricatorScreen::name).toList();
        boolean told = spec != null && spec.info != null;
        String text = told ? spec.info : used.isEmpty() ? "Ready to use as it is." : String.join(", ", used) + ".";
        Theme.box(g, fx, fy, fw, 47, Theme.BOX);
        Draw.diamond(g, fx + 8, fy + 8.6f, 2.2f, Theme.BLUE);
        Draw.text(g, Face.PIXEL, told || used.isEmpty() ? "Role" : "Used for", fx + 14, fy + 6.4f, 7, Theme.WHITE);
        List<String> lines = Draw.wrap(Face.TEXT, text, 6.6f, fw - 14);
        for (int i = 0; i < Math.min(3, lines.size()); i++) {
            String line = i == 2 && lines.size() > 3 ? Draw.clip(Face.TEXT, lines.get(i) + " " + lines.get(3), 6.6f, fw - 14) : lines.get(i);
            Draw.text(g, Face.TEXT, line, fx + 7, fy + 17 + i * 9, 6.6f, 0xFFB9B8C4);
        }
    }

    private void parts(GuiGraphics g, float tx, float ty, float tw) {
        int done = 0;
        int i = 0;
        float cell = (tw - 4) / 2;
        for (Map.Entry<String, Integer> entry : selected.ingredients.entrySet()) {
            int need = entry.getValue() * times;
            int have = stock.getOrDefault(entry.getKey(), 0);
            boolean enough = free() || have >= need;
            done += enough ? 1 : 0;
            float rx = tx + i % 2 * (cell + 4);
            float ry = ty + 16 + i / 2 * 20;
            boolean over = over(rx, ry, cell, 18);
            ItemStack part = new ItemStack(Blueprint.resolve(entry.getKey()));
            Theme.box(g, rx, ry, cell, 18, over && Blueprint.of(entry.getKey()) != null ? 0xFF383744 : 0xFF22222A);
            if (over) {
                tip = part;
            }
            Draw.item(g, part, rx + 3, ry + 2.5f, 13);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, part.getHoverName().getString(), 5.9f, cell - 24), rx + 20, ry + 3.6f, 5.9f, Theme.WHITE);
            Draw.text(g, Face.PIXEL, free() ? "x" + need : have + " / " + need, rx + 20, ry + 11, 6, enough ? Theme.GREEN : Theme.RED);
            i++;
        }
        Theme.header(g, "Parts", done + "/" + selected.ingredients.size(), tx, ty, tw);
        if (!free() && selected.plan(stock, times, chain) == null) {
            Map<String, Integer> missing = selected.shortage(stock, times);
            String text = missing.isEmpty() ? "Turn on Auto parts to build this." : "Gather " + missing.entrySet().stream().map(e -> e.getValue() + " " + name(e.getKey()).toLowerCase()).collect(Collectors.joining(", ")) + ".";
            List<String> lines = Draw.wrap(Face.TEXT, text, 6, tw);
            float ry = ty + 18 + (i + 1) / 2 * 20;
            for (int n = 0; n < lines.size() && ry < y + 296; n++, ry += 7.6f) {
                String line = ry + 7.6f >= y + 296 && n < lines.size() - 1 ? Draw.clip(Face.TEXT, lines.get(n) + " " + lines.get(n + 1), 6, tw) : lines.get(n);
                Draw.text(g, Face.TEXT, line, tx, ry, 6, 0xFFFF8A7C);
            }
        }
    }

    public void tab(int to) {
        tab = to;
        scrollTo = scroll = 0;
        filter();
    }

    private void controls(GuiGraphics g, float px, float cy, float pw) {
        Theme.button(g, "-", px, cy + 2, 17, 17, times > 1, over(px, cy + 2, 17, 17));
        Theme.box(g, px + 18.5f, cy + 2, 21, 17, counting ? Theme.WHITE : over(px + 18.5f, cy + 2, 21, 17) ? 0xFF8D8C9A : Theme.FRAME);
        Theme.box(g, px + 19.3f, cy + 2.8f, 19.4f, 15.4f, Theme.WELL);
        Draw.centre(g, Face.PIXEL, counting && fresh ? "_" : String.valueOf(times), px + 29, cy + 10.5f - Draw.half(Face.PIXEL, times > 99 ? 7 : 9), times > 99 ? 7 : 9, Theme.WHITE);
        Theme.button(g, "+", px + 41, cy + 2, 17, 17, times < selected.most(), over(px + 41, cy + 2, 17, 17));
        if (!free()) {
            boolean over = over(px + 64, cy + 2, 58, 17);
            Draw.rect(g, px + 65, cy + 5.6f, 10, 10, 0xFF0F1013);
            Draw.frame(g, px + 65, cy + 5.6f, 10, 10, 1.2f, over ? Theme.WHITE : 0xFF6A6978);
            if (chain) {
                Draw.rect(g, px + 67.6f, cy + 8.2f, 4.8f, 4.8f, Theme.GREEN);
            }
            Draw.text(g, Face.PIXEL, "Auto parts", px + 79, cy + 8.6f, 6, Theme.WHITE);
        }
        boolean able = free() || selected.plan(stock, times, chain) != null;
        Theme.solid(g, able ? "Build " + selected.count * times : "Missing parts", px + pw - 98, cy, 98, 21, 0xFF5B5A67, able, over(px + pw - 98, cy, 98, 21), Util.getMillis() - pressed < 110);
    }

    @Override
    protected void tips(GuiGraphics g, int mouseX, int mouseY) {
        if (!tip.isEmpty()) {
            List<Component> lines = new ArrayList<>(getTooltipFromItem(minecraft, tip));
            lines.addAll(hints.computeIfAbsent(Guide.id(tip), id -> RecipeHints.of(tip)));
            g.renderComponentTooltip(font, lines, mouseX, mouseY);
        }
    }

    private boolean count(int key, char c) {
        if (!counting) {
            return false;
        }
        if (c >= '0' && c <= '9') {
            if (!fresh || c != '0') {
                times = Mth.clamp((fresh ? 0 : times * 10) + c - '0', 1, selected.most());
                fresh = false;
            }
        } else if (key == GLFW.GLFW_KEY_BACKSPACE) {
            fresh = fresh || times < 10;
            times = Math.max(1, times / 10);
        } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_ESCAPE) {
            counting = false;
        }
        return true;
    }

    @Override
    protected boolean press(int button) {
        counting = false;
        typing = over(x + 190, y + 16, 122, 14);
        if (typing) {
            if (button == 1) {
                search("");
            }
            return true;
        }
        for (int i = 0; i < tabs.size(); i++) {
            if (over(tabX(i), tabY(i), tabW(i), 11)) {
                tab = i;
                scrollTo = 0;
                scroll = 0;
                filter();
                click(0.9f);
                return true;
            }
        }
        if (hot != null && mx < x + 318) {
            open(Blueprint.of(hot));
            click(1);
            return true;
        }
        float px = x + 330;
        int i = 0;
        for (String id : selected.ingredients.keySet()) {
            if (over(px + i % 2 * 118, y + 205 + i / 2 * 20, 114, 18) && Blueprint.of(id) != null) {
                open(Blueprint.of(id));
                click(1);
                return true;
            }
            i++;
        }
        float cy = y + 302;
        int step = hasShiftDown() ? 10 : 1;
        if (over(px + 18.5f, cy + 2, 21, 17)) {
            counting = fresh = true;
            click(1);
            return true;
        }
        if (over(px, cy + 2, 17, 17) || over(px + 41, cy + 2, 17, 17)) {
            times = Mth.clamp(times + (mx < px + 30 ? -step : step), 1, selected.most());
            click(1);
            return true;
        }
        if (!free() && over(px + 64, cy + 2, 58, 17)) {
            chain = !chain;
            checked = 0;
            click(1);
            return true;
        }
        if (over(px + 134, cy, 98, 21)) {
            if (free() || selected.plan(Blueprint.stock(minecraft.player.getInventory()), times, chain) != null) {
                pressed = Util.getMillis();
                Net.toServer(new CraftPacket(Blueprint.ALL.indexOf(selected), times, chain));
            } else {
                click(0.6f);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (count(0, c)) {
            return true;
        }
        if (typing && search.length() < 24 && net.minecraft.SharedConstants.isAllowedChatCharacter(c)) {
            search(search + c);
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (count(key, ' ')) {
            return true;
        }
        if (typing) {
            if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
                search(hasControlDown() ? "" : search.substring(0, search.length() - 1));
                return true;
            }
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_ESCAPE) {
                typing = false;
                return true;
            }
            return true;
        }
        if (minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void tick() {
        if (!minecraft.player.isAlive() || minecraft.player.isRemoved()) {
            minecraft.player.closeContainer();
        }
    }

    @Override
    public void onClose() {
        minecraft.player.closeContainer();
        super.onClose();
    }
}
