package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.TechPackets;
import dev.timorousshadow.steelfront.net.TechPackets.Act;
import dev.timorousshadow.steelfront.tech.ComputerEntity;
import dev.timorousshadow.steelfront.tech.ComputerEntity.Rule;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class ComputerScreen extends PaperScreen {
    private static final String[] TABS = {"Overview", "Machines", "Reactors", "Automation", "Notes", "Intrusion", "Grid"};
    private static final int ROWS = 8;
    private static int tab;
    private final BlockPos desk;
    private final Rule draft = new Rule();
    private CompoundTag data;
    private List<Rule> rules = new ArrayList<>();
    private ListTag machines = new ListTag(), reactors = new ListTag();
    private boolean allowed, typing, edited;
    private String notes = "";
    private int age, scroll;

    public ComputerScreen(BlockPos desk) {
        super(Component.literal("Computer"), 470, 300);
        this.desk = desk;
        draft.value = 20;
        draft.action = 1;
        ask(Act.LOOK, desk, 0, 0, 0, 0, "");
    }

    public static void receive(TechPackets.View packet) {
        if (Minecraft.getInstance().screen instanceof ComputerScreen open && open.desk.equals(packet.desk())) {
            open.take(packet.tag());
        }
    }

    public static void page(int which) {
        tab = which;
    }

    private void take(CompoundTag tag) {
        data = tag;
        allowed = tag.getBoolean("Allowed");
        machines = tag.getList("Machines", Tag.TAG_COMPOUND);
        reactors = tag.getList("Reactors", Tag.TAG_COMPOUND);
        rules = tag.getList("Rules", Tag.TAG_COMPOUND).stream().map(t -> Rule.load((CompoundTag) t)).toList();
        scroll = Mth.clamp(scroll, 0, Math.max(0, machines.size() - ROWS));
        if (!edited) {
            notes = tag.getString("Notes");
        }
    }

    private void ask(Act act, BlockPos at, int a, int b, int c, int d, String text) {
        Net.toServer(new TechPackets.Order(desk, act, at, a, b, c, d, text));
    }

    @Override
    public void tick() {
        if (minecraft.player.distanceToSqr(desk.getCenter()) > 64) {
            onClose();
        } else if (++age % 20 == 0) {
            ask(Act.LOOK, desk, 0, 0, 0, 0, "");
        }
    }

    @Override
    public void removed() {
        store();
        super.removed();
    }

    private void store() {
        if (edited && allowed) {
            ask(Act.NOTES, desk, 0, 0, 0, 0, notes);
        }
        edited = false;
    }

    private float tabX(int i) {
        return x + 18 + i * 62.5f;
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Theme.title(g, "Computer", x + 18, y + 13, 18, Theme.RED);
        if (data == null) {
            Draw.centre(g, Face.TEXT, "Reading the network...", x + sheetW / 2, y + 150, 8, Theme.MUTED);
            return;
        }
        boolean alert = data.getBoolean("Alert");
        Theme.tag(g, alert ? "Alarm" : allowed ? "Online" : "View only", x + 28 + Draw.width(Face.TITLE, "Computer", 18), y + 18, alert ? Theme.RED : allowed ? 0xFF1E8A4C : Theme.FRAME, Theme.WHITE);
        for (int i = 0; i < TABS.length; i++) {
            Theme.solid(g, TABS[i], tabX(i), y + 40, 59, 18, tab == i ? Theme.RED : 0xFF5B5A67, true, over(tabX(i), y + 40, 59, 18), false);
        }
        switch (tab) {
            case 0 -> overview(g);
            case 1 -> machines(g);
            case 2 -> reactors(g);
            case 3 -> automation(g);
            case 6 -> grid(g);
            default -> notes(g);
        }
    }

    private void chart(GuiGraphics g, String name, String now, int[] past, float most, int colour, float cx) {
        float w = 212;
        Theme.header(g, name, now, cx, y + 142, w);
        Draw.rect(g, cx, y + 158, w, 118, Theme.WELL);
        for (int i = 1; i < 4; i++) {
            Draw.rect(g, cx, y + 158 + 118 * i / 4f, w, 0.6f, 0xFF24252D);
        }
        float step = w / ComputerEntity.PAST;
        for (int i = 0; i < past.length; i++) {
            float high = Mth.clamp(past[i] / Math.max(1, most), 0, 1) * 112;
            float px = cx + w - (past.length - i) * step;
            Draw.vertical(g, px, y + 276 - high, step, high, Draw.fade(colour, 0.6f), Draw.fade(colour, 0.12f));
            Draw.rect(g, px, y + 276 - Math.max(1.4f, high), step, 1.4f, Draw.mix(colour, 0xFFFFFFFF, 0.3f));
        }
    }

    private void overview(GuiGraphics g) {
        int[] s = data.getIntArray("State");
        long stored = data.getLong("Stored");
        long room = data.getLong("Room");
        String[][] facts = {
            {"Power made", MachineScreen.count(data.getLong("Made")) + " FE/t"}, {"Power used", MachineScreen.count(data.getLong("Used")) + " FE/t"},
            {"Stored", room == 0 ? "No batteries" : MachineScreen.count(stored) + " FE"}, {"Machines", s[1] + " of " + s[0] + " running"},
            {"Hottest core", s[2] == 0 ? "No reactors" : s[3] + " \u00B0C"}, {"Radiation here", s[4] + " mSv/s"}, {"Tanks", s[5] + "% full"}, {"Redstone", data.getBoolean("Signal") ? "On" : "Off"}};
        for (int i = 0; i < facts.length; i++) {
            fact(g, facts[i][0], facts[i][1], x + 18 + i % 4 * 109, y + 68 + i / 4 * 34, 105, 30);
        }
        int[] power = data.getIntArray("Power");
        int most = 1;
        for (int p : power) {
            most = Math.max(most, p);
        }
        chart(g, "Battery charge, last minute", room == 0 ? "" : stored * 100 / room + "%", data.getIntArray("Past"), 1000, 0xFF4257E8, x + 18);
        chart(g, "Power made, last minute", "Top " + MachineScreen.count(most) + " FE/t", power, most, 0xFF1E9A52, x + 240);
    }

    private void machines(GuiGraphics g) {
        int count = machines.size();
        Theme.header(g, "Machines on this network", count > ROWS ? scroll + 1 + " to " + Math.min(count, scroll + ROWS) + " of " + count : String.valueOf(count), x + 18, y + 68, 434);
        if (count == 0) {
            Draw.centre(g, Face.TEXT, "No machines here. They must stand on the same faction's land within 96 blocks.", x + sheetW / 2, y + 150, 7, Theme.MUTED);
        }
        for (int i = 0; i < Math.min(ROWS, count - scroll); i++) {
            CompoundTag m = machines.getCompound(scroll + i);
            float ry = y + 85 + i * 20.5f;
            MachineEntity.Status status = MachineEntity.Status.values()[m.getInt("Status")];
            BlockPos at = BlockPos.of(m.getLong("At"));
            ItemStack stack = new ItemStack(Content.item(m.getString("Id")));
            Theme.box(g, x + 18, ry, 434, 18.5f, Theme.BOX);
            Draw.item(g, stack, x + 23, ry + 2.2f, 14);
            Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, stack.getHoverName().getString(), 6.6f, 116), x + 42, ry + 9.2f - Draw.half(Face.PIXEL, 6.6f), 6.6f, Theme.WHITE);
            Theme.tag(g, MachineScreen.state(status), x + 164, ry + 4.8f, MachineScreen.colour(status), Theme.WHITE);
            Draw.text(g, Face.TEXT, at.getX() + ", " + at.getY() + ", " + at.getZ(), x + 262, ry + 9.2f - Draw.half(Face.TEXT, 6.4f), 6.4f, Theme.MUTED);
            float energy = m.getFloat("Energy");
            Draw.right(g, Face.TEXT, energy < 0 ? "" : Math.round(energy * 100) + "%", x + 382, ry + 9.2f - Draw.half(Face.TEXT, 6.6f), 6.6f, 0xFFB9B8C4);
            if (m.getBoolean("Switch")) {
                boolean off = m.getBoolean("Off");
                Theme.solid(g, off ? "Off" : "On", x + 392, ry + 1.8f, 54, 15, off ? 0xFF5B5A67 : 0xFF1E8A4C, allowed, over(x + 392, ry + 1.8f, 54, 15), false);
            }
        }
        Theme.button(g, "Turn all on", x + 18, y + 258, 104, 20, allowed, over(x + 18, y + 258, 104, 20));
        Theme.button(g, "Turn all off", x + 130, y + 258, 104, 20, allowed, over(x + 130, y + 258, 104, 20));
        Draw.right(g, Face.TEXT, "Air defences are left out", x + 452, y + 265, 6.6f, Theme.DIM);
    }

    private void grid(GuiGraphics g) {
        float left = x + 18, top = y + 86, wide = 434, high = 190;
        Theme.header(g, "Network", machines.size() + " machines", x + 18, y + 68, 434);
        Draw.rect(g, left, top, wide, high, 0xFF16151B);
        int lowX = desk.getX() - 8, highX = desk.getX() + 8, lowZ = desk.getZ() - 8, highZ = desk.getZ() + 8;
        for (int i = 0; i < machines.size(); i++) {
            BlockPos at = BlockPos.of(machines.getCompound(i).getLong("At"));
            lowX = Math.min(lowX, at.getX());
            highX = Math.max(highX, at.getX());
            lowZ = Math.min(lowZ, at.getZ());
            highZ = Math.max(highZ, at.getZ());
        }
        float scale = Math.min((wide - 24) / (highX - lowX + 1), (high - 24) / (highZ - lowZ + 1));
        float size = Mth.clamp(scale * 0.8f, 3, 12);
        float midX = left + wide / 2 - (lowX + highX) / 2f * scale, midZ = top + high / 2 - (lowZ + highZ) / 2f * scale;
        Draw.rect(g, midX + desk.getX() * scale - 1, top + 4, 2, high - 8, 0x18FFFFFF);
        Draw.rect(g, left + 4, midZ + desk.getZ() * scale - 1, wide - 8, 2, 0x18FFFFFF);
        String shown = null;
        for (int i = 0; i < machines.size(); i++) {
            CompoundTag m = machines.getCompound(i);
            BlockPos at = BlockPos.of(m.getLong("At"));
            float px = midX + at.getX() * scale - size / 2, pz = midZ + at.getZ() * scale - size / 2;
            MachineEntity.Status status = MachineEntity.Status.values()[Mth.clamp(m.getInt("Status"), 0, MachineEntity.Status.values().length - 1)];
            int colour = status == MachineEntity.Status.RUNNING ? 0xFF3FB56B : status == MachineEntity.Status.NO_POWER || status == MachineEntity.Status.STOPPED ? Theme.RED : 0xFFE0A21E;
            Draw.rect(g, px, pz, size, size, colour);
            if (over(px, pz, size, size)) {
                float energy = m.getFloat("Energy");
                shown = Component.translatable("block.steelfront." + m.getString("Id")).getString() + (energy < 0 ? "" : ", " + Math.round(energy * 100) + "% charged") + ", at " + at.toShortString();
            }
        }
        Draw.text(g, Face.TEXT, shown == null ? "Green is running, yellow is waiting, red has no power or is off. Point at a machine for details." : shown, left + 2, top + high + 7, 6.4f, Theme.MUTED);
    }

    private void reactors(GuiGraphics g) {
        if (reactors.isEmpty()) {
            Draw.centre(g, Face.TEXT, "No reactors on this network.", x + sheetW / 2, y + 150, 8, Theme.MUTED);
        }
        for (int i = 0; i < Math.min(4, reactors.size()); i++) {
            CompoundTag r = reactors.getCompound(i);
            float rx = x + 18 + i % 2 * 222;
            float ry = y + 68 + i / 2 * 106;
            double heat = r.getDouble("Heat");
            double hold = r.getDouble("Hold");
            Theme.header(g, "Unit " + (i + 1), Math.round(r.getDouble("Power") * 100) + " MW", rx, ry, 212);
            fact(g, "Core heat", Math.round(heat) + " \u00B0C", rx, ry + 17, 104, 27);
            fact(g, "Control rods", Math.round(r.getDouble("Rods") * 100) + "% in", rx + 108, ry + 17, 104, 27);
            fact(g, "Fuel", r.getInt("Fuel") + " of 4 rods", rx, ry + 47, 104, 27);
            fact(g, "Holding", hold > 0 ? Math.round(hold * 100) + " MW" : "By hand", rx + 108, ry + 47, 104, 27);
            Theme.solid(g, "Stop", rx, ry + 78, 67, 20, Theme.RED, allowed, over(rx, ry + 78, 67, 20), false);
            Theme.button(g, "Hold 100 MW", rx + 71, ry + 78, 68, 20, allowed, over(rx + 71, ry + 78, 68, 20));
            Theme.button(g, "Hold 200 MW", rx + 143, ry + 78, 69, 20, allowed, over(rx + 143, ry + 78, 69, 20));
        }
    }

    private static String say(Rule r) {
        return ComputerEntity.METRICS[r.metric] + (r.above ? " is at least " : " is at most ") + MachineScreen.count(r.value) + ComputerEntity.UNITS[r.metric];
    }

    private void automation(GuiGraphics g) {
        Theme.header(g, "Rules", rules.size() + " of " + ComputerEntity.RULES, x + 18, y + 68, 434);
        for (int i = 0; i < rules.size(); i++) {
            Rule r = rules.get(i);
            float ry = y + 84 + i * 19;
            Theme.box(g, x + 18, ry, 434, 17, Theme.BOX);
            Draw.diamond(g, x + 28, ry + 8.5f, 2.6f, r.met ? Theme.GREEN : Theme.DIM);
            Draw.text(g, Face.PIXEL, "If " + say(r), x + 37, ry + 8.5f - Draw.half(Face.PIXEL, 6.6f), 6.6f, Theme.WHITE);
            Draw.right(g, Face.PIXEL, ComputerEntity.ACTIONS[r.action], x + 384, ry + 8.5f - Draw.half(Face.PIXEL, 6.6f), 6.6f, Theme.YELLOW);
            Theme.solid(g, "Remove", x + 392, ry + 1.2f, 56, 14.6f, 0xFF5B5A67, allowed, over(x + 392, ry + 1.2f, 56, 14.6f), false);
        }
        if (rules.isEmpty()) {
            Draw.centre(g, Face.TEXT, "No rules yet. Make one below, and it runs even when nobody is watching.", x + sheetW / 2, y + 130, 7, Theme.MUTED);
        }
        Theme.header(g, "New rule", "Click a part to change it", x + 18, y + 208, 434);
        Theme.button(g, ComputerEntity.METRICS[draft.metric], x + 18, y + 226, 104, 20, true, over(x + 18, y + 226, 104, 20));
        Theme.button(g, draft.above ? "is at least" : "is at most", x + 128, y + 226, 78, 20, true, over(x + 128, y + 226, 78, 20));
        Theme.button(g, "-", x + 212, y + 226, 20, 20, true, over(x + 212, y + 226, 20, 20));
        Draw.centre(g, Face.PIXEL, MachineScreen.count(draft.value) + ComputerEntity.UNITS[draft.metric], x + 270, y + 236 - Draw.half(Face.PIXEL, 7), 7, Theme.WHITE);
        Theme.button(g, "+", x + 308, y + 226, 20, 20, true, over(x + 308, y + 226, 20, 20));
        Theme.button(g, ComputerEntity.ACTIONS[draft.action], x + 334, y + 226, 118, 20, true, over(x + 334, y + 226, 118, 20));
        boolean open = allowed && rules.size() < ComputerEntity.RULES;
        Theme.solid(g, "Add rule", x + 334, y + 254, 118, 22, Theme.RED, open, over(x + 334, y + 254, 118, 22), false);
        Draw.text(g, Face.TEXT, "Hold Shift for bigger steps. Reactors act once each time a rule becomes true.", x + 18, y + 262, 6.4f, Theme.MUTED);
    }

    private void notes(GuiGraphics g) {
        Theme.header(g, "Notes", notes.length() + " of " + ComputerEntity.NOTES, x + 18, y + 68, 434);
        Theme.box(g, x + 18, y + 84, 434, 194, typing ? Theme.WHITE : Theme.FRAME);
        Theme.box(g, x + 18.8f, y + 84.8f, 432.4f, 192.4f, Theme.WELL);
        List<String> lines = new ArrayList<>();
        for (String part : (notes + (typing && Util.getMillis() % 1000 < 500 ? "_" : "")).split("\n", -1)) {
            lines.addAll(part.isEmpty() ? List.of("") : Draw.wrap(Face.TEXT, part, 7.4f, 416));
        }
        for (int i = 0; i < Math.min(17, lines.size()); i++) {
            Draw.text(g, Face.TEXT, lines.get(i), x + 26, y + 92 + i * 11, 7.4f, Theme.WHITE);
        }
        if (notes.isEmpty() && !typing) {
            Draw.text(g, Face.TEXT, allowed ? "Click to write. Everyone on this land can read it." : "Nothing written.", x + 26, y + 92, 7.4f, Theme.DIM);
        }
    }

    @Override
    protected boolean press(int button) {
        for (int i = 0; i < TABS.length; i++) {
            if (over(tabX(i), y + 40, 59, 18)) {
                store();
                if (i == 5) {
                    click(1.1f);
                    minecraft.setScreen(new HackScreen(desk));
                    return true;
                }
                tab = i;
                typing = false;
                click(1.1f);
                return true;
            }
        }
        if (data == null) {
            return false;
        }
        if (tab == 3) {
            int step = ComputerEntity.STEPS[draft.metric] * (hasShiftDown() ? 10 : 1);
            if (over(x + 18, y + 226, 104, 20)) {
                draft.metric = (draft.metric + 1) % ComputerEntity.METRICS.length;
                draft.value = new int[]{20, 700, 1000, 50, 90}[draft.metric];
            } else if (over(x + 128, y + 226, 78, 20)) {
                draft.above = !draft.above;
            } else if (over(x + 212, y + 226, 20, 20)) {
                draft.value = Math.max(0, draft.value - step);
            } else if (over(x + 308, y + 226, 20, 20)) {
                draft.value = Math.min(ComputerEntity.MOST[draft.metric], draft.value + step);
            } else if (over(x + 334, y + 226, 118, 20)) {
                draft.action = (draft.action + 1) % ComputerEntity.ACTIONS.length;
            } else if (allowed && rules.size() < ComputerEntity.RULES && over(x + 334, y + 254, 118, 22)) {
                ask(Act.ADD, desk, draft.metric, draft.value, draft.action, draft.above ? 1 : 0, "");
            } else {
                for (int i = 0; allowed && i < rules.size(); i++) {
                    if (over(x + 392, y + 85.2f + i * 19, 56, 14.6f)) {
                        ask(Act.REMOVE, desk, i, 0, 0, 0, "");
                        click(0.8f);
                        return true;
                    }
                }
                return false;
            }
            click(1);
            return true;
        }
        typing = tab == 4 && allowed && over(x + 18, y + 84, 434, 194);
        if (typing || !allowed) {
            return typing;
        }
        if (tab == 1) {
            for (int i = 0; i < Math.min(ROWS, machines.size() - scroll); i++) {
                CompoundTag m = machines.getCompound(scroll + i);
                if (m.getBoolean("Switch") && over(x + 392, y + 86.8f + i * 20.5f, 54, 15)) {
                    ask(Act.SWITCH, BlockPos.of(m.getLong("At")), 0, 0, 0, 0, "");
                    click(1);
                    return true;
                }
            }
            for (int i = 0; i < 2; i++) {
                if (over(x + 18 + i * 112, y + 258, 104, 20)) {
                    ask(i == 0 ? Act.ALL_ON : Act.ALL_OFF, desk, 0, 0, 0, 0, "");
                    click(0.9f);
                    return true;
                }
            }
        }
        if (tab == 2) {
            for (int i = 0; i < Math.min(4, reactors.size()); i++) {
                float rx = x + 18 + i % 2 * 222;
                float ry = y + 146 + i / 2 * 106;
                BlockPos at = BlockPos.of(reactors.getCompound(i).getLong("At"));
                int which = over(rx, ry, 67, 20) ? 0 : over(rx + 71, ry, 68, 20) ? 1 : over(rx + 143, ry, 69, 20) ? 2 : -1;
                if (which >= 0) {
                    ask(which == 0 ? Act.STOP : Act.START, at, 0, which * 100, 0, 0, "");
                    click(which == 0 ? 0.7f : 1);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double by) {
        scroll = Mth.clamp(scroll - (int) Math.signum(by), 0, Math.max(0, machines.size() - ROWS));
        return true;
    }

    private void write(String next) {
        if (next.length() <= ComputerEntity.NOTES) {
            notes = next;
            edited = true;
        }
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (typing && c >= ' ' && c != '\u00A7') {
            write(notes + c);
            return true;
        }
        return super.charTyped(c, mods);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (typing && key != GLFW.GLFW_KEY_ESCAPE) {
            if (key == GLFW.GLFW_KEY_BACKSPACE && !notes.isEmpty()) {
                write(notes.substring(0, notes.length() - 1));
            } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                write(notes + "\n");
            }
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
