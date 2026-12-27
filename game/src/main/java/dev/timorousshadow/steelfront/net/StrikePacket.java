package dev.timorousshadow.steelfront.net;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;

public record StrikePacket(UUID id, String by, String target, String weapon, int left, int total, State state, boolean mine, int x, int z, int ready) {
    public enum State { INBOUND, INTERCEPTED, IMPACT }

    public static final class Live {
        public StrikePacket at;
        public int left, age, over;

        Live(StrikePacket at) {
            this.at = at;
            left = at.left;
        }
    }

    public static final List<Live> LIVE = new ArrayList<>();

    public void write(FriendlyByteBuf buf) {
        buf.writeUUID(id).writeUtf(by).writeUtf(target).writeUtf(weapon);
        buf.writeVarInt(left).writeVarInt(total).writeEnum(state).writeBoolean(mine).writeInt(x).writeInt(z);
        buf.writeVarInt(ready);
    }

    public static StrikePacket read(FriendlyByteBuf buf) {
        return new StrikePacket(buf.readUUID(), buf.readUtf(), buf.readUtf(), buf.readUtf(), buf.readVarInt(), buf.readVarInt(), buf.readEnum(State.class), buf.readBoolean(), buf.readInt(), buf.readInt(), buf.readVarInt());
    }

    public void handle() {
        for (Live l : LIVE) {
            if (l.at.id.equals(id)) {
                l.at = this;
                l.left = left;
                return;
            }
        }
        LIVE.add(new Live(this));
    }
}
