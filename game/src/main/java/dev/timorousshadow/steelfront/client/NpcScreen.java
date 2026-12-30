package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.world.NpcEntity;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

public class NpcScreen extends PaperScreen {
    private final NpcEntity npc;
    private final NpcEntity.Role role;
    private String line;
    private int next = 1;
    private long since = Util.getMillis();

    public NpcScreen(NpcEntity npc) {
        super(Component.literal(npc.role().name), 470, 150);
        this.npc = npc;
        role = npc.role();
        line = role.lines.get(0);
    }

    @Override
    protected void place(double mouseX, double mouseY) {
        super.place(mouseX, mouseY);
        y = h - sheetH - Math.min(34, (h - sheetH) / 2);
    }

    private int shown() {
        return (int) Math.min(line.length(), (Util.getMillis() - since) / 16);
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        int ink = 0xFF000000 | role.colour;
        float px = x + 12;
        float py = y + 12;
        stage(g, px, py, 96, 126, ink);
        Draw.window(g, px, py, 96, 126);
        g.flush();
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, Math.round(px + 48), Math.round(py + 160), 74, px + 48 - mx, py + 40 - my, npc);
        g.flush();
        Draw.unwindow(g);
        float tx = x + 122;
        Draw.text(g, Face.BOLD, role.name, tx, y + 15, 12, Theme.WHITE);
        Theme.tag(g, role.title, tx + Draw.width(Face.BOLD, role.name, 12) + 8, y + 16, Draw.mix(ink, 0xFF000000, 0.35f), Theme.WHITE);
        float ty = y + 38;
        int left = shown();
        for (String part : Draw.wrap(Face.TEXT, line, 7.6f, 168)) {
            if (left <= 0) {
                break;
            }
            Draw.text(g, Face.TEXT, part.substring(0, Math.min(left, part.length())), tx, ty, 7.6f, 0xFFE4E2EA);
            left -= part.length() + 1;
            ty += 11.4f;
        }
        if (next < role.lines.size()) {
            Theme.button(g, "Next", tx, y + 117, 60, 18, true, over(tx, y + 117, 60, 18));
        }
        List<NpcEntity.Option> options = role.options;
        for (int i = 0; i < options.size(); i++) {
            float by = y + 38 + i * 25;
            Theme.solid(g, options.get(i).text, x + 304, by, 152, 21, 0xFF2F5FA8, true, over(x + 304, by, 152, 21), false);
        }
        float by = y + 38 + options.size() * 25;
        Theme.solid(g, "Goodbye", x + 304, by, 152, 21, 0xFF4A4957, true, over(x + 304, by, 152, 21), false);
    }

    private void speak(String text) {
        line = text;
        since = Util.getMillis();
    }

    private void run(String run) {
        int cut = run.indexOf(':');
        String kind = cut < 0 ? run : run.substring(0, cut);
        String rest = run.substring(cut + 1);
        switch (kind) {
            case "say" -> speak(rest);
            case "open" -> minecraft.setScreen(new MoneyScreen(rest));
            case "join" -> minecraft.setScreen(new JoinScreen(false));
            case "faction" -> minecraft.setScreen(new FactionScreen(Integer.parseInt(rest)));
            case "cmd" -> {
                minecraft.setScreen(null);
                minecraft.player.connection.sendCommand(rest);
            }
            default -> onClose();
        }
        if (kind.equals("open")) {
            DeskScreen.ask("look", "", "", 0, 0, 0);
        }
    }

    @Override
    protected boolean press(int button) {
        for (int i = 0; i <= role.options.size(); i++) {
            if (over(x + 304, y + 38 + i * 25, 152, 21)) {
                click(1);
                run(i == role.options.size() ? "close" : role.options.get(i).run);
                return true;
            }
        }
        if (over(x + 116, y + 12, 180, 126)) {
            if (shown() < line.length()) {
                since = 0;
            } else if (next < role.lines.size()) {
                speak(role.lines.get(next++));
                click(1);
            }
            return true;
        }
        return false;
    }
}
