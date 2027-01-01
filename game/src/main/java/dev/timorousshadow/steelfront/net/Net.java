package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.Steelfront;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Net {
    private static final String VERSION = Steelfront.RELEASE;
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(Steelfront.id("main"), () -> VERSION, VERSION::equals, VERSION::equals);
    private static int next;

    private Net() {
    }

    public static void register() {
        client(SealPackets.Challenge.class, SealPackets.Challenge::write, SealPackets.Challenge::read, SealPackets.Challenge::handle);
        client(SealPackets.Answer.class, SealPackets.Answer::write, SealPackets.Answer::read, SealPackets.Answer::handle);
        open(SealPackets.Open.class, SealPackets.Open::write, SealPackets.Open::read, dev.timorousshadow.steelfront.lock.Gate::open);
        open(SealPackets.Proof.class, SealPackets.Proof::write, SealPackets.Proof::read, dev.timorousshadow.steelfront.lock.Gate::proof);
        server(VehicleInputPacket.class, VehicleInputPacket::write, VehicleInputPacket::read, VehicleInputPacket::handle);
        server(VehicleActionPacket.class, VehicleActionPacket::write, VehicleActionPacket::read, VehicleActionPacket::handle);
        server(GunPacket.class, GunPacket::write, GunPacket::read, GunPacket::handle);
        server(CraftPacket.class, CraftPacket::write, CraftPacket::read, CraftPacket::handle);
        server(ReactorPacket.class, ReactorPacket::write, ReactorPacket::read, ReactorPacket::handle);
        server(GearPackets.Order.class, GearPackets.Order::write, GearPackets.Order::read, GearPackets.Order::handle);
        client(RelicPackets.State.class, RelicPackets.State::write, RelicPackets.State::read, RelicPackets.State::handle);
        client(RelicPackets.Fx.class, RelicPackets.Fx::write, RelicPackets.Fx::read, RelicPackets.Fx::handle);
        client(RelicPackets.Verdict.class, RelicPackets.Verdict::write, RelicPackets.Verdict::read, RelicPackets.Verdict::handle);
        client(RelicPackets.Ready.class, RelicPackets.Ready::write, RelicPackets.Ready::read, RelicPackets.Ready::handle);
        server(RelicPackets.Cast.class, RelicPackets.Cast::write, RelicPackets.Cast::read, RelicPackets.Cast::handle);
        client(GodPackets.View.class, GodPackets.View::write, GodPackets.View::read, GodPackets.View::handle);
        client(GodPackets.Say.class, GodPackets.Say::write, GodPackets.Say::read, GodPackets.Say::handle);
        client(GodPackets.Act.class, GodPackets.Act::write, GodPackets.Act::read, GodPackets.Act::handle);
        client(FxPacket.class, FxPacket::write, FxPacket::read, FxPacket::handle);
        client(FieldPacket.class, FieldPacket::write, FieldPacket::read, FieldPacket::handle);
        server(DevPackets.Ask.class, DevPackets.Ask::write, DevPackets.Ask::read, DevPackets.Ask::handle);
        client(DevPackets.Data.class, DevPackets.Data::write, DevPackets.Data::read, DevPackets.Data::handle);
        client(DevPackets.Trace.class, DevPackets.Trace::write, DevPackets.Trace::read, DevPackets.Trace::handle);
        client(FactionPacket.class, FactionPacket::write, FactionPacket::read, FactionPacket::handle);
        server(FactionPacket.Claim.class, FactionPacket.Claim::write, FactionPacket.Claim::read, FactionPacket.Claim::handle);
        client(ChatPacket.class, ChatPacket::write, ChatPacket::read, ChatPacket::handle);
        server(ChatPacket.Typing.class, ChatPacket.Typing::write, ChatPacket.Typing::read, ChatPacket.Typing::handle);
        client(ChatPacket.Typist.class, ChatPacket.Typist::write, ChatPacket.Typist::read, ChatPacket.Typist::handle);
        server(ChatPacket.Answer.class, ChatPacket.Answer::write, ChatPacket.Answer::read, ChatPacket.Answer::handle);
        server(ChatPacket.React.class, ChatPacket.React::write, ChatPacket.React::read, ChatPacket.React::handle);
        client(ChatPacket.Marks.class, ChatPacket.Marks::write, ChatPacket.Marks::read, ChatPacket.Marks::handle);
        server(ChatPacket.Talk.class, ChatPacket.Talk::write, ChatPacket.Talk::read, ChatPacket.Talk::handle);
        server(MarkPackets.Point.class, MarkPackets.Point::write, MarkPackets.Point::read, MarkPackets.Point::handle);
        client(MarkPackets.Seen.class, MarkPackets.Seen::write, MarkPackets.Seen::read, MarkPackets.Seen::handle);
        client(LaunchPackets.Desk.class, LaunchPackets.Desk::write, LaunchPackets.Desk::read, LaunchPackets.Desk::handle);
        server(LaunchPackets.Order.class, LaunchPackets.Order::write, LaunchPackets.Order::read, LaunchPackets.Order::handle);
        server(DeskPackets.Order.class, DeskPackets.Order::write, DeskPackets.Order::read, DeskPackets.Order::handle);
        client(DeskPackets.View.class, DeskPackets.View::write, DeskPackets.View::read, DeskPackets.View::handle);
        server(TechPackets.Order.class, TechPackets.Order::write, TechPackets.Order::read, TechPackets.Order::handle);
        server(TechPackets.Write.class, TechPackets.Write::write, TechPackets.Write::read, TechPackets.Write::handle);
        client(TechPackets.View.class, TechPackets.View::write, TechPackets.View::read, TechPackets.View::handle);
        server(TechPackets.Hack.class, TechPackets.Hack::write, TechPackets.Hack::read, TechPackets.Hack::handle);
        client(TechPackets.Trace.class, TechPackets.Trace::write, TechPackets.Trace::read, TechPackets.Trace::handle);
        server(QuestPackets.Order.class, QuestPackets.Order::write, QuestPackets.Order::read, QuestPackets.Order::handle);
        client(QuestPackets.View.class, QuestPackets.View::write, QuestPackets.View::read, QuestPackets.View::handle);
        server(ProgressPackets.Order.class, ProgressPackets.Order::write, ProgressPackets.Order::read, ProgressPackets.Order::handle);
        client(ProgressPackets.View.class, ProgressPackets.View::write, ProgressPackets.View::read, ProgressPackets.View::handle);
        client(EventPacket.class, EventPacket::write, EventPacket::read, EventPacket::handle);
        client(LightPacket.class, LightPacket::write, LightPacket::read, LightPacket::handle);
        server(TradePackets.Shop.class, TradePackets.Shop::write, TradePackets.Shop::read, TradePackets.Shop::handle);
        server(TradePackets.Order.class, TradePackets.Order::write, TradePackets.Order::read, TradePackets.Order::handle);
        client(TradePackets.View.class, TradePackets.View::write, TradePackets.View::read, TradePackets.View::handle);
        client(StaffPacket.class, StaffPacket::write, StaffPacket::read, StaffPacket::handle);
        client(PilotPacket.class, PilotPacket::write, PilotPacket::read, PilotPacket::handle);
        client(GravePacket.class, GravePacket::write, GravePacket::read, GravePacket::handle);
        client(MovePacket.class, MovePacket::write, MovePacket::read, MovePacket::handle);
        client(NoticePacket.class, NoticePacket::write, NoticePacket::read, NoticePacket::handle);
        client(StrikePacket.class, StrikePacket::write, StrikePacket::read, StrikePacket::handle);
        client(CardPacket.class, CardPacket::write, CardPacket::read, CardPacket::handle);
        client(BodyPacket.class, BodyPacket::write, BodyPacket::read, BodyPacket::handle);
        client(DosePacket.class, DosePacket::write, DosePacket::read, DosePacket::handle);
        client(GearPackets.Worn.class, GearPackets.Worn::write, GearPackets.Worn::read, GearPackets.Worn::handle);
        client(FeedPacket.class, FeedPacket::write, FeedPacket::read, FeedPacket::handle);
        server(MusicPackets.Order.class, MusicPackets.Order::write, MusicPackets.Order::read, MusicPackets.Order::handle);
        server(MusicPackets.Cast.class, MusicPackets.Cast::write, MusicPackets.Cast::read, MusicPackets.Cast::handle);
        server(MusicPackets.Batch.class, MusicPackets.Batch::write, MusicPackets.Batch::read, MusicPackets.Batch::handle);
        client(LinkPacket.class, LinkPacket::write, LinkPacket::read, LinkPacket::handle);
        client(MusicPackets.Library.class, MusicPackets.Library::write, MusicPackets.Library::read, MusicPackets.Library::handle);
        client(MusicPackets.Deck.class, MusicPackets.Deck::write, MusicPackets.Deck::read, MusicPackets.Deck::handle);
        server(ScreenPackets.Order.class, ScreenPackets.Order::write, ScreenPackets.Order::read, ScreenPackets.Order::handle);
        client(ScreenPackets.Shelf.class, ScreenPackets.Shelf::write, ScreenPackets.Shelf::read, ScreenPackets.Shelf::handle);
        client(ScreenPackets.Show.class, ScreenPackets.Show::write, ScreenPackets.Show::read, ScreenPackets.Show::handle);
        client(ScreenPackets.Door.class, ScreenPackets.Door::write, ScreenPackets.Door::read, ScreenPackets.Door::handle);
        server(ArcadePackets.Order.class, ArcadePackets.Order::write, ArcadePackets.Order::read, ArcadePackets.Order::handle);
        client(ArcadePackets.View.class, ArcadePackets.View::write, ArcadePackets.View::read, ArcadePackets.View::handle);
        CHANNEL.messageBuilder(HitReportPacket.class, next++, NetworkDirection.PLAY_TO_CLIENT).encoder(HitReportPacket::write).decoder(HitReportPacket::read)
            .consumerMainThread((packet, context) -> packet.handle()).add();
    }

    private static <T> void client(Class<T> type, BiConsumer<T, FriendlyByteBuf> write, Function<FriendlyByteBuf, T> read, java.util.function.Consumer<T> handle) {
        CHANNEL.messageBuilder(type, next++, NetworkDirection.PLAY_TO_CLIENT).encoder(write).decoder(read).consumerMainThread((packet, context) -> handle.accept(packet)).add();
    }

    private static <T> void server(Class<T> type, BiConsumer<T, FriendlyByteBuf> write, Function<FriendlyByteBuf, T> read, BiConsumer<T, ServerPlayer> handle) {
        open(type, write, read, (packet, player) -> {
            if (!dev.timorousshadow.steelfront.lock.Gate.closed(player)) {
                handle.accept(packet, player);
            }
        });
    }

    private static <T> void open(Class<T> type, BiConsumer<T, FriendlyByteBuf> write, Function<FriendlyByteBuf, T> read, BiConsumer<T, ServerPlayer> handle) {
        CHANNEL.messageBuilder(type, next++, NetworkDirection.PLAY_TO_SERVER).encoder(write).decoder(read).consumerMainThread((packet, context) -> {
            NetworkEvent.Context c = context.get();
            if (c.getSender() != null) {
                handle.accept(packet, c.getSender());
            }
        }).add();
    }

    public static void toServer(Object packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void toTracking(ServerPlayer player, Object packet) {
    }

    public static void toPlayer(ServerPlayer player, Object packet) {
    }
}
