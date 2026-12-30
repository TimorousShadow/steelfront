package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.FactionPacket;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.QuestPackets;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class JoinScreen extends PaperScreen {
    private static final int ROWS = 4;
    private static final float ROW = 38;
    private static final int GREY = 0xFF5B5A67, GOOD = 0xFF1E8A4C;
    private final boolean lesson;
    private boolean making, open = true, own;
    private String name = "", tag = "", asked = "", told = "";
    private int field, scroll;
    private long sent;

    public JoinScreen(boolean lesson) {
        super(Component.literal("Join a faction"), 460, 274);
        this.lesson = lesson;
    }

    public JoinScreen making(String name) {
        making = true;
        this.name = name;
        guess();
        return this;
    }

    public static List<FactionPacket.Other> shown() {
        return FactionPacket.last.others().stream().filter(o -> o.open() || o.invited() || !o.advert().isEmpty())
            .sorted(Comparator.comparing((FactionPacket.Other o) -> !o.invited()).thenComparing(o -> !o.open()).thenComparing(o -> -o.online()).thenComparing(o -> -o.members())).toList();
    }

    @Override
    public void tick() {
        if (FactionPacket.last.role() >= 0) {
            onClose();
        }
        if (sent > 0 && Util.getMillis() - sent > 4000) {
            sent = 0;
            told = making ? "That didn't work. The reason is in the chat" : told;
        }
    }

    private void guess() {
        if (!own) {
            StringBuilder s = new StringBuilder();
            String[] words = name.trim().split("[^A-Za-z0-9]+");
            if (words.length > 1) {
                for (String word : words) {
                    s.append(word.isEmpty() ? "" : word.substring(0, 1));
                }
            }
            String plain = name.replaceAll("[^A-Za-z0-9]", "");
            tag = (s.length() >= 2 ? s.substring(0, Math.min(5, s.length())) : plain.substring(0, Math.min(3, plain.length()))).toUpperCase(Locale.ROOT);
        }
    }

    private String problem() {
        String n = name.trim();
        if (!n.matches("[\\p{L}0-9 '-]{3,24}")) {
            return "The name needs 3 to 24 letters or numbers";
        }
        if (!tag.matches("[A-Za-z0-9]{2,5}")) {
            return "The tag needs 2 to 5 letters or numbers";
        }
        return FactionPacket.last.others().stream().anyMatch(o -> o.name().equalsIgnoreCase(n) || o.tag().equalsIgnoreCase(tag) || o.name().equalsIgnoreCase(tag) || o.tag().equalsIgnoreCase(n)) ? "That name or tag is taken" : null;
    }

    private void head(GuiGraphics g, String title, String text) {
        if (lesson) {
            Draw.text(g, Face.PIXEL, "Step " + (QuestScreen.step() + 1) + " of " + QuestScreen.now().getInt("Steps"), x + 20, y + 13, 7, Theme.YELLOW);
        }
        Theme.title(g, title, x + 20, y + (lesson ? 24 : 15), 17, Theme.RED);
        Draw.text(g, Face.TEXT, text, x + 20, y + (lesson ? 46 : 40), 7.4f, 0xFFB9B8C4);
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        if (making) {
            form(g);
            return;
        }
        head(g, "Join a faction", "Members share land, chat and defence. You can leave whenever you like.");
        List<FactionPacket.Other> all = shown();
        scroll = Mth.clamp(scroll, 0, Math.max(0, all.size() - ROWS));
        float top = y + 62;
        if (all.isEmpty()) {
            Theme.box(g, x + 20, top, 420, ROW * ROWS - 4, Theme.WELL);
            Draw.centre(g, Face.BOLD, "No faction is open right now", x + 230, top + 58, 10, Theme.WHITE);
            Draw.centre(g, Face.TEXT, "Create the first one and others can join you.", x + 230, top + 76, 7.4f, 0xFFB9B8C4);
        }
        for (int i = 0; i < Math.min(ROWS, all.size() - scroll); i++) {
            FactionPacket.Other o = all.get(i + scroll);
            float ry = top + i * ROW;
            int colour = 0xFF000000 | o.colour();
            Theme.box(g, x + 20, ry, 420, ROW - 4, Theme.WELL);
            Theme.box(g, x + 26, ry + 6, 40, 22, Draw.mix(colour, 0xFF000000, 0.2f));
            Draw.mid(g, Face.PIXEL, o.tag(), x + 46, ry + 17, Math.min(7.4f, 7.4f * 34 / Math.max(1, Draw.width(Face.PIXEL, o.tag(), 7.4f))), Theme.WHITE);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, o.name(), 8.6f, 150), x + 74, ry + 7, 8.6f, Theme.WHITE);
            String says = !o.advert().isEmpty() ? o.advert() : o.motto().isEmpty() ? "No motto yet" : o.motto();
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, says, 6.6f, 176), x + 74, ry + 20.5f, 6.6f, Theme.MUTED);
            if (o.online() > 0) {
                Draw.disc(g, x + 262, ry + 11, 2.4f, 0xFF1EDC6E);
            }
            Draw.text(g, Face.TEXT, o.online() + " online", x + 268, ry + 7.6f, 6.8f, o.online() > 0 ? Theme.WHITE : Theme.MUTED);
            Draw.text(g, Face.TEXT, o.members() + (o.members() == 1 ? " member" : " members"), x + 268, ry + 20.5f, 6.6f, Theme.MUTED);
            boolean in = o.open() || o.invited();
            boolean done = asked.contains("|" + o.tag() + "|");
            Theme.solid(g, in ? "Join" : done ? "Asked" : "Ask to join", x + 346, ry + 6, 86, 22, in ? GOOD : GREY, sent == 0 && !done, over(x + 346, ry + 6, 86, 22), false);
        }
        if (all.size() > ROWS) {
            float tall = ROW * ROWS - 4;
            Draw.rect(g, x + 443, top, 3, tall, Theme.WELL);
            Draw.rect(g, x + 443, top + tall * scroll / all.size(), 3, tall * ROWS / all.size(), 0xFF5B5A67);
        }
        Draw.rect(g, x + 20, y + 221, 420, 1, Theme.EDGE);
        Theme.solid(g, "Create my own", x + 20, y + 233, 170, 26, 0xFFE8362A, true, over(x + 20, y + 233, 170, 26), false);
        if (lesson) {
            Theme.solid(g, "Skip this step", x + 330, y + 233, 110, 26, GREY, true, over(x + 330, y + 233, 110, 26), false);
        }
    }

    private void entry(GuiGraphics g, int id, String label, String text, float ex, float ey, float ew) {
        Draw.text(g, Face.PIXEL, label, ex, ey, 7, Theme.WHITE);
        Theme.box(g, ex, ey + 12, ew, 22, field == id ? 0xFF5B5A67 : 0xFF33343C);
        Theme.box(g, ex + 1, ey + 13, ew - 2, 20, Theme.WELL);
        float end = Draw.text(g, Face.BOLD, text, ex + 7, ey + 23 - Draw.half(Face.BOLD, 9), 9, Theme.WHITE);
        if (field == id && Util.getMillis() / 500 % 2 == 0) {
            Draw.rect(g, ex + 8 + Draw.width(Face.BOLD, text, 9), ey + 17, 1, 12, Theme.WHITE);
        }
    }

    private void form(GuiGraphics g) {
        head(g, "Create your faction", "You lead it. You can claim land and invite people right away.");
        entry(g, 0, "Name", name, x + 20, y + 66, 250);
        entry(g, 1, "Tag", tag, x + 284, y + 66, 156);
        Draw.text(g, Face.PIXEL, "Who can join", x + 20, y + 114, 7, Theme.WHITE);
        String[] title = {"Everyone", "Invited players only"};
        String[] text = {"New players find you in the list and join by themselves.", "You invite each player with /f invite."};
        for (int i = 0; i < 2; i++) {
            boolean on = open == (i == 0);
            float bx = x + 20 + i * 214;
            Theme.box(g, bx, y + 126, 206, 48, on ? Theme.WHITE : over(bx, y + 126, 206, 48) ? 0xFF5B5A67 : 0xFF33343C);
            Theme.box(g, bx + 1.2f, y + 127.2f, 203.6f, 45.6f, on ? 0xFF282732 : Theme.WELL);
            Draw.text(g, Face.BOLD, title[i], bx + 10, y + 135, 8.4f, on ? Theme.WHITE : 0xFFB9B8C4);
            int line = 0;
            for (String s : Draw.wrap(Face.TEXT, text[i], 6.6f, 184)) {
                Draw.text(g, Face.TEXT, s, bx + 10, y + 149 + line++ * 9, 6.6f, 0xFFB9B8C4);
            }
        }
        String wrong = problem();
        String say = !told.isEmpty() ? told : name.isEmpty() ? "New members start as recruits and can't build on your land until you promote them." : wrong != null ? wrong : "New members start as recruits and can't build on your land until you promote them.";
        Draw.text(g, Face.TEXT, say, x + 20, y + 190, 7, !told.isEmpty() || wrong != null && !name.isEmpty() ? Theme.YELLOW : Theme.MUTED);
        Draw.rect(g, x + 20, y + 221, 420, 1, Theme.EDGE);
        Theme.solid(g, sent > 0 ? "Creating" : "Create", x + 20, y + 233, 170, 26, 0xFFE8362A, wrong == null && sent == 0, over(x + 20, y + 233, 170, 26), false);
        Theme.solid(g, "Back", x + 330, y + 233, 110, 26, GREY, true, over(x + 330, y + 233, 110, 26), false);
    }

    private void run(String command) {
        minecraft.player.connection.sendCommand(command);
    }

    private void create() {
        if (problem() == null && sent == 0) {
            told = "";
            sent = Util.getMillis();
            click(1);
            run("f create " + tag + " " + name.trim());
            if (open) {
                run("f open");
            }
        }
    }

    @Override
    protected boolean press(int button) {
        if (making) {
            if (over(x + 20, y + 78, 250, 22) || over(x + 284, y + 78, 156, 22)) {
                field = mx < x + 277 ? 0 : 1;
            } else if (over(x + 20, y + 126, 206, 48) || over(x + 234, y + 126, 206, 48)) {
                open = mx < x + 230;
                click(1);
            } else if (over(x + 20, y + 233, 170, 26)) {
                create();
            } else if (over(x + 330, y + 233, 110, 26)) {
                making = false;
                told = "";
                click(0.9f);
            } else {
                return false;
            }
            return true;
        }
        List<FactionPacket.Other> all = shown();
        for (int i = 0; i < Math.min(ROWS, all.size() - scroll); i++) {
            FactionPacket.Other o = all.get(i + scroll);
            if (sent == 0 && over(x + 346, y + 68 + i * ROW, 86, 22)) {
                if (o.open() || o.invited()) {
                    sent = Util.getMillis();
                    run("f join " + o.name());
                } else if (!asked.contains("|" + o.tag() + "|")) {
                    asked += "|" + o.tag() + "|";
                    run("apply " + o.tag() + " I would like to join");
                }
                click(1);
                return true;
            }
        }
        if (over(x + 20, y + 233, 170, 26)) {
            making = true;
            click(1);
            return true;
        }
        if (lesson && over(x + 330, y + 233, 110, 26)) {
            click(1);
            minecraft.setScreen(null);
            Net.toServer(new QuestPackets.Order(QuestPackets.Act.NEXT, 0));
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        scroll -= (int) Math.signum(amount);
        return true;
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (!making) {
            return false;
        }
        told = "";
        if (field == 0 && name.length() < 24 && String.valueOf(c).matches("[\\p{L}0-9 '-]")) {
            name += c;
            guess();
        } else if (field == 1 && tag.length() < 5 && String.valueOf(c).matches("[A-Za-z0-9]")) {
            tag += Character.toUpperCase(c);
            own = true;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (making && key == GLFW.GLFW_KEY_BACKSPACE) {
            if (field == 0) {
                name = name.isEmpty() || hasControlDown() ? "" : name.substring(0, name.length() - 1);
                guess();
            } else {
                tag = tag.isEmpty() || hasControlDown() ? "" : tag.substring(0, tag.length() - 1);
                own = !tag.isEmpty();
            }
            return true;
        }
        if (making && key == GLFW.GLFW_KEY_TAB) {
            field = 1 - field;
            return true;
        }
        if (making && key == GLFW.GLFW_KEY_ENTER) {
            create();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
