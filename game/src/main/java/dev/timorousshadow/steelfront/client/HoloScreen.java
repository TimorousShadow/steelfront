package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class HoloScreen extends PaperScreen {
    private int at;

    public HoloScreen() {
        super(Component.literal("Blueprints"), 460, 286);
        at = Math.max(0, Holo.ALL.indexOf(Holo.current()));
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        Theme.title(g, "Blueprints", x + 18, y + 14, 20, Theme.RED);
        for (int i = 0; i < Holo.ALL.size(); i++) {
            Holo.Setup s = Holo.ALL.get(i);
            float ry = y + 44 + i * 28;
            boolean on = i == at;
            Theme.box(g, x + 18, ry, 178, 26, on ? 0xFF2F5FA8 : over(x + 18, ry, 178, 26) ? 0xFF33323F : Theme.BOX);
            Draw.text(g, Face.PIXEL, s.name, x + 26, ry + 5.6f, 7.4f, Theme.WHITE);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, s.info, 6, 164), x + 26, ry + 16, 6, on ? 0xFFE3ECF8 : Theme.MUTED);
        }
        Holo.Setup s = Holo.ALL.get(at);
        float px = x + 208;
        Theme.header(g, s.name, s.w + " by " + s.d + " blocks", px, y + 44, 234);
        float cell = Math.min(226f / s.w, 74f / s.d);
        float gx = px + (234 - cell * s.w) / 2;
        float gy = y + 60 + (78 - cell * s.d) / 2;
        Draw.vertical(g, px, y + 58, 234, 82, 0xFF1A1B20, 0xFF131417);
        for (Holo.Cell c : s.cells) {
            if (c.y > 0) {
                continue;
            }
            float cx = gx + c.x * cell;
            float cy = gy + c.z * cell;
            if (c.y < 0) {
                Draw.rect(g, cx, cy, cell - 0.5f, cell - 0.5f, 0xFF27509A);
            } else {
                Draw.rect(g, cx, cy, cell - 0.5f, cell - 0.5f, 0xFF2C2D36);
                Draw.item(g, c.item(), cx + cell * 0.06f, cy + cell * 0.06f, cell * 0.86f);
            }
        }
        Map<String, ItemStack> icons = new HashMap<>();
        s.cells.forEach(c -> icons.putIfAbsent(c.id, c.item()));
        List<Map.Entry<String, Integer>> parts = List.copyOf(s.parts().entrySet());
        boolean free = minecraft.player.isCreative();
        for (int i = 0; i < parts.size(); i++) {
            ItemStack icon = icons.get(parts.get(i).getKey());
            int need = parts.get(i).getValue();
            int have = minecraft.player.getInventory().countItem(icon.getItem());
            float cx = px + i % 2 * 118;
            float cy = y + 146 + i / 2 * 17.5f;
            Theme.box(g, cx, cy, 116, 16, Theme.BOX);
            Draw.item(g, icon, cx + 3, cy + 2, 12);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, icon.getHoverName().getString(), 6.2f, 58), cx + 18, cy + 8 - Draw.half(Face.TEXT, 6.2f), 6.2f, Theme.WHITE);
            boolean enough = free || have >= need || icon.is(Items.WATER_BUCKET) && have > 0;
            Draw.right(g, Face.BOLD, Math.min(have, 999) + "/" + need, cx + 111, cy + 8 - Draw.half(Face.BOLD, 6.4f), 6.4f, enough ? Theme.GREEN : 0xFFFF7A6C);
        }
        boolean mine = Holo.current() != null;
        Theme.solid(g, "Show hologram", px, y + 247, 112, 22, 0xFF1E8A4C, true, over(px, y + 247, 112, 22), false);
        Theme.solid(g, "Guide", px + 116, y + 247, 57, 22, 0xFF5B5A67, true, over(px + 116, y + 247, 57, 22), false);
        Theme.solid(g, "Remove", px + 177, y + 247, 57, 22, Theme.RED, mine, over(px + 177, y + 247, 57, 22), false);
    }

    @Override
    protected boolean press(int button) {
        for (int i = 0; i < Holo.ALL.size(); i++) {
            if (over(x + 18, y + 44 + i * 28, 178, 26)) {
                at = i;
                click(1);
                return true;
            }
        }
        float px = x + 208;
        if (over(px, y + 247, 112, 22)) {
            click(1.2f);
            Holo.pick(Holo.ALL.get(at));
            onClose();
            return true;
        }
        if (over(px + 116, y + 247, 57, 22)) {
            click(1);
            minecraft.setScreen(new WikiScreen(Holo.ALL.get(at).page));
            return true;
        }
        if (Holo.current() != null && over(px + 177, y + 247, 57, 22)) {
            click(0.8f);
            Holo.clear();
            return true;
        }
        return false;
    }
}
