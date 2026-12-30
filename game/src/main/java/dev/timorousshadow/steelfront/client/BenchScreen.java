package dev.timorousshadow.steelfront.client;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.config.sync.SyncConfig;
import com.tacz.guns.crafting.GunSmithTableIngredient;
import com.tacz.guns.crafting.GunSmithTableRecipe;
import com.tacz.guns.init.ModRecipe;
import com.tacz.guns.inventory.GunSmithTableMenu;
import com.tacz.guns.network.NetworkHandler;
import com.tacz.guns.network.message.ClientMessageCraft;
import com.tacz.guns.resource.pojo.data.block.TabConfig;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BenchScreen extends CodexScreen implements MenuAccess<GunSmithTableMenu> {
    private static final int MOST = 16;
    private final GunSmithTableMenu menu;
    private final Map<String, GunSmithTableRecipe> recipes = new LinkedHashMap<>();
    private final Map<String, List<String>> groups = new LinkedHashMap<>();
    private final List<String> tabs = new ArrayList<>(List.of("All"));
    private final Set<String> can = new HashSet<>();
    private float[][] tabAt = new float[0][];
    private int tab, times = 1;
    private String selected = "", search = "";
    private boolean typing, fitting;
    private boolean counting, fresh;
    private long pressed, turned, checked;
    private ItemStack tip = ItemStack.EMPTY;

    public BenchScreen(GunSmithTableMenu menu, Component title) {
        super(title);
        this.menu = menu;
    }

    @Override
    public GunSmithTableMenu getMenu() {
        return menu;
    }

    @Override
    protected void init() {
        if (recipes.isEmpty()) {
            read();
        }
    }

    private void read() {
        ResourceLocation block = menu.getBlockId();
        var index = TimelessAPI.getCommonBlockIndex(block).orElse(null);
        boolean open = DefaultAssets.DEFAULT_BLOCK_ID.equals(block) && !SyncConfig.ENABLE_TABLE_FILTER.get();
        Map<ResourceLocation, String> names = new LinkedHashMap<>();
        for (TabConfig config : open || index == null ? TabConfig.DEFAULT_TABS : index.getData().getTabs()) {
            names.put(config.id(), config.getName().getString());
            groups.put(config.getName().getString(), new ArrayList<>());
        }
        var filter = open || index == null ? null : index.getFilter();
        List<GunSmithTableRecipe> all = new ArrayList<>(minecraft.level.getRecipeManager().getAllRecipesFor(ModRecipe.GUN_SMITH_TABLE_CRAFTING.get()));
        all.sort(java.util.Comparator.comparing(r -> r.getOutput().getHoverName().getString()));
        for (GunSmithTableRecipe recipe : all) {
            String group = names.get(recipe.getResult().getGroup());
            if (group != null && !recipe.getOutput().isEmpty() && (filter == null || filter.contains(recipe.getId()))) {
                recipes.put(recipe.getId().toString(), recipe);
                groups.get(group).add(recipe.getId().toString());
            }
        }
        groups.values().removeIf(List::isEmpty);
        tabs.addAll(groups.keySet());
        float at = 0;
        float row = 0;
        tabAt = new float[tabs.size()][];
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
        groups.values().stream().findFirst().ifPresent(first -> selected = first.get(0));
        filter();
    }

    private void filter() {
        String words = search.toLowerCase();
        ItemStack held = minecraft.player.getMainHandItem();
        Map<String, List<String>> shown = new LinkedHashMap<>();
        groups.forEach((name, ids) -> {
            if (tab == 0 || name.equals(tabs.get(tab))) {
                List<String> left = ids.stream().filter(id -> caption(id).toLowerCase().contains(words) && (!fitting || suits(held, icon(id)))).toList();
                if (!left.isEmpty()) {
                    shown.put(name, left);
                }
            }
        });
        lay(shown);
    }

    private static boolean suits(ItemStack held, ItemStack made) {
        IGun gun = IGun.getIGunOrNull(held);
        if (gun == null) {
            return true;
        }
        return made.getItem() instanceof IAmmo ammo ? ammo.isAmmoOfGun(held, made) : made.getItem() instanceof IAttachment && gun.allowAttachment(held, made);
    }

    private boolean armed() {
        return IGun.mainHandHoldGun(minecraft.player);
    }

    public void show(int index, String words) {
        search = words;
        tab = Math.min(index, tabs.size() - 1);
        filter();
        groups.values().stream().flatMap(List::stream).filter(id -> caption(id).toLowerCase().contains(words.toLowerCase())).findFirst().ifPresent(id -> selected = id);
    }

    private boolean free() {
        return minecraft.player.getAbilities().instabuild;
    }

    private int have(GunSmithTableIngredient part) {
        int n = 0;
        var inventory = minecraft.player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && part.getIngredient().test(stack)) {
                n += stack.getCount();
            }
        }
        return n;
    }

    private boolean able(GunSmithTableRecipe recipe, int count) {
        return free() || recipe.getInputs().stream().allMatch(part -> have(part) >= part.getCount() * count);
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
        return recipes.get(id).getOutput();
    }

    @Override
    protected boolean chosen(String id) {
        return selected.equals(id);
    }

    @Override
    protected boolean ready(String id) {
        return free() || can.contains(id);
    }

    @Override
    protected String tag(String id) {
        return ready(id) ? "Ready" : "Locked";
    }

    @Override
    protected String count(List<String> ids) {
        return ids.stream().filter(this::ready).count() + "/" + ids.size();
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        tip = ItemStack.EMPTY;
        if (!free() && Util.getMillis() - checked > 500) {
            checked = Util.getMillis();
            can.clear();
            recipes.forEach((id, recipe) -> {
                if (able(recipe, 1)) {
                    can.add(id);
                }
            });
        }
        Draw.window(g, x + 3.2f, y + 3.2f, 319, sheetH - 6.4f);
        Theme.grid(g, x + 3, y + 3, 319, sheetH - 6, 34);
        Draw.unwindow(g);
        String name = menu.getBlockId() == null ? "Gun bench" : switch (menu.getBlockId().getPath()) {
            case "ammo_workbench" -> "Ammo bench";
            case "attachment_workbench" -> "Attachments";
            default -> "Gun bench";
        };
        Theme.title(g, name, x + 16, y + 13, Math.min(20, 20 * 154 / Draw.width(Face.TITLE, name, 20)), Theme.RED);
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
        for (int i = 0; i < tabs.size(); i++) {
            boolean on = i == tab;
            Draw.rect(g, tabX(i), tabY(i), tabW(i), 10, on ? Theme.RED : over(tabX(i), tabY(i), tabW(i), 11) ? 0xFF565564 : Theme.FRAME);
            Draw.rect(g, tabX(i), tabY(i) + 10, tabW(i), 1.4f, on ? Theme.RED_DARK : Theme.LIP);
            Draw.text(g, Face.PIXEL, tabs.get(i), tabX(i) + 3.5f, tabY(i) + 5 - Draw.half(Face.PIXEL, 6), 6, Theme.WHITE);
        }
        if (limit() == 0 && groups.values().stream().flatMap(List::stream).noneMatch(id -> caption(id).toLowerCase().contains(search.toLowerCase()) && (!fitting || suits(minecraft.player.getMainHandItem(), icon(id))))) {
            Draw.centre(g, Face.TEXT, "Nothing matches that search.", x + 160, y + 190, 8, Theme.MUTED);
        }
        grid(g);
        GunSmithTableRecipe recipe = recipes.get(selected);
        Draw.rect(g, x + 322, y + 3.2f, 248, sheetH - 6.4f, Theme.DEEP);
        if (recipe != null) {
            page(g, recipe, x + 330, 232);
        }
    }

    private void page(GuiGraphics g, GunSmithTableRecipe recipe, float px, float pw) {
        ItemStack stack = recipe.getOutput();
        boolean gun = stack.getItem() instanceof IGun;
        stage(g, px, y + 12, pw, 120, Theme.BLUE);
        halo(g, px + pw / 2, y + 113, 52, Theme.BLUE);
        float turn = Math.min(1, (Util.getMillis() - turned) / 260f);
        float grow = 0.85f + 0.15f * (1 - (1 - turn) * (1 - turn) * (1 - turn));
        Draw.window(g, px, y + 12, pw, 120);
        if (gun || stack.getItem() instanceof IAttachment) {
            Draw.model(g, stack.copyWithCount(1), px + pw / 2, y + 74, (gun ? 118 : 96) * grow, 14, Util.getMillis() % 18000 / 50f, 0);
        } else {
            float size = 62 * grow;
            Draw.item(g, stack.copyWithCount(1), px + pw / 2 - size / 2, y + 70 - size / 2, size);
        }
        Draw.unwindow(g);
        badge(g, stack.getHoverName().getString(), px + pw / 2, y - 3);
        facts(g, stack, px, y + 137, pw);
        parts(g, recipe, px, y + 189, pw);
        controls(g, recipe, px, y + 302, pw);
    }

    private void facts(GuiGraphics g, ItemStack stack, float fx, float fy, float fw) {
        List<Tips.Row> rows = new ArrayList<>();
        List<Component> lines = new ArrayList<>();
        String[] about = GunTips.fill(stack, rows, lines);
        if (!rows.isEmpty()) {
            float cell = (fw - 6) / 3;
            for (int i = 0; i < Math.min(6, rows.size()); i++) {
                fact(g, rows.get(i).name(), rows.get(i).text(), fx + i % 3 * (cell + 3), fy + i / 3 * 25, cell, 22);
            }
            return;
        }
        Theme.box(g, fx, fy, fw, 47, Theme.BOX);
        Draw.diamond(g, fx + 8, fy + 8.6f, 2.2f, Theme.BLUE);
        Draw.text(g, Face.PIXEL, about[0], fx + 14, fy + 6.4f, 7, Theme.WHITE);
        List<String> told = new ArrayList<>();
        lines.forEach(line -> told.addAll(Draw.wrap(Face.TEXT, line.getString(), 6.2f, fw - 14)));
        if (told.isEmpty()) {
            told.add(stack.getItem() instanceof IAmmo ? "Makes " + stack.getCount() + " rounds at a time." : "Ready to use as it is.");
        }
        boolean wide = told.size() > 3 && told.stream().limit(6).allMatch(t -> Draw.width(Face.TEXT, t, 6.2f) < fw / 2 - 12);
        int most = wide ? 6 : 3;
        for (int i = 0; i < Math.min(most, told.size()); i++) {
            Draw.text(g, Face.TEXT, told.get(i), fx + 7 + (wide ? i % 2 * (fw / 2 - 4) : 0), fy + 17 + (wide ? i / 2 : i) * 9, 6.2f, 0xFFB9B8C4);
        }
    }

    private void parts(GuiGraphics g, GunSmithTableRecipe recipe, float tx, float ty, float tw) {
        int done = 0;
        float cell = (tw - 4) / 2;
        List<GunSmithTableIngredient> inputs = recipe.getInputs();
        float step = inputs.size() > 8 ? 17 : 20;
        for (int i = 0; i < inputs.size(); i++) {
            GunSmithTableIngredient part = inputs.get(i);
            ItemStack[] options = part.getIngredient().getItems();
            ItemStack shown = options.length == 0 ? ItemStack.EMPTY : options[(int) (Util.getMillis() / 1200 % options.length)];
            int need = part.getCount() * times;
            int have = have(part);
            boolean enough = free() || have >= need;
            done += enough ? 1 : 0;
            float rx = tx + i % 2 * (cell + 4);
            float ry = ty + 16 + i / 2 * step;
            boolean over = over(rx, ry, cell, step - 2);
            Theme.box(g, rx, ry, cell, step - 2, over ? 0xFF383744 : 0xFF22222A);
            if (over && !shown.isEmpty()) {
                tip = shown;
            }
            float mid = ry + (step - 2) / 2;
            Draw.item(g, shown, rx + 3, mid - 6.5f, 13);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, shown.getHoverName().getString(), 5.9f, cell - 24), rx + 20, mid - 5.4f, 5.9f, Theme.WHITE);
            Draw.text(g, Face.PIXEL, free() ? "x" + need : have + " / " + need, rx + 20, mid + 1.8f, 6, enough ? Theme.GREEN : Theme.RED);
        }
        Theme.header(g, "Parts", done + "/" + inputs.size(), tx, ty, tw);
    }

    private void controls(GuiGraphics g, GunSmithTableRecipe recipe, float px, float cy, float pw) {
        Theme.button(g, "-", px, cy + 2, 17, 17, times > 1, over(px, cy + 2, 17, 17));
        Theme.box(g, px + 18.5f, cy + 2, 21, 17, counting ? Theme.WHITE : over(px + 18.5f, cy + 2, 21, 17) ? 0xFF8D8C9A : Theme.FRAME);
        Theme.box(g, px + 19.3f, cy + 2.8f, 19.4f, 15.4f, Theme.WELL);
        Draw.centre(g, Face.PIXEL, counting && fresh ? "_" : String.valueOf(times), px + 29, cy + 10.5f - Draw.half(Face.PIXEL, 9), 9, Theme.WHITE);
        Theme.button(g, "+", px + 41, cy + 2, 17, 17, times < MOST, over(px + 41, cy + 2, 17, 17));
        if (armed()) {
            Draw.rect(g, px + 65, cy + 5.6f, 10, 10, 0xFF0F1013);
            Draw.frame(g, px + 65, cy + 5.6f, 10, 10, 1.2f, over(px + 64, cy + 2, 64, 17) ? Theme.WHITE : 0xFF6A6978);
            if (fitting) {
                Draw.rect(g, px + 67.6f, cy + 8.2f, 4.8f, 4.8f, Theme.GREEN);
            }
            Draw.text(g, Face.PIXEL, "Fits my gun", px + 79, cy + 10.6f - Draw.half(Face.PIXEL, 6), 6, Theme.WHITE);
        }
        boolean able = able(recipe, times);
        Theme.solid(g, able ? "Build " + recipe.getOutput().getCount() * times : "Missing parts", px + pw - 98, cy, 98, 21, 0xFF5B5A67, able, over(px + pw - 98, cy, 98, 21), Util.getMillis() - pressed < 110);
    }

    @Override
    protected void tips(GuiGraphics g, int mouseX, int mouseY) {
        if (!tip.isEmpty()) {
            g.renderTooltip(font, tip, mouseX, mouseY);
        }
    }

    private boolean count(int key, char c) {
        if (!counting) {
            return false;
        }
        if (c >= '0' && c <= '9') {
            if (!fresh || c != '0') {
                times = Mth.clamp((fresh ? 0 : times * 10) + c - '0', 1, MOST);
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
                search = "";
                filter();
            }
            return true;
        }
        for (int i = 0; i < tabs.size(); i++) {
            if (over(tabX(i), tabY(i), tabW(i), 11)) {
                tab = i;
                scroll = scrollTo = 0;
                filter();
                click(0.9f);
                return true;
            }
        }
        if (hot != null && mx < x + 318) {
            if (!selected.equals(hot)) {
                selected = hot;
                times = 1;
                turned = Util.getMillis();
            }
            click(1);
            return true;
        }
        float px = x + 330;
        float cy = y + 302;
        if (over(px + 18.5f, cy + 2, 21, 17)) {
            counting = fresh = true;
            click(1);
            return true;
        }
        if (over(px, cy + 2, 17, 17) || over(px + 41, cy + 2, 17, 17)) {
            times = Mth.clamp(times + (mx < px + 30 ? -1 : 1) * (hasShiftDown() ? 5 : 1), 1, MOST);
            click(1);
            return true;
        }
        if (armed() && over(px + 64, cy + 2, 64, 17)) {
            fitting = !fitting;
            scroll = scrollTo = 0;
            filter();
            click(1);
            return true;
        }
        GunSmithTableRecipe recipe = recipes.get(selected);
        if (recipe != null && over(px + 134, cy, 98, 21)) {
            if (able(recipe, times)) {
                pressed = Util.getMillis();
                checked = 0;
                for (int i = 0; i < times; i++) {
                    NetworkHandler.CHANNEL.sendToServer(new ClientMessageCraft(recipe.getId(), menu.containerId));
                }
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
        if (typing && search.length() < 24 && SharedConstants.isAllowedChatCharacter(c)) {
            search += c;
            filter();
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (count(key, ' ')) {
            return true;
        }
        if (typing && key != GLFW.GLFW_KEY_ESCAPE) {
            if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
                search = search.substring(0, search.length() - 1);
                filter();
            } else if (key == GLFW.GLFW_KEY_ENTER) {
                typing = false;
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
    public void onClose() {
        minecraft.player.closeContainer();
        super.onClose();
    }

    public void build() {
        mouseClicked((x + 330 + 180) * k, (y + 312) * k, 0);
    }
}
