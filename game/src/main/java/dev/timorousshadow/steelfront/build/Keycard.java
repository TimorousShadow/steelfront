package dev.timorousshadow.steelfront.build;

import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public final class Keycard {
    public static final IntegerProperty ROLE = IntegerProperty.create("role", 0, 3);

    private Keycard() {
    }

    private static String named(int role) {
        return Faction.Role.values()[role].name().toLowerCase(Locale.ROOT) + "s and above";
    }

    private static int rank(Faction land, ServerPlayer player) {
        return 0;
    }

    public static boolean refused(ServerPlayer player, Level level, BlockPos pos, int least) {
        return false;
    }

    public static void change(ServerPlayer player, Level level, BlockPos pos, List<BlockPos> all) {
    }
}
