package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Fit;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Parts;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.item.GunItem;
import dev.timorousshadow.steelfront.net.GunPacket;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.vehicle.VehicleAction;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class WheelScreen extends Screen {
    private record Choice(String name, String detail, String item, String shell, boolean enabled, Runnable run) {
    }

    private final List<Choice> choices = new ArrayList<>();
    private final long opened = Util.getMillis();
    private final float[] glow;
    private int hover = -1;

    public WheelScreen() {
        super(Component.literal("Actions"));
        fill();
        glow = new float[choices.size()];
    }

    private void work(VehicleEntity v) {
        if (v.spec.armed()) {
            return;
        }
        if (v.spec.cargo > 54) {
            for (int i = 0; i < v.spec.cargo / 54; i++) {
                int page = i;
                choices.add(new Choice("Container " + (i + 1), "54 stacks", "steel_plate", null, true, () -> VehicleControl.send(v, VehicleAction.CARGO, page)));
            }
        } else if (v.spec.cargo > 0) {
            choices.add(new Choice("Open the hold", v.spec.cargo + " stacks", "steel_plate", null, true, () -> VehicleControl.send(v, VehicleAction.CARGO, 0)));
        } else if (v.spec.stock > 0) {
            choices.add(new Choice("Animals", "Load or let out", "steel_plate", null, true, () -> VehicleControl.send(v, VehicleAction.CARGO, 0)));
        } else if (v.spec.deck > 0) {
            choices.add(new Choice(v.spec.decks > 1 ? "Vehicles on deck" : "Vehicle on deck", "Load or set down", "steel_plate", null, true, () -> VehicleControl.send(v, VehicleAction.CARGO, 0)));
        }
        if (v.spec.tank > 0) {
            choices.add(new Choice("Fill the tank", "From a machine nearby", "valve", null, true, () -> VehicleControl.send(v, VehicleAction.FILL, 0)));
            choices.add(new Choice("Empty the tank", "Into a machine nearby", "valve", null, true, () -> VehicleControl.send(v, VehicleAction.DRAIN, 0)));
        }
        if (!v.spec.boat && (v.spec.towed || v.spec.wheeled && v.spec.mass >= 2)) {
            choices.add(new Choice(v.spec.rail ? "Wagons" : "Trailer", v.spec.rail ? v.spec.towed ? "Release this one" : "Couple the next one" : "Attach or release", "track_link", null, true, () -> VehicleControl.send(v, VehicleAction.HITCH, 0)));
        }
    }

    private void fill() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        VehicleEntity riding = VehicleControl.riding();
        if (riding != null) {
            if (riding.controlsGun(mc.player)) {
                List<String> shells = riding.spec.gun.shells;
                for (int i = 0; i < shells.size(); i++) {
                    int at = i + 1;
                    int count = riding.ammo(shells.get(i));
                    boolean loaded = shells.get(i).equals(riding.shell());
                    choices.add(new Choice("Load " + Parts.shortName(shells.get(i)), loaded ? "Loaded now" : count + " left", null, Specs.ROUNDS.get(shells.get(i)).kind, count > 0 && !loaded, () -> VehicleControl.send(riding, VehicleAction.NEXT_SHELL, at)));
                }
                if (riding.spec.flight == null) choices.add(new Choice("Measure range", "Sets the sight", "optics", null, true, () -> VehicleControl.measure(riding)));
            }
            if (riding.seatOf(mc.player) == riding.seat("driver")) {
                choices.add(new Choice(riding.engineOn() ? "Stop engine" : "Start engine", Math.round(riding.fuel()) + " L of fuel", "diesel_engine", null, true, () -> VehicleControl.send(riding, VehicleAction.ENGINE, 0)));
            }
            work(riding);
            choices.add(new Choice("Vehicle page", riding.spec.armed() ? "Crew, repairs, ammunition" : "Seats and repairs", "repair_kit", null, true, () -> minecraft.setScreen(new VehicleScreen(riding))));
            choices.add(new Choice("Change seat", "Next free seat", "road_wheel", null, true, () -> VehicleControl.send(riding, VehicleAction.NEXT_SEAT, 0)));
            if (riding.spec.flight != null && !riding.spec.flight.heli() && !riding.spec.flight.glide) {
                choices.add(new Choice("Eject", "Leaves by parachute", "pack_parachute", null, !riding.onGround(), () -> VehicleControl.send(riding, VehicleAction.EJECT, 0)));
            }
            if (riding.spec.job.equals("winch")) {
                choices.add(new Choice("Winch", "Lift someone below", "servo", null, true, () -> VehicleControl.send(riding, VehicleAction.HITCH, 0)));
            }
            choices.add(new Choice("Get out", "Leave the vehicle", "track_link", null, true, () -> VehicleControl.send(riding, VehicleAction.EXIT, 0)));
        } else {
            ItemStack held = mc.player.getMainHandItem();
            if (held.getItem() instanceof GunItem gun) {
                choices.add(new Choice("Reload", GunItem.ammo(held) + " of " + gun.spec.magazine, gun.spec.round.isEmpty() ? null : Specs.ROUNDS.get(gun.spec.round).item, null, true, () -> Net.toServer(new GunPacket(GunPacket.Kind.RELOAD, false))));
                choices.add(new Choice("Fire mode", "Now " + gun.mode(held).toLowerCase(), "machined_parts", null, gun.spec.modes.size() > 1, () -> Net.toServer(new GunPacket(GunPacket.Kind.MODE, false))));
            }
            VehicleEntity near = VehicleControl.looking;
            if (near != null && !near.wrecked()) {
                work(near);
                choices.add(new Choice("Vehicle page", near.spec.name, "repair_kit", null, true, () -> minecraft.setScreen(new VehicleScreen(near))));
                for (int i = 0; i < Math.min(4, near.spec.seats.size()); i++) {
                    int seat = i + 1;
                    choices.add(new Choice(Theme.label(near.spec.seats.get(i).role), near.occupant(i) == null ? "Get in here" : "Seat taken", "road_wheel", null, near.occupant(i) == null, () -> VehicleControl.send(near, VehicleAction.ENTER, seat)));
                }
            }
        }
        if (riding == null) {
            choices.add(new Choice("Gear", "Kits and clothing", "vest_plate_olive", null, true, () -> minecraft.setScreen(new GearScreen())));
        }
        choices.add(new Choice("Display", "HUD size and options", "electronics", null, true, () -> minecraft.setScreen(new SettingsScreen())));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        float k = Fit.base(width, height);
        float cx = width / k / 2;
        float cy = height / k / 2 - 14;
        float dx = mouseX / k - cx;
        float dy = mouseY / k - cy;
        int n = choices.size();
        float each = 360f / n;
        hover = Math.hypot(dx, dy) < 30 ? -1 : (int) (((Math.toDegrees(Math.atan2(dy, dx)) + 90 + each / 2 + 720) % 360) / each) % n;
        float t = Math.min(1, (Util.getMillis() - opened) / 130f);
        float ease = 1 - (1 - t) * (1 - t);
        float before = Draw.scale;
        g.fill(0, 0, width, height, (int) (0xA0 * ease) << 24 | 0x08080E);
        g.flush();
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        Draw.scale = k;
        float reach = (84 + 26 * ease) * (n > 9 ? 1.1f : 1);
        float size = n > 8 ? 21 : 25;
        Draw.glow(g, cx, cy, 250, 170, Draw.fade(0xFF2A3BB8, 0.4f * ease));
        Draw.ellipse(g, cx, cy, reach * 0.62f, reach * 0.62f, 0.5f, Draw.fade(0x30A9B4FF, ease));
        Draw.ellipse(g, cx, cy, reach, reach, 0.5f, Draw.fade(0x30A9B4FF, ease));
        for (int i = 0; i < n; i++) {
            Choice c = choices.get(i);
            glow[i] = Mth.lerp(1 - (float) Math.pow(0.55, minecraft.getDeltaFrameTime() * 2), glow[i], hover == i && c.enabled ? 1 : 0);
            double a = Math.toRadians(i * each - 90);
            float px = cx + (float) Math.cos(a) * reach;
            float py = cy + (float) Math.sin(a) * reach;
            int wire = Draw.mix(0xFF4A4960, 0xFF9DB4FF, glow[i]);
            Draw.line(g, cx, cy, px, py, 3.4f, Draw.fade(wire, ease));
            Draw.line(g, cx, cy, px, py, 1.8f, Draw.fade(0xFF14141A, ease));
        }
        for (int i = 0; i < n; i++) {
            Choice c = choices.get(i);
            double a = Math.toRadians(i * each - 90);
            float px = cx + (float) Math.cos(a) * reach;
            float py = cy + (float) Math.sin(a) * reach;
            float r = size + glow[i] * 3;
            if (glow[i] > 0.02f) {
                Draw.glow(g, px, py, r * 1.7f, r * 1.7f, Draw.fade(0xFF8FA6FF, 0.75f * glow[i]));
            }
            Draw.diamond(g, px, py, r + 1.6f, Draw.fade(Draw.mix(c.enabled ? 0xFF4A4960 : 0xFF2C2C36, 0xFFE4E9FF, glow[i]), ease));
            Draw.diamond(g, px, py, r, Draw.fade(c.enabled ? 0xFF1D1D25 : 0xFF17171C, ease));
            if (c.shell != null) {
                Parts.shell(g, c.shell, px - 3.6f, py - 13.5f, 27, c.enabled ? 1 : 0.35f);
            } else if (c.item != null) {
                Draw.item(g, new ItemStack(Content.item(c.item)), px - 11, py - 11, 22);
            }
            String name = Draw.clip(Face.PIXEL, c.name, 6.8f, 86);
            float half = Draw.width(Face.PIXEL, name, 6.8f) / 2 + 4;
            float ly = py < cy - 12 ? py - r - 12 : py + r + 4;
            Draw.lift(g, 260, () -> {
                Draw.rect(g, px - half, ly - 2, half * 2, 9, Draw.fade(0xB0101015, ease));
                Draw.centre(g, Face.PIXEL, name, px, ly, 6.8f, Draw.fade(c.enabled ? Theme.WHITE : 0xFF7D7C8A, ease));
            });
        }
        for (int i = 0; i < 4; i++) {
            double a = Math.toRadians(45 + i * 90);
            double b = Math.toRadians(45 + i * 90 - 24);
            double d = Math.toRadians(45 + i * 90 + 24);
            Draw.convex(g, Draw.fade(0xFFDCE6FF, ease), cx + (float) Math.cos(a) * 33, cy + (float) Math.sin(a) * 33, cx + (float) Math.cos(b) * 22, cy + (float) Math.sin(b) * 22, cx + (float) Math.cos(d) * 22, cy + (float) Math.sin(d) * 22);
        }
        Draw.glow(g, cx, cy, 52, 52, Draw.fade(0xFF5B7BFF, 0.8f * ease));
        Draw.diamond(g, cx, cy, 33, Draw.fade(0xFFDCE6FF, ease));
        Draw.diamond(g, cx, cy, 30, Draw.fade(0xFF1B2F86, ease));
        VehicleEntity riding = VehicleControl.riding();
        if (riding != null) {
            Parts.plan(g, riding, cx, cy, 0.27f, partial, null);
        } else {
            ItemStack held = minecraft.player.getMainHandItem();
            Draw.item(g, held.isEmpty() ? new ItemStack(Content.item("vest_plate_olive")) : held, cx - 14, cy - 14, 28);
        }
        Choice c = hover < 0 ? null : choices.get(hover);
        String title = c == null ? "Pick an action" : c.name;
        String detail = c == null ? "Let go to cancel" : c.detail;
        float bw = Math.max(Draw.width(Face.PIXEL, title, 9.5f), Draw.width(Face.TEXT, detail, 7)) + 26;
        float by = Math.min(height / k - 34, cy + reach + size + 22);
        Draw.lift(g, 270, () -> {
            Theme.notched(g, cx - bw / 2, by + 2.4f, bw, 27, 3, Draw.fade(Theme.BLUE_DARK, ease));
            Theme.notched(g, cx - bw / 2, by, bw, 27, 3, Draw.fade(Theme.BLUE, ease));
            Draw.centre(g, Face.PIXEL, title, cx, by + 5.6f, 9.5f, Draw.fade(0xFFFFFFFF, ease));
            Draw.centre(g, Face.TEXT, detail, cx, by + 16.6f, 7, Draw.fade(0xFF0E2140, ease));
        });
        g.flush();
        g.pose().popPose();
        Draw.scale = before;
    }

    public void choose() {
        Choice c = hover < 0 ? null : choices.get(hover);
        minecraft.setScreen(null);
        if (c != null && c.enabled) {
            c.run.run();
        }
    }

    @Override
    public boolean keyReleased(int key, int scan, int mods) {
        if (ClientSetup.WHEEL.matches(key, scan)) {
            choose();
            return true;
        }
        return super.keyReleased(key, scan, mods);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        choose();
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
