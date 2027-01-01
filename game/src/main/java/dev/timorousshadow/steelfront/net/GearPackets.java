package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.gear.Gear;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public final class GearPackets {
    private GearPackets() {
    }

    public record Worn(UUID player, List<String> ids, int state) {
        public void write(FriendlyByteBuf buf) {
            buf.writeUUID(player).writeCollection(ids, FriendlyByteBuf::writeUtf);
            buf.writeVarInt(state);
        }

        public static Worn read(FriendlyByteBuf buf) {
            return new Worn(buf.readUUID(), buf.readList(FriendlyByteBuf::readUtf), buf.readVarInt());
        }

        public void handle() {
            Gear.show(player, ids, state);
        }
    }

    public record Order(Kind kind, String id, int index) {
        public enum Kind { WEAR, REMOVE, KIT, NVG, PACK, PLAIN, ARMOUR }

        public void write(FriendlyByteBuf buf) {
            buf.writeEnum(kind).writeUtf(id).writeVarInt(index);
        }

        public static Order read(FriendlyByteBuf buf) {
            return new Order(buf.readEnum(Kind.class), buf.readUtf(64), buf.readVarInt());
        }

        public void handle(ServerPlayer player) {
    }
    }
}
