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
import dev.timorousshadow.steelfront.tech.Cyber;
import java.util.UUID;

public class HackScreen extends PaperScreen {
    private static final int[] INKS = {0xFFE5484D, 0xFFF2A93B, 0xFFF4E04D, 0xFF35B86B, 0xFF4F8FE8, 0xFFB57BF2};
    private static final String[] NAMES = {"Stop production", "Cut the power", "Copy their logs", "Stop their robots"};
    private static final String[] TEXTS = {"Their processing machines stop for 3 minutes.", "Batteries and generators stop sending power for 1 minute.", "Read what their server recorded. Does no damage.", "Every robot they own freezes for 3 minutes."};
    private static final int ROWS = 9;
    private final BlockPos desk;
    private final int[] pick = new int[Cyber.LENGTH];
    private CompoundTag data;
    private List<CompoundTag> stolen = List.of();
    private String said = "";
    private int age, scroll;
    private long got;

    public HackScreen(BlockPos desk) {
        super(Component.literal("Intrusion"), 470, 300);
        this.desk = desk;
        ask(Break.LOOK, Util.NIL_UUID, 0);
    }

    private void ask(Break act, UUID target, int value) {
        Net.toServer(new TechPackets.Hack(desk, act, target, value));
    }

    public static void receive(TechPackets.Trace packet) {
        var open = Minecraft.getInstance().screen;
        if (open instanceof RackScreen rack) {
            rack.take(packet);
        } else if (open instanceof HackScreen hack && hack.desk.equals(packet.at())) {
            hack.take(packet.tag());
        }
    }

    private void take(CompoundTag tag) {
        data = tag;
        got = Util.getMillis();
        if (!tag.getString("Said").isEmpty()) {
            said = tag.getString("Said");
        }
        if (tag.contains("Stolen")) {
            stolen = tag.getList("Stolen", Tag.TAG_COMPOUND).stream().map(t -> (CompoundTag) t).toList();
        }
    }

    @Override
    public void tick() {
        if (minecraft.player.distanceToSqr(desk.getCenter()) > 64) {
            onClose();
        } else if (++age % 20 == 0) {
            ask(Break.LOOK, Util.NIL_UUID, 0);
        }
    }

    private void symbol(GuiGraphics g, int which, float cx, float cy, float r) {
        Draw.diamond(g, cx, cy, r, INKS[which]);
        Draw.centre(g, Face.PIXEL, String.valueOf((char) ('A' + which)), cx, cy - Draw.half(Face.PIXEL, r * 0.95f), r * 0.95f, 0xFF15161B);
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Theme.title(g, "Intrusion", x + 18, y + 13, 18, Theme.RED);
        Theme.button(g, "Back", x + 372, y + 14, 60, 18, true, over(x + 372, y + 14, 60, 18));
        if (data == null) {
            Draw.centre(g, Face.TEXT, "Connecting...", x + sheetW / 2, y + 150, 8, Theme.MUTED);
        } else if (data.contains("Session")) {
            CompoundTag s = data.getCompound("Session");
            if (s.getBoolean("Open")) {
                choose(g, s);
            } else {
                crack(g, s);
            }
        } else if (!stolen.isEmpty()) {
            Theme.header(g, "Copied log", stolen.size() + " lines", x + 18, y + 44, 434);
            Draw.rect(g, x + 18, y + 60, 434, 214, Theme.WELL);
            RackScreen.lines(g, stolen, scroll, 15, x + 18, y + 62, 434);
        } else {
            targets(g);
        }
    }

