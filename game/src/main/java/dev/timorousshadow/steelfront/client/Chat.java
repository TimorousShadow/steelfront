package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Fit;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.faction.FactionEvents.Channel;
import dev.timorousshadow.steelfront.net.ChatPacket;
import dev.timorousshadow.steelfront.net.FactionPacket;
import dev.timorousshadow.steelfront.net.Net;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.util.Mth;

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

    private record Line(Component text, Channel channel, long at, boolean named) {
    }

    private static final int KEEP = 300;
    private static final float HIGH = 14;
    private static final List<Line> LINES = new ArrayList<>();
    private static Tab tab = Tab.GENERAL;

    private Chat() {
    }

    public static void clear() {
        LINES.clear();
        tab = Tab.GENERAL;
        for (Tab t : Tab.values()) {
            t.unread = 0;
        }
    }

    private static boolean fits(Line line, Tab in) {
        return line.channel == null || Minecraft.getInstance().options.chatVisibility().get() == ChatVisiblity.FULL && in != Tab.SERVER && in.channel == line.channel;
    }

    private static void store(Line line) {
        LINES.add(line);
        if (LINES.size() > KEEP) {
            LINES.remove(0);
        }
    }

    public static void system(Component text) {
        store(new Line(text, null, Util.getMillis(), false));
    }

    public static void receive(ChatPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isBlocked(packet.from())) {
            return;
        }
        String me = mc.player.getGameProfile().getName();
        String said = packet.line().getString();
        boolean named = !packet.from().equals(mc.player.getUUID()) && java.util.regex.Pattern.compile("\\b" + java.util.regex.Pattern.quote(me) + "\\b", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(said.substring(said.indexOf(": ") + 1)).find();
        if (named) {
            mc.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP, 1.2f, 0.4f));
        }
        Line line = new Line(packet.line(), packet.channel(), Util.getMillis(), named);
        store(line);
        if (mc.options.chatVisibility().get() != ChatVisiblity.FULL) {
            return;
        }
        mc.getNarrator().sayChat(packet.line());
        if (fits(line, tab)) {
            mc.gui.getChat().addMessage(packet.line());
        } else {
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
        Net.toServer(new ChatPacket.Talk(to.channel));
        ChatComponent chat = Minecraft.getInstance().gui.getChat();
        chat.clearMessages(false);
        LINES.stream().filter(l -> fits(l, to)).forEach(l -> chat.addMessage(l.text));
    }

    private static float size(Tab t) {
        return Draw.width(Face.PIXEL, t.title, 6.6f) + 12 + (t.unread > 0 ? Draw.width(Face.PIXEL, count(t), 5) + 8 : 0);
    }

    private static String count(Tab t) {
        return t.unread > 99 ? "+99" : String.valueOf(t.unread);
    }

    private static void strip(GuiGraphics g, float x, float y) {
        for (Tab t : tabs()) {
            float w = size(t);
            boolean on = t == tab;
            Draw.vertical(g, x, y, w, HIGH, on ? 0xFFF23A36 : 0xF0232430, on ? 0xFFDA1E24 : 0xF015161B);
            Draw.rect(g, x, y + HIGH - 1.2f, w, 1.2f, on ? 0xFFB3161C : 0xF0101115);
            Draw.text(g, Face.PIXEL, t.title, x + 6, y + (HIGH - 1.2f) / 2 - Draw.half(Face.PIXEL, 6.6f), 6.6f, Theme.WHITE);
            if (t.unread > 0) {
                float cw = Draw.width(Face.PIXEL, count(t), 5) + 5;
                Draw.rect(g, x + w - cw - 4, y + 3.2f, cw, 7, 0xFFE8262A);
                Draw.text(g, Face.PIXEL, count(t), x + w - cw - 1.5f, y + 6.7f - Draw.half(Face.PIXEL, 5), 5, Theme.WHITE);
            }
            x += w;
        }
    }

    private static void check() {
        if (!tabs().contains(tab)) {
            open(Tab.GENERAL);
        }
    }

    private static List<FormattedCharSequence> wrap(Component text, ChatComponent chat) {
        return ComponentRenderUtils.wrapComponents(text, Mth.floor(chat.getWidth() / chat.getScale()), Minecraft.getInstance().font);
    }

    private static float unit(ChatComponent chat) {
        return Fit.base() * (float) chat.getScale();
    }

    private static float pitch(Minecraft mc, ChatComponent chat) {
        return (float) (9 * (mc.options.chatLineSpacing().get() + 1) * chat.getScale());
    }

    public static void hud(GuiGraphics g, float height, float lift, float room, float k) {
        Minecraft mc = Minecraft.getInstance();
        ChatComponent chat = mc.gui.getChat();
        float scale = (float) chat.getScale();
        if (mc.screen instanceof ChatScreen || mc.options.chatVisibility().get() == ChatVisiblity.HIDDEN || scale <= 0.01f) {
            return;
        }
        check();
        int most = chat.getLinesPerPage();
        List<FormattedCharSequence> rows = new ArrayList<>();
        List<Line> from = new ArrayList<>();
        for (int i = LINES.size() - 1; i >= 0 && rows.size() < most; i--) {
            Line line = LINES.get(i);
            if (Util.getMillis() - line.at > 11000) {
                break;
            }
            if (!fits(line, tab)) {
                continue;
            }
            List<FormattedCharSequence> split = wrap(line.text, chat);
            for (int j = split.size() - 1; j >= 0 && rows.size() < most; j--) {
                rows.add(0, split.get(j));
                from.add(0, line);
            }
        }
        if (rows.isEmpty() && tabs().stream().noneMatch(t -> t.unread > 0)) {
            return;
        }
        float unit = unit(chat);
        float pitch = pitch(mc, chat);
        float wide = chat.getWidth() + 8 * scale;
        float bottom = height - Math.max(lift, wide > room ? Math.max(40, 48 * k) : 4 * k);
        float y = bottom - rows.size() * pitch;
        bar(g, y - (HIGH + 2) * unit, unit);
        float text = mc.options.chatOpacity().get().floatValue() * 0.9f + 0.1f;
        for (int i = 0; i < rows.size(); i++) {
            float alpha = Mth.clamp((11000 - (Util.getMillis() - from.get(i).at)) / 1200f, 0, 1);
            float back = alpha * Fit.backdrop();
            boolean named = from.get(i).named;
            float ry = y + i * pitch;
            Draw.sideways(g, 0, ry, wide, pitch, Draw.fade(named ? 0xB05A4410 : 0xA8101115, back), Draw.fade(named ? 0x205A4410 : 0x30101115, back));
            if (alpha * text < 0.05f) {
                continue;
            }
            g.flush();
            g.pose().pushPose();
            g.pose().translate(4 * scale, ry + (pitch - 8 * scale) / 2, 0.5f);
            g.pose().scale(scale, scale, 1);
            g.drawString(mc.font, rows.get(i), 0, 0, (int) (alpha * text * 255) << 24 | 0xFFFFFF, true);
            g.pose().popPose();
        }
        g.flush();
    }

    private static void bar(GuiGraphics g, float y, float unit) {
        float before = Draw.scale;
        g.flush();
        g.pose().pushPose();
        g.pose().translate(0, y, 0);
        g.pose().scale(unit, unit, 1);
        Draw.scale = unit;
        strip(g, 0, 0);
        g.flush();
        g.pose().popPose();
        Draw.scale = before;
    }

    private static float top(Minecraft mc, ChatComponent chat) {
        int most = chat.getLinesPerPage();
        int total = 0;
        for (int i = LINES.size() - 1; i >= 0 && total < most; i--) {
            total += fits(LINES.get(i), tab) ? wrap(LINES.get(i).text, chat).size() : 0;
        }
        return Mth.floor((mc.getWindow().getGuiScaledHeight() - 40) / chat.getScale()) * (float) chat.getScale() - Math.round(Hud.chatLift() * chat.getScale()) / (float) chat.getScale() - Math.min(total, most) * pitch(mc, chat) - (HIGH + 2) * unit(chat);
    }

    private static boolean off(Minecraft mc) {
        return Draw.shader == null || mc.gui.getChat().getScale() <= 0.01 || mc.options.chatVisibility().get() == ChatVisiblity.HIDDEN;
    }

    public static void screen(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (off(mc)) {
            return;
        }
        check();
        bar(g, top(mc, mc.gui.getChat()), unit(mc.gui.getChat()));
    }

    public static void back(GuiGraphics g, boolean input) {
        Minecraft mc = Minecraft.getInstance();
        if (off(mc)) {
            return;
        }
        check();
        ChatComponent chat = mc.gui.getChat();
        float w = mc.getWindow().getGuiScaledWidth();
        float h = mc.getWindow().getGuiScaledHeight();
        float low = h - 16;
        float before = Draw.scale;
        g.flush();
        Draw.scale = 1;
        if (!input) {
            float y = top(mc, chat) + HIGH * unit(chat);
            Draw.sideways(g, 0, y, Math.min(w, chat.getWidth() * 1.25f), low - y, Draw.fade(0xD0131419, Fit.backdrop()), 0x00131419);
        } else {
            Draw.vertical(g, 0, low, w, 16, 0xF01F2028, 0xF0121317);
            Draw.rect(g, 0, low, w, 0.8f, 0xFF43424F);
            String to = "Talking in " + tab.channel.name().toLowerCase(java.util.Locale.ROOT).replace("ally", "allies").replace("global", "general");
            float tw = Draw.width(Face.PIXEL, to, 6.2f) + 12;
            Draw.rect(g, w - tw - 3, low + 3, tw, 10, 0xFFE8262A);
            Draw.centre(g, Face.PIXEL, to, w - 3 - tw / 2, low + 8 - Draw.half(Face.PIXEL, 6.2f), 6.2f, Theme.WHITE);
        }
        g.flush();
        Draw.scale = before;
    }

    public static boolean click(double mouseX, double mouseY) {
        Minecraft mc = Minecraft.getInstance();
        if (off(mc)) {
            return false;
        }
        float k = unit(mc.gui.getChat());
        float x = 0;
        float y = top(mc, mc.gui.getChat()) / k;
        for (Tab t : tabs()) {
            float w = size(t);
            if (Theme.over(mouseX / k, mouseY / k, x, y, w, HIGH)) {
                open(t);
                return true;
            }
            x += w;
        }
        return false;
    }
}
