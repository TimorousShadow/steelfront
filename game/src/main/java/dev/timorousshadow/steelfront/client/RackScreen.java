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
import dev.timorousshadow.steelfront.net.TechPackets.Break;
import dev.timorousshadow.steelfront.tech.RackEntity;

public class RackScreen extends PaperScreen {
    private static final String[] TABS = {"All", "Machines", "Power", "Access", "Security"};
    private static final int[] COLOURS = {0xFF4257E8, 0xFFB9851E, 0xFF1E8A4C, 0xFFC23A32};
    private static final int ROWS = 12;
    private final BlockPos rack;
    private CompoundTag data;
    private int tab, scroll, age;

    public RackScreen(BlockPos rack) {
        super(Component.literal("Server"), 470, 300);
        this.rack = rack;
        ask(Break.LOOK);
    }

    private void ask(Break act) {
        Net.toServer(new TechPackets.Hack(rack, act, Util.NIL_UUID, 0));
    }

    public void take(TechPackets.Trace packet) {
        if (packet.at().equals(rack)) {
            data = packet.tag();
            scroll = Mth.clamp(scroll, 0, Math.max(0, shown().size() - ROWS));
        }
    }

    private List<CompoundTag> shown() {
        return data == null ? List.of() : data.getList("Log", Tag.TAG_COMPOUND).stream().map(t -> (CompoundTag) t).filter(t -> tab == 0 || t.getInt("Kind") == tab - 1).toList();
    }

    @Override
    public void tick() {
        if (minecraft.player.distanceToSqr(rack.getCenter()) > 64) {
            onClose();
        } else if (++age % 20 == 0) {
            ask(Break.LOOK);
        }
    }

    static void lines(GuiGraphics g, List<CompoundTag> list, int from, int rows, float x, float y, float w) {
        var clock = java.time.format.DateTimeFormatter.ofPattern("dd/MM HH:mm:ss").withZone(java.time.ZoneId.systemDefault());
        for (int i = 0; i < Math.min(rows, list.size() - from); i++) {
            CompoundTag t = list.get(from + i);
            float ry = y + i * 14;
            int kind = Math.floorMod(t.getInt("Kind"), COLOURS.length);
            if (i % 2 == 0) {
                Draw.rect(g, x, ry, w, 14, 0x12FFFFFF);
            }
            Draw.text(g, Face.TEXT, clock.format(java.time.Instant.ofEpochMilli(t.getLong("When"))), x + 7, ry + 7 - Draw.half(Face.TEXT, 6.4f), 6.4f, Theme.MUTED);
            Draw.diamond(g, x + 82, ry + 7, 2.4f, COLOURS[kind]);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, t.getString("Text"), 6.8f, w - 100), x + 91, ry + 7 - Draw.half(Face.TEXT, 6.8f), 6.8f, kind == 3 ? 0xFFFF9C92 : Theme.WHITE);
        }
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Theme.title(g, "Server", x + 18, y + 13, 18, Theme.RED);
        if (data == null) {
            Draw.centre(g, Face.TEXT, "Reading the logs...", x + sheetW / 2, y + 150, 8, Theme.MUTED);
            return;
        }
        boolean attack = data.getBoolean("Attack");
        int jam = data.getInt("Jam");
        Theme.tag(g, attack ? "Intruder" : jam > 0 ? "Breached" : "Secure", x + 28 + Draw.width(Face.TITLE, "Server", 18), y + 18, attack || jam > 0 ? Theme.RED : 0xFF1E8A4C, Theme.WHITE);
        for (int i = 0; i < TABS.length; i++) {
            Theme.solid(g, TABS[i], x + 18 + i * 87, y + 40, 84, 18, tab == i ? Theme.RED : 0xFF5B5A67, true, over(x + 18 + i * 87, y + 40, 84, 18), false);
        }
        List<CompoundTag> list = shown();
        Theme.header(g, "Live log", list.isEmpty() ? "Empty" : scroll + 1 + " to " + Math.min(list.size(), scroll + ROWS) + " of " + list.size(), x + 18, y + 66, 434);
        Draw.rect(g, x + 18, y + 82, 434, 172, Theme.WELL);
        lines(g, list, scroll, ROWS, x + 18, y + 84, 434);
        if (list.isEmpty()) {
            Draw.centre(g, Face.TEXT, "Nothing recorded yet. This server writes down what happens on your land.", x + sheetW / 2, y + 164, 7, Theme.MUTED);
        }
        int racks = data.getInt("Racks");
        String state = data.getInt("Running") + " of " + data.getInt("Machines") + " machines running. Firewall " + Math.min(4, racks) + " of 4.";
        Draw.text(g, Face.TEXT, jam > 0 ? "Breached for " + jam + " more seconds. " + state : state, x + 18, y + 269, 6.8f, jam > 0 ? 0xFFFF9C92 : Theme.MUTED);
        Theme.solid(g, attack ? "Cut connection" : "Purge intruder", x + 334, y + 262, 118, 20, Theme.RED, attack || jam > 0, over(x + 334, y + 262, 118, 20), false);
    }

    @Override
    protected boolean press(int button) {
        for (int i = 0; i < TABS.length; i++) {
            if (over(x + 18 + i * 87, y + 40, 84, 18)) {
                tab = i;
                scroll = 0;
                click(1.1f);
                return true;
            }
        }
        if (data != null && (data.getBoolean("Attack") || data.getInt("Jam") > 0) && over(x + 334, y + 262, 118, 20)) {
            ask(Break.PURGE);
            click(0.8f);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double by) {
        scroll = Mth.clamp(scroll - (int) Math.signum(by) * 3, 0, Math.max(0, shown().size() - ROWS));
        return true;
    }
}
