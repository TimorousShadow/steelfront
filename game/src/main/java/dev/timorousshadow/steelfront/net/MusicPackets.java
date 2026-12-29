package dev.timorousshadow.steelfront.net;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class MusicPackets {
    public static final BlockPos POCKET = new BlockPos(0, -2000, 0);

    public static final int CARRIED = -2001;

    public enum Act { PLAY, ADD, SKIP, PAUSE, MODE, VOLUME, STOP, DROP, DELETE, TONE, SEEK, BACK, PRESET, TURN, WEAR }

    public record Song(String id, String title, String artist, String style, float length, String name, boolean mine, boolean cover) {
        void write(FriendlyByteBuf buf) {
            buf.writeUtf(id, 32).writeUtf(title, 80).writeUtf(artist, 60).writeUtf(style, 20).writeFloat(length);
            buf.writeUtf(name, 16).writeBoolean(mine).writeBoolean(cover);
        }

        static Song read(FriendlyByteBuf buf) {
            return new Song(buf.readUtf(32), buf.readUtf(80), buf.readUtf(60), buf.readUtf(20), buf.readFloat(), buf.readUtf(16), buf.readBoolean(), buf.readBoolean());
        }
    }

    public record Library(BlockPos open, boolean show, List<Song> songs) {
        public static Consumer<Library> listener = p -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(open).writeBoolean(show);
            buf.writeCollection(songs, (b, s) -> s.write(b));
        }

        public static Library read(FriendlyByteBuf buf) {
            return new Library(buf.readBlockPos(), buf.readBoolean(), buf.readList(Song::read));
        }

        public void handle() {
            listener.accept(this);
        }
    }

    public record Deck(BlockPos pos, String song, String title, String artist, float length, long elapsed, boolean paused, int mode, int volume, boolean may, List<BlockPos> speakers, List<String> queue, boolean cover, String next, List<Integer> tone, int face) {
        public static Consumer<Deck> listener = p -> {
        };

        public Deck with(List<Integer> tone) {
            return new Deck(pos, song, title, artist, length, elapsed, paused, mode, volume, may, speakers, queue, cover, next, tone, face);
        }

        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(pos).writeUtf(song, 32).writeUtf(title, 80).writeUtf(artist, 60).writeFloat(length);
            buf.writeVarLong(elapsed).writeBoolean(paused);
            buf.writeByte(mode).writeByte(volume);
            buf.writeBoolean(may);
            buf.writeCollection(speakers, FriendlyByteBuf::writeBlockPos);
            buf.writeCollection(queue, (b, s) -> b.writeUtf(s, 32));
            buf.writeBoolean(cover);
            buf.writeUtf(next, 80);
            buf.writeCollection(tone, (b, v) -> b.writeShort(v));
            buf.writeByte(face);
        }

        public static Deck read(FriendlyByteBuf buf) {
            return new Deck(buf.readBlockPos(), buf.readUtf(32), buf.readUtf(80), buf.readUtf(60), buf.readFloat(), buf.readVarLong(), buf.readBoolean(), buf.readByte(), buf.readByte(), buf.readBoolean(), buf.readList(FriendlyByteBuf::readBlockPos), buf.readList(b -> b.readUtf(32)), buf.readBoolean(), buf.readUtf(80), buf.readList(b -> (int) b.readShort()), buf.readByte());
        }

        public void handle() {
            listener.accept(this);
        }
    }

    public record Order(BlockPos pos, Act act, String id, int value) {
        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(pos).writeEnum(act).writeUtf(id, 32).writeVarInt(value);
        }

        public static Order read(FriendlyByteBuf buf) {
            return new Order(buf.readBlockPos(), buf.readEnum(Act.class), buf.readUtf(32), buf.readVarInt());
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record Cast(String song, int elapsed, int volume, List<Integer> tone) {
        public void write(FriendlyByteBuf buf) {
            buf.writeUtf(song, 32).writeVarInt(elapsed).writeByte(volume);
            buf.writeCollection(tone, (b, v) -> b.writeShort(v));
        }

        public static Cast read(FriendlyByteBuf buf) {
            return new Cast(buf.readUtf(32), buf.readVarInt(), buf.readByte(), buf.readCollection(FriendlyByteBuf.limitValue(ArrayList::new, 16), FriendlyByteBuf::readShort).stream().map(Short::intValue).toList());
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record Batch(BlockPos pos, List<String> ids) {
        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(pos);
            buf.writeCollection(ids, (b, s) -> b.writeUtf(s, 32));
        }

        public static Batch read(FriendlyByteBuf buf) {
            BlockPos pos = buf.readBlockPos();
            return new Batch(pos, buf.readCollection(FriendlyByteBuf.limitValue(ArrayList::new, 51), b -> b.readUtf(32)));
        }

        public void handle(ServerPlayer player) {
    }
    }

    private MusicPackets() {
    }
}
