package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.ReactorPacket;
import dev.timorousshadow.steelfront.nuclear.Core;
import dev.timorousshadow.steelfront.nuclear.ReactorEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class ReactorScreen extends PaperScreen {
    private final java.util.List<BlockPos> units;
    private final BlockPos desk;
    private BlockPos pos;
    private boolean dragging;
    private float want = -1;

    public ReactorScreen(BlockPos pos) {
        this(java.util.List.of(pos), pos);
    }

    public ReactorScreen(java.util.List<BlockPos> units, BlockPos desk) {
        super(Component.literal("Reactor"), 460, 288);
        this.units = units;
        this.desk = desk;
        pos = units.get(0);
    }

    public static java.util.List<BlockPos> units(BlockPos desk) {
        java.util.List<BlockPos> found = new java.util.ArrayList<>();
        var level = net.minecraft.client.Minecraft.getInstance().level;
        int reach = dev.timorousshadow.steelfront.nuclear.ConsoleBlock.RANGE;
        for (int cx = desk.getX() - reach >> 4; cx <= desk.getX() + reach >> 4; cx++) {
            for (int cz = desk.getZ() - reach >> 4; cz <= desk.getZ() + reach >> 4; cz++) {
                if (level.getChunkSource().hasChunk(cx, cz)) {
                    level.getChunk(cx, cz).getBlockEntities().forEach((at, be) -> {
                        if (be instanceof ReactorEntity && at.distSqr(desk) < reach * reach) {
                            found.add(at);
                        }
                    });
                }
            }
        }
        found.sort(java.util.Comparator.comparingInt((BlockPos p) -> p.getX()).thenComparingInt(p -> p.getZ()));
        return found.size() > 6 ? found.subList(0, 6) : found;
    }

    private boolean remote() {
        return !desk.equals(pos);
    }

    private float tab(int i) {
        return x + 420 - (units.size() - i) * 27;
    }

    private ReactorEntity reactor() {
        return minecraft.level.getBlockEntity(pos) instanceof ReactorEntity r ? r : null;
    }

    @Override
    public void tick() {
        if (reactor() == null || minecraft.player.distanceToSqr(desk.getCenter()) > 64) {
            onClose();
        }
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        ReactorEntity r = reactor();
        if (r == null) {
            return;
        }
        Core core = r.core;
        String name = units.size() > 1 ? "Unit " + (units.indexOf(pos) + 1) : r.drill() ? "Simulator" : "Reactor";
        Theme.title(g, name, x + 18, y + 14, 20, Theme.RED);
        for (int i = 0; units.size() > 1 && i < units.size(); i++) {
            boolean on = units.get(i).equals(pos);
            Theme.solid(g, String.valueOf(i + 1), tab(i), y + 14, 23, 18, on ? Theme.RED : 0xFF5B5A67, true, over(tab(i), y + 14, 23, 18), false);
        }
        double rho = core.reactivity();
        boolean hot = core.heat > 850;
        String state = core.fuel < 3 ? "Load 3 fuel rods" : hot ? "Overheating" : core.power < 0.001 ? "Shut down" : rho > 0.0003 ? "Power rising" : rho < -0.0003 ? "Power falling" : "Steady";
        Theme.tag(g, state, x + 28 + Draw.width(Face.TITLE, name, 20), y + 20, hot ? Theme.RED : core.power < 0.001 ? Theme.FRAME : Theme.YELLOW, hot || core.power < 0.001 ? Theme.WHITE : 0xFF3A2A08);
        float drift = net.minecraft.Util.getMillis() % 1000 / 100f * (core.power > 0.001 ? 1 : 0);
        gauge(g, "Power", Math.round(core.power * 100) + " MW", (float) core.power / 2, core.power > 1.2 ? Theme.RED : 0xFF3F57E8, y + 45, drift);
        gauge(g, "Core heat", Math.round(core.heat) + " \u00B0C", (float) core.heat / 1200, hot ? Theme.RED : core.heat > 600 ? 0xFFE08A1E : 0xFF1FA463, y + 77, drift);
        row(g, 0, "Fuel", fuel(r), core.fuel >= 3);
        row(g, 1, "Water", r.water.getFluidAmount() > 0 ? MachineScreen.count(r.water.getFluidAmount()) + " mB" : r.sides > 0 ? r.sides + " open sides" : "None", r.water.getFluidAmount() > 500 || r.sides >= 4);
        row(g, 2, "Reactivity", String.format("%+d pcm", Math.round(rho * 1e5)), rho < Core.BETA * 0.6);
        row(g, 3, "Xenon", Math.round(core.xenon * 100) + "%", true);
        row(g, 4, "Decay heat", String.format("%.1f MW", core.decay * 100), true);
        row(g, 5, "Steam", MachineScreen.count(r.boiled) + " mB/t", true);
        boolean auto = r.hold > 0;
        float aim = want >= 0 ? want : auto ? (float) r.hold / 2.5f : (float) r.target;
        float level = auto ? (float) Math.min(1, core.power / 2.5) : (float) core.rods;
        Theme.header(g, auto ? "Power target" : "Control rods", auto ? Math.round(aim * 250) + " MW, rods " + Math.round(core.rods * 100) + "% in" : Math.round(core.rods * 100) + "% in", x + 18, y + 170, 424);
        float bx = x + 32;
        float bw = 396;
        Draw.rect(g, bx, y + 194, bw, 12, Theme.WELL);
        Draw.rect(g, bx, y + 194, bw * level, 12, auto ? 0xFF3F57E8 : 0xFF6A6978);
        Draw.rect(g, bx, y + 194, bw * level, 1.6f, auto ? 0xFF7F91FF : 0xFF8D8C9A);
        for (int i = 1; i < 10; i++) {
            Draw.rect(g, bx + bw * i / 10, y + 194, 0.8f, 12, 0xFF1E1D23);
        }
        Theme.tile(g, bx + bw * aim, y + 200, 10, Theme.RED, dragging || over(x + 18, y + 188, 424, 24) ? Theme.WHITE : Theme.RED_DARK);
        Draw.text(g, Face.PIXEL, auto ? "0 MW" : "Out", bx, y + 214, 6.4f, Theme.MUTED);
        Draw.right(g, Face.PIXEL, auto ? "250 MW" : "In", bx + bw, y + 214, 6.4f, Theme.MUTED);
        Draw.centre(g, Face.TEXT, auto ? "Drag the diamond to set the power. The rods move by themselves to hold it." : "Drag the diamond. With 4 rods the core starts below 60% in. Go slowly from there.", x + 230, y + 225, 6.6f, Theme.MUTED);
        Theme.solid(g, "Emergency stop", x + 18, y + 246, 100, 24, Theme.RED, true, over(x + 18, y + 246, 100, 24), false);
        Theme.button(g, r.guard ? "Heat stop: on" : "Heat stop: off", x + 126, y + 247, 100, 22, true, over(x + 126, y + 247, 100, 22));
        Theme.button(g, auto ? "Hold power: on" : "Hold power: off", x + 234, y + 247, 100, 22, true, over(x + 234, y + 247, 100, 22));
        Theme.solid(g, remote() ? "Rods: at the core" : "Take out rods", x + 342, y + 246, 100, 24, 0xFF5B5A67, !remote(), over(x + 342, y + 246, 100, 24), false);
    }

    private static String fuel(ReactorEntity r) {
        if (r.drill()) {
            return "Simulated";
        }
        int spent = 0;
        double worn = 0;
        String name = "";
        for (int i = 0; i < 4; i++) {
            ReactorEntity.Fuel fuel = ReactorEntity.FUELS.get(r.slots[i]);
            spent += r.spent(i) ? 1 : 0;
            if (fuel != null) {
                worn += r.wear[i];
                name = name.isEmpty() || name.equals(fuel.name()) ? fuel.name() : "Mixed";
            }
        }
        String text = r.core.fuel == 0 ? "None" : r.core.fuel + " " + name + ", " + Math.round(100 - 100 * worn / r.core.fuel) + "% left";
        return spent > 0 ? text + ", " + spent + " spent" : text;
    }

    private void gauge(GuiGraphics g, String name, String value, float fill, int colour, float gy, float drift) {
        int light = Draw.mix(colour, 0xFFFFFFFF, 0.35f);
        Draw.text(g, Face.TITLE, name, x + 18, gy, 8.5f, light);
        Draw.right(g, Face.TITLE, value, x + 442, gy, 8.5f, light);
        Theme.stripes(g, x + 18, gy + 11, 424, 14, fill, colour, drift);
    }

    private void row(GuiGraphics g, int i, String name, String value, boolean good) {
        float rx = x + 18 + i % 3 * 142.6f;
        float ry = y + 112 + i / 3 * 27;
        fact(g, name, good ? value : "", rx, ry, 138.8f, 24);
        if (!good) {
            Draw.text(g, Face.BOLD, value, rx + 5, ry + 13.4f, 6.6f, 0xFFFF6B5C);
        }
    }

    private void hold(float power, boolean guard) {
        Net.toServer(new ReactorPacket(pos, desk, 1, power, false, guard, false));
    }

    private void send(float rods, boolean scram, boolean guard) {
        Net.toServer(new ReactorPacket(pos, desk, rods, 0, scram, guard, false));
    }

    @Override
    protected boolean press(int button) {
        ReactorEntity r = reactor();
        if (r == null) {
            return false;
        }
        for (int i = 0; units.size() > 1 && i < units.size(); i++) {
            if (over(tab(i), y + 14, 23, 18)) {
                pos = units.get(i);
                click(1.1f);
                return true;
            }
        }
        if (over(x + 18, y + 188, 424, 24)) {
            dragging = true;
            want = Mth.clamp((mx - x - 32) / 396, 0, 1);
            return true;
        }
        if (over(x + 18, y + 246, 100, 24)) {
            send(1, true, r.guard);
            click(0.7f);
            return true;
        }
        if (over(x + 234, y + 247, 100, 22)) {
            if (r.hold > 0) {
                send((float) r.target, false, r.guard);
            } else {
                hold(r.core.power < 0.1 ? 1 : (float) r.core.power, r.guard);
            }
            click(1);
            return true;
        }
        if (over(x + 126, y + 247, 100, 22)) {
            if (r.hold > 0) {
                hold((float) r.hold, !r.guard);
            } else {
                send((float) r.target, false, !r.guard);
            }
            click(1);
            return true;
        }
        if (!remote() && over(x + 342, y + 246, 100, 24)) {
            Net.toServer(new ReactorPacket(pos, desk, (float) r.target, 0, false, r.guard, true));
            click(1);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        place(mouseX, mouseY);
        if (dragging) {
            want = Mth.clamp((mx - x - 32) / 396, 0, 1);
        }
        return dragging;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging && reactor() != null) {
            if (reactor().hold > 0) {
                hold(Math.max(0.05f, want * 2.5f), reactor().guard);
            } else {
                send(want, false, reactor().guard);
            }
            click(1.2f);
        }
        dragging = false;
        want = -1;
        return super.mouseReleased(mouseX, mouseY, button);
    }
}
