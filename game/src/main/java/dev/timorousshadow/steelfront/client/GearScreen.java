package dev.timorousshadow.steelfront.client;

import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.gear.Gear;
import dev.timorousshadow.steelfront.net.GearPackets.Order;
import dev.timorousshadow.steelfront.net.Net;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

public class GearScreen extends CodexScreen {
    private static final int[] COLOURS = {Theme.TEAL, Theme.VIOLET, Theme.PINK};
    private boolean pieces, dragging;
    private int page;
    private float turn = 24;

    public GearScreen() {
        super(Component.literal("Gear"));
        gridTop = 44;
        gridH = 282;
        Map<String, List<String>> groups = new LinkedHashMap<>();
        for (Gear.Slot slot : Gear.Slot.values()) {
            groups.put(slot.label, Gear.SPECS.entrySet().stream().filter(e -> e.getValue().slot == slot).map(Map.Entry::getKey).toList());
        }
        lay(groups);
    }

    public void open(int tab) {
        pieces = tab >= 0;
        if (pieces) {
            jump(Gear.Slot.values()[tab].label);
        }
    }

    public void page(int page) {
        pieces = false;
        this.page = page;
    }

    private boolean free() {
        return minecraft.player.getAbilities().instabuild;
    }

    private String[] worn() {
        return Gear.worn(minecraft.player);
    }

    private int pages() {
        return (Gear.KITS.size() + 2) / 3;
    }

    private float cardX(int i) {
        return x + 34 + i * 182;
    }

    @Override
    protected boolean chosen(String id) {
        return List.of(worn()).contains(id);
    }

    @Override
    protected boolean ready(String id) {
        return free() || chosen(id) || minecraft.player.getInventory().countItem(Content.item(id)) > 0;
    }

    @Override
    protected String tag(String id) {
        return chosen(id) ? "Worn" : ready(id) ? "Wear" : "Locked";
    }

    @Override
    protected String count(List<String> ids) {
        return ids.stream().filter(this::ready).count() + "/" + ids.size();
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        if (pieces) {
            wardrobe(g);
        } else {
            kits(g);
        }
    }

    private void kits(GuiGraphics g) {
        String[] worn = worn();
        Theme.title(g, "Gear kits", x + 34, y + 14, 23, Theme.RED);
        Draw.right(g, Face.PIXEL, page + 1 + "/" + pages(), x + 562, y + 24, 9, Theme.WHITE);
        for (int i = 0; i < 3 && page * 3 + i < Gear.KITS.size(); i++) {
            Gear.Kit kit = Gear.KITS.get(page * 3 + i);
            int colour = COLOURS[(page + i) % 3];
            float cx = cardX(i);
            float cy = y + 76;
            float mid = cx + 84;
            boolean ready = Gear.ready(minecraft.player, kit);
            boolean mine = List.of(worn).equals(kit.items);
            boolean hover = over(cx, cy, 168, 182);
            Theme.card(g, cx, cy, 168, 182, mine ? colour : Theme.EDGE);
            Theme.emblem(g, mid, cy + 38, 58, colour, i, hover);
            figure(g, kit.items.toArray(String[]::new), mid, cy + 84, 0.5f, hover ? Util.getMillis() % 9000 / 25f : 24);
            long count = kit.items.stream().filter(s -> !s.isEmpty()).count();
            Draw.lift(g, 240, () -> {
                Draw.centre(g, Face.PIXEL, kit.name, mid, cy + 102, 10, Theme.WHITE);
                Draw.rhomb(g, cx + 26, cy + 112, 2, 0.7f, Theme.FRAME);
                Draw.rhomb(g, cx + 142, cy + 112, 2, 0.7f, Theme.FRAME);
                Draw.rect(g, cx + 30, cy + 111.6f, 108, 0.8f, Theme.EDGE);
                Draw.centre(g, Face.PIXEL, count + " pieces", mid, cy + 116, 6.4f, Theme.WHITE);
                List<String> lines = Draw.wrap(Face.TEXT, kit.info, 6.4f, 138);
                for (int n = 0; n < Math.min(2, lines.size()); n++) {
                    Draw.centre(g, Face.TEXT, lines.get(n), mid, cy + 125.4f + n * 8, 6.4f, Theme.MUTED);
                }
            });
            Gear.Stats stats = Gear.stats(kit.items.toArray(String[]::new));
            float by = cy + 141;
            Draw.vertical(g, cx + 5, by, 158, 19, 0xFF16402F, 0xFF13281F);
            Draw.text(g, Face.BOLD, "PROTECTION", cx + 8, by + 3, 5.4f, Theme.WHITE);
            Theme.tag(g, String.format("%.1f kg", stats.weight()), cx + 52, by + 0.8f, Theme.YELLOW, 0xFF3A2A08);
            Draw.right(g, Face.BOLD, Math.round(stats.protect()) + "%", cx + 160, by + 3, 5.8f, Theme.WHITE);
            Draw.rect(g, cx + 8, by + 11.4f, 152, 5, 0xFF0C1712);
            Draw.rect(g, cx + 8, by + 11.4f, 152 * Math.min(1, stats.protect() / 70), 5, Theme.GREEN);
            Theme.button(g, mine ? "Wearing" : ready ? "Wear kit" : "Pieces missing", cx + 5, cy + 162.5f, 158, 16, ready && !mine, over(cx + 5, cy + 162.5f, 158, 16));
        }
        Theme.button(g, "<", x + 9, y + 152, 16, 24, page > 0, over(x + 9, y + 152, 16, 24));
        Theme.button(g, ">", x + 575, y + 152, 16, 24, page < pages() - 1, over(x + 575, y + 152, 16, 24));
        banner(g, worn);
    }

