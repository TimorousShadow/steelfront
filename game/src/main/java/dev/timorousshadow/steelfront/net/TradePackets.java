package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.trade.Shops;
import dev.timorousshadow.steelfront.trade.Treaties;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public final class TradePackets {
    public enum Deal { SET, PRICE, FILL, EMPTY, BUY, CHEST, TEAM }

    public enum Act { LOOK, PEACE, SWAP, ACCEPT, REFUSE }

    private TradePackets() {
    }

    public record Shop(Deal act, BlockPos pos, int count, long price) {
        public void write(FriendlyByteBuf buf) {
            buf.writeEnum(act).writeBlockPos(pos).writeInt(count).writeLong(price);
        }

        public static Shop read(FriendlyByteBuf buf) {
            return new Shop(buf.readEnum(Deal.class), buf.readBlockPos(), buf.readInt(), buf.readLong());
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record Order(Act act, UUID id, int days, long money) {
        public void write(FriendlyByteBuf buf) {
            buf.writeEnum(act).writeUUID(id).writeInt(days).writeLong(money);
        }

        public static Order read(FriendlyByteBuf buf) {
            return new Order(buf.readEnum(Act.class), buf.readUUID(), buf.readInt(), buf.readLong());
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record View(CompoundTag tag) {
        public static Consumer<View> listener = packet -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeNbt(tag);
        }

        public static View read(FriendlyByteBuf buf) {
            return new View(buf.readNbt());
        }

        public void handle() {
            listener.accept(this);
        }
    }
}
