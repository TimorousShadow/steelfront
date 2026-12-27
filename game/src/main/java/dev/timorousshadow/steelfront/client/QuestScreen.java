package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.QuestPackets;
import dev.timorousshadow.steelfront.net.QuestPackets.Act;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class QuestScreen extends PaperScreen {
    public static CompoundTag now = new CompoundTag();
    private static final int ROWS = 7;
    private final long got = Util.getMillis();
    private final CompoundTag data;
    private String tab;
    private int scroll;

    public QuestScreen(String tab, CompoundTag data) {
        super(Component.literal("Missions"), 470, 300);
        this.tab = tab;
        this.data = data;
    }

    public static void receive(QuestPackets.View packet) {
        now = packet.tag();
        if (packet.open().equals("welcome")) {
            Minecraft.getInstance().setScreen(new TutorialScreen(active() ? step() : -1, now.getCompound("Now")));
        } else if (!packet.open().isEmpty()) {
            Minecraft.getInstance().setScreen(new QuestScreen(packet.open(), packet.tag()));
        }
        TutorialScreen.changed(now.getInt("Step"), now.getInt("Steps"));
    }

    static CompoundTag now() {
        return now;
    }

    static int step() {
        return now.getInt("Step");
    }

    public static boolean active() {
        return now.contains("Now");
    }

    static String money(long amount) {
        return "$" + String.format(java.util.Locale.ENGLISH, "%,d", amount);
    }

    public static void card(GuiGraphics g, float w, float h) {
        CompoundTag t = now.getCompound("Now");
        float[] b = Layout.ALL.get("quest").spot().at(w, h);
        float x = b[0];
        float y = b[1];
        Theme.plate(g, x, y, b[2], b[3], Layout.glass());
        Draw.text(g, Face.PIXEL, "Tutorial " + (now.getInt("Step") + 1) + " of " + now.getInt("Steps"), x + 8, y + 7, 6, Theme.YELLOW);
        Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, t.getString("Title"), 7.4f, b[2] - 16), x + 8, y + 17, 7.4f, Layout.colour());
        List<String> lines = Draw.wrap(Face.TEXT, t.getString("Text"), 6.4f, b[2] - 16);
        for (int i = 0; i < Math.min(2, lines.size()); i++) {
            Draw.text(g, Face.TEXT, lines.get(i), x + 8, y + 29 + i * 8.6f, 6.4f, 0xFFB9B8C4);
        }
        int need = t.getInt("Need");
        float part = Mth.clamp((float) t.getInt("Have") / Math.max(1, need), 0, 1);
        Draw.rect(g, x + 8, y + 50, b[2] - 16, 3, Theme.WELL);
        Draw.rect(g, x + 8, y + 50, (b[2] - 16) * part, 3, Theme.RED);
        Draw.text(g, Face.TEXT, need > 1 ? t.getInt("Have") + " of " + need : "/tutorial for help", x + 8, y + 57, 5.8f, Theme.MUTED);
        Draw.right(g, Face.PIXEL, money(t.getInt("Pay")), x + b[2] - 8, y + 56.6f, 6.4f, Theme.GREEN);
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        boolean deals = tab.equals("contracts");
        Theme.title(g, deals ? "Contracts" : "Missions", x + 18, y + 13, 18, Theme.RED);
        Theme.solid(g, "Missions", x + 18, y + 40, 215, 18, deals ? 0xFF5B5A67 : Theme.RED, true, over(x + 18, y + 40, 215, 18), false);
        Theme.solid(g, "Contracts", x + 237, y + 40, 215, 18, deals ? Theme.RED : 0xFF5B5A67, true, over(x + 237, y + 40, 215, 18), false);
        if (deals) {
            contracts(g);
        } else {
            missions(g);
        }
    }

    private void missions(GuiGraphics g) {
        ListTag list = data.getList("Missions", Tag.TAG_COMPOUND);
        long done = list.stream().filter(t -> ((CompoundTag) t).getBoolean("Paid")).count();
        Theme.header(g, "What to do next", done + " of " + list.size() + " done", x + 18, y + 66, 434);
        for (int i = 0; i < ROWS && scroll + i < list.size(); i++) {
            CompoundTag t = list.getCompound(scroll + i);
            float ry = y + 83 + i * 27.5f;
            boolean paid = t.getBoolean("Paid");
            int need = t.getInt("Need");
            Theme.box(g, x + 18, ry, 434, 25.5f, Theme.BOX);
            Draw.diamond(g, x + 29, ry + 12.7f, 3, paid ? Theme.GREEN : Theme.DIM);
            Draw.text(g, Face.PIXEL, t.getString("Title"), x + 40, ry + 5, 7.2f, paid ? Theme.MUTED : Theme.WHITE);
            Draw.text(g, Face.TEXT, t.getString("Text"), x + 40, ry + 15.4f, 6.4f, Theme.MUTED);
            Draw.right(g, Face.TEXT, paid ? "Done" : need > 1 ? t.getInt("Have") + " of " + need : "", x + 322, ry + 12.7f - Draw.half(Face.TEXT, 6.8f), 6.8f, paid ? Theme.GREEN : 0xFFB9B8C4);
            Draw.right(g, Face.PIXEL, money(t.getInt("Pay")), x + 376, ry + 12.7f - Draw.half(Face.PIXEL, 7), 7, paid ? Theme.DIM : Theme.GREEN);
            Theme.solid(g, "Guide", x + 386, ry + 5, 58, 15.5f, 0xFF5B5A67, true, over(x + 386, ry + 5, 58, 15.5f), false);
        }
        Draw.right(g, Face.TEXT, "Scroll for more", x + 452, y + 279, 6.4f, Theme.DIM);
    }

    private int held(ItemStack stack) {
        return minecraft.player.getInventory().items.stream().filter(i -> i.is(stack.getItem()) && !i.hasTag()).mapToInt(ItemStack::getCount).sum();
    }

    private void contracts(GuiGraphics g) {
        long left = Math.max(0, data.getLong("Next") - Util.getMillis() + got) / 60_000;
        Theme.header(g, "Deliveries wanted", "New ones in " + left / 60 + " h " + left % 60 + " min", x + 18, y + 66, 434);
        ListTag list = data.getList("Contracts", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            float ry = y + 84 + i * 46;
            ItemStack stack = ItemStack.of(t.getCompound("Item"));
            int need = t.getInt("Need");
            int have = Math.min(need, held(stack));
            boolean sent = t.getBoolean("Sent");
            Theme.box(g, x + 18, ry, 434, 42, Theme.BOX);
            Theme.box(g, x + 25, ry + 6, 30, 30, Theme.WELL);
            Draw.item(g, stack, x + 29, ry + 10, 22);
            Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, need + " x " + stack.getHoverName().getString(), 8, 210), x + 65, ry + 11, 8, sent ? Theme.MUTED : Theme.WHITE);
            Draw.text(g, Face.TEXT, (t.getBoolean("Week") ? "This week. " : "Today. ") + (sent ? "Delivered" : "You have " + have), x + 65, ry + 26, 6.8f, sent ? Theme.GREEN : Theme.MUTED);
            Draw.right(g, Face.PIXEL, money(t.getLong("Pay")), x + 346, ry + 21 - Draw.half(Face.PIXEL, 9), 9, sent ? Theme.DIM : Theme.GREEN);
            Theme.solid(g, sent ? "Done" : "Deliver", x + 358, ry + 10, 84, 22, Theme.RED, !sent && have >= need, over(x + 358, ry + 10, 84, 22), false);
        }
    }

    @Override
    protected boolean press(int button) {
        for (int i = 0; i < 2; i++) {
            if (over(x + 18 + i * 219, y + 40, 215, 18)) {
                tab = i == 0 ? "missions" : "contracts";
                click(1.1f);
                return true;
            }
        }
        if (tab.equals("missions")) {
            ListTag list = data.getList("Missions", Tag.TAG_COMPOUND);
            for (int i = 0; i < ROWS && scroll + i < list.size(); i++) {
                if (over(x + 386, y + 88 + i * 27.5f, 58, 15.5f)) {
                    click(1);
                    minecraft.setScreen(new WikiScreen(list.getCompound(scroll + i).getString("Page")));
                    return true;
                }
            }
            return false;
        }
        ListTag list = data.getList("Contracts", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            if (!t.getBoolean("Sent") && held(ItemStack.of(t.getCompound("Item"))) >= t.getInt("Need") && over(x + 358, y + 94 + i * 46, 84, 22)) {
                Net.toServer(new QuestPackets.Order(Act.DELIVER, i));
                click(1);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double by) {
        scroll = Mth.clamp(scroll - (int) Math.signum(by), 0, Math.max(0, data.getList("Missions", Tag.TAG_COMPOUND).size() - ROWS));
        return true;
    }
}
