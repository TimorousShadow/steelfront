package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Fit;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.faction.FactionEvents.Channel;
import dev.timorousshadow.steelfront.faction.Ranks;
import dev.timorousshadow.steelfront.net.CardPacket;
import dev.timorousshadow.steelfront.net.ChatPacket;
import dev.timorousshadow.steelfront.net.FactionPacket;
import dev.timorousshadow.steelfront.net.Net;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import net.minecraft.Util;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.lwjgl.glfw.GLFW;
import org.slf4j.LoggerFactory;

public final class Chat {
    public enum Tab {
        SERVER("Server", Channel.GLOBAL), GENERAL("General", Channel.GLOBAL), LOCAL("Local", Channel.LOCAL), FACTION("Faction", Channel.FACTION), ALLIES("Allies", Channel.ALLY);

        final String title;
        final Channel channel;
        int unread;

        Tab(String title, Channel channel) {
            this.title = title;
            this.channel = channel;
        }
    }

    private static final class Line {
        final Component head, body;
        final Channel channel;
        final UUID from;
        final Ranks.Rank rank;
        final boolean named;
        final String plain, time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        final long born = Util.getMillis();
        long at = born;
        int times = 1;
        private String key = "";
        private List<FormattedCharSequence> rows = List.of();

        Line(Component head, Component body, Channel channel, UUID from, Ranks.Rank rank, boolean named) {
            this.head = head;
            this.body = body;
            this.channel = channel;
            this.from = from;
            this.rank = rank;
            this.named = named;
            this.plain = (head == null ? "" : head.getString() + ": ") + body.getString();
        }

        float pad(boolean follow) {
            return head == null || follow || rank == Ranks.Rank.PLAYER ? 0 : Draw.width(Face.PIXEL, rank.title(), 5.4f) + 9;
        }

        List<FormattedCharSequence> rows(float width, boolean follow) {
            String now = width + " " + follow + " " + times;
            if (!now.equals(key)) {
                key = now;
                MutableComponent all = Component.empty();
                if (head != null && !follow) {
                    all.append(Component.literal(Character.toString(ChatText.PAD))).append(head).append("  ");
                }
                all.append(body);
                if (times > 1) {
                    all.append(Component.literal("  x" + times).withStyle(s -> s.withColor(0xFFC43D)));
                }
                rows = ChatText.wrap(all, width, pad(follow));
            }
            return rows;
        }
    }

    private record Row(Line line, FormattedCharSequence text, boolean first, boolean follow) {
    }

    private static final int KEEP = 300, STAY = 11000;
    private static final float HIGH = 14, INDENT = 15;
    private static final List<Line> LINES = new ArrayList<>();
    private static Tab tab = Tab.GENERAL;
    private static Object screen;
    private static int scroll, fresh, before;
    private static long copied;

    private Chat() {
    }

    public static void clear() {
        LINES.clear();
        tab = Tab.GENERAL;
        scroll = fresh = before = 0;
        for (Tab t : Tab.values()) {
            t.unread = 0;
        }
    }

    private static boolean fits(Line line, Tab in) {
        return line.channel == null || Minecraft.getInstance().options.chatVisibility().get() == ChatVisiblity.FULL && in != Tab.SERVER && in.channel == line.channel;
    }

    private static void store(Line line) {
        Line last = LINES.isEmpty() ? null : LINES.get(LINES.size() - 1);
        if (last != null && last.plain.equals(line.plain) && last.channel == line.channel && line.born - last.at < 60_000) {
            last.times++;
            last.at = line.born;
            return;
        }
        LINES.add(line);
        if (scroll > 0 && fits(line, tab)) {
            fresh++;
        }
        if (LINES.size() > KEEP) {
            LINES.remove(0);
        }
    }

