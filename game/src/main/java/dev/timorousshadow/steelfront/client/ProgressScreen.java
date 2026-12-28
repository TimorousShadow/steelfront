package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.ProgressPackets;
import dev.timorousshadow.steelfront.quest.Job;
import dev.timorousshadow.steelfront.quest.Research;
import dev.timorousshadow.steelfront.world.Blueprint;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class ProgressScreen extends PaperScreen {
    private static final String[] TABS = {"Jobs", "Faction", "Season"};
    private final CompoundTag data;
    private int tab;

    public ProgressScreen(int tab, CompoundTag data) {
        super(Component.literal("Progress"), 470, 300);
        this.tab = tab;
        this.data = data;
    }

    public static void receive(ProgressPackets.View packet) {
        Minecraft.getInstance().setScreen(new ProgressScreen(packet.tab(), packet.tag()));
    }

    private void bar(GuiGraphics g, float bx, float by, float bw, float part) {
        Draw.rect(g, bx, by, bw, 5, Theme.WELL);
        Draw.rect(g, bx, by, bw * Mth.clamp(part, 0, 1), 5, Theme.RED);
    }

    private static String trim(float n) {
        return n == (int) n ? String.valueOf((int) n) : String.format(java.util.Locale.ENGLISH, "%.1f", n);
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Theme.title(g, TABS[tab], x + 18, y + 13, 18, Theme.RED);
        for (int i = 0; i < 3; i++) {
            Theme.solid(g, TABS[i], x + 18 + i * 146, y + 40, 142, 18, i == tab ? Theme.RED : 0xFF5B5A67, true, over(x + 18 + i * 146, y + 40, 142, 18), false);
        }
        switch (tab) {
            case 0 -> jobs(g);
            case 1 -> faction(g);
            default -> season(g);
        }
    }

    private void jobs(GuiGraphics g) {
        Theme.header(g, "You level up by doing the work", "Every level pays money", x + 18, y + 66, 434);
        int[] xp = data.getIntArray("Xp");
        for (Job job : Job.values()) {
            float jx = x + 18 + job.ordinal() % 2 * 219;
            float ry = y + 84 + job.ordinal() / 2 * 50;
            int have = xp[job.ordinal()];
            int level = Job.level(have);
            Theme.box(g, jx, ry, 215, 46, Theme.BOX);
            Theme.box(g, jx + 7, ry + 7, 32, 32, Theme.WELL);
            Draw.item(g, new ItemStack(Blueprint.resolve(job.icon)), jx + 12, ry + 12, 22);
            Draw.text(g, Face.PIXEL, job.label, jx + 47, ry + 6, 7.6f, Theme.WHITE);
            Draw.text(g, Face.TEXT, job.how, jx + 47, ry + 17, 6.2f, Theme.MUTED);
            String perk = trim(job == Job.MEDIC ? level * job.per / 20 : level * job.per) + (job == Job.MEDIC ? " " : "% ") + job.perk;
            Draw.text(g, Face.TEXT, perk, jx + 47, ry + 26, 6.2f, level > 0 ? Theme.GREEN : Theme.MUTED);
            Draw.right(g, Face.PIXEL, "Level " + level, jx + 208, ry + 6, 7.6f, Theme.YELLOW);
            boolean top = level >= Job.TOP;
            bar(g, jx + 47, ry + 37, 104, top ? 1 : (float) Job.past(have) / Job.need(level));
            Draw.right(g, Face.TEXT, top ? "Highest level" : Job.past(have) + " of " + Job.need(level), jx + 208, ry + 36, 5.8f, Theme.MUTED);
        }
    }

    private void faction(GuiGraphics g) {
        if (!data.contains("Faction")) {
            Draw.centre(g, Face.TEXT, "Join a faction to share levels and research. Press O to found one or see invitations.", x + sheetW / 2, y + 160, 7.4f, Theme.MUTED);
            return;
        }
        CompoundTag f = data.getCompound("Faction");
        int xp = f.getInt("Xp");
        int level = Research.level(xp);
        boolean top = level >= Research.LEVELS;
        Theme.header(g, f.getString("Name") + ", level " + level, "Members' work earns points", x + 18, y + 66, 434);
        bar(g, x + 18, y + 84, 434, top ? 1 : (float) (xp - Research.need(level)) / (Research.need(level + 1) - Research.need(level)));
        Draw.text(g, Face.TEXT, top ? "Highest level" : "Next level: 3 more chunks and " + QuestScreen.money((level + 1) * 250L) + " for the treasury", x + 18, y + 94, 6.8f, Theme.MUTED);
        Draw.right(g, Face.TEXT, top ? "" : xp + " of " + Research.need(level + 1), x + 452, y + 94, 6.8f, Theme.MUTED);
        int points = f.getInt("Points");
        Theme.header(g, "Research", points + " points to spend", x + 18, y + 108, 434);
        int[] done = f.getIntArray("Research");
        for (Research r : Research.values()) {
            float ry = y + 125 + r.ordinal() * 39;
            int step = done[r.ordinal()];
            boolean full = step >= Research.STEPS;
            Theme.box(g, x + 18, ry, 434, 36, Theme.BOX);
            Draw.item(g, new ItemStack(Blueprint.resolve(r.icon)), x + 27, ry + 8, 20);
            Draw.text(g, Face.PIXEL, r.label, x + 58, ry + 7, 8, Theme.WHITE);
            Draw.text(g, Face.TEXT, String.format(r.text, (full ? step : step + 1) * r.per), x + 58, ry + 21, 6.8f, full ? Theme.GREEN : Theme.MUTED);
            for (int i = 0; i < Research.STEPS; i++) {
                Theme.box(g, x + 268 + i * 22, ry + 14, 19, 8, i < step ? Theme.GREEN : Theme.WELL);
            }
            boolean can = !full && f.getBoolean("May") && points >= Research.cost(step);
            Theme.solid(g, full ? "Done" : Research.cost(step) + " points", x + 346, ry + 8, 98, 20, Theme.RED, can, over(x + 346, ry + 8, 98, 20), false);
        }
        Draw.text(g, Face.TEXT, "Officers and the leader choose. Bonuses work on your faction's land.", x + 18, y + 282, 6.4f, Theme.DIM);
    }

    private void table(GuiGraphics g, String title, String key, float tx) {
        Theme.header(g, title, "", tx, y + 84, 213);
        ListTag list = data.getList(key, Tag.TAG_COMPOUND);
        if (list.isEmpty()) {
            Draw.text(g, Face.TEXT, "Nobody has points yet.", tx + 8, y + 108, 7, Theme.MUTED);
        }
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            float ry = y + 101 + i * 16;
            boolean own = t.getBoolean("Own");
            Theme.box(g, tx, ry, 213, 14.6f, own ? 0xFF4A4959 : Theme.BOX);
            float mid = ry + 7.3f;
            Draw.text(g, Face.PIXEL, String.valueOf(i + 1), tx + 8, mid - Draw.half(Face.PIXEL, 7), 7, i < 3 ? Theme.YELLOW : Theme.MUTED);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, t.getString("Name"), 7, 130), tx + 26, mid - Draw.half(Face.TEXT, 7), 7, Theme.WHITE);
            Draw.right(g, Face.PIXEL, String.valueOf(t.getInt("Points")), tx + 205, mid - Draw.half(Face.PIXEL, 7), 7, Theme.GREEN);
        }
    }

    private void season(GuiGraphics g) {
        long hours = data.getLong("Left") / 3_600_000;
        Theme.header(g, "Season " + data.getInt("Number"), "Ends in " + hours / 24 + " d " + hours % 24 + " h. You have " + data.getInt("Mine") + " points", x + 18, y + 66, 434);
        table(g, "Players", "People", x + 18);
        table(g, "Factions", "Sides", x + 239);
        Theme.box(g, x + 18, y + 234, 434, 48, Theme.BOX);
        Draw.text(g, Face.PIXEL, "Rewards for the top 3", x + 26, y + 240, 7.2f, Theme.WHITE);
        Draw.text(g, Face.TEXT, "Players: $5,000, $3,000 and $1,500, plus a title you can't buy. Top factions: the title for every member.", x + 26, y + 253, 6.8f, 0xFFB9B8C4);
        String won = data.getString("Won");
        List<String> last = Draw.wrap(Face.TEXT, won.isEmpty() ? "All work in your jobs counts." : "Last winners: " + won, 6.8f, 418);
        Draw.text(g, Face.TEXT, last.get(0), x + 26, y + 266, 6.8f, Theme.MUTED);
    }

    @Override
    protected boolean press(int button) {
        for (int i = 0; i < 3; i++) {
            if (over(x + 18 + i * 146, y + 40, 142, 18)) {
                tab = i;
                click(1.1f);
                return true;
            }
        }
        if (tab == 1 && data.contains("Faction") && data.getCompound("Faction").getBoolean("May")) {
            CompoundTag f = data.getCompound("Faction");
            for (int i = 0; i < Research.values().length; i++) {
                int step = f.getIntArray("Research")[i];
                if (step < Research.STEPS && f.getInt("Points") >= Research.cost(step) && over(x + 346, y + 133 + i * 39, 98, 20)) {
                    Net.toServer(new ProgressPackets.Order(i));
                    click(1);
                    return true;
                }
            }
        }
        return false;
    }
}
