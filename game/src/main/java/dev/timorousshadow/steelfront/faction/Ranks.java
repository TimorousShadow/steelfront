package dev.timorousshadow.steelfront.faction;

import dev.timorousshadow.steelfront.Steelfront;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

public class Ranks extends SavedData {
    public enum Rank {
        PLAYER(0xC9C8D2, 0x8E8E96), VIP(0xFFC43D, 0xFFC43D), BUILDER(0x25E874, 0x1E8A4C), MODERATOR(0x6FA8DC, 0x1C62F0), ADMIN(0xFF8A3C, 0xE8661E), OWNER(0xF03A28, 0xE8262A);

        public final int colour, fill;

        Rank(int colour, int fill) {
            this.colour = colour;
            this.fill = fill;
        }

        public String title() {
            return this == MODERATOR ? "Mod" : this == VIP ? "VIP" : name().charAt(0) + name().substring(1).toLowerCase(java.util.Locale.ROOT);
        }

        public MutableComponent badge() {
            return Component.empty().append(Component.literal(String.valueOf((char) (0xE000 + ordinal()))).withStyle(Style.EMPTY.withFont(Steelfront.id("tags")).withColor(0xFFFFFF))).append(Component.literal(" "));
        }
    }

    private final Map<UUID, Rank> given = new HashMap<>();

    public static Ranks of(MinecraftServer server) {
        return null;
    }

    private static Ranks load(CompoundTag tag) {
        Ranks ranks = new Ranks();
        tag.getAllKeys().forEach(id -> ranks.given.put(UUID.fromString(id), Rank.valueOf(tag.getString(id))));
        return ranks;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        given.forEach((id, rank) -> tag.putString(id.toString(), rank.name()));
        return tag;
    }

    public static Rank rank(ServerPlayer player) {
        return null;
    }

    public void set(UUID id, Rank rank) {
        given.put(id, rank);
        setDirty();
    }
}