    private void targets(GuiGraphics g) {
        ListTag list = data.getList("Enemies", Tag.TAG_COMPOUND);
        Theme.header(g, "Enemy factions", String.valueOf(list.size()), x + 18, y + 44, 434);
        if (list.isEmpty()) {
            Draw.centre(g, Face.TEXT, "Your faction has no enemies.", x + sheetW / 2, y + 140, 8, Theme.MUTED);
        }
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            float ry = y + 61 + i * 24;
            String no = t.getString("No");
            Theme.box(g, x + 18, ry, 434, 22, Theme.BOX);
            Draw.diamond(g, x + 29, ry + 11, 3, 0xFF000000 | t.getInt("Colour"));
            Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, t.getString("Name"), 7, 108), x + 39, ry + 11 - Draw.half(Face.PIXEL, 7), 7, Theme.WHITE);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, no.isEmpty() ? "Firewall " + t.getInt("Wall") + " of 4" + (t.getBoolean("Drive") ? ". Your drive is plugged in" : "") : no, 6.6f, 196), x + 156, ry + 11 - Draw.half(Face.TEXT, 6.6f), 6.6f, Theme.MUTED);
            Theme.solid(g, "Break in", x + 364, ry + 3, 82, 16, Theme.RED, no.isEmpty(), over(x + 364, ry + 3, 82, 16), false);
        }
        Draw.text(g, Face.TEXT, said.isEmpty() ? "Failing tells them who and where you are." : said, x + 18, y + 270, 7, said.isEmpty() ? Theme.MUTED : Theme.YELLOW);
    }

    private void crack(GuiGraphics g, CompoundTag s) {
        int[] all = s.getIntArray("Guesses");
        int used = all.length / 6;
        int tries = s.getInt("Tries");
        long left = Math.max(0, s.getInt("Left") - (Util.getMillis() - got));
        Theme.header(g, "Breaking into " + s.getString("Name"), s.getInt("Left") < 0 ? "No time limit" : left / 1000 + " seconds left", x + 18, y + 44, 434);
        int first = Mth.clamp(used - ROWS + 1, 0, Math.max(0, tries - ROWS));
        for (int i = first; i < Math.min(tries, first + ROWS); i++) {
            float ry = y + 61 + (i - first) * 24;
            Theme.box(g, x + 18, ry, 258, 22, i == used ? 0xFF3A3947 : Theme.BOX);
            Draw.text(g, Face.PIXEL, String.valueOf(i + 1), x + 27, ry + 11 - Draw.half(Face.PIXEL, 7), 7, Theme.MUTED);
            for (int j = 0; j < Cyber.LENGTH; j++) {
                float cx = x + 58 + j * 26;
                if (i < used) {
                    symbol(g, all[i * 6 + j], cx, ry + 11, 8.5f);
                } else {
                    Draw.diamond(g, cx, ry + 11, 3, Theme.DIM);
                }
            }
            if (i < used) {
                Draw.text(g, Face.TEXT, all[i * 6 + 4] + " in place, " + all[i * 6 + 5] + " misplaced", x + 164, ry + 11 - Draw.half(Face.TEXT, 6.6f), 6.6f, Theme.WHITE);
            }
        }
        float px = x + 288;
        Theme.header(g, "Your guess", "Click to change", px, y + 65, 164);
        for (int j = 0; j < Cyber.LENGTH; j++) {
            float bx = px + j * 42;
            Theme.box(g, bx, y + 83, 38, 38, over(bx, y + 83, 38, 38) ? 0xFF3A3947 : Theme.BOX);
            symbol(g, pick[j], bx + 19, y + 102, 14);
        }
        Theme.solid(g, "Try this code", px, y + 128, 164, 22, Theme.RED, true, over(px, y + 128, 164, 22), false);
        boolean warned = s.getBoolean("Warned");
        fact(g, "Firewall", s.getInt("Wall") + " of 4", px, y + 160, 80, 28);
        fact(g, "Detection", warned ? "They know" : "Unseen", px + 84, y + 160, 80, 28);
        List<String> help = Draw.wrap(Face.TEXT, "Find the four symbols in the right order. A symbol can appear twice. Right click goes back one.", 6.8f, 160);
        for (int i = 0; i < help.size(); i++) {
            Draw.text(g, Face.TEXT, help.get(i), px, y + 200 + i * 10, 6.8f, Theme.MUTED);
        }
    }

    private void choose(GuiGraphics g, CompoundTag s) {
        long left = Math.max(0, s.getInt("Left") - (Util.getMillis() - got));
        Theme.header(g, "Inside " + s.getString("Name"), left / 1000 + " seconds left", x + 18, y + 44, 434);
        for (int i = 0; i < NAMES.length; i++) {
            float ry = y + 62 + i * 49;
            Theme.box(g, x + 18, ry, 434, 45, Theme.BOX);
            Draw.text(g, Face.PIXEL, NAMES[i], x + 32, ry + 10, 9, Theme.WHITE);
            Draw.text(g, Face.TEXT, TEXTS[i], x + 32, ry + 27, 7, Theme.MUTED);
            Theme.solid(g, "Run", x + 356, ry + 11, 82, 22, Theme.RED, true, over(x + 356, ry + 11, 82, 22), false);
        }
        Draw.text(g, Face.TEXT, "You can pick one. After that they are protected for 30 minutes.", x + 18, y + 262, 7, Theme.MUTED);
    }

    @Override
    protected boolean press(int button) {
        if (over(x + 372, y + 14, 60, 18)) {
            click(0.9f);
            if (!stolen.isEmpty()) {
                stolen = List.of();
            } else {
                minecraft.setScreen(new ComputerScreen(desk));
            }
            return true;
        }
        if (data == null || !stolen.isEmpty()) {
            return false;
        }
        if (data.contains("Session")) {
            if (data.getCompound("Session").getBoolean("Open")) {
                for (int i = 0; i < NAMES.length; i++) {
                    if (over(x + 356, y + 73 + i * 49, 82, 22)) {
                        ask(Break.PAYLOAD, Util.NIL_UUID, i);
                        click(0.7f);
                        return true;
                    }
                }
                return false;
            }
            for (int j = 0; j < Cyber.LENGTH; j++) {
                if (over(x + 288 + j * 42, y + 83, 38, 38)) {
                    pick[j] = Math.floorMod(pick[j] + (button == 1 ? -1 : 1), Cyber.SYMBOLS);
                    click(1 + pick[j] * 0.06f);
                    return true;
                }
            }
            if (over(x + 288, y + 128, 164, 22)) {
                int packed = 0;
                for (int j = Cyber.LENGTH - 1; j >= 0; j--) {
                    packed = packed * Cyber.SYMBOLS + pick[j];
                }
                ask(Break.GUESS, Util.NIL_UUID, packed);
                click(0.8f);
                return true;
            }
            return false;
        }
        ListTag list = data.getList("Enemies", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            if (t.getString("No").isEmpty() && over(x + 364, y + 64 + i * 24, 82, 16)) {
                said = "";
                ask(Break.BREACH, t.getUUID("Id"), 0);
                click(0.7f);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double by) {
        scroll = Mth.clamp(scroll - (int) Math.signum(by) * 3, 0, Math.max(0, stolen.size() - 15));
        return true;
    }
}
