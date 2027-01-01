package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.TradePackets;
import dev.timorousshadow.steelfront.net.TradePackets.Deal;
import dev.timorousshadow.steelfront.trade.ShopEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public class ShopScreen extends PaperScreen {
    private static final int[] STEPS = {-100, -10, -1, 1, 10, 100};
    private final BlockPos pos;

    public ShopScreen(BlockPos pos) {
        super(Component.literal("Shop"), 330, own(pos) ? 232 : 164);
        this.pos = pos;
    }

    private static boolean own(BlockPos pos) {
        var game = net.minecraft.client.Minecraft.getInstance();
        return game.level.getBlockEntity(pos) instanceof ShopEntity s && runs(s);
    }

    private ShopEntity shop() {
        return minecraft.level.getBlockEntity(pos) instanceof ShopEntity s ? s : null;
    }

    private static boolean runs(ShopEntity s) {
        var mine = dev.timorousshadow.steelfront.net.FactionPacket.last;
        return net.minecraft.client.Minecraft.getInstance().player.getUUID().equals(s.owner) || s.team != null && mine.role() >= 2 && mine.name().equals(s.teamName);
    }

    private boolean own(ShopEntity s) {
        return runs(s);
    }

    private void button(GuiGraphics g, String text, float bx, float by, float bw, int colour, boolean on) {
        Theme.solid(g, text, bx, by, bw, 20, colour, on, over(bx, by, bw, 20), false);
    }

    private void steps(GuiGraphics g, float by) {
        for (int i = 0; i < 6; i++) {
            float bx = x + 114 + i * 33;
            Theme.solid(g, (STEPS[i] > 0 ? "+" : "") + STEPS[i], bx, by, 31, 16, 0xFF5B5A67, true, over(bx, by, 31, 16), false);
        }
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        ShopEntity s = shop();
        if (s == null) {
            minecraft.setScreen(null);
            return;
        }
        Theme.title(g, own(s) ? "Your shop" : "Shop", x + 18, y + 13, 18, Theme.RED);
        Theme.box(g, x + 18, y + 42, 294, 50, Theme.BOX);
        Theme.box(g, x + 25, y + 49, 36, 36, Theme.WELL);
        Draw.item(g, s.item, x + 31, y + 55, 24);
        Draw.text(g, Face.PIXEL, s.item.isEmpty() ? "Nothing for sale yet" : Draw.clip(Face.PIXEL, s.lot + " x " + s.item.getHoverName().getString(), 8.4f, 160), x + 71, y + 53, 8.4f, Theme.WHITE);
        Draw.text(g, Face.TEXT, own(s) ? "In stock: " + s.total() : "Sold by " + (s.team == null ? s.name : s.teamName), x + 71, y + 67, 7, Theme.MUTED);
        Draw.text(g, Face.TEXT, own(s) ? s.team == null ? "Money goes to " + s.name + "'s bank account" : "Money goes to " + s.teamName : "In stock: " + s.total(), x + 71, y + 77, 7, Theme.MUTED);
        Draw.right(g, Face.PIXEL, QuestScreen.money(s.price), x + 304, y + 62, 10, Theme.GREEN);
        if (own(s)) {
            Draw.text(g, Face.PIXEL, "Price " + QuestScreen.money(s.price), x + 18, y + 106 - Draw.half(Face.PIXEL, 7), 7, Theme.WHITE);
            steps(g, y + 98);
            Draw.text(g, Face.PIXEL, "Amount " + s.lot, x + 18, y + 126 - Draw.half(Face.PIXEL, 7), 7, Theme.WHITE);
            steps(g, y + 118);
            button(g, "Sell the item in my hand", x + 18, y + 144, 294, Theme.RED, s.stock == 0 && !minecraft.player.getMainHandItem().isEmpty());
            button(g, "Add my stock", x + 18, y + 168, 145, 0xFF5B5A67, !s.item.isEmpty());
            button(g, "Take stock out", x + 167, y + 168, 145, 0xFF5B5A67, s.stock > 0);
            button(g, s.linked ? "Stop using the chest" : "Use the chest below", x + 18, y + 192, 145, s.linked ? Theme.RED : 0xFF5B5A67, true);
            button(g, s.team == null ? "Money to faction" : "Money to owner", x + 167, y + 192, 145, 0xFF5B5A67, minecraft.player.getUUID().equals(s.owner) && (s.team != null || dev.timorousshadow.steelfront.net.FactionPacket.last.role() >= 2));
        } else {
            for (int i = 0; i < 3; i++) {
                int lots = new int[]{1, 4, 16}[i];
                button(g, "Buy " + lots * s.lot, x + 18 + i * 99, y + 110, 96, Theme.RED, !s.item.isEmpty() && s.total() >= lots * s.lot);
                Draw.centre(g, Face.TEXT, QuestScreen.money(s.price * lots), x + 66 + i * 99, y + 135, 7, Theme.MUTED);
            }
        }
    }

    private void send(Deal act, int count, long price) {
        Net.toServer(new TradePackets.Shop(act, pos, count, price));
        click(1);
    }

    @Override
    protected boolean press(int button) {
        ShopEntity s = shop();
        if (s == null) {
            return false;
        }
        if (!own(s)) {
            for (int i = 0; i < 3; i++) {
                int lots = new int[]{1, 4, 16}[i];
                if (over(x + 18 + i * 99, y + 110, 96, 20) && s.total() >= lots * s.lot && !s.item.isEmpty()) {
                    send(Deal.BUY, lots * s.lot, lots * s.price);
                    return true;
                }
            }
            return false;
        }
        for (int i = 0; i < 6; i++) {
            if (over(x + 114 + i * 33, y + 98, 31, 16)) {
                send(Deal.PRICE, s.lot, Math.max(1, s.price + STEPS[i]));
                return true;
            }
            if (over(x + 114 + i * 33, y + 118, 31, 16)) {
                send(Deal.PRICE, Math.max(1, s.lot + STEPS[i]), s.price);
                return true;
            }
        }
        if (over(x + 18, y + 144, 294, 20)) {
            send(Deal.SET, 0, 0);
            return true;
        }
        if (over(x + 18, y + 192, 145, 20) || over(x + 167, y + 192, 145, 20)) {
            send(over(x + 18, y + 192, 145, 20) ? Deal.CHEST : Deal.TEAM, 0, 0);
            return true;
        }
        if (over(x + 18, y + 168, 145, 20) || over(x + 167, y + 168, 145, 20)) {
            send(over(x + 18, y + 168, 145, 20) ? Deal.FILL : Deal.EMPTY, 0, 0);
            return true;
        }
        return false;
    }
}