    private void banner(GuiGraphics g, String[] worn) {
        float by = y + 272;
        Draw.rect(g, x + 30, by, 540, 46, Theme.DEEP);
        Draw.frame(g, x + 30, by, 540, 46, 0.9f, Theme.EDGE);
        for (int i = 0; i < 4; i++) {
            float sx = i % 2 == 0 ? x + 28 : x + 567;
            float sy = i < 2 ? by - 2 : by + 43;
            Draw.frame(g, sx, sy, 5, 5, 0.9f, Theme.FRAME);
        }
        Draw.sideways(g, x + 31, by + 1, 150, 44, 0xFF4A3A20, 0x004A3A20);
        float ix = x + 37;
        for (String id : worn) {
            if (!id.isEmpty()) {
                Draw.item(g, new ItemStack(Content.item(id)), ix, by + 12.5f, 21);
                ix += 26;
            }
        }
        String name = Gear.KITS.stream().filter(k -> List.of(worn).equals(k.items)).map(k -> k.name).findFirst().orElse(List.of(worn).stream().allMatch(String::isEmpty) ? "Nothing yet" : "Own mix");
        Draw.text(g, Face.PIXEL, "Wearing", x + 172, by + 9, 7, Theme.WHITE);
        Theme.title(g, name, x + 172, by + 19, 16, Theme.WHITE);
        Theme.solid(g, "Pick pieces", x + 424, by + 10, 134, 26, 0xFF5B5A67, true, over(x + 424, by + 10, 134, 26), false);
    }

