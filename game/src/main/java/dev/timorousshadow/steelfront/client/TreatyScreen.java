package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.TradePackets;
import dev.timorousshadow.steelfront.net.TradePackets.Act;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class TreatyScreen extends PaperScreen {
    private static final int[] CASH = {-1000, -100, -10, 10, 100, 1000}, DAYS = {-7, -1, 1, 7};
    private static final int LIST = 4, SIDES = 11;
    private final CompoundTag data;
    public boolean fresh, swap;
    private int pick, scroll, down, days = 7;
    private long money = 100;

    public TreatyScreen(CompoundTag data) {
        super(Component.literal("Treaties"), 470, 300);
        this.data = data;
    }

    public static void receive(TradePackets.View packet) {
        TreatyScreen next = new TreatyScreen(packet.tag());
        if (Minecraft.getInstance().screen instanceof TreatyScreen old) {
            next.scroll = old.scroll;
        }
        Minecraft.getInstance().setScreen(next);
    }

    private ListTag list(String key) {
        return data.getList(key, Tag.TAG_COMPOUND);
    }

    private void solid(GuiGraphics g, String text, float bx, float by, float bw, float bh, int colour, boolean on) {
        Theme.solid(g, text, bx, by, bw, bh, colour, on, over(bx, by, bw, bh), false);
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Theme.title(g, "Treaties", x + 18, y + 13, 18, Theme.RED);
        if (!data.contains("Pacts")) {
            Draw.centre(g, Face.TEXT, "Join a faction first. Press O to found one or see invitations.", x + sheetW / 2, y + 150, 7.4f, Theme.MUTED);
            return;
        }
        solid(g, "Agreements", x + 18, y + 40, 215, 18, fresh ? 0xFF5B5A67 : Theme.RED, true);
        solid(g, "New offer", x + 237, y + 40, 215, 18, fresh ? Theme.RED : 0xFF5B5A67, true);
        if (fresh) {
            offer(g);
        } else {
            pacts(g);
        }
    }

    private void pacts(GuiGraphics g) {
        ListTag list = list("Pacts");
        Theme.header(g, "Treaties and offers", "Treasury " + QuestScreen.money(data.getLong("Cash")), x + 18, y + 66, 434);
        if (list.isEmpty()) {
            Draw.centre(g, Face.TEXT, "Nothing yet. Make a new offer to another faction.", x + sheetW / 2, y + 160, 7.4f, Theme.MUTED);
        }
        for (int i = 0; i < LIST && scroll + i < list.size(); i++) {
            CompoundTag t = list.getCompound(scroll + i);
            float ry = y + 84 + i * 48;
            boolean peace = t.getBoolean("Peace");
            boolean active = t.getBoolean("Active");
            boolean out = t.getBoolean("Out");
            long money = t.getLong("Money");
            ItemStack item = ItemStack.of(t.getCompound("Item"));
            Theme.box(g, x + 18, ry, 434, 44, Theme.BOX);
            Theme.box(g, x + 25, ry + 6, 32, 32, Theme.WELL);
            Draw.item(g, peace ? new ItemStack(net.minecraft.world.item.Items.WRITABLE_BOOK) : item, x + 30, ry + 11, 22);
            String title = peace ? "Peace with " + t.getString("With") : item.getCount() + " x " + item.getHoverName().getString();
            Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, title, 8, 220), x + 67, ry + 9, 8, Theme.WHITE);
            String terms = peace ? money == 0 ? "No payments" : (out ? "You pay " : "They pay ") + QuestScreen.money(money) + " a day" : (out ? "Offered to " : "Offered by ") + t.getString("With") + " for " + QuestScreen.money(money);
            Draw.text(g, Face.TEXT, terms, x + 67, ry + 21, 6.8f, 0xFFB9B8C4);
            long hours = Math.max(0, t.getLong("Left") / 3_600_000);
            String left = hours >= 24 ? hours / 24 + " d " + hours % 24 + " h" : hours + " h";
            Draw.text(g, Face.TEXT, active ? (t.getBoolean("Ending") ? "Ending, " : "Active, ") + left + " left" : (peace ? t.getInt("Days") + " days. " : "") + (out ? "Waiting for an answer" : "Waiting for you"), x + 67, ry + 31, 6.8f, active ? Theme.GREEN : Theme.YELLOW);
            boolean may = data.getBoolean("May");
            if (!active && !out) {
                solid(g, "Accept", x + 306, ry + 11, 66, 22, Theme.RED, may);
            }
            solid(g, active ? "End" : out ? "Take back" : "Refuse", x + 376, ry + 11, 68, 22, 0xFF5B5A67, may && !t.getBoolean("Ending"));
        }
        if (list.size() > LIST) {
            Draw.right(g, Face.TEXT, "Scroll for more", x + 452, y + 280, 6.4f, Theme.DIM);
        }
    }

    private void offer(GuiGraphics g) {
        ListTag sides = list("Others");
        Theme.header(g, "Offer to", "", x + 18, y + 66, 150);
        if (sides.isEmpty()) {
            Draw.text(g, Face.TEXT, "No other faction yet.", x + 24, y + 90, 7, Theme.MUTED);
        }
        for (int i = 0; i < SIDES && down + i < sides.size(); i++) {
            CompoundTag t = sides.getCompound(down + i);
            float ry = y + 84 + i * 17;
            boolean on = down + i == pick;
            Theme.box(g, x + 18, ry, 150, 15.4f, on ? Theme.RED : over(x + 18, ry, 150, 15.4f) ? 0xFF4A4959 : Theme.BOX);
            Draw.diamond(g, x + 27, ry + 7.7f, 2.6f, 0xFF000000 | t.getInt("Colour"));
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, t.getString("Name"), 7, 122), x + 36, ry + 7.7f - Draw.half(Face.TEXT, 7), 7, Theme.WHITE);
        }
        float rx = x + 178;
        Theme.header(g, "Terms", "", rx, y + 66, 274);
        solid(g, "Peace treaty", rx, y + 84, 135, 20, swap ? 0xFF5B5A67 : Theme.RED, true);
        solid(g, "Sell items", rx + 139, y + 84, 135, 20, swap ? Theme.RED : 0xFF5B5A67, true);
        Theme.box(g, rx, y + 110, 274, 30, Theme.BOX);
        if (swap) {
            ItemStack held = minecraft.player.getMainHandItem();
            Draw.item(g, held, rx + 8, y + 116, 18);
            Draw.text(g, Face.TEXT, held.isEmpty() ? "Hold the items you want to sell" : held.getCount() + " x " + held.getHoverName().getString(), rx + 34, y + 125 - Draw.half(Face.TEXT, 7.2f), 7.2f, held.isEmpty() ? Theme.YELLOW : Theme.WHITE);
        } else {
            Draw.text(g, Face.PIXEL, days + (days == 1 ? " day" : " days"), rx + 9, y + 125 - Draw.half(Face.PIXEL, 8), 8, Theme.WHITE);
            for (int i = 0; i < 4; i++) {
                solid(g, (DAYS[i] > 0 ? "+" : "") + DAYS[i], rx + 126 + i * 36, y + 117, 34, 16, 0xFF5B5A67, true);
            }
        }
        Theme.box(g, rx, y + 144, 274, 46, Theme.BOX);
        Draw.text(g, Face.TEXT, swap ? "Price, paid by their treasury" : "You pay them every day", rx + 9, y + 151, 7, Theme.MUTED);
        Draw.right(g, Face.PIXEL, QuestScreen.money(money), rx + 265, y + 150, 9, Theme.GREEN);
        for (int i = 0; i < 6; i++) {
            solid(g, (CASH[i] > 0 ? "+" : "") + CASH[i], rx + 8 + i * 43.4f, y + 167, 41, 16, 0xFF5B5A67, true);
        }
        String[] notes = swap ? new String[]{"Your items are held until they answer, for 3 days at most.", "If they refuse, you get them back in the auction house."}
            : new String[]{"Nobody can declare war on the other while it lasts.", "Either side can end it with 24 hours' notice."};
        Draw.text(g, Face.TEXT, notes[0], rx, y + 200, 6.8f, Theme.MUTED);
        Draw.text(g, Face.TEXT, notes[1], rx, y + 211, 6.8f, Theme.MUTED);
        boolean can = data.getBoolean("May") && !sides.isEmpty() && (!swap || !minecraft.player.getMainHandItem().isEmpty() && money > 0);
        solid(g, "Send offer", rx, y + 230, 274, 24, Theme.RED, can);
        if (!data.getBoolean("May")) {
            Draw.text(g, Face.TEXT, "Only officers and the leader can send offers.", rx, y + 262, 6.8f, Theme.YELLOW);
        }
    }

    @Override
    protected boolean press(int button) {
        if (!data.contains("Pacts")) {
            return false;
        }
        for (int i = 0; i < 2; i++) {
            if (over(x + 18 + i * 219, y + 40, 215, 18)) {
                fresh = i == 1;
                click(1.1f);
                return true;
            }
        }
        if (!fresh) {
            ListTag list = list("Pacts");
            for (int i = 0; i < LIST && scroll + i < list.size() && data.getBoolean("May"); i++) {
                CompoundTag t = list.getCompound(scroll + i);
                float ry = y + 95 + i * 48;
                boolean yes = !t.getBoolean("Active") && !t.getBoolean("Out") && over(x + 306, ry, 66, 22);
                if (yes || over(x + 376, ry, 68, 22) && !t.getBoolean("Ending")) {
                    Net.toServer(new TradePackets.Order(yes ? Act.ACCEPT : Act.REFUSE, t.getUUID("Id"), 0, 0));
                    click(yes ? 1 : 0.8f);
                    return true;
                }
            }
            return false;
        }
        ListTag sides = list("Others");
        for (int i = 0; i < SIDES && down + i < sides.size(); i++) {
            if (over(x + 18, y + 84 + i * 17, 150, 15.4f)) {
                pick = down + i;
                click(1.1f);
                return true;
            }
        }
        float rx = x + 178;
        for (int i = 0; i < 2; i++) {
            if (over(rx + i * 139, y + 84, 135, 20)) {
                swap = i == 1;
                click(1.1f);
                return true;
            }
        }
        for (int i = 0; i < 4 && !swap; i++) {
            if (over(rx + 126 + i * 36, y + 117, 34, 16)) {
                days = Mth.clamp(days + DAYS[i], 1, 30);
                click(1.2f);
                return true;
            }
        }
        for (int i = 0; i < 6; i++) {
            if (over(rx + 8 + i * 43.4f, y + 167, 41, 16)) {
                money = Math.max(0, Math.min(1_000_000, money + CASH[i]));
                click(1.2f);
                return true;
            }
        }
        if (over(rx, y + 230, 274, 24) && data.getBoolean("May") && !sides.isEmpty() && (!swap || !minecraft.player.getMainHandItem().isEmpty() && money > 0)) {
            Net.toServer(new TradePackets.Order(swap ? Act.SWAP : Act.PEACE, sides.getCompound(pick).getUUID("Id"), days, money));
            click(1);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double by) {
        if (fresh) {
            down = Mth.clamp(down - (int) Math.signum(by), 0, Math.max(0, list("Others").size() - SIDES));
        } else {
            scroll = Mth.clamp(scroll - (int) Math.signum(by), 0, Math.max(0, list("Pacts").size() - LIST));
        }
        return true;
    }
}
