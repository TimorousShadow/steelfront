package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Ranks;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;

public record CardPacket(List<Card> cards) {
    public record Card(UUID player, Ranks.Rank rank, String tag, String faction, int colour, List<String> looks, Faction.Relation relation) {
    }

    public static final Map<UUID, Card> KNOWN = new HashMap<>();

    public void write(FriendlyByteBuf buf) {
        buf.writeCollection(cards, (b, c) -> {
            b.writeUUID(c.player).writeEnum(c.rank).writeUtf(c.tag).writeUtf(c.faction).writeInt(c.colour);
            b.writeCollection(c.looks, FriendlyByteBuf::writeUtf);
        });
        cards.forEach(c -> buf.writeEnum(c.relation));
    }

    public static CardPacket read(FriendlyByteBuf buf) {
        List<Card> half = buf.readList(b -> new Card(b.readUUID(), b.readEnum(Ranks.Rank.class), b.readUtf(), b.readUtf(), b.readInt(), b.readList(FriendlyByteBuf::readUtf), Faction.Relation.NEUTRAL));
        return new CardPacket(half.stream().map(c -> new Card(c.player, c.rank, c.tag, c.faction, c.colour, c.looks, buf.readEnum(Faction.Relation.class))).toList());
    }

    public void handle() {
        KNOWN.clear();
        cards.forEach(c -> KNOWN.put(c.player, c));
    }
}
