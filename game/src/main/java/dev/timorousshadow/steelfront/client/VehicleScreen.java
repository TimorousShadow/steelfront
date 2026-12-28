package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Parts;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.vehicle.VehicleAction;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public class VehicleScreen extends PaperScreen {
    private final VehicleEntity vehicle;

    public VehicleScreen(VehicleEntity vehicle) {
        super(Component.literal(vehicle.spec.name), 600, 334);
        this.vehicle = vehicle;
    }

    @Override
    public void tick() {
        if (vehicle.isRemoved() || vehicle.wrecked() || minecraft.player.getVehicle() != vehicle && minecraft.player.distanceToSqr(vehicle) > 81) {
            onClose();
        }
    }

    private float rowY(int i) {
        return y + 62 + i * 27;
    }

    private int have(String item) {
        return minecraft.player.getAbilities().instabuild ? 999 : minecraft.player.getInventory().countItem(Content.item(item));
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        List<Specs.Zone> modules = vehicle.spec.modules;
        Draw.window(g, x + 3.2f, y + 3.2f, sheetW - 6.4f, sheetH - 6.4f);
        Theme.grid(g, x + 3, y + 3, sheetW - 6, sheetH - 6, 34);
        Draw.unwindow(g);
        float size = Math.min(20, 20 * 190 / Draw.width(Face.TITLE, vehicle.spec.name, 20));
        Theme.title(g, vehicle.spec.name, x + 16, y + 14, size, Theme.RED);
        String hot = null;
        boolean kit = have("repair_kit") > 0;
        int sound = 0;
        for (int i = 0; i < modules.size(); i++) {
            Specs.Zone module = modules.get(i);
            float ry = rowY(i);
            float c = vehicle.condition(module.name);
            sound += c > 0.995f ? 1 : 0;
            boolean on = over(x + 16, ry, 190, 24);
            if (on) {
                hot = module.name;
            }
            Theme.box(g, x + 16, ry, 190, 24, on ? 0xFF33323F : Theme.BOX);
            Draw.diamond(g, x + 25, ry + 8, 2.6f, Theme.lamp(c));
            Draw.text(g, Face.PIXEL, Theme.label(module.name), x + 32, ry + 5.6f, 7, Theme.WHITE);
            Draw.right(g, Face.PIXEL, c <= 0 ? "Broken" : Math.round(c * 100) + "%", x + 145, ry + 5.6f, 7, Theme.lamp(c));
            Parts.bar(g, x + 22, ry + 16, 123, 3, c, Theme.WELL, Theme.lamp(c));
            if (c < 0.995f) {
                Theme.button(g, "Repair", x + 151, ry + 4, 50, 16, kit, over(x + 151, ry + 4, 50, 16));
            }
        }
        Theme.header(g, "Parts", sound + "/" + modules.size(), x + 16, y + 44, 190);
        stage(g, x + 214, y + 14, 172, 246, Theme.BLUE);
        Parts.plan(g, vehicle, x + 300, y + 138, 1.55f, partial, hot);
        badge(g, vehicle.spec.type, x + 300, y - 3);
        float f = vehicle.fuel() / vehicle.spec.fuel;
        int colour = f > 0.15f ? 0xFF3F57E8 : Theme.RED;
        Draw.text(g, Face.TITLE, "Fuel", x + 214, y + 268, 8, Draw.mix(colour, 0xFFFFFFFF, 0.35f));
        Draw.right(g, Face.TITLE, Math.round(vehicle.fuel()) + "/" + Math.round(vehicle.spec.fuel) + " L", x + 386, y + 268, 8, Draw.mix(colour, 0xFFFFFFFF, 0.35f));
        Theme.stripes(g, x + 214, y + 279, 172, 13, f, colour, 0);
        Draw.text(g, Face.TEXT, "Use a jerrycan on the vehicle to refuel.", x + 214, y + 299, 6.4f, Theme.MUTED);
        String note = kit ? minecraft.player.getAbilities().instabuild ? "" : "Repair kits: " + have("repair_kit") + ". Each repair uses one charge." : "You need a repair kit to fix parts.";
        Draw.text(g, Face.TEXT, note, x + 16, y + 316, 6.4f, kit ? Theme.MUTED : 0xFFFF8A7C);
        crew(g);
        ammunition(g);
    }

    private float ammoY() {
        return y + 52 + vehicle.spec.seats.size() * 18;
    }

    private void crew(GuiGraphics g) {
        int aboard = 0;
        for (int i = 0; i < vehicle.spec.seats.size(); i++) {
            float ry = y + 46 + i * 18;
            Entity who = vehicle.occupant(i);
            Theme.box(g, x + 394, ry, 190, 16, Theme.BOX);
            Draw.diamond(g, x + 402, ry + 8, 2.4f, who == minecraft.player ? Theme.YELLOW : who != null ? Theme.WHITE : Theme.DIM);
            Draw.text(g, Face.PIXEL, Theme.label(vehicle.spec.seats.get(i).role), x + 409, ry + 5.7f, 7, Theme.WHITE);
            if (who != null) {
                aboard++;
                String name = who == minecraft.player ? "You" : who.getName().getString();
                Draw.right(g, Face.TEXT, Draw.clip(Face.TEXT, name, 6.8f, 90), x + 578, ry + 5.5f, 6.8f, 0xFFB9B8C4);
            } else {
                Theme.button(g, minecraft.player.getVehicle() == vehicle ? "Move here" : "Get in", x + 516, ry + 1.5f, 65, 13, true, over(x + 516, ry + 1.5f, 65, 13));
            }
        }
        Theme.header(g, "Crew", aboard + "/" + vehicle.spec.seats.size(), x + 394, y + 30, 190);
    }

    private void ammunition(GuiGraphics g) {
        if (!vehicle.spec.armed()) {
            return;
        }
        Theme.header(g, "Ammunition", "", x + 394, ammoY(), 190);
        List<String> rounds = vehicle.rounds();
        for (int i = 0; i < rounds.size(); i++) {
            Specs.Round round = Specs.ROUNDS.get(rounds.get(i));
            float ry = ammoY() + 16 + i * 28;
            int count = vehicle.ammo(rounds.get(i));
            int room = vehicle.capacity(rounds.get(i));
            Theme.box(g, x + 394, ry, 190, 25, Theme.BOX);
            if (round.kind.equals("BALL") || vehicle.spec.flight != null) {
                Draw.item(g, new ItemStack(Content.item(round.item)), x + 398, ry + 4, 17);
            } else {
                Parts.shell(g, round.kind, x + 404, ry + 2.5f, 20, 1);
            }
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, round.name, 6.6f, 84), x + 420, ry + 5.5f, 6.6f, Theme.WHITE);
            Draw.right(g, Face.PIXEL, count + "/" + room, x + 544, ry + 5.7f, 6.4f, count == 0 ? 0xFFFF6B5C : Theme.WHITE);
            Parts.bar(g, x + 420, ry + 16.3f, 124, 3, count / (float) room, Theme.WELL, count == 0 ? Theme.RED : Theme.GREEN);
            Theme.button(g, "-", x + 549, ry + 5, 15, 15, count > 0, over(x + 549, ry + 5, 15, 15));
            Theme.button(g, "+", x + 566, ry + 5, 15, 15, count < room && have(round.item) > 0, over(x + 566, ry + 5, 15, 15));
        }
    }

    @Override
    protected boolean press(int button) {
        for (int i = 0; i < vehicle.spec.modules.size(); i++) {
            if (over(x + 151, rowY(i) + 4, 50, 16) && vehicle.condition(vehicle.spec.modules.get(i).name) < 0.995f && have("repair_kit") > 0) {
                VehicleControl.send(vehicle, VehicleAction.REPAIR_PART, i);
                click(1);
                return true;
            }
        }
        for (int i = 0; i < vehicle.spec.seats.size(); i++) {
            if (over(x + 516, y + 47.5f + i * 18, 65, 13) && vehicle.occupant(i) == null) {
                boolean aboard = minecraft.player.getVehicle() == vehicle;
                VehicleControl.send(vehicle, aboard ? VehicleAction.NEXT_SEAT : VehicleAction.ENTER, i + 1);
                click(1);
                if (!aboard) {
                    onClose();
                }
                return true;
            }
        }
        for (int i = 0; i < vehicle.rounds().size(); i++) {
            float ry = ammoY() + 21 + i * 28;
            if (over(x + 549, ry, 15, 15) || over(x + 566, ry, 15, 15)) {
                boolean add = mx >= x + 565;
                for (int n = 0; n < (hasShiftDown() ? 5 : 1); n++) {
                    VehicleControl.send(vehicle, add ? VehicleAction.STOW : VehicleAction.UNSTOW, i);
                }
                click(add ? 1.1f : 0.9f);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (ClientSetup.PAGE.matches(key, scan) || minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
