package dev.timorousshadow.steelfront.net;

import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;

public final class SealPackets {
    private SealPackets() {
    }

    public record Challenge(byte[] nonce) {
        public static Consumer<Challenge> listener = p -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeByteArray(nonce);
        }

        public static Challenge read(FriendlyByteBuf buf) {
            return new Challenge(buf.readByteArray(64));
        }

        public void handle() {
            listener.accept(this);
        }
    }

    public record Open(byte[] nonce, byte[] key, String release) {
        public void write(FriendlyByteBuf buf) {
            buf.writeByteArray(nonce);
            buf.writeByteArray(key);
            buf.writeUtf(release, 16);
        }

        public static Open read(FriendlyByteBuf buf) {
            return new Open(buf.readByteArray(64), buf.readByteArray(128), buf.isReadable() ? buf.readUtf(16) : "");
        }
    }

    public record Answer(byte[] key, byte[] signature, byte[] content) {
        public static Consumer<Answer> listener = p -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeByteArray(key);
            buf.writeByteArray(signature);
            buf.writeByteArray(content);
        }

        public static Answer read(FriendlyByteBuf buf) {
            return new Answer(buf.readByteArray(128), buf.readByteArray(128), buf.readByteArray(128));
        }

        public void handle() {
            listener.accept(this);
        }
    }

    public record Proof(byte[] mac) {
        public void write(FriendlyByteBuf buf) {
            buf.writeByteArray(mac);
        }

        public static Proof read(FriendlyByteBuf buf) {
            return new Proof(buf.readByteArray(64));
        }
    }
}
