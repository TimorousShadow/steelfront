package dev.timorousshadow.steelfront.net;

import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;

public record NoticePacket(Kind kind, String title, String text, int ticks) {
    public enum Kind { NEWS, EVENT, WARNING, RESTART }

    public static final int TITLE = 40, TEXT = 240;
    public static Consumer<NoticePacket> listener = packet -> {
    };

    public static NoticePacket of(Kind kind, String raw) {
        int cut = raw.indexOf('|');
        String title = cut < 0 ? switch (kind) {
            case NEWS -> "Announcement";
            case EVENT -> "Event";
            case WARNING -> "Warning";
            case RESTART -> "Server restart";
        } : raw.substring(0, cut).strip();
        String text = (cut < 0 ? raw : raw.substring(cut + 1)).strip();
        title = title.length() > TITLE ? title.substring(0, TITLE) : title;
        text = text.length() > TEXT ? text.substring(0, TEXT) : text;
        return new NoticePacket(kind, title, text, Math.min(300, 120 + text.length() * 2));
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeEnum(kind).writeUtf(title, TITLE).writeUtf(text, TEXT).writeVarInt(ticks);
    }

    public static NoticePacket read(FriendlyByteBuf buf) {
        return new NoticePacket(buf.readEnum(Kind.class), buf.readUtf(TITLE), buf.readUtf(TEXT), buf.readVarInt());
    }

    public void handle() {
        listener.accept(this);
    }
}
