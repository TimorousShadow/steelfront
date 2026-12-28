package dev.timorousshadow.steelfront.net;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;

public record EventPacket(List<Mark> marks) {
    public enum Kind { OUTPOST, DROP, CRASH, STORM, RADIATION }

    public record Mark(Kind kind, String name, String note, int x, int z, int colour, float part, int left) {
    }

    public static final String OVER = "Finished";
    public static List<Mark> live = List.of();
    public static long at;

    public void write(FriendlyByteBuf buf) {
        buf.writeCollection(marks, (b, m) -> {
            b.writeEnum(m.kind).writeUtf(m.name, 40).writeUtf(m.note, 60).writeInt(m.x).writeInt(m.z).writeInt(m.colour);
            b.writeFloat(m.part);
            b.writeInt(m.left);
        });
    }

    public static EventPacket read(FriendlyByteBuf buf) {
        return new EventPacket(buf.readCollection(ArrayList::new, b -> new Mark(b.readEnum(Kind.class), b.readUtf(40), b.readUtf(60), b.readInt(), b.readInt(), b.readInt(), b.readFloat(), b.readInt())));
    }

    public void handle() {
        live = marks;
        at = System.currentTimeMillis();
    }
}