    private void wardrobe(GuiGraphics g) {
        Draw.window(g, x + 3.2f, y + 3.2f, 319, sheetH - 6.4f);
        Theme.grid(g, x + 3, y + 3, 319, sheetH - 6, 34);
        Draw.unwindow(g);
        Theme.title(g, "Gear", x + 16, y + 13, 20, Theme.RED);
        Theme.button(g, "Back to kits", x + 222, y + 14, 88, 17, true, over(x + 222, y + 14, 88, 17));
        String[] worn = worn();
        if (packed(worn)) {
            Theme.button(g, "Open pack", x + 126, y + 14, 88, 17, true, over(x + 126, y + 14, 88, 17));
        }
        grid(g);
        String[] shown = worn.clone();
        if (hot != null) {
            shown[Gear.SPECS.get(hot).slot.ordinal()] = hot;
        }
        float px = x + 330;
        float pw = 232;
        Draw.rect(g, x + 322, y + 3.2f, 248, sheetH - 6.4f, Theme.DEEP);
        stage(g, px, y + 12, pw, 164, Theme.BLUE);
        halo(g, px + pw / 2, y + 160, 50, Theme.BLUE);
        figure(g, shown, px + pw / 2, y + 162, 0.68f, turn);
        badge(g, hot != null ? Gear.SPECS.get(hot).name : "Your gear", px + pw / 2, y - 3);
        Theme.button(g, Gear.state(minecraft.player, Gear.PLAIN) ? "Show gear" : "Hide gear", px + 4, y + 155, 62, 17, true, over(px + 4, y + 155, 62, 17));
        Theme.button(g, Gear.state(minecraft.player, Gear.ARMOUR) ? "Show armour" : "Hide armour", px + pw - 84, y + 155, 80, 17, true, over(px + pw - 84, y + 155, 80, 17));
        Gear.Stats now = Gear.stats(worn);
        Gear.Stats next = Gear.stats(shown);
        float cell = (pw - 6) / 3;
        stat(g, "Protection", now.protect(), next.protect(), "%", px, y + 181, cell);
        stat(g, "Weight", now.weight(), next.weight(), " kg", px + cell + 3, y + 181, cell);
        stat(g, "Speed lost", now.slow() * 100, next.slow() * 100, "%", px + 2 * (cell + 3), y + 181, cell);
        stat(g, "Radiation", now.rad() * 100, next.rad() * 100, "% blocked", px, y + 206, (pw - 3) / 2);
        stat(g, "Fire", now.fire() * 100, next.fire() * 100, "% blocked", px + (pw + 3) / 2, y + 206, (pw - 3) / 2);
        long count = java.util.Arrays.stream(worn).filter(s -> !s.isEmpty()).count();
        Theme.header(g, "Wearing", count + "/5", px, y + 235, pw);
        for (int i = 0; i < 5; i++) {
            float cx = px + pw * (i + 0.5f) / 5;
            boolean over = !worn[i].isEmpty() && over(cx - 21, y + 252, 42, 62);
            Theme.tile(g, cx, y + 275, 19, over ? 0xFF34353E : 0xFF25262C, over ? Theme.RED : 0);
            if (!worn[i].isEmpty()) {
                Draw.item(g, new ItemStack(Content.item(worn[i])), cx - 11.5f, y + 263.5f, 23);
            }
            Draw.centre(g, Face.PIXEL, Gear.Slot.values()[i].label, cx, y + 300, 6.2f, worn[i].isEmpty() ? Theme.DIM : Theme.WHITE);
            Draw.centre(g, Face.TEXT, worn[i].isEmpty() ? "Empty" : "Take off", cx, y + 309, 5.4f, over ? 0xFFFF8A7C : Theme.MUTED);
        }
    }

    private void stat(GuiGraphics g, String name, float now, float next, String unit, float sx, float sy, float sw) {
        boolean change = Math.abs(now - next) > 0.05f;
        String text = (unit.equals(" kg") ? String.format("%.1f", next) : String.valueOf(Math.round(next))) + unit;
        fact(g, name, change ? "" : text, sx, sy, sw, 22);
        if (change) {
            boolean better = name.equals("Weight") || name.equals("Speed lost") ? next < now : next > now;
            Draw.text(g, Face.BOLD, text, sx + 5, sy + 13.4f, 6.6f, better ? Theme.GREEN : 0xFFFF6B5C);
        }
    }