    private static void gather() {
        ChatComponent chat = Minecraft.getInstance().gui.getChat();
        List<GuiMessage> waiting = ObfuscationReflectionHelper.getPrivateValue(ChatComponent.class, chat, "f_93760_");
        if (waiting == null || waiting.isEmpty()) {
            return;
        }
        for (int i = waiting.size() - 1; i >= 0; i--) {
            store(new Line(null, waiting.get(i).content(), null, null, Ranks.Rank.PLAYER, false));
        }
        chat.clearMessages(false);
    }

    public static void receive(ChatPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isBlocked(packet.from())) {
            return;
        }
        gather();
        List<Component> parts = packet.line().getSiblings();
        if (parts.size() < 4) {
            store(new Line(null, packet.line(), packet.channel(), packet.from(), Ranks.Rank.PLAYER, false));
            return;
        }
        Component said = parts.get(parts.size() - 1);
        Component who = parts.get(parts.size() - 3);
        String name = who.getString();
        MutableComponent head = Component.empty();
        parts.subList(1, parts.size() - 3).forEach(head::append);
        head.append(Component.empty().withStyle(Style.EMPTY.withBold(true)).append(who));
        var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(packet.from());
        String real = info == null ? name : info.getProfile().getName();
        head.withStyle(s -> s.withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/msg " + real + " ")).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Click to message " + real))));
        String me = mc.player.getGameProfile().getName();
        boolean named = !packet.from().equals(mc.player.getUUID()) && Pattern.compile("(?<!\\w)" + Pattern.quote(me) + "(?!\\w)", Pattern.CASE_INSENSITIVE).matcher(said.getString()).find();
        if (named) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.2f, 0.4f));
        }
        CardPacket.Card card = CardPacket.KNOWN.get(packet.from());
        Line line = new Line(head, said, packet.channel(), packet.from(), card == null ? Ranks.Rank.PLAYER : card.rank(), named);
        store(line);
        LoggerFactory.getLogger("steelfront").info("[CHAT] {}", line.plain);
        if (mc.options.chatVisibility().get() != ChatVisiblity.FULL) {
            return;
        }
        mc.getNarrator().sayChat(Component.literal(line.plain));
        if (!fits(line, tab)) {
            for (Tab t : Tab.values()) {
                t.unread += t != Tab.SERVER && t.channel == packet.channel() ? 1 : 0;
            }
        }
    }

    private static List<Tab> tabs() {
        return FactionPacket.last.role() >= 0 ? List.of(Tab.values()) : List.of(Tab.SERVER, Tab.GENERAL, Tab.LOCAL);
    }

    public static void open(Tab to) {
        tab = to;
        to.unread = 0;
        scroll = fresh = before = 0;
        Net.toServer(new ChatPacket.Talk(to.channel));
    }

    private static void check() {
        gather();
        if (!tabs().contains(tab)) {
            open(Tab.GENERAL);
        }
    }

    private static List<Row> rows(float width) {
        List<Row> rows = new ArrayList<>();
        Line last = null;
        for (Line line : LINES) {
            if (!fits(line, tab)) {
                continue;
            }
            boolean follow = last != null && line.from != null && line.from.equals(last.from) && line.channel == last.channel && line.born - last.at < 60_000;
            boolean first = true;
            for (FormattedCharSequence text : line.rows(width - INDENT - 8, follow)) {
                rows.add(new Row(line, text, first, follow));
                first = false;
            }
            last = line;
        }
        return rows;
    }

    private static float size(Tab t) {
        return Draw.width(Face.PIXEL, t.title, 6.4f) + 14 + (t.unread > 0 ? Draw.width(Face.PIXEL, count(t), 5) + 8 : 0);
    }

    private static String count(Tab t) {
        return t.unread > 99 ? "99+" : String.valueOf(t.unread);
    }

    private static void strip(GuiGraphics g, float x, float y, float alpha) {
        for (Tab t : tabs()) {
            float w = size(t);
            boolean on = t == tab;
            Draw.vertical(g, x, y, w - 1, HIGH, Draw.fade(on ? 0xFFF03A28 : 0xF02A2B35, alpha), Draw.fade(on ? 0xFFC9241B : 0xF01A1B21, alpha));
            Draw.rect(g, x, y, w - 1, 0.8f, Draw.fade(on ? 0xFFFF7A66 : 0xFF43424F, alpha));
            Draw.text(g, Face.PIXEL, t.title, x + 6.5f, y + HIGH / 2 - Draw.half(Face.PIXEL, 6.4f), 6.4f, Draw.fade(on ? Theme.WHITE : 0xFFC9C8D2, alpha));
            if (t.unread > 0) {
                float cw = Draw.width(Face.PIXEL, count(t), 5) + 5;
                Draw.rect(g, x + w - cw - 5, y + 3.5f, cw, 7, Draw.fade(0xFFFFC43D, alpha));
                Draw.centre(g, Face.PIXEL, count(t), x + w - cw / 2 - 5, y + 7 - Draw.half(Face.PIXEL, 5), 5, Draw.fade(0xFF17150F, alpha));
            }
            x += w;
        }
    }

    private static void row(GuiGraphics g, Row r, float y, float pitch, float alpha) {
        Minecraft mc = Minecraft.getInstance();
        Line line = r.line;
        float mid = y + pitch / 2;
        if (r.first && line.head == null) {
            Integer tint = line.body.getStyle().getColor() == null ? null : line.body.getStyle().getColor().getValue();
            Draw.diamond(g, 8, mid, 1.9f, Draw.fade(tint == null ? 0xFF8E8E96 : 0xFF000000 | tint, alpha));
        } else if (r.first && !r.follow) {
            var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(line.from);
            g.flush();
            g.pose().pushPose();
            g.pose().translate(4, mid - 4, 0);
            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(1, 1, 1, alpha);
            PlayerFaceRenderer.draw(g, info == null ? DefaultPlayerSkin.getDefaultSkin(line.from) : info.getSkinLocation(), 0, 0, 8);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            g.pose().popPose();
            float pad = line.pad(false);
            if (pad > 0) {
                Draw.rect(g, INDENT, mid - 3.8f, pad - 3, 7.6f, Draw.fade(0xFF000000 | line.rank.fill, alpha));
                Draw.centre(g, Face.PIXEL, line.rank.title(), INDENT + (pad - 3) / 2, mid - Draw.half(Face.PIXEL, 5.4f), 5.4f, Draw.fade(line.rank == Ranks.Rank.VIP ? 0xFF17150F : 0xFFFFFFFF, alpha));
            }
        }
        ChatText.draw(g, r.text, INDENT, mid - Draw.half(Face.TEXT, ChatText.SIZE), line.pad(r.follow), line.head == null ? 0xD5D4DE : 0xF1F0F5, alpha);
    }

    private static float pitch() {
        return (float) (10.4 * (1 + Minecraft.getInstance().options.chatLineSpacing().get()));
    }

    private static boolean off(Minecraft mc) {
        return Draw.shader == null || mc.gui.getChat().getScale() <= 0.01 || mc.options.chatVisibility().get() == ChatVisiblity.HIDDEN;
    }

    private static float ink(Minecraft mc) {
        return mc.options.chatOpacity().get().floatValue() * 0.9f + 0.1f;
    }

    public static void hud(GuiGraphics g, float height, float lift, float room, float k) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof ChatScreen || off(mc)) {
            return;
        }
        check();
        ChatComponent chat = mc.gui.getChat();
        float s = (float) chat.getScale();
        float wide = chat.getWidth() / s;
        float pitch = pitch();
        long now = Util.getMillis();
        List<Row> all = rows(wide);
        int most = Math.max(1, (int) (chat.getHeight() / pitch));
        int from = all.size();
        while (from > 0 && all.size() - from < most && now - all.get(from - 1).line.at < STAY) {
            from--;
        }
        List<Row> rows = all.subList(from, all.size());
        if (rows.isEmpty() && tabs().stream().noneMatch(t -> t.unread > 0)) {
            return;
        }
        float bottom = height - Math.max(lift, chat.getWidth() > room ? Math.max(40, 48 * k) : 4 * k);
        float old = Draw.scale;
        g.flush();
        g.pose().pushPose();
        g.pose().translate(0, bottom, 0);
        g.pose().scale(s, s, 1);
        Draw.scale = s;
        float y = -rows.size() * pitch;
        strip(g, 2, y - HIGH - 2, 0.92f);
        for (Row r : rows) {
            float gone = Mth.clamp((STAY - (now - r.line.at)) / 1200f, 0, 1);
            float in = Mth.clamp((now - r.line.born) / 180f, 0, 1);
            float alpha = gone * in;
            float back = alpha * Fit.backdrop();
            Draw.sideways(g, 2, y, wide, pitch, Draw.fade(r.line.named ? 0xC05A4410 : 0xB4131419, back), Draw.fade(r.line.named ? 0x305A4410 : 0x18131419, back));
            if (alpha * ink(mc) > 0.05f) {
                g.pose().pushPose();
                g.pose().translate(-(1 - in) * (1 - in) * 14, 0, 0.5f);
                row(g, r, y, pitch, alpha * ink(mc));
                g.flush();
                g.pose().popPose();
            }
            y += pitch;
        }
        g.flush();
        g.pose().popPose();
        Draw.scale = old;
    }

    private record Box(float s, float x, float y, float w, float h, float pitch, int most) {
        float mx(double mouse) {
            return (float) mouse / s - x;
        }

        float my(double mouse) {
            return (float) mouse / s - y;
        }

        boolean over(double mouseX, double mouseY) {
            return Theme.over(mx(mouseX), my(mouseY), 0, 0, w, h);
        }
    }

    private static Box box(Minecraft mc) {
        ChatComponent chat = mc.gui.getChat();
        float s = (float) chat.getScale();
        float pitch = pitch();
        float low = (mc.getWindow().getGuiScaledHeight() - 20 - Hud.chatLift()) / s;
        int most = Math.max(3, (int) (Math.min(chat.getHeight(), low - HIGH - 14) / pitch));
        float h = most * pitch + 7;
        return new Box(s, 3 / s, low - h, chat.getWidth() / s, h, pitch, most);
    }

    private static int start(List<Row> rows, Box b) {
        if (scroll > 0 && before > 0 && rows.size() > before) {
            scroll += rows.size() - before;
        }
        before = rows.size();
        scroll = Mth.clamp(scroll, 0, Math.max(0, rows.size() - b.most));
        if (scroll == 0) {
            fresh = 0;
        }
        return Math.max(0, rows.size() - b.most - scroll);
    }

    private static Row under(List<Row> rows, Box b, double mouseX, double mouseY) {
        int from = start(rows, b);
        int shown = Math.min(b.most, rows.size());
        float top = b.h - 3.5f - shown * b.pitch;
        int i = Mth.floor((b.my(mouseY) - top) / b.pitch);
        return b.over(mouseX, mouseY) && i >= 0 && i < shown ? rows.get(from + i) : null;
    }

    private static String typed(Minecraft mc) {
        return mc.screen == null ? "" : mc.screen.children().stream().filter(c -> c instanceof EditBox).map(c -> ((EditBox) c).getValue()).findFirst().orElse("");
    }

    private static boolean busy(Minecraft mc, double mouseY) {
        return typed(mc).startsWith("/") && mouseY > mc.getWindow().getGuiScaledHeight() - 14 - 12 * 11;
    }

    public static void back(GuiGraphics g, int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != screen) {
            screen = mc.screen;
            scroll = fresh = before = 0;
        }
        if (off(mc)) {
            return;
        }
        check();
        float w = mc.getWindow().getGuiScaledWidth();
        float low = mc.getWindow().getGuiScaledHeight() - 16;
        Box b = box(mc);
        List<Row> rows = rows(b.w);
        int from = start(rows, b);
        Row over = busy(mc, mouseY) ? null : under(rows, b, mouseX, mouseY);
        float old = Draw.scale;
        float glass = Fit.backdrop();
        g.flush();
        g.pose().pushPose();
        g.pose().scale(b.s, b.s, 1);
        g.pose().translate(b.x, b.y, 0);
        Draw.scale = b.s;
        Draw.vertical(g, 0, 0, b.w, b.h, Draw.fade(0xE822232B, glass), Draw.fade(0xF0121317, glass));
        Draw.glow(g, b.w * 0.2f, 0, b.w * 0.4f, b.h * 0.5f, Draw.fade(0x24F03A28, glass));
        Draw.frame(g, 0, 0, b.w, b.h, 0.8f, 0xFF43424F);
        strip(g, 0, -HIGH, 1);
        int shown = Math.min(b.most, rows.size());
        float y = b.h - 3.5f - shown * b.pitch;
        for (int i = 0; i < shown; i++) {
            Row r = rows.get(from + i);
            boolean hover = over != null && over.line == r.line;
            if (r.line.named || hover) {
                Draw.rect(g, 1, y, b.w - 2, b.pitch, r.line.named ? 0x605A4410 : 0x24FFFFFF);
            }
            row(g, r, y, b.pitch, 1);
            if (hover && r.first) {
                float tw = Draw.width(Face.TEXT, r.line.time, 5.8f);
                Draw.rect(g, b.w - tw - 11, y + 1, tw + 6, b.pitch - 2, 0xF02A2B35);
                Draw.text(g, Face.TEXT, r.line.time, b.w - tw - 8, y + b.pitch / 2 - Draw.half(Face.TEXT, 5.8f), 5.8f, 0xFFC9C8D2);
            }
            y += b.pitch;
        }
        if (rows.isEmpty()) {
            Draw.centre(g, Face.TEXT, "Nothing here yet. Say hello.", b.w / 2, b.h / 2 - 3, 7, Theme.MUTED);
        }
        if (rows.size() > b.most) {
            float bar = Math.max(12, (b.h - 4) * b.most / rows.size());
            Draw.rect(g, b.w - 3, 2 + (b.h - 4 - bar) * from / (rows.size() - b.most), 2, bar, 0xFF6B6A78);
        }
        if (scroll > 0) {
            String text = jump();
            float jw = Draw.width(Face.PIXEL, text, 6) + 14;
            Draw.rect(g, (b.w - jw) / 2, b.h - 15, jw, 11, fresh > 0 ? 0xFFE8262A : 0xFF43424F);
            Draw.centre(g, Face.PIXEL, text, b.w / 2, b.h - 9.5f - Draw.half(Face.PIXEL, 6), 6, Theme.WHITE);
        }
        g.flush();
        g.pose().popPose();
        Draw.scale = 1;
        Draw.vertical(g, 0, low, w, 16, 0xF01F2028, 0xF0121317);
        Draw.rect(g, 0, low, w, 0.8f, 0xFF43424F);
        g.flush();
        Draw.scale = old;
    }

    private static String jump() {
        return fresh > 0 ? fresh + (fresh == 1 ? " new message" : " new messages") : "Back to newest";
    }

    public static void front(GuiGraphics g, int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getInstance();
        if (off(mc)) {
            return;
        }
        float w = mc.getWindow().getGuiScaledWidth();
        float h = mc.getWindow().getGuiScaledHeight();
        float old = Draw.scale;
        Draw.scale = 1;
        String text = typed(mc);
        boolean done = Util.getMillis() - copied < 1400;
        String to = done ? "Copied" : text.startsWith("/") ? "Command" : tab == Tab.SERVER ? "General" : tab.title;
        float tw = Draw.width(Face.PIXEL, to, 6.2f) + 12;
        Draw.rect(g, w - tw - 4, h - 13, tw, 10, done ? 0xFF1E8A4C : text.startsWith("/") ? 0xFF5B5A67 : 0xFFE8262A);
        Draw.centre(g, Face.PIXEL, to, w - 4 - tw / 2, h - 8 - Draw.half(Face.PIXEL, 6.2f), 6.2f, Theme.WHITE);
        if (text.isEmpty()) {
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, "Write a message. Tab completes a name, [item] shows what you hold, right-click copies a line.", 6.4f, w - tw - 24), 11, h - 8 - Draw.half(Face.TEXT, 6.4f), 6.4f, 0xFF8E8E9A);
        } else if (text.length() > 200) {
            Draw.right(g, Face.TEXT, 256 - text.length() + " left", w - tw - 9, h - 8 - Draw.half(Face.TEXT, 6.2f), 6.2f, text.length() > 245 ? Theme.RED : Theme.YELLOW);
        }
        g.flush();
        Draw.scale = old;
        Style style = busy(mc, mouseY) ? null : style(mc, mouseX, mouseY);
        if (style != null && style.getHoverEvent() != null) {
            g.renderComponentHoverEffect(mc.font, style, mouseX, mouseY);
        }
    }

    private static Style style(Minecraft mc, double mouseX, double mouseY) {
        Box b = box(mc);
        Row r = under(rows(b.w), b, mouseX, mouseY);
        return r == null ? null : ChatText.at(r.text, b.mx(mouseX) - INDENT, r.line.pad(r.follow));
    }

    public static boolean click(double mouseX, double mouseY, int button) {
        Minecraft mc = Minecraft.getInstance();
        if (off(mc) || button > 1 || busy(mc, mouseY)) {
            return false;
        }
        Box b = box(mc);
        float x = 0;
        for (Tab t : tabs()) {
            float w = size(t);
            if (button == 0 && Theme.over(b.mx(mouseX), b.my(mouseY), x, -HIGH, w, HIGH)) {
                open(t);
                mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.1f));
                return true;
            }
            x += w;
        }
        float jw = Draw.width(Face.PIXEL, jump(), 6) + 14;
        if (button == 0 && scroll > 0 && Theme.over(b.mx(mouseX), b.my(mouseY), (b.w - jw) / 2, b.h - 15, jw, 11)) {
            scroll = 0;
            return true;
        }
        if (button == 1) {
            Row r = under(rows(b.w), b, mouseX, mouseY);
            if (r != null) {
                mc.keyboardHandler.setClipboard(r.line.plain);
                copied = Util.getMillis();
            }
            return r != null;
        }
        Style style = style(mc, mouseX, mouseY);
        return style != null && mc.screen.handleComponentClicked(style);
    }

    public static boolean wheel(double mouseX, double mouseY, double by) {
        Minecraft mc = Minecraft.getInstance();
        if (off(mc) || busy(mc, mouseY) || !box(mc).over(mouseX, mouseY)) {
            return false;
        }
        scroll = Math.max(0, scroll + (int) Math.signum(by) * (net.minecraft.client.gui.screens.Screen.hasShiftDown() ? 1 : 3));
        return true;
    }

    public static boolean key(int key) {
        Minecraft mc = Minecraft.getInstance();
        if (off(mc) || key != GLFW.GLFW_KEY_PAGE_UP && key != GLFW.GLFW_KEY_PAGE_DOWN) {
            return false;
        }
        int page = box(mc).most - 1;
        scroll = Math.max(0, scroll + (key == GLFW.GLFW_KEY_PAGE_UP ? page : -page));
        return true;
    }

    static String describe() {
        return tab.name().toLowerCase(Locale.ROOT) + " " + LINES.size() + " " + scroll;
    }
}
