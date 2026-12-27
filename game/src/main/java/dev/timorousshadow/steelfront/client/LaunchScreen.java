package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.launch.LaunchEntity.Step;
import dev.timorousshadow.steelfront.net.LaunchPackets;
import dev.timorousshadow.steelfront.net.LaunchPackets.Act;
import dev.timorousshadow.steelfront.net.LaunchPackets.Desk;
import dev.timorousshadow.steelfront.net.Net;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class LaunchScreen extends PaperScreen {
    private static final String[] NAMES = {"Raise", "Fuel", "Ready", "Countdown", "Lift-off"};
    private static final int ROWS = 4;
    private Desk desk;
    private UUID target;
    private int left, age, scroll;
    private long sure;
    private String note = "";
    private final String[] aim = {"", ""};
    private int field = -1;

    public LaunchScreen(Desk desk) {
        super(Component.literal("Launch desk"), 460, 300);
        take(desk);
    }

    public static void receive(Desk packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof LaunchScreen open && open.desk.desk().equals(packet.desk())) {
            open.take(packet);
        } else if (packet.open()) {
            mc.setScreen(new LaunchScreen(packet));
        }
    }

    private void take(Desk packet) {
        desk = packet;
        left = packet.left();
        if (!packet.note().isEmpty()) {
            note = packet.note();
        }
        if (target != null && packet.marks().stream().noneMatch(m -> m.id().equals(target))) {
            target = null;
        }
        scroll = Math.max(0, Math.min(scroll, packet.marks().size() - ROWS));
    }

    private Step step() {
        return Step.values()[desk.step()];
    }

    private void send(Act act) {
        boolean aimed = whole(aim[0]) && whole(aim[1]);
        Net.toServer(new LaunchPackets.Order(desk.desk(), act, target == null ? new UUID(0, 0) : target, aimed, aimed ? Integer.parseInt(aim[0]) : 0, aimed ? Integer.parseInt(aim[1]) : 0));
    }

    @Override
    public void tick() {
        if (minecraft.player.distanceToSqr(desk.desk().getCenter()) > 64) {
            onClose();
            return;
        }
        if (left > 0 && !desk.stalled()) {
            left--;
        }
        if (++age % 10 == 0) {
            send(Act.LOOK);
        }
    }

    private static boolean whole(String text) {
        return text.matches("-?\\d{1,7}");
    }

    private boolean aimable() {
        return aim[0].isEmpty() && aim[1].isEmpty() || whole(aim[0]) && whole(aim[1]);
    }

    private float fieldX(int i) {
        return x + 291 + i * 77;
    }

    private boolean type(String next) {
        if (field >= 0 && (next.isEmpty() || next.equals("-") || whole(next))) {
            aim[field] = next;
            sure = 0;
            return true;
        }
        return false;
    }

    @Override
    public boolean charTyped(char c, int mods) {
        return field >= 0 && type(aim[field] + c) || super.charTyped(c, mods);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (field >= 0) {
            if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_BACKSPACE) {
                return type(aim[field].isEmpty() ? "" : aim[field].substring(0, aim[field].length() - 1));
            }
            if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_TAB) {
                field = 1 - field;
                return true;
            }
            if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER || key == org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER) {
                field = -1;
                return true;
            }
        }
        return super.keyPressed(key, scan, mods);
    }

    private boolean ready() {
        return desk.checks().size() == 6 && desk.checks().stream().allMatch(LaunchPackets.Check::ok);
    }

    private boolean canRaise() {
        return desk.allowed() && step() == Step.IDLE && ready();
    }

    private boolean canLaunch() {
        return desk.allowed() && step() == Step.READY && target != null && aimable() && desk.marks().stream().anyMatch(m -> m.id().equals(target) && m.problem().isEmpty());
    }

    private boolean canStop() {
        return desk.allowed() && (step() == Step.RAISING || step() == Step.FUELLING || step() == Step.READY || step() == Step.COUNTDOWN);
    }

    private boolean asked() {
        return Util.getMillis() - sure < 5000;
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Step step = step();
        Theme.title(g, "Launch desk", x + 18, y + 14, 20, Theme.RED);
        String state = desk.stalled() ? "Waiting for power or fuel" : switch (step) {
            case IDLE -> ready() ? "Ready to raise" : "Not ready";
            case RAISING -> "Raising the ramp";
            case FUELLING -> "Fuelling";
            case READY -> "Ready to launch";
            case COUNTDOWN -> "Launch in " + (left + 19) / 20 + " s";
            case LIFTOFF -> "Lift-off";
            case LOWERING -> "Lowering the ramp";
        };
        boolean hot = step == Step.COUNTDOWN || step == Step.LIFTOFF;
        boolean good = !desk.stalled() && (step == Step.READY || step == Step.IDLE && ready());
        Theme.tag(g, state, x + 28 + Draw.width(Face.TITLE, "Launch desk", 20), y + 20, hot ? Theme.RED : good ? 0xFF1E8A4C : step == Step.IDLE ? Theme.FRAME : Theme.YELLOW, hot || good || step == Step.IDLE ? Theme.WHITE : 0xFF3A2A08);
        chain(g, step, partial);
        Theme.header(g, "Checks", "", x + 18, y + 106, 205);
        for (int i = 0; i < desk.checks().size(); i++) {
            LaunchPackets.Check c = desk.checks().get(i);
            float ry = y + 126 + i * 18;
            Theme.box(g, x + 18, ry, 205, 16, Theme.BOX);
            Draw.diamond(g, x + 27, ry + 8, 2.4f, c.ok() ? Theme.GREEN : Theme.RED);
            Draw.text(g, Face.PIXEL, c.name(), x + 35, ry + 5, 6.4f, Theme.WHITE);
            Draw.right(g, Face.TEXT, Draw.clip(Face.TEXT, c.value(), 6.6f, 118), x + 217, ry + 4.8f, 6.6f, c.ok() ? 0xFFB9B8C4 : 0xFFFF8A7A);
        }
        int count = desk.marks().size();
        Theme.header(g, "Target", count > ROWS ? scroll + 1 + " to " + (scroll + ROWS) + " of " + count : "", x + 237, y + 106, 205);
        for (int i = 0; i < Math.min(ROWS, count - scroll); i++) {
            LaunchPackets.Mark m = desk.marks().get(scroll + i);
            float ry = y + 126 + i * 21.6f;
            boolean on = m.id().equals(target);
            boolean open = m.problem().isEmpty();
            Theme.box(g, x + 237, ry, 205, 19.6f, on ? Theme.RED_DARK : open && over(x + 237, ry, 205, 19.6f) ? Theme.EDGE : Theme.BOX);
            Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, m.name(), 6.6f, open ? 150 : 190), x + 245, ry + (open ? 6.6f : 3), 6.6f, open ? Theme.WHITE : Theme.MUTED);
            if (open) {
                Draw.right(g, Face.TEXT, on ? "Chosen" : "Choose", x + 436, ry + 6.6f, 6.4f, on ? Theme.WHITE : Theme.MUTED);
            } else {
                Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, m.problem(), 5.6f, 192), x + 245, ry + 11.6f, 5.6f, Theme.DIM);
            }
        }
        Draw.text(g, Face.PIXEL, "Aim point", x + 239, y + 220, 6.4f, Theme.WHITE);
        for (int i = 0; i < 2; i++) {
            float fx = fieldX(i);
            Theme.box(g, fx, y + 214, 74, 17, field == i ? Theme.WHITE : over(fx, y + 214, 74, 17) ? Theme.EDGE : Theme.FRAME);
            Theme.box(g, fx + 0.8f, y + 214.8f, 72.4f, 15.4f, Theme.WELL);
            Draw.text(g, Face.PIXEL, i == 0 ? "X" : "Z", fx + 6, y + 220, 6.4f, Theme.MUTED);
            String shown = aim[i].isEmpty() && field != i ? "centre" : aim[i] + (field == i && Util.getMillis() % 1000 < 500 ? "_" : "");
            Draw.text(g, Face.TEXT, shown, fx + 16, y + 219.4f, 6.8f, aim[i].isEmpty() ? Theme.DIM : aimable() ? Theme.WHITE : Theme.YELLOW);
        }
        if (count == 0) {
            Draw.centre(g, Face.TEXT, "Your faction has no enemies.", x + 339.5f, y + 160, 6.8f, Theme.MUTED);
            Draw.centre(g, Face.TEXT, "Use /f enemy <faction> to declare one.", x + 339.5f, y + 170, 6.8f, Theme.MUTED);
        }
        Draw.centre(g, Face.TEXT, Draw.clip(Face.TEXT, note, 6.8f, 420), x + 230, y + 243, 6.8f, Theme.YELLOW);
        Theme.button(g, "Raise and fuel", x + 18, y + 259, 132, 24, canRaise(), over(x + 18, y + 259, 132, 24));
        Theme.solid(g, asked() ? "Press again to launch" : "Launch", x + 164, y + 258, 132, 26, asked() ? 0xFFE08A1E : Theme.RED, canLaunch(), over(x + 164, y + 258, 132, 26), false);
        Theme.button(g, "Stop and lower", x + 310, y + 259, 132, 24, canStop(), over(x + 310, y + 259, 132, 24));
    }

    private void chain(GuiGraphics g, Step step, float partial) {
        int now = step == Step.IDLE || step == Step.LOWERING ? -1 : step.ordinal() - 1;
        float from = x + 58;
        float gap = 86;
        float part = step.ticks == 0 ? 0 : 1 - Math.max(0, left - (desk.stalled() ? 0 : partial)) / step.ticks;
        for (int i = 0; i < 4; i++) {
            float lx = from + i * gap;
            Draw.rect(g, lx, y + 64.8f, gap, 2.4f, Theme.FRAME);
            float full = now > i ? 1 : now == i ? part : 0;
            Draw.rect(g, lx, y + 64.8f, gap * full, 2.4f, Theme.RED);
        }
        for (int i = 0; i < 5; i++) {
            float cx = from + i * gap;
            boolean on = i == now;
            if (on) {
                Draw.glow(g, cx, y + 66, 26, 26, Draw.fade(Theme.RED, 0.45f));
            }
            Theme.tile(g, cx, y + 66, on ? 14 : 11, i <= now ? Theme.RED : Theme.BOX, i <= now ? Theme.WHITE : Theme.FRAME);
            Draw.centre(g, Face.PIXEL, on && step == Step.COUNTDOWN ? String.valueOf((left + 19) / 20) : String.valueOf(i + 1), cx, y + 62.6f, 7, i <= now ? Theme.WHITE : Theme.MUTED);
            Draw.centre(g, Face.PIXEL, NAMES[i], cx, y + 87, 6.4f, on ? Theme.WHITE : Theme.MUTED);
        }
    }

    @Override
    protected boolean press(int button) {
        field = -1;
        for (int i = 0; i < 2; i++) {
            if (over(fieldX(i), y + 214, 74, 17)) {
                field = i;
                click(1.1f);
                return true;
            }
        }
        for (int i = 0; i < Math.min(ROWS, desk.marks().size() - scroll); i++) {
            LaunchPackets.Mark m = desk.marks().get(scroll + i);
            if (m.problem().isEmpty() && over(x + 237, y + 126 + i * 21.6f, 205, 19.6f)) {
                click(1);
                target = m.id();
                sure = 0;
                return true;
            }
        }
        if (canRaise() && over(x + 18, y + 259, 132, 24)) {
            click(1);
            note = "";
            send(Act.RAISE);
            return true;
        }
        if (canLaunch() && over(x + 164, y + 258, 132, 26)) {
            click(asked() ? 0.8f : 1.2f);
            note = "";
            if (asked()) {
                sure = 0;
                send(Act.LAUNCH);
            } else {
                sure = Util.getMillis();
            }
            return true;
        }
        if (canStop() && over(x + 310, y + 259, 132, 24)) {
            click(0.9f);
            send(Act.ABORT);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        scroll = Math.max(0, Math.min(scroll - (int) Math.signum(delta), desk.marks().size() - ROWS));
        return true;
    }
}
