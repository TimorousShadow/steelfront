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
        int id;
        String author = "", quote = "", web;
        List<ChatPacket.Mark> marks = List.of();
        int times = 1;
        private static int hue(Channel channel) {
            return switch (channel) {
                case GLOBAL -> 0xC9C8D2;
                case LOCAL -> 0xF2C53D;
                case FACTION -> 0x5BE08E;
                case ALLY -> 0x7DB8F5;
            };
        }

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
            this.web = head == null ? null : dev.timorousshadow.steelfront.net.Emotes.web(body.getString());
        }

        boolean picture() {
            return WebGif.shows(web);
        }

        float pad(boolean follow) {
            return head == null || follow || rank == Ranks.Rank.PLAYER ? 0 : Draw.width(Face.PIXEL, rank.title(), 5.4f) + 9;
        }

        List<FormattedCharSequence> rows(float width, boolean follow) {
            boolean label = tab == Tab.GENERAL && channel != null && channel != Channel.GLOBAL;
            String now = width + " " + follow + " " + times + " " + label + " " + picture();
            if (!now.equals(key)) {
                key = now;
                MutableComponent all = Component.empty();
                if (head != null && !follow) {
                    all.append(Component.literal(Character.toString(ChatText.PAD)));
                    if (label) {
                        String word = channel == Channel.ALLY ? "Allies" : channel == Channel.FACTION ? "Faction" : "Local";
                        all.append(Component.literal(word + "  ").withStyle(s -> s.withBold(true).withColor(hue(channel))));
                    }
                    all.append(head).append("  ");
                }
                if (!picture()) {
                    all.append(body);
                } else if (follow) {
                    all.append("GIF");
                }
                if (times > 1) {
                    all.append(Component.literal("  x" + times).withStyle(s -> s.withColor(0xFFC43D)));
                }
                rows = ChatText.wrap(all, width, pad(follow));
            }
            return rows;
        }
    }

    private enum Part { TEXT, QUOTE, GIF, MARKS }

    private record Row(Line line, FormattedCharSequence text, boolean first, boolean follow, Part part, int slice) {
    }

    private static final int KEEP = 300, STAY = 11000, TALL = 5;
    private static final float HIGH = 14, INDENT = 15, LANE = 9;
    private static final List<Line> LINES = new ArrayList<>();
    private static Tab tab = Tab.GENERAL;
    private static Object screen;
    private static int scroll, fresh, before;
    private static long copied;
    private static Line answering, marking;
    private static boolean picking;

    private Chat() {
    }

    public static void clear() {
        LINES.clear();
        ChatText.SHOWN.clear();
        WebGif.clear();
        answering = marking = null;
        picking = false;
        Bubbles.clear();
        Typing.clear();
        tab = Tab.GENERAL;
        scroll = fresh = before = 0;
        for (Tab t : Tab.values()) {
            t.unread = 0;
        }
    }

    private static boolean fits(Line line, Tab in) {
        return line.channel == null || Minecraft.getInstance().options.chatVisibility().get() == ChatVisiblity.FULL && in != Tab.SERVER && (in == Tab.GENERAL || in.channel == line.channel);
    }

    private static void store(Line line) {
        Line last = LINES.isEmpty() ? null : LINES.get(LINES.size() - 1);
        if (last != null && line.web == null && line.quote.isEmpty() && last.quote.isEmpty() && last.marks.isEmpty() && last.plain.equals(line.plain) && last.channel == line.channel && line.born - last.at < 60_000) {
            last.times++;
            last.id = line.id;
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
        Typing.stop(packet.from());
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
        Pattern mine = Pattern.compile("(?<!\\w)@?" + Pattern.quote(me) + "(?!\\w)", Pattern.CASE_INSENSITIVE);
        boolean called = mine.matcher(said.getString()).find();
        boolean named = !packet.from().equals(mc.player.getUUID()) && (called || packet.author().equals(me));
        if (named && called) {
            said = mark(said, mine, 0xFFC43D);
        }
        String others = mc.getConnection() == null ? "" : mc.getConnection().getOnlinePlayers().stream().map(p -> p.getProfile().getName()).filter(n -> !n.equals(me)).map(Pattern::quote).collect(java.util.stream.Collectors.joining("|"));
        if (!others.isEmpty() && said.getString().indexOf('@') >= 0) {
            said = mark(said, Pattern.compile("(?<!\\w)@(?:" + others + ")(?!\\w)", Pattern.CASE_INSENSITIVE), 0x6FB1FF);
        }
        if (mc.options.chatVisibility().get() == ChatVisiblity.FULL) {
            Bubbles.say(packet.from(), said, packet.channel());
        }
        if (named) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.2f, 0.4f));
        }
        CardPacket.Card card = CardPacket.KNOWN.get(packet.from());
        Line line = new Line(head, said, packet.channel(), packet.from(), card == null ? Ranks.Rank.PLAYER : card.rank(), named);
        line.id = packet.id();
        line.author = packet.author();
        line.quote = packet.quote();
        store(line);
        LoggerFactory.getLogger("steelfront").info("[CHAT] {}", dev.timorousshadow.steelfront.net.Emotes.words(line.plain));
        if (mc.options.chatVisibility().get() != ChatVisiblity.FULL) {
            return;
        }
        mc.getNarrator().sayChat(Component.literal(dev.timorousshadow.steelfront.net.Emotes.words(line.plain)));
        if (!fits(line, tab)) {
            for (Tab t : Tab.values()) {
                t.unread += t != Tab.SERVER && t.channel == packet.channel() ? 1 : 0;
            }
        }
    }

    public static void marks(ChatPacket.Marks packet) {
        for (int i = LINES.size() - 1; i >= 0; i--) {
            if (LINES.get(i).id == packet.id() && packet.id() != 0) {
                LINES.get(i).marks = packet.all();
                LINES.get(i).at = Util.getMillis();
                return;
            }
        }
    }

    private static Component mark(Component said, Pattern name, int colour) {
        MutableComponent out = Component.empty();
        said.visit((style, text) -> {
            var m = name.matcher(text);
            int from = 0;
            while (m.find()) {
                out.append(Component.literal(text.substring(from, m.start())).withStyle(style));
                out.append(Component.literal(m.group()).withStyle(style.withColor(colour).withBold(true)));
                from = m.end();
            }
            out.append(Component.literal(text.substring(from)).withStyle(style));
            return java.util.Optional.empty();
        }, Style.EMPTY);
        return out;
    }

    private static final String[] ACTS = {"React", "Reply", "Copy"};

    private static float act(Box b, Line line, int i) {
        return b.w - 5 - Draw.width(Face.TEXT, line.time, 5.8f) - (ACTS.length - i) * 27;
    }

    private static int act(Box b, Row r, double mouseX) {
        for (int i = 0; r != null && r.first && r.line.from != null && i < ACTS.length; i++) {
            if (b.mx(mouseX) >= act(b, r.line, i) && b.mx(mouseX) < act(b, r.line, i) + 25) {
                return i;
            }
        }
        return -1;
    }

    private static void answer(Line line) {
        answering = line;
        Net.toServer(new ChatPacket.Answer(line == null ? 0 : line.id));
    }

    private static EditBox input(Minecraft mc) {
        return mc.screen == null ? null : (EditBox) mc.screen.children().stream().filter(c -> c instanceof EditBox).findFirst().orElse(null);
    }

    private static final int WIDE = 8, DEEP = 5;
    private static final java.util.regex.Pattern HUNT = java.util.regex.Pattern.compile(":([a-z0-9_]{1,40})$");
    private static List<Integer> found = List.of();
    private static String sought;
    private static int slid;

    private static String hunt(Minecraft mc) {
        EditBox box = marking != null ? null : input(mc);
        var m = HUNT.matcher(box == null ? "" : box.getValue());
        return m.find() ? m.group(1) : "";
    }

    private static List<Integer> found(Minecraft mc) {
        String now = hunt(mc);
        if (!now.equals(sought)) {
            sought = now;
            slid = 0;
            found = dev.timorousshadow.steelfront.net.Emotes.find(now);
        }
        return found;
    }

    private static final Pattern CALL = Pattern.compile("(?:^|\\s)@(\\w{0,16})$");
    private static int chosen;
    private static String called = "";

    private static List<net.minecraft.client.multiplayer.PlayerInfo> names(Minecraft mc) {
        EditBox box = input(mc);
        if (box == null || mc.getConnection() == null || box.getValue().startsWith("/")) {
            return List.of();
        }
        var m = CALL.matcher(box.getValue().substring(0, box.getCursorPosition()));
        if (!m.find()) {
            return List.of();
        }
        String part = m.group(1).toLowerCase(Locale.ROOT);
        if (!part.equals(called)) {
            called = part;
            chosen = 0;
        }
        java.util.function.Function<net.minecraft.client.multiplayer.PlayerInfo, String> name = p -> p.getProfile().getName().toLowerCase(Locale.ROOT);
        return mc.getConnection().getOnlinePlayers().stream().filter(p -> !p.getProfile().getId().equals(mc.player.getUUID()) && name.apply(p).contains(part) && !name.apply(p).equals(part))
            .sorted(java.util.Comparator.comparing((net.minecraft.client.multiplayer.PlayerInfo p) -> !name.apply(p).startsWith(part)).thenComparing(name)).limit(6).toList();
    }

    private static void mention(Minecraft mc, int i) {
        EditBox box = input(mc);
        String all = box.getValue();
        String before = all.substring(0, box.getCursorPosition());
        String head = before.substring(0, before.lastIndexOf('@') + 1) + names(mc).get(i).getProfile().getName() + " ";
        box.setValue(head + all.substring(before.length()));
        box.moveCursorTo(Math.min(head.length(), box.getValue().length()));
    }

    private static int named(Minecraft mc, double mouseX, double mouseY) {
        int n = names(mc).size();
        double y = mouseY - (mc.getWindow().getGuiScaledHeight() - 19 - n * 13);
        return n == 0 || mouseX < 4 || mouseX > 154 || y < 0 || y >= n * 13 ? -1 : (int) (y / 13);
    }

    private static void callers(Minecraft mc, GuiGraphics g, double mouseX, double mouseY) {
        var all = names(mc);
        if (all.isEmpty()) {
            return;
        }
        chosen = Mth.clamp(chosen, 0, all.size() - 1);
        int over = named(mc, mouseX, mouseY);
        float top = mc.getWindow().getGuiScaledHeight() - 19 - all.size() * 13;
        g.flush();
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        Draw.rect(g, 3, top - 1, 152, all.size() * 13 + 2, 0xFF5B5A67);
        for (int i = 0; i < all.size(); i++) {
            float y = top + i * 13;
            var id = all.get(i).getProfile().getId();
            CardPacket.Card card = CardPacket.KNOWN.get(id);
            Draw.rect(g, 4, y, 150, 13, i == over || over < 0 && i == chosen ? 0xFF3D3C4B : 0xFF23232D);
            g.flush();
            net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g, all.get(i).getSkinLocation(), 7, (int) y + 2, 9);
            boolean away = card != null && card.away();
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, all.get(i).getProfile().getName(), 7, 84), 20, y + 6.5f - Draw.half(Face.TEXT, 7), 7, away ? Theme.MUTED : Theme.WHITE);
            Draw.right(g, Face.PIXEL, away ? "AFK" : card == null ? "" : card.tag(), 150, y + 6.5f - Draw.half(Face.PIXEL, 6), 6, away || card == null ? Theme.MUTED : 0xFF000000 | card.colour());
        }
        g.flush();
        g.pose().popPose();
    }

    private static int last(Minecraft mc) {
        return Math.max(0, (found(mc).size() + WIDE - 1) / WIDE - DEEP);
    }

    private static boolean slide(double mouseX, double mouseY, double by) {
        Minecraft mc = Minecraft.getInstance();
        float[] p = panel(mc);
        if (!picking || off(mc) || !Theme.over((float) mouseX, (float) mouseY, p[0], p[1], p[2], p[3])) {
            return false;
        }
        slid = Mth.clamp(slid - (int) Math.signum(by) * 2, 0, last(mc));
        return true;
    }

    private static float[] panel(Minecraft mc) {
        float h = 19 + DEEP * 20 + (marking != null ? 0 : 11);
        return new float[]{mc.getWindow().getGuiScaledWidth() - 180, mc.getWindow().getGuiScaledHeight() - 20 - h, 176, h};
    }

    private static int at(Minecraft mc, double mouseX, double mouseY) {
        float[] p = panel(mc);
        int cx = Mth.floor((mouseX - p[0] - 6) / 20);
        int cy = Mth.floor((mouseY - p[1] - 15) / 20);
        int n = (slid + cy) * WIDE + cx;
        return cx < 0 || cy < 0 || cx >= WIDE || cy >= DEEP || n >= found(mc).size() ? -1 : found(mc).get(n);
    }

    private static void picker(Minecraft mc, GuiGraphics g, double mouseX, double mouseY) {
        float[] p = panel(mc);
        Draw.vertical(g, p[0], p[1], p[2], p[3], 0xFF22232B, 0xFF121317);
        Draw.frame(g, p[0], p[1], p[2], p[3], 0.8f, 0xFF43424F);
        List<Integer> all = found(mc);
        int on = at(mc, mouseX, mouseY);
        for (int i = 0; i < WIDE * DEEP && slid * WIDE + i < all.size(); i++) {
            int e = all.get(slid * WIDE + i);
            float x = p[0] + 6 + i % WIDE * 20;
            float y = p[1] + 15 + i / WIDE * 20;
            if (e == on) {
                Draw.rect(g, x, y, 20, 20, 0xFF43424F);
                g.flush();
            }
            ChatText.emote(g, e, x + 2, y + 2, 16, 1);
        }
        int last = last(mc);
        if (last > 0) {
            float bar = Math.max(8, 100f * DEEP / (last + DEEP));
            Draw.rect(g, p[0] + 169, p[1] + 15, 2, 100, 0xFF17171B);
            Draw.rect(g, p[0] + 169, p[1] + 15 + (100 - bar) * slid / last, 2, bar, 0xFF75768A);
        }
        String title = on >= 0 ? ":" + dev.timorousshadow.steelfront.net.Emotes.ALL.get(on) + ":" : marking != null ? "Pick a reaction" : all.isEmpty() ? "No emoji found" : "Emojis";
        Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, title, 6.4f, on < 0 && marking == null ? 60 : 162), p[0] + 7, p[1] + 5, 6.4f, Theme.WHITE);
        if (marking == null) {
            if (on < 0) {
                Draw.right(g, Face.TEXT, "Type :name to search", p[0] + 169, p[1] + 5, 5.8f, 0xFF9A99A6);
            }
            Draw.centre(g, Face.TEXT, "Paste a link to a GIF, picture or video", p[0] + p[2] / 2, p[1] + 119, 5.8f, 0xFF9A99A6);
        }
    }

    private static boolean pick(Minecraft mc, double mouseX, double mouseY) {
        float[] p = panel(mc);
        if (!Theme.over((float) mouseX, (float) mouseY, p[0], p[1], p[2], p[3])) {
            return false;
        }
        int e = at(mc, mouseX, mouseY);
        EditBox box = input(mc);
        if (e >= 0 && marking != null) {
            Net.toServer(new ChatPacket.React(marking.id, e));
            marking = null;
            picking = false;
        } else if (e >= 0 && box != null) {
            String hunt = hunt(mc);
            String had = box.getValue();
            String name = ":" + dev.timorousshadow.steelfront.net.Emotes.ALL.get(e) + ": ";
            if (had.length() + name.length() <= 256) {
                box.setValue(hunt.isEmpty() ? had + name : had.substring(0, had.length() - hunt.length() - 1) + name);
            }
        }
        return true;
    }

    private static float[] pill(Minecraft mc) {
        String text = "Replying to " + name(answering) + "   x";
        float w = Draw.width(Face.PIXEL, text, 6) + 14;
        float low = picking ? panel(mc)[1] : mc.getWindow().getGuiScaledHeight() - 18;
        return new float[]{mc.getWindow().getGuiScaledWidth() - w - 4, low - 15, w, 13};
    }

    private static String name(Line line) {
        var mc = Minecraft.getInstance();
        var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(line.from);
        return info != null ? info.getProfile().getName() : line.plain.contains(":") ? line.plain.substring(0, line.plain.indexOf(':')).replaceAll("^\\[[^\\]]*\\] ?", "") : "a message";
    }

    private static float smile(Minecraft mc) {
        return mc.getWindow().getGuiScaledWidth() - 4 - channel(mc) - 16;
    }

    private static float channel(Minecraft mc) {
        String text = typed(mc);
        return Draw.width(Face.PIXEL, Util.getMillis() - copied < 1400 ? "Copied" : text.startsWith("/") ? "Command" : tab == Tab.SERVER ? "General" : tab.title, 6.2f) + 12;
    }

    private static int badge(Line line, float x) {
        float at = INDENT;
        for (int i = 0; i < line.marks.size(); i++) {
            float w = 14 + Draw.width(Face.PIXEL, String.valueOf(line.marks.get(i).count()), 5.6f);
            if (x >= at && x < at + w) {
                return i;
            }
            at += w + 2;
        }
        return -1;
    }

    private static void reply(Minecraft mc, UUID who) {
        var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(who);
        if (info != null && mc.screen != null) {
            mc.screen.children().stream().filter(c -> c instanceof EditBox).map(c -> (EditBox) c).findFirst().ifPresent(box -> {
                String at = "@" + info.getProfile().getName() + " ";
                box.setValue(at + (box.getValue().startsWith("/") ? "" : box.getValue()));
                box.moveCursorToEnd();
            });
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
            boolean follow = last != null && line.quote.isEmpty() && line.author.isEmpty() && line.from != null && line.from.equals(last.from) && line.channel == last.channel && line.born - last.at < 60_000;
            boolean first = true;
            if (!line.author.isEmpty()) {
                rows.add(new Row(line, FormattedCharSequence.EMPTY, false, false, Part.QUOTE, 0));
            }
            for (FormattedCharSequence text : line.rows(width - INDENT - 27, follow)) {
                rows.add(new Row(line, text, first, follow, Part.TEXT, 0));
                first = false;
            }
            for (int i = 0; line.picture() && i < TALL; i++) {
                rows.add(new Row(line, FormattedCharSequence.EMPTY, false, follow, Part.GIF, i));
            }
            if (!line.marks.isEmpty()) {
                rows.add(new Row(line, FormattedCharSequence.EMPTY, false, follow, Part.MARKS, 0));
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
        if (r.part == Part.QUOTE) {
            Draw.rect(g, 7.6f, mid - 0.4f, 0.8f, pitch / 2, Draw.fade(0xFF8E8E96, alpha));
            Draw.rect(g, 7.6f, mid - 0.4f, 5.4f, 0.8f, Draw.fade(0xFF8E8E96, alpha));
            Draw.text(g, Face.BOLD, line.author, INDENT, mid - Draw.half(Face.BOLD, 5.8f), 5.8f, Draw.fade(0xFFC9C8D2, alpha));
            float nw = Draw.width(Face.BOLD, line.author, 5.8f) + 4;
            List<FormattedCharSequence> said = ChatText.wrap(Component.literal(dev.timorousshadow.steelfront.net.Emotes.signs(line.quote)), Minecraft.getInstance().gui.getChat().getWidth() / (float) Minecraft.getInstance().gui.getChat().getScale() - INDENT - nw - 34, 0);
            if (!said.isEmpty()) {
                ChatText.draw(g, said.get(0), INDENT + nw, mid - Draw.half(Face.TEXT, ChatText.SIZE), 0, 0x9A99A6, alpha);
            }
            return;
        }
        if (r.part == Part.GIF) {
            WebGif.draw(g, line.web, INDENT, y, WebGif.wide(line.web, TALL * pitch), pitch, r.slice / (float) TALL, 1f / TALL, alpha);
            return;
        }
        if (r.part == Part.MARKS) {
            float at = INDENT;
            for (ChatPacket.Mark m : line.marks) {
                String n = String.valueOf(m.count());
                float w = 14 + Draw.width(Face.PIXEL, n, 5.6f);
                Draw.round(g, at, y + 0.5f, w, pitch - 1, 2.4f, Draw.fade(m.mine() ? 0xFF2F5FA8 : 0xFF33343F, alpha));
                g.flush();
                ChatText.emote(g, m.emote(), at + 1.6f, mid - 4, 8, alpha);
                Draw.text(g, Face.PIXEL, n, at + 11, mid - Draw.half(Face.PIXEL, 5.6f), 5.6f, Draw.fade(Theme.WHITE, alpha));
                at += w + 2;
            }
            return;
        }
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
        picking = false;
        marking = null;
        if (answering != null) {
            answer(null);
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
        String writers = Typing.line(tab == Tab.GENERAL || tab == Tab.SERVER ? null : tab.channel);
        if (rows.isEmpty() && writers.isEmpty() && tabs().stream().noneMatch(t -> t.unread > 0)) {
            return;
        }
        float bottom = (writers.isEmpty() ? 0 : -LANE * s) + height - Math.max(lift, chat.getWidth() > room ? Math.max(40, 48 * k) : 4 * k);
        float old = Draw.scale;
        g.flush();
        g.pose().pushPose();
        g.pose().translate(0, bottom, 0);
        g.pose().scale(s, s, 1);
        Draw.scale = s;
        float y = -rows.size() * pitch;
        if (!rows.isEmpty() || tabs().stream().anyMatch(t -> t.unread > 0)) {
            strip(g, 2, y - HIGH - 2, 0.92f);
        }
        if (!writers.isEmpty()) {
            float back = Fit.backdrop();
            Draw.sideways(g, 2, 0, Draw.width(Face.TEXT, writers, 6.2f) + 34, LANE, Draw.fade(0xB4131419, back), Draw.fade(0x18131419, back));
            typing(g, 8, LANE / 2, ink(mc));
        }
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
        int most = Math.max(3, (int) (Math.min(chat.getHeight(), low - HIGH - 14 - LANE) / pitch));
        float h = most * pitch + 7 + LANE;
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
        float top = b.h - 3.5f - LANE - shown * b.pitch;
        int i = Mth.floor((b.my(mouseY) - top) / b.pitch);
        return b.over(mouseX, mouseY) && i >= 0 && i < shown ? rows.get(from + i) : null;
    }

    private static void typing(GuiGraphics g, float x, float y, float alpha) {
        String text = Typing.line(tab == Tab.GENERAL || tab == Tab.SERVER ? null : tab.channel);
        if (text.isEmpty()) {
            return;
        }
        for (int i = 0; i < 3; i++) {
            Draw.rect(g, x + i * 3.4f, y - 0.9f - Typing.dot(i) * 1.6f, 1.8f, 1.8f, Draw.fade(0xFFC9C8D2, alpha));
        }
        Draw.text(g, Face.TEXT, text, x + 13, y - Draw.half(Face.TEXT, 6.2f), 6.2f, Draw.fade(0xFFC9C8D2, alpha));
    }

    static String typed(Minecraft mc) {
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
        float y = b.h - 3.5f - LANE - shown * b.pitch;
        for (int i = 0; i < shown; i++) {
            Row r = rows.get(from + i);
            boolean hover = over != null && over.line == r.line;
            if (r.line.head != null) {
                float gap = r.first && !r.follow ? 1 : 0;
                Draw.rect(g, 3, y + gap, b.w - 8, b.pitch - gap, 0x12FFFFFF);
            }
            if (r.line.named || hover) {
                Draw.rect(g, 1, y, b.w - 2, b.pitch, r.line.named ? 0x605A4410 : 0x24FFFFFF);
            }
            row(g, r, y, b.pitch, 1);
            if (r.first && (hover || !r.follow)) {
                Draw.right(g, Face.TEXT, r.line.time, b.w - 7, y + b.pitch / 2 - Draw.half(Face.TEXT, 5.8f), 5.8f, hover ? 0xFFF1F0F5 : 0xFF777683);
            }
            if (r == over && r.first && r.line.from != null) {
                int at = act(b, r, mouseX);
                for (int j = 0; j < ACTS.length; j++) {
                    float ax = act(b, r.line, j);
                    Draw.round(g, ax, y + 0.8f, 25, b.pitch - 1.6f, 2, at == j ? 0xFFE8262A : 0xFF43424F);
                    Draw.centre(g, Face.PIXEL, ACTS[j], ax + 12.5f, y + b.pitch / 2 - Draw.half(Face.PIXEL, 5.4f), 5.4f, Theme.WHITE);
                }
            }
            y += b.pitch;
        }
        typing(g, 8, b.h - 2 - LANE / 2, 1);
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
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, "Write a message. Type @ to mention someone, [item] shows what you hold, **bold** and *italic* work too.", 6.4f, w - tw - 44), 11, h - 8 - Draw.half(Face.TEXT, 6.4f), 6.4f, 0xFF8E8E9A);
        } else if (text.length() > 200) {
            Draw.right(g, Face.TEXT, 256 - text.length() + " left", w - tw - 27, h - 8 - Draw.half(Face.TEXT, 6.2f), 6.2f, text.length() > 245 ? Theme.RED : Theme.YELLOW);
        }
        float sx = smile(mc);
        Draw.rect(g, sx, h - 14, 14, 12, picking ? 0xFFE8262A : Theme.over(mouseX, mouseY, sx, h - 14, 14, 12) ? 0xFF5B5A67 : 0xFF33343F);
        g.flush();
        ChatText.emote(g, 0, sx + 2.2f, h - 12.8f, 9.6f, 1);
        if (picking) {
            picker(mc, g, mouseX, mouseY);
        }
        callers(mc, g, mouseX, mouseY);
        if (answering != null) {
            float[] p = pill(mc);
            Draw.rect(g, p[0], p[1], p[2], p[3], 0xFF2F5FA8);
            Draw.centre(g, Face.PIXEL, "Replying to " + name(answering) + "   x", p[0] + p[2] / 2, p[1] + p[3] / 2 - Draw.half(Face.PIXEL, 6), 6, Theme.WHITE);
        }
        g.flush();
        Draw.scale = old;
        Style style = busy(mc, mouseY) || picking ? null : style(mc, mouseX, mouseY);
        if (style != null && style.getHoverEvent() != null) {
            g.renderComponentHoverEffect(mc.font, style, mouseX, mouseY);
        }
    }

    private static Style style(Minecraft mc, double mouseX, double mouseY) {
        Box b = box(mc);
        Row r = under(rows(b.w), b, mouseX, mouseY);
        return r == null || r.part != Part.TEXT ? null : ChatText.at(r.text, b.mx(mouseX) - INDENT, r.line.pad(r.follow));
    }

    public static boolean click(double mouseX, double mouseY, int button) {
        Minecraft mc = Minecraft.getInstance();
        if (off(mc) || button > 1 || busy(mc, mouseY)) {
            return false;
        }
        if (button == 0 && named(mc, mouseX, mouseY) >= 0) {
            mention(mc, named(mc, mouseX, mouseY));
            return true;
        }
        if (button == 0 && picking && pick(mc, mouseX, mouseY)) {
            return true;
        }
        if (button == 0 && Theme.over((float) mouseX, (float) mouseY, smile(mc), mc.getWindow().getGuiScaledHeight() - 14, 14, 12)) {
            picking = !picking;
            marking = null;
            return true;
        }
        if (button == 0 && answering != null) {
            float[] p = pill(mc);
            if (Theme.over((float) mouseX, (float) mouseY, p[0], p[1], p[2], p[3])) {
                answer(null);
                return true;
            }
        }
        Box b = box(mc);
        Row hit = under(rows(b.w), b, mouseX, mouseY);
        if (button == 0 && hit != null && hit.part == Part.MARKS) {
            int i = badge(hit.line, b.mx(mouseX));
            if (i >= 0) {
                Net.toServer(new ChatPacket.React(hit.line.id, hit.line.marks.get(i).emote()));
            }
            return true;
        }
        if (button == 0 && hit != null && hit.part == Part.GIF && act(b, hit, mouseX) < 0 && WebGif.ready(hit.line.web)
            && b.mx(mouseX) >= INDENT && b.mx(mouseX) <= INDENT + WebGif.wide(hit.line.web, TALL * b.pitch)) {
            mc.setScreen(new PictureScreen(mc.screen, hit.line.web));
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.1f));
            return true;
        }
        Style touched = button == 0 ? style(mc, mouseX, mouseY) : null;
        if (touched != null && touched.getInsertion() != null && touched.getInsertion().startsWith("sf:")) {
            if (ChatText.secret(touched)) {
                ChatText.SHOWN.add(touched.getInsertion());
            }
            return true;
        }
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
        int act = button == 0 ? act(b, under(rows(b.w), b, mouseX, mouseY), mouseX) : -1;
        if (act >= 0) {
            Line line = under(rows(b.w), b, mouseX, mouseY).line;
            if (act == 0) {
                marking = line.id == 0 ? null : line;
                picking = marking != null;
            } else if (act == 1 && line.id != 0) {
                answer(line);
            } else if (act == 1) {
                reply(mc, line.from);
            } else {
                mc.keyboardHandler.setClipboard(dev.timorousshadow.steelfront.net.Emotes.words(line.plain));
                copied = Util.getMillis();
            }
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.1f));
            return true;
        }
        if (button == 1) {
            Row r = under(rows(b.w), b, mouseX, mouseY);
            if (r != null) {
                mc.keyboardHandler.setClipboard(dev.timorousshadow.steelfront.net.Emotes.words(r.line.plain));
                copied = Util.getMillis();
            }
            return r != null;
        }
        Style style = style(mc, mouseX, mouseY);
        return style != null && mc.screen.handleComponentClicked(style);
    }

    public static boolean wheel(double mouseX, double mouseY, double by) {
        if (slide(mouseX, mouseY, by)) {
            return true;
        }
        Minecraft mc = Minecraft.getInstance();
        if (off(mc) || busy(mc, mouseY) || !box(mc).over(mouseX, mouseY)) {
            return false;
        }
        scroll = Math.max(0, scroll + (int) Math.signum(by) * (net.minecraft.client.gui.screens.Screen.hasShiftDown() ? 1 : 3));
        return true;
    }

    public static boolean key(int key) {
        Minecraft mc = Minecraft.getInstance();
        int many = off(mc) ? 0 : names(mc).size();
        if (many > 0 && (key == GLFW.GLFW_KEY_TAB || key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_DOWN)) {
            if (key == GLFW.GLFW_KEY_TAB) {
                mention(mc, Mth.clamp(chosen, 0, many - 1));
            } else {
                chosen = Math.floorMod(chosen + (key == GLFW.GLFW_KEY_UP ? -1 : 1), many);
            }
            return true;
        }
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
