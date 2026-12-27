package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public abstract class CodexScreen extends PaperScreen {
    private record Cell(String id, float cx, float top) {
    }

    private record Section(String name, float top, List<String> ids) {
    }

    protected static final float CELL_W = 59, CELL_H = 76;
    private final List<Cell> cells = new ArrayList<>();
    private final List<Section> sections = new ArrayList<>();
    private float total;
    protected float scroll, scrollTo, gridTop = 62, gridH = 262;
    protected String hot;

    protected CodexScreen(Component title) {
        super(title, 600, 334);
    }

    protected abstract boolean chosen(String id);

    protected abstract boolean ready(String id);

    protected abstract String tag(String id);

    protected abstract String count(List<String> ids);

    protected ItemStack icon(String id) {
        return new ItemStack(Content.item(id));
    }

    protected String caption(String id) {
        return icon(id).getHoverName().getString();
    }

    protected void lay(Map<String, List<String>> groups) {
        cells.clear();
        sections.clear();
        float at = 2;
        for (Map.Entry<String, List<String>> group : groups.entrySet()) {
            sections.add(new Section(group.getKey(), at, group.getValue()));
            at += 13;
            for (int i = 0; i < group.getValue().size(); i++) {
                cells.add(new Cell(group.getValue().get(i), 14 + CELL_W * (i % 5 + 0.5f), at + i / 5 * CELL_H));
            }
            at += (group.getValue().size() + 4) / 5 * CELL_H + 5;
        }
        total = at;
        scrollTo = Mth.clamp(scrollTo, 0, limit());
    }

    protected void jump(String section) {
        sections.stream().filter(s -> s.name.equals(section)).findFirst().ifPresent(s -> scroll = scrollTo = Mth.clamp(s.top - 2, 0, limit()));
    }

    protected float limit() {
        return Math.max(0, total - gridH);
    }

    protected void grid(GuiGraphics g) {
        scroll += (scrollTo - scroll) * (1 - (float) Math.pow(0.6, minecraft.getDeltaFrameTime() * 2));
        float top = y + gridTop;
        hot = null;
        boolean inside = over(x + 8, top, 306, gridH);
        Draw.window(g, x + 4, top, 312, gridH);
        for (Section s : sections) {
            float sy = top + s.top - scroll;
            if (sy > top - 12 && sy < top + gridH) {
                Theme.divider(g, s.name, count(s.ids), x + 14, sy + 1, 292);
            }
        }
        for (Cell c : cells) {
            float cy = top + c.top - scroll;
            if (cy < top - CELL_H || cy > top + gridH) {
                continue;
            }
            float cx = x + c.cx;
            boolean over = inside && over(cx - CELL_W / 2, cy, CELL_W, CELL_H);
            if (over) {
                hot = c.id;
            }
            boolean on = chosen(c.id);
            boolean can = ready(c.id);
            Theme.tile(g, cx, cy + 23, 20, over ? 0xFF34353E : 0xFF25262C, on ? Theme.RED : 0);
            Theme.label(g, tag(c.id), cx - 25, cy + 46, 50, on ? Theme.BLUE : Theme.FRAME, on ? 0xFFFFFFFF : can ? Theme.GREEN : 0xFFB9B8C4);
            List<String> lines = Draw.wrap(Face.TEXT, caption(c.id), 5.5f, CELL_W - 3);
            for (int i = 0; i < Math.min(2, lines.size()); i++) {
                Draw.centre(g, Face.TEXT, Draw.clip(Face.TEXT, lines.get(i), 5.5f, CELL_W - 2), cx, cy + 60 + i * 6.8f, 5.5f, over || on ? Theme.WHITE : Theme.MUTED);
            }
            float size = over ? 27 : 24;
            Draw.item(g, icon(c.id), cx - size / 2, cy + 23 - size / 2, size);
        }
        Draw.unwindow(g);
        if (limit() > 0) {
            float size = gridH * gridH / total;
            Draw.rect(g, x + 313, top, 2, gridH, 0xFF17171B);
            Draw.rect(g, x + 313, top + scroll / limit() * (gridH - size), 2, size, 0xFF5C5B6A);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        place(mouseX, mouseY);
        if (mx < x + 320) {
            scrollTo = Mth.clamp(scrollTo - (float) amount * 38, 0, limit());
        }
        return true;
    }
}
