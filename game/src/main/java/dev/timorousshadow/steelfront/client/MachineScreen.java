package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.industry.Fluids;
import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.industry.MachineMenu;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.fluids.capability.templates.FluidTank;

public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    private static final int TOP = 34, TALL = 58;

    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = MachineMenu.WIDTH;
        imageHeight = MachineMenu.HEIGHT;
        slotColor = 0x50FFFFFF;
    }

    public static String state(MachineEntity.Status status) {
        return switch (status) {
            case IDLE -> "Standing by";
            case RUNNING -> "Running";
            case NO_POWER -> "No power";
            case NO_INPUT -> "Nothing to process";
            case NO_FUEL -> "No fuel";
            case NO_WATER -> "No water";
            case NO_SUN -> "No sun";
            case NO_SKY -> "Sky blocked";
            case NO_OIL -> "No oil here";
            case FULL -> "Output full";
            case STOPPED -> "Stopped";
            case NO_SERVER -> "Needs a server";
            case SAVING -> "Saving power";
        };
    }

    public static int colour(MachineEntity.Status status) {
        return status == MachineEntity.Status.RUNNING ? 0xFF1E8A4C : status == MachineEntity.Status.IDLE || status == MachineEntity.Status.NO_INPUT || status == MachineEntity.Status.FULL ? Theme.FRAME : Theme.RED;
    }

    public static String count(long value) {
        return value >= 10_000_000 ? String.format("%.1fM", value / 1e6) : String.format("%,d", value);
    }

    public static String flow(MachineEntity m) {
        return switch (m.spec.kind) {
            case SOLAR, WIND, BURNER, TURBINE -> "+" + count(m.rate) + " FE/t";
            case BATTERY -> count(m.rate) + " FE/t out";
            case DEFENSE -> "";
            case RADAR -> m.rate + (m.rate == 1 ? " target" : " targets");
            case BOILER, PUMP, PUMPJACK -> count(m.rate) + " mB/t";
            case GRID -> count(m.rate) + " FE/t";
            case WORKS -> m.id.equals("item_counter") ? count(m.rate) + " per minute" : m.spec.use + " FE/t";
            default -> m.spec.use > 0 ? m.spec.use + " FE/t" : "";
        };
    }

    private int tankX(int i) {
        int n = menu.machine.tanks.size();
        boolean slots = menu.machine.spec.in + menu.machine.spec.out > 0;
        return leftPos + (slots ? 150 : imageWidth / 2) - n * 12 + i * 24 + 1;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        MachineEntity m = menu.machine;
        if (m == null) {
            return;
        }
        float before = Draw.scale;
        g.flush();
        Draw.scale = 1;
        float x = leftPos;
        float y = topPos;
        Theme.sheet(g, x, y, imageWidth, imageHeight);
        float size = Math.min(14, 14 * 170 / Math.max(1, Draw.width(Face.TITLE, title.getString(), 14)));
        Theme.title(g, title.getString(), x + 14, y + 12, size, Theme.RED);
        Theme.tag(g, state(m.status), x + 22 + Draw.width(Face.TITLE, title.getString(), size), y + 14, colour(m.status), Theme.WHITE);
        Draw.right(g, Face.PIXEL, flow(m), x + imageWidth - 14, y + 16, 7, Theme.MUTED);
        for (Slot slot : menu.slots) {
            Draw.rect(g, x + slot.x - 1, y + slot.y - 1, 18, 18, 0xFF6C6B78);
            Draw.rect(g, x + slot.x - 0.3f, y + slot.y - 0.3f, 16.6f, 16.6f, 0xFF17171C);
        }
        for (int i = 0; i < m.tanks.size(); i++) {
            FluidTank tank = m.tanks.get(i);
            float tx = tankX(i);
            Draw.rect(g, tx, y + TOP, 22, TALL, m.spec.tanks.get(i).out ? 0xFF8D8C9A : 0xFF565564);
            Draw.rect(g, tx + 1, y + TOP + 1, 20, TALL - 2, Theme.WELL);
            float share = tank.getFluidAmount() / (float) tank.getCapacity();
            if (!tank.isEmpty()) {
                int colour = Fluids.colour(tank.getFluid().getFluid()) | 0xFF000000;
                float fill = Math.max(1.4f, share * (TALL - 2));
                Draw.sideways(g, tx + 1, y + TOP + TALL - 1 - fill, 20, fill, Draw.mix(colour, 0xFFFFFFFF, 0.16f), Draw.mix(colour, 0xFF000000, 0.24f));
                Draw.rect(g, tx + 1, y + TOP + TALL - 1 - fill, 20, 1, Draw.mix(colour, 0xFFFFFFFF, 0.45f));
            }
            for (int t = 1; t < 4; t++) {
                Draw.rect(g, tx + 1, y + TOP + TALL * t / 4f, t == 2 ? 7 : 4, 0.8f, 0x90FFFFFF);
            }
        }
        boolean fire = m.spec.kind == Industry.Kind.BOILER || m.spec.kind == Industry.Kind.BURNER && m.spec.fuels.isEmpty();
        if (m.spec.kind == Industry.Kind.PROCESS || fire) {
            float value = fire ? m.burn / (float) Math.max(1, m.burnTotal) : m.progress;
            if (m.tanks.isEmpty()) {
                Draw.centre(g, Face.TITLE, Math.round(value * 100) + "%", x + 150, y + TOP + 8, 14, m.status == MachineEntity.Status.RUNNING ? Theme.WHITE : Theme.DIM);
                Theme.stripes(g, x + 90, y + TOP + 32, 120, 12, value, fire ? 0xFFE08A1E : 0xFF1FA463, m.status == MachineEntity.Status.RUNNING ? Util.getMillis() % 1000 / 100f : 0);
            } else {
                Theme.stripes(g, x + 14, y + 97, imageWidth - 28, 8, value, fire ? 0xFFE08A1E : 0xFF1FA463, m.status == MachineEntity.Status.RUNNING ? Util.getMillis() % 1000 / 100f : 0);
            }
        } else if (m.tanks.isEmpty() && m.spec.in + m.spec.out == 0) {
            Draw.centre(g, Face.TITLE, flow(m), x + 150, y + TOP + 10, 20, m.status == MachineEntity.Status.RUNNING ? Theme.WHITE : Theme.DIM);
            Draw.centre(g, Face.TEXT, m.spec.info, x + 150, y + TOP + 40, 7, Theme.MUTED);
        }
        if (m.spec.kind == Industry.Kind.DEFENSE) {
            choice(g, "Missiles", 0, BOMBS, m.bombs ? 0 : 1, mouseX, mouseY);
            if (m.patriot()) {
                choice(g, "Aircraft", 1, PLANES, 2 - m.planes, mouseX, mouseY);
            }
            int reach = dev.timorousshadow.steelfront.nuclear.Strikes.reach(m);
            Draw.text(g, Face.TEXT, m.patriot() ? "Reach: " + reach + " blocks for missiles, 160 for aircraft." : "Reach: " + reach + " blocks.", x + 84, y + (m.patriot() ? 82 : 62), 6.4f, Theme.MUTED);
            Draw.text(g, Face.TEXT, m.patriot() ? "Guards you and your allies. Ignores Creative pilots." : "Guards your faction and its allies.", x + 84, y + (m.patriot() ? 91 : 71), 6.4f, Theme.MUTED);
        }
        if (m.spec.buffer > 0) {
            float share = m.energy / (float) m.spec.buffer;
            Theme.stripes(g, x + 14, y + 110, imageWidth - 28, 14, share, 0xFF3F57E8, 0);
            Draw.centre(g, Face.PIXEL, count(m.energy) + " / " + count(m.spec.buffer) + " FE", x + 150, y + 114.4f, 7, Theme.WHITE);
        } else {
            Draw.centre(g, Face.TEXT, m.spec.info, x + 150, y + 113, 7, Theme.MUTED);
        }
        g.flush();
        Draw.scale = before;
    }

    private static final String[] BOMBS = {"Shoot down", "Ignore"}, PLANES = {"All foreign", "Enemies", "Ignore"};

    private float choiceX(int count, int i) {
        return leftPos + 132 + i * (154f + 3) / count;
    }

    private void choice(GuiGraphics g, String name, int row, String[] options, int on, int mouseX, int mouseY) {
        float cy = topPos + 38 + row * 20;
        float cw = (154f + 3) / options.length - 3;
        Draw.text(g, Face.PIXEL, name, leftPos + 84, cy + 8 - Draw.half(Face.PIXEL, 6.6f), 6.6f, Theme.WHITE);
        for (int i = 0; i < options.length; i++) {
            float cx = choiceX(options.length, i);
            boolean hover = Theme.over(mouseX, mouseY, cx, cy, cw, 16);
            Theme.box(g, cx, cy, cw, 16, i == on ? Theme.RED_DARK : hover ? Theme.EDGE : Theme.BOX);
            Draw.centre(g, Face.PIXEL, options[i], cx + cw / 2, cy + 8 - Draw.half(Face.PIXEL, 6.2f), 6.2f, i == on ? Theme.WHITE : Theme.MUTED);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        MachineEntity m = menu.machine;
        if (m != null && m.spec.kind == Industry.Kind.DEFENSE) {
            for (int row = 0; row < (m.patriot() ? 2 : 1); row++) {
                int count = row == 0 ? BOMBS.length : PLANES.length;
                for (int i = 0; i < count; i++) {
                    if (Theme.over((float) mouseX, (float) mouseY, choiceX(count, i), topPos + 38 + row * 20, (154f + 3) / count - 3, 16)) {
                        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, row == 0 ? 1 - i : 12 - i);
                        minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1));
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
        MachineEntity m = menu.machine;
        for (int i = 0; m != null && i < m.tanks.size(); i++) {
            if (Theme.over(mouseX, mouseY, tankX(i), topPos + TOP, 22, TALL)) {
                FluidTank tank = m.tanks.get(i);
                List<Component> lines = new ArrayList<>();
                List<String> allowed = m.spec.tanks.get(i).fluids;
                lines.add(tank.isEmpty() ? Component.literal(allowed.isEmpty() ? "Empty" : "Empty. Takes " + String.join(", ", allowed.stream().map(f -> Component.translatable(f.equals("water") ? "block.minecraft.water" : "fluid.steelfront." + f).getString().toLowerCase()).toList())) : tank.getFluid().getDisplayName());
                lines.add(Component.literal(count(tank.getFluidAmount()) + " / " + count(tank.getCapacity()) + " mB" + (m.spec.tanks.get(i).out ? ", output" : ", input")));
                g.renderComponentTooltip(font, lines, mouseX, mouseY);
            }
        }
    }
}
