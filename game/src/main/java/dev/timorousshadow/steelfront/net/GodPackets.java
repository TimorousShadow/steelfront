package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.god.GodView;
import dev.timorousshadow.steelfront.god.Stage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

public final class GodPackets {
    private GodPackets() {
    }

    public record View(GodView view) {
        public void write(FriendlyByteBuf b) {
            b.writeEnum(view.stage()).writeDouble(view.x()).writeDouble(view.y()).writeDouble(view.z()).writeFloat(view.radius());
            b.writeVarInt(view.left()).writeVarInt(view.total()).writeFloat(view.health()).writeFloat(view.most());
            b.writeVarInt(view.phase()).writeFloat(view.taken());
            b.writeVarInt(view.pillars()).writeVarInt(view.quiet()).writeVarInt(view.near());
        }

        public static View read(FriendlyByteBuf b) {
            return new View(new GodView(b.readEnum(Stage.class), b.readDouble(), b.readDouble(), b.readDouble(), b.readFloat(), b.readVarInt(), b.readVarInt(), b.readFloat(), b.readFloat(), b.readVarInt(), b.readFloat(), b.readVarInt(), b.readVarInt(), b.readVarInt()));
        }

        public void handle() {
            if (view.stage() != GodView.now.stage()) {
                GodView.turned = System.currentTimeMillis();
            }
            GodView.now = view;
            GodView.at = System.currentTimeMillis();
        }
    }

    public record Say(String line) {
        public static Consumer<String> listener = line -> {
        };

        public void write(FriendlyByteBuf b) {
            b.writeUtf(line, 128);
        }

        public static Say read(FriendlyByteBuf b) {
            return new Say(b.readUtf(128));
        }

        public void handle() {
            listener.accept(line);
        }
    }

    public record Act(Kind kind, Vec3 from, Vec3 to, float size, int life) {
        public enum Kind { WARN_CIRCLE, WARN_LINE, SLAM, SWEEP, BEAM, STILL, SUMMON, JUDGE, PILLAR_RISE, PILLAR_BREAK, FURY, ERUPT, DEATH, REWARD, TRANSFORM, CROOK, FLAIL, FEATHER, ANKH, SCARAB }

        public static Consumer<Act> listener = act -> {
        };

        public void write(FriendlyByteBuf b) {
            b.writeEnum(kind);
            for (Vec3 v : new Vec3[]{from, to}) {
                b.writeDouble(v.x).writeDouble(v.y).writeDouble(v.z);
            }
            b.writeFloat(size);
            b.writeVarInt(life);
        }

        public static Act read(FriendlyByteBuf b) {
            return new Act(b.readEnum(Kind.class), new Vec3(b.readDouble(), b.readDouble(), b.readDouble()), new Vec3(b.readDouble(), b.readDouble(), b.readDouble()), b.readFloat(), b.readVarInt());
        }

        public void handle() {
            listener.accept(this);
        }
    }
}
