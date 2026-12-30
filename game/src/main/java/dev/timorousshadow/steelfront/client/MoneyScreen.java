package dev.timorousshadow.steelfront.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.economy.Look;
import dev.timorousshadow.steelfront.economy.Ware;
import dev.timorousshadow.steelfront.net.CardPacket;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.item.ItemStack;

public class MoneyScreen extends DeskScreen {
    private static final List<String> IDS = List.of("account", "loans", "faction", "shop", "auctions", "style");
    private static final int[] PACKS = {1, 4, 16, 64};
    private String shelf = Ware.SHOP.keySet().iterator().next();

    public void shelf(String name) {
        shelf = name;
    }
    private int packs, asked, sure = -1;
    private boolean ours;
    private String parsed = "";
    private List<ItemStack> goods = List.of();

    public MoneyScreen(String open) {
        super("Bank", new String[]{"Account", "Loans", "Faction", "Shop", "Auctions", "Style"});
        tab = Math.max(0, IDS.indexOf(open));
    }

    @Override
    public void tick() {
        if (++asked % 100 == 0) {
            ask("look", "", "", 0, 0, 0);
        }
    }

    @Override
    protected void page(GuiGraphics g) {
        switch (tab) {
            case 0 -> account(g);
            case 1 -> loans(g);
            case 2 -> faction(g);
            case 3 -> shop(g);
            case 4 -> auctions(g);
            default -> style(g);
        }
    }

