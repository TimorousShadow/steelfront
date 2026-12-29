package dev.timorousshadow.steelfront.net;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.function.Consumer;

public final class ScreenPackets {
    public enum Act { LOOK, PLAY, ADD, SKIP, PAUSE, SEEK, VOLUME, STOP, DROP, DELETE, UPLOAD }

    public record Video(String id, String title, String name, float length, int part, boolean mine) {
        void write(FriendlyByteBuf buf) {
            buf.writeUtf(id, 32).writeUtf(title, 80).writeUtf(name, 16).writeFloat(length).writeByte(part).writeBoolean(mine);
        }

        static Video read(FriendlyByteBuf buf) {
            return new Video(buf.readUtf(32), buf.readUtf(80), buf.readUtf(16), buf.readFloat(), buf.readByte(), buf.readBoolean());
        }
    }

    public record Place(BlockPos corner, int wide, int high, int far, boolean may) {
        void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(corner).writeVarInt(far).writeByte(wide).writeByte(high).writeBoolean(may);
        }

        static Place read(FriendlyByteBuf buf) {
            return ScreenPackets.read(buf, buf.readBlockPos(), buf.readVarInt());
        }
    }

    private static Place read(FriendlyByteBuf buf, BlockPos corner, int far) {
        return new Place(corner, buf.readByte(), buf.readByte(), far, buf.readBoolean());
    }

    public record Shelf(BlockPos from, boolean show, List<Video> videos, List<Place> places) {
        public static Consumer<Shelf> listener = p -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(from).writeBoolean(show);
            buf.writeCollection(videos, (b, v) -> v.write(b));
            buf.writeCollection(places, (b, p) -> p.write(b));
        }

        public static Shelf read(FriendlyByteBuf buf) {
            return new Shelf(buf.readBlockPos(), buf.readBoolean(), buf.readList(Video::read), buf.readList(Place::read));
        }

        public void handle() {
            listener.accept(this);
        }
    }

    public record Show(BlockPos corner, int wide, int high, String id, String title, float length, long elapsed, boolean paused, int volume, boolean sound, List<String> queue) {
        public static Consumer<Show> listener = p -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(corner).writeUtf(id, 32).writeUtf(title, 80).writeFloat(length);
            buf.writeByte(wide).writeByte(high);
            buf.writeLong(elapsed).writeBoolean(paused).writeByte(volume).writeBoolean(sound);
            buf.writeCollection(queue, (b, s) -> b.writeUtf(s, 32));
        }

        public static Show read(FriendlyByteBuf buf) {
            return ScreenPackets.read(buf, buf.readBlockPos(), buf.readUtf(32), buf.readUtf(80), buf.readFloat(), buf.readByte(), buf.readByte(), buf.readLong(), buf.readBoolean(), buf.readByte(), buf.readBoolean(), buf.readList(b -> b.readUtf(32)));
        }

        public void handle() {
            listener.accept(this);
        }
    }

    private static Show read(FriendlyByteBuf buf, BlockPos corner, String id, String title, float length, int wide, int high, long elapsed, boolean paused, int volume, boolean sound, List<String> queue) {
        return new Show(corner, wide, high, id, title, length, elapsed, paused, volume, sound, queue);
    }

    public record Door(String token) {
        public static Consumer<Door> listener = p -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeUtf(token, 64);
        }

        public static Door read(FriendlyByteBuf buf) {
            return new Door(buf.readUtf(64));
        }

        public void handle() {
            listener.accept(this);
        }
    }

    public record Order(BlockPos from, BlockPos corner, Act act, String id, int value) {
        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(from).writeBlockPos(corner).writeEnum(act).writeUtf(id, 32).writeVarInt(value);
        }

        public static Order read(FriendlyByteBuf buf) {
            return new Order(buf.readBlockPos(), buf.readBlockPos(), buf.readEnum(Act.class), buf.readUtf(32), buf.readVarInt());
        }

        public void handle(ServerPlayer player) {
    }
    }

    private ScreenPackets() {
    }
}