    static void figure(GuiGraphics g, String[] shown, float fx, float fy, float size, float turn) {
        var body = net.minecraft.client.Minecraft.getInstance().player;
        float[] old = {body.yBodyRot, body.getYRot(), body.getXRot(), body.yHeadRot, body.yHeadRotO, body.yBodyRotO, body.xRotO, body.yRotO};
        body.yBodyRot = body.yBodyRotO = body.yHeadRot = body.yHeadRotO = body.yRotO = 180;
        body.setYRot(180);
        body.setXRot(0);
        body.xRotO = 0;
        Quaternionf q = Axis.ZP.rotationDegrees(180).mul(Axis.XP.rotationDegrees(-8)).mul(Axis.YP.rotationDegrees(turn));
        g.flush();
        g.pose().pushPose();
        g.pose().translate(fx, fy, 120);
        g.pose().scale(size, size, size);
        GearLayer.preview = shown;
        InventoryScreen.renderEntityInInventory(g, 0, 0, 100, q, null, body);
        GearLayer.preview = null;
        g.pose().popPose();
        body.yBodyRot = old[0];
        body.setYRot(old[1]);
        body.setXRot(old[2]);
        body.yHeadRot = old[3];
        body.yHeadRotO = old[4];
        body.yBodyRotO = old[5];
        body.xRotO = old[6];
        body.yRotO = old[7];
    }

    @Override
    protected void tips(GuiGraphics g, int mouseX, int mouseY) {
        if (pieces && hot != null) {
            g.renderTooltip(font, new ItemStack(Content.item(hot)), mouseX, mouseY);
        }
    }

    @Override
    protected boolean press(int button) {
        return pieces ? pressPiece() : pressKit();
    }

    private boolean pressKit() {
        if (over(x + 9, y + 152, 16, 24) && page > 0 || over(x + 575, y + 152, 16, 24) && page < pages() - 1) {
            page += mx < x + 300 ? -1 : 1;
            click(1.1f);
            return true;
        }
        if (over(x + 424, y + 282, 134, 26)) {
            pieces = true;
            click(1);
            return true;
        }
        for (int i = 0; i < 3 && page * 3 + i < Gear.KITS.size(); i++) {
            if (over(cardX(i) + 5, y + 238.5f, 158, 16)) {
                boolean ready = Gear.ready(minecraft.player, Gear.KITS.get(page * 3 + i));
                if (ready) {
                    Net.toServer(new Order(Order.Kind.KIT, "", page * 3 + i));
                }
                click(ready ? 1 : 0.6f);
                return true;
            }
        }
        return false;
    }

    private static boolean packed(String[] worn) {
        return java.util.Arrays.stream(worn).anyMatch(id -> dev.timorousshadow.steelfront.gear.Packs.size(id) > 0);
    }

    private boolean pressPiece() {
        boolean armour = over(x + 478, y + 155, 80, 17);
        if (armour || over(x + 334, y + 155, 62, 17)) {
            Net.toServer(new Order(armour ? Order.Kind.ARMOUR : Order.Kind.PLAIN, "", 0));
            click(1);
            return true;
        }
        if (packed(worn()) && over(x + 126, y + 14, 88, 17)) {
            Net.toServer(new Order(Order.Kind.PACK, "", 0));
            click(1);
            return true;
        }
        if (over(x + 222, y + 14, 88, 17)) {
            pieces = false;
            click(0.9f);
            return true;
        }
        String[] worn = worn();
        if (hot != null && mx < x + 318) {
            int slot = Gear.SPECS.get(hot).slot.ordinal();
            Net.toServer(worn[slot].equals(hot) ? new Order(Order.Kind.REMOVE, "", slot) : new Order(Order.Kind.WEAR, hot, 0));
            click(1);
            return true;
        }
        for (int i = 0; i < 5; i++) {
            if (!worn[i].isEmpty() && over(x + 330 + 232 * (i + 0.5f) / 5 - 21, y + 252, 42, 62)) {
                Net.toServer(new Order(Order.Kind.REMOVE, "", i));
                click(0.8f);
                return true;
            }
        }
        dragging = over(x + 330, y + 12, 232, 164);
        return dragging;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (!pieces) {
            page = net.minecraft.util.Mth.clamp(page - (int) Math.signum(amount), 0, pages() - 1);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (dragging) {
            turn += (float) dx * 1.4f;
        }
        return dragging;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (ClientSetup.GEAR.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