    private void purse(GuiGraphics g, String name, long amount, String under, float px, float py, float pw) {
        Draw.vertical(g, px, py, pw, 54, 0xFF23303F, 0xFF16191F);
        Draw.glow(g, px + pw * 0.8f, py + 10, pw * 0.2f, 10, 0x226FA8DC);
        Draw.text(g, Face.TEXT, name, px + 9, py + 8, 6, 0xFFB9C8DC);
        String money = cash(amount);
        Theme.title(g, money, px + 9, py + 18, Math.min(17, 17 * (pw - 20) / Math.max(1, Draw.width(Face.TITLE, money, 17))), Theme.WHITE);
        Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, under, 5.8f, pw - 18), px + 9, py + 42, 5.8f, Theme.MUTED);
    }

    private void mine(GuiGraphics g, float tx, float ty, float tw) {
        boolean can = yes("officer");
        ours &= can;
        Theme.solid(g, "Me", tx, ty, tw / 2 - 1, 15, ours ? PLAIN : CALM, true, over(tx, ty, tw / 2 - 1, 15), false);
        Theme.solid(g, "Faction", tx + tw / 2 + 1, ty, tw / 2 - 1, 15, ours ? CALM : PLAIN, can, over(tx + tw / 2 + 1, ty, tw / 2 - 1, 15), false);
        area(tx, ty, tw / 2 - 1, 15, () -> ours = false);
        if (can) {
            area(tx + tw / 2 + 1, ty, tw / 2 - 1, 15, () -> ours = true);
        }
    }

    private void account(GuiGraphics g) {
        float lx = x + 20;
        purse(g, "YOUR BALANCE", whole("balance"), text("saving") + "% interest a day", lx, y + 34, 190);
        Theme.divider(g, "Send money", "", lx, y + 100, 190);
        field(g, "to", "Player or faction", "Name", lx, y + 116, 190, false, 32);
        field(g, "sum", "Amount", "0", lx, y + 146, 92, true, 12);
        Draw.text(g, Face.TEXT, "Pay from", lx + 98, y + 146, 5.8f, 0xFFB9B8C4);
        mine(g, lx + 98, y + 155.6f, 92);
        field(g, "note", "Note", "Optional", lx, y + 176, 190, false, 60);
        button(g, "Send", lx, y + 212, 190, 22, GO, number("sum") > 0 && !words("to").isEmpty(), () -> {
            ask("pay", words("to"), words("note"), number("sum"), 0, ours ? 1 : 0);
            typed.remove("sum");
        });
        Theme.divider(g, "History", "", x + 230, y + 34, 290);
        ledger(g, "history", x + 230, y + 52, 290, 11, true);
    }

    private void loans(GuiGraphics g) {
        float lx = x + 20;
        Theme.divider(g, "For", "", lx, y + 32, 190);
        mine(g, lx, y + 47, 190);
        Theme.divider(g, "Borrow from the Central Bank", "", lx, y + 74, 190);
        long limit = whole(ours ? "factionLimit" : "limit");
        field(g, "loan", "Amount, up to " + cash(limit), "0", lx, y + 90, 118, true, 12);
        field(g, "loandays", "Days, 1 to 14", "7", lx + 124, y + 90, 66, true, 2);
        long days = words("loandays").isEmpty() ? 7 : number("loandays");
        button(g, "Borrow at " + text("rate") + "% a day", lx, y + 121, 190, 19, CALM, number("loan") >= 100, () -> ask("borrow", "", "", number("loan"), days, ours ? 1 : 0));
        Theme.divider(g, "Lend to someone", "", lx, y + 154, 190);
        field(g, "lendto", "Player or faction", "Name", lx, y + 170, 118, false, 32);
        field(g, "lend", "Amount", "0", lx + 124, y + 170, 66, true, 12);
        field(g, "lendrate", "Interest a day, up to 25%", "5", lx, y + 200, 118, false, 5);
        field(g, "lenddays", "Days, 1 to 30", "7", lx + 124, y + 200, 66, true, 2);
        button(g, "Send the offer", lx, y + 232, 190, 19, GO, number("lend") >= 100 && !words("lendto").isEmpty(), () ->
            ask("lend", words("lendto"), words("lendrate").isEmpty() ? "5" : words("lendrate").replace(',', '.'), number("lend"), words("lenddays").isEmpty() ? 7 : number("lenddays"), ours ? 1 : 0));
        JsonArray all = rows("loans");
        Theme.divider(g, "Open loans", String.valueOf(all.size()), x + 230, y + 32, 290);
        field(g, "part", "Payment for a loan", "All of it", x + 230, y + 46, 110, true, 12);
        int at = from("loans", all.size(), 5);
        if (all.isEmpty()) {
            Draw.text(g, Face.TEXT, "No loans or offers", x + 232, y + 88, 7, Theme.MUTED);
        }
        for (int i = at; i < Math.min(all.size(), at + 5); i++) {
            JsonObject l = all.get(i).getAsJsonObject();
            float ry = y + 80 + (i - at) * 41;
            boolean owe = l.get("owe").getAsBoolean();
            boolean lent = l.get("lent").getAsBoolean();
            String state = l.get("state").getAsString();
            boolean offer = state.equals("OFFER");
            int id = l.get("id").getAsInt();
            well(g, x + 230, ry, 285, 38);
            Theme.tag(g, offer ? "Offer" : state.equals("LATE") ? "Late" : "Open", x + 236, ry + 5, state.equals("LATE") ? STOP : offer ? 0xFFB07A18 : GO, Theme.WHITE);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, l.get("lender").getAsString() + " to " + l.get("borrower").getAsString(), 7.4f, 130), x + 278, ry + 6.4f, 7.4f, Theme.WHITE);
            Draw.text(g, Face.TEXT, cash(l.get("amount").getAsLong()) + " at " + l.get("rate").getAsString() + "% a day, " + (offer ? l.get("days").getAsString() + " days" : state.equals("LATE") ? "overdue" : span(l.get("due").getAsLong() - System.currentTimeMillis()) + " left"), x + 236, ry + 23, 6.2f, 0xFFB9B8C4);
            if (!offer) {
                Draw.right(g, Face.BOLD, "Owes " + cash(l.get("owed").getAsLong()), x + 507, ry + 6.4f, 7, Theme.YELLOW);
            }
            if (offer) {
                if (owe) {
                    button(g, "Accept", x + 404, ry + 19, 50, 15, GO, true, () -> ask("accept", "", "", 0, 0, id));
                }
                button(g, owe ? "Refuse" : "Cancel", x + 458, ry + 19, 50, 15, STOP, owe || lent, () -> ask("refuse", "", "", 0, 0, id));
            } else if (owe) {
                button(g, "Pay", x + 458, ry + 19, 50, 15, GO, true, () -> ask("repay", "", "", number("part") > 0 ? number("part") : l.get("owed").getAsLong(), 0, id));
            }
        }
        rail(g, x + 518, y + 80, 202, at, all.size(), 5);
    }

    private void faction(GuiGraphics g) {
        if (text("faction").isEmpty()) {
            Draw.centre(g, Face.BOLD, "You are not in a faction", x + sheetW / 2, y + 120, 11, Theme.WHITE);
            Draw.centre(g, Face.TEXT, "Press " + Theme.name(ClientSetup.FACTION) + " to found or join one. Every faction gets its own account.", x + sheetW / 2, y + 140, 7, 0xFFB9B8C4);
            return;
        }
        float lx = x + 20;
        purse(g, text("faction").toUpperCase(java.util.Locale.ROOT), whole("factionBalance"), "Your own balance: " + cash(whole("balance")), lx, y + 34, 190);
        Theme.divider(g, "Move money", "", lx, y + 100, 190);
        field(g, "move", "Amount", "0", lx, y + 116, 190, true, 12);
        button(g, "Deposit", lx, y + 150, 92, 20, GO, number("move") > 0, () -> ask("deposit", "", "", number("move"), 0, 0));
        button(g, "Withdraw", lx + 98, y + 150, 92, 20, CALM, number("move") > 0 && yes("officer"), () -> ask("withdraw", "", "", number("move"), 0, 0));
        float ty = y + 182;
        for (String line : Draw.wrap(Face.TEXT, "Every member can deposit. Leaders and officers can withdraw, pay, borrow and lend. Everyone in the faction sees the history.", 6.6f, 190)) {
            Draw.text(g, Face.TEXT, line, lx, ty, 6.6f, Theme.MUTED);
            ty += 9.6f;
        }
        Theme.divider(g, "Faction history", "", x + 230, y + 34, 290);
        ledger(g, "factionHistory", x + 230, y + 52, 290, 11, true);
    }

    private void shop(GuiGraphics g) {
        float ty = y + 34;
        float step = Math.min(23, 186f / Ware.SHOP.size());
        float tall = step - Math.min(4, step * 0.17f);
        for (String name : Ware.SHOP.keySet()) {
            boolean on = name.equals(shelf);
            Theme.solid(g, name, x + 20, ty, 96, tall, on ? CALM : PLAIN, true, over(x + 20, ty, 96, tall), false);
            area(x + 20, ty, 96, tall, () -> {
                shelf = name;
                scroll.remove("shop");
                click(1);
            });
            ty += step;
        }
        Draw.text(g, Face.TEXT, "Balance", x + 20, y + 226, 5.8f, 0xFFB9B8C4);
        Draw.text(g, Face.BOLD, cash(whole("balance")), x + 20, y + 235, 9, Theme.WHITE);
        Draw.text(g, Face.TEXT, "You can still sell", x + 20, y + 252, 5.8f, 0xFFB9B8C4);
        Draw.text(g, Face.BOLD, cash(whole("sellLeft")) + " today", x + 20, y + 261, 7.6f, Theme.GREEN);
        Draw.text(g, Face.TEXT, "Packs per click", x + 130, y + 38, 6.4f, 0xFFB9B8C4);
        for (int i = 0; i < PACKS.length; i++) {
            int at = i;
            float bx = x + 190 + i * 32;
            Theme.solid(g, "x" + PACKS[i], bx, y + 32, 29, 17, i == packs && typed.getOrDefault("lots", "").isEmpty() ? CALM : PLAIN, true, over(bx, y + 32, 29, 17), false);
            area(bx, y + 32, 29, 17, () -> {
                packs = at;
                typed.remove("lots");
            });
        }
        field(g, "lots", "", "Type a number", x + 322, y + 23.4f, 78, true, 4);
        if (number("lots") > dev.timorousshadow.steelfront.economy.Teller.MOST) {
            typed.put("lots", String.valueOf(dev.timorousshadow.steelfront.economy.Teller.MOST));
        }
        long n = typed.getOrDefault("lots", "").isEmpty() ? PACKS[packs] : Math.max(1, Math.min(dev.timorousshadow.steelfront.economy.Teller.MOST, number("lots")));
        List<Ware> all = Ware.SHOP.get(shelf);
        int rows = (all.size() + 1) / 2;
        int first = from("shop", rows, 7);
        for (int i = first * 2; i < Math.min(all.size(), (first + 7) * 2); i++) {
            Ware ware = all.get(i);
            ItemStack stack = ware.stack();
            float cx = x + 130 + i % 2 * 195;
            float cy = y + 56 + (i / 2 - first) * 33;
            well(g, cx, cy, 191, 30);
            Draw.item(g, stack, cx + 5, cy + 6, 18);
            if (over(cx, cy, 100, 30)) {
                hovered = stack;
            }
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, stack.getHoverName().getString(), 6.8f, 74), cx + 28, cy + 8, 6.8f, Theme.WHITE);
            Draw.text(g, Face.TEXT, ware.count == 1 ? "Single" : "Pack of " + ware.count, cx + 28, cy + 18, 5.6f, Theme.MUTED);
            if (ware.buy > 0) {
                button(g, "Buy " + cash(ware.buy * n), cx + 105, cy + (ware.sell > 0 ? 1.5f : 8), 82, 13, GO, whole("balance") >= ware.buy * n, () -> ask("buy", ware.item, "", n, 0, 0));
            }
            if (ware.sell > 0) {
                button(g, "Sell " + cash(ware.sell * n), cx + 105, cy + (ware.buy > 0 ? 15.5f : 8), 82, 13, 0xFFB07A18, true, () -> ask("sell", ware.item, "", n, 0, 0));
            }
        }
        rail(g, x + 524, y + 56, 228, first, rows, 7);
    }

    private void auctions(GuiGraphics g) {
        JsonArray all = rows("lots");
        String key = all.toString();
        if (!key.equals(parsed)) {
            parsed = key;
            java.util.ArrayList<ItemStack> read = new java.util.ArrayList<>();
            all.forEach(e -> {
                try {
                    read.add(ItemStack.of(TagParser.parseTag(e.getAsJsonObject().get("item").getAsString())));
                } catch (CommandSyntaxException bad) {
                    read.add(ItemStack.EMPTY);
                }
            });
            goods = read;
        }
        float lx = x + 20;
        ItemStack held = minecraft.player.getMainHandItem();
        Theme.divider(g, "Sell what you hold", "", lx, y + 34, 130);
        well(g, lx, y + 50, 130, 28);
        if (held.isEmpty()) {
            Draw.text(g, Face.TEXT, "Your hand is empty", lx + 8, y + 61, 6.6f, Theme.MUTED);
        } else {
            Draw.item(g, held, lx + 5, y + 55, 18);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, held.getHoverName().getString(), 6.8f, 92), lx + 29, y + 56, 6.8f, Theme.WHITE);
            Draw.text(g, Face.TEXT, "Amount " + held.getCount(), lx + 29, y + 66, 5.8f, Theme.MUTED);
            if (over(lx, y + 50, 130, 28)) {
                hovered = held;
            }
        }
        field(g, "start", "Starting bid", "0", lx, y + 86, 130, true, 12);
        field(g, "buyout", "Buy-now price", "None", lx, y + 116, 130, true, 12);
        field(g, "hours", "Hours, 1 to 72", "24", lx, y + 146, 130, true, 2);
        Draw.text(g, Face.TEXT, "Listing fee " + cash(Math.max(5, number("start") / 50)), lx, y + 178, 6.2f, 0xFFB9B8C4);
        button(g, "Start the auction", lx, y + 190, 130, 20, GO, !held.isEmpty() && number("start") > 0, () -> ask("list", "", "", number("start"), number("buyout"), words("hours").isEmpty() ? 24 : (int) number("hours")));
        long mail = whole("mail");
        Theme.divider(g, "Waiting for you", "", lx, y + 222, 130);
        button(g, mail == 0 ? "Nothing to collect" : "Collect " + mail + (mail == 1 ? " item" : " items"), lx, y + 238, 130, 20, 0xFFB07A18, mail > 0, () -> ask("collect", "", "", 0, 0, 0));
        Theme.divider(g, "Open auctions", String.valueOf(all.size()), x + 166, y + 34, 354);
        Draw.text(g, Face.TEXT, "Your balance", x + 166, y + 53, 6, 0xFFB9B8C4);
        Draw.text(g, Face.BOLD, cash(whole("balance")), x + 172 + Draw.width(Face.TEXT, "Your balance", 6), y + 51.6f, 7.6f, Theme.WHITE);
        field(g, "bid", "Your bid", "Lowest", x + 420, y + 46, 95, true, 12);
        int at = from("lots", all.size(), 6);
        if (all.isEmpty()) {
            Draw.text(g, Face.TEXT, "No auctions right now. Be the first to sell something.", x + 168, y + 90, 7, Theme.MUTED);
        }
        for (int i = at; i < Math.min(all.size(), at + 6); i++) {
            JsonObject l = all.get(i).getAsJsonObject();
            ItemStack stack = goods.get(i);
            float ry = y + 80 + (i - at) * 33;
            int id = l.get("id").getAsInt();
            boolean own = l.get("own").getAsBoolean();
            boolean top = l.get("top").getAsBoolean();
            long bid = l.get("bid").getAsLong();
            long buyout = l.get("buyout").getAsLong();
            long least = l.get("least").getAsLong();
            long left = l.get("ends").getAsLong() - whole("now") - (net.minecraft.Util.getMillis() - got);
            well(g, x + 166, ry, 349, 30);
            Draw.item(g, stack, x + 171, ry + 6, 18);
            if (over(x + 166, ry, 140, 30)) {
                hovered = stack;
            }
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, (stack.getCount() > 1 ? stack.getCount() + " x " : "") + stack.getHoverName().getString(), 7, 104), x + 195, ry + 7, 7, Theme.WHITE);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, "by " + l.get("seller").getAsString(), 5.8f, 104), x + 195, ry + 18, 5.8f, Theme.MUTED);
            Draw.text(g, Face.TEXT, bid == 0 ? "No bids yet" : top ? "Your bid" : "Highest bid", x + 304, ry + 6, 5.6f, top ? Theme.GREEN : Theme.MUTED);
            Draw.text(g, Face.BOLD, cash(bid == 0 ? least : bid), x + 304, ry + 15, 7.4f, Theme.YELLOW);
            Draw.text(g, Face.TEXT, "Ends in", x + 356, ry + 6, 5.6f, Theme.MUTED);
            Draw.text(g, Face.BOLD, span(left), x + 356, ry + 15, 7.4f, left < 300_000 ? Theme.RED : Theme.WHITE);
            if (own) {
                button(g, "Take back", x + 436, ry + 7.5f, 74, 15, STOP, bid == 0, () -> ask("cancel", "", "", 0, 0, id));
            } else {
                long mine = number("bid") >= least ? number("bid") : least;
                button(g, "Bid " + cash(mine), x + 400, ry + (buyout > 0 ? 1.5f : 8), 110, 13, CALM, !top || number("bid") >= least, () -> ask("bid", "", "", mine, 0, id));
                if (buyout > 0) {
                    button(g, sure == id ? "Click again to buy" : "Buy now " + cash(buyout), x + 400, ry + 15.5f, 110, 13, GO, whole("balance") >= buyout, () -> {
                        if (sure == id) {
                            ask("bid", "", "", buyout, 0, id);
                        }
                        sure = sure == id ? -1 : id;
                    });
                }
            }
        }
        rail(g, x + 518, y + 80, 195, at, all.size(), 6);
    }

    private Look.Kind rack = Look.Kind.TITLE;
    private String chosen = "";

    public void rack(Look.Kind kind, String id) {
        rack = kind;
        chosen = id;
    }

    private List<String> ids(String key) {
        java.util.ArrayList<String> out = new java.util.ArrayList<>();
        rows(key).forEach(e -> out.add(e.getAsString()));
        return out;
    }

    private void style(GuiGraphics g) {
        List<String> owned = ids("owned");
        List<String> worn = ids("worn");
        float ty = y + 34;
        float step = Math.min(23, 172f / Look.Kind.values().length);
        float tall = step - Math.min(4, step * 0.17f);
        for (Look.Kind kind : Look.Kind.values()) {
            boolean on = kind == rack;
            Theme.solid(g, kind.label, x + 20, ty, 96, tall, on ? CALM : PLAIN, true, over(x + 20, ty, 96, tall), false);
            area(x + 20, ty, 96, tall, () -> {
                rack = kind;
                chosen = "";
                scroll.remove("style");
                click(1);
            });
            ty += step;
        }
        Draw.text(g, Face.TEXT, "Balance", x + 20, y + 212, 5.8f, 0xFFB9B8C4);
        Draw.text(g, Face.BOLD, cash(whole("balance")), x + 20, y + 221, 9, Theme.WHITE);
        float ny = y + 240;
        for (String line : Draw.wrap(Face.TEXT, "Looks only. Nothing here makes you stronger.", 6, 96)) {
            Draw.text(g, Face.TEXT, line, x + 20, ny, 6, Theme.MUTED);
            ny += 8.6f;
        }
        List<Look> all = Look.ALL.values().stream().filter(l -> l.kind == rack).toList();
        int first = from("style", all.size(), 7);
        for (int i = first; i < Math.min(all.size(), first + 7); i++) {
            Look look = all.get(i);
            float ry = y + 34 + (i - first) * 34;
            boolean on = worn.contains(look.id);
            boolean earned = !look.stat.isEmpty() && whole("feat_" + look.stat) >= look.need;
            boolean mine = owned.contains(look.id) || earned;
            boolean picked = look.id.equals(chosen);
            well(g, x + 130, ry, 248, 31);
            if (picked || over(x + 130, ry, 248, 31)) {
                Draw.frame(g, x + 130, ry, 248, 31, 0.8f, picked ? Theme.BLUE : 0xFF565564);
            }
            area(x + 130, ry, 248, 31, () -> {
                chosen = look.id;
                click(1);
            });
            float nx = x + 139;
            if (look.kind == Look.Kind.PLATE) {
                Overhead.back(g, look, x + 136, ry + 6, 30, 19, 1);
                nx = x + 174;
            }
            if (look.kind == Look.Kind.NAME) {
                float tw = Draw.width(Face.BOLD, look.name, 7.8f);
                Overhead.ink(g, look, look.name, nx + tw / 2, ry + 7.6f, 7.8f, Theme.WHITE, 1);
            } else {
                Draw.text(g, Face.BOLD, look.name, nx, ry + 7.6f, 7.8f, look.kind == Look.Kind.TITLE ? 0xFF000000 | look.first() : Theme.WHITE);
            }
            String under = !look.stat.isEmpty() ? look.task() + (mine ? "" : ", " + whole("feat_" + look.stat) + " so far") : mine ? on ? "In use" : "Yours" : cash(look.price);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, look.info.isEmpty() ? under : under + ". " + look.info, 6.2f, 170 - nx + x + 130), nx, ry + 18.6f, 6.2f, on ? Theme.GREEN : Theme.MUTED);
            float bx = x + 306;
            if (mine) {
                button(g, on ? "Take off" : "Use", bx, ry + 8, 64, 15, on ? PLAIN : GO, true, () -> {
                    chosen = look.id;
                    ask("lookwear", look.id, "", 0, 0, 0);
                });
            } else if (look.stat.isEmpty()) {
                button(g, sure == look.id.hashCode() ? "Confirm" : "Buy", bx, ry + 8, 64, 15, CALM, whole("balance") >= look.price, () -> {
                    chosen = look.id;
                    if (sure == look.id.hashCode()) {
                        ask("lookbuy", look.id, "", 0, 0, 0);
                        sure = -1;
                    } else {
                        sure = look.id.hashCode();
                    }
                });
            } else {
                button(g, "Locked", bx, ry + 8, 64, 15, PLAIN, false, () -> {
                });
            }
        }
        rail(g, x + 382, y + 34, 235, first, all.size(), 7);
        mirror(g, worn);
    }

    private static int tint(String style, int i) {
        return switch (style) {
            case "petals" -> 0xFFF8B8D8;
            case "frost" -> 0xFFE8F8FF;
            case "sparks", "thunder" -> i % 2 == 0 ? 0xFFFFF4C0 : 0xFF9CD8FF;
            case "embers" -> i % 2 == 0 ? 0xFFFFB03C : 0xFFF0582C;
            case "souls" -> 0xFF6CE8E8;
            case "notes", "confetti", "fireworks" -> new int[]{0xFFF03A28, 0xFFFFC43D, 0xFF25E874, 0xFF6FA8DC, 0xFFFF5CA8}[i % 5];
            case "gold" -> 0xFFFFC83C;
            case "smoke" -> 0xFF8E8E96;
            default -> 0xFFB4A284;
        };
    }

    private void mirror(GuiGraphics g, List<String> worn) {
        float px = x + 394;
        float py = y + 34;
        float pw = 126;
        float ph = 235;
        java.util.ArrayList<String> shown = new java.util.ArrayList<>(worn);
        Look trial = Look.ALL.get(chosen);
        if (trial != null) {
            shown.removeIf(id -> Look.ALL.get(id).kind == trial.kind);
            shown.add(trial.id);
        }
        Look hat = Look.find(shown, Look.Kind.HAT);
        Look back = Look.find(shown, Look.Kind.BACK);
        stage(g, px, py, pw, ph, 0xFF6FA8DC);
        Draw.window(g, px, py, pw, ph);
        float cx = px + pw / 2;
        float time = net.minecraft.Util.getMillis() / 1000f;
        float turn = rack == Look.Kind.BACK ? 180 + (float) Math.sin(time * 0.7f) * 50 : (float) Math.sin(time * 0.7f) * 38;
        GearScreen.figure(g, new String[]{hat == null ? "" : hat.id, back == null ? "" : back.id}, cx, py + ph - 24, 0.62f, turn);
        Look move = Look.find(shown, rack == Look.Kind.KILL ? Look.Kind.KILL : Look.Kind.TRAIL);
        if (move != null) {
            for (int i = 0; i < 26; i++) {
                float t = (time * 0.7f + i * 0.371f) % 1;
                float a = i * 2.4f;
                float dx = move.kind == Look.Kind.KILL ? (float) Math.cos(a) * t * 54 : (float) Math.sin(a) * 30;
                float dy = move.kind == Look.Kind.KILL ? py + ph - 80 + (float) Math.sin(a) * t * 50 : py + ph - 24 - t * 34;
                float s = move.style.equals("smoke") ? 5 : 2.4f;
                int colour = Draw.fade(tint(move.style, i), 1 - t);
                Draw.lift(g, 260, () -> Draw.rect(g, cx + dx - s / 2, dy - s / 2, s, s, colour));
            }
        }
        CardPacket.Card card = Overhead.card(minecraft.player);
        Draw.lift(g, 270, () -> {
            g.pose().pushPose();
            CardPacket.Card tried = new CardPacket.Card(card.player(), card.rank(), card.tag(), card.faction(), card.colour(), shown, card.relation());
            float grow = Math.min(1.2f, (pw - 12) / Overhead.wide(minecraft.player, tried));
            float before = Draw.scale;
            g.pose().translate(cx, py + 60, 0);
            g.pose().scale(grow, grow, 1);
            Draw.scale = before * grow;
            Overhead.plate(g, minecraft.player, tried, 1);
            Draw.scale = before;
            g.pose().popPose();
        });
        g.flush();
        Draw.unwindow(g);
        Draw.centre(g, Face.TEXT, trial != null && !worn.contains(trial.id) ? "Preview" : "How others see you", cx, py + ph - 12, 6.2f, 0xFFB9B8C4);
    }
}
