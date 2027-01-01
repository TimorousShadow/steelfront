package dev.timorousshadow.steelfront.compat;

import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.world.SafeZone;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public final class Borders {
    private Borders() {
    }

    public static boolean may(Level level, BlockPos from, BlockPos to) {
        if (to != null && level instanceof ServerLevel land && dev.timorousshadow.steelfront.god.Desert.covers(land, to)) {
            return false;
        }
        if (!(level instanceof ServerLevel server) || from == null || to == null || from.getX() >> 4 == to.getX() >> 4 && from.getZ() >> 4 == to.getZ() >> 4) {
            return true;
        }
        if (SafeZone.guards(server, to) && !SafeZone.guards(server, from)) {
            return false;
        }
        var factions = Factions.of(server.getServer());
        var owner = factions.at(server, to);
        return owner == null || owner == factions.at(server, from);
    }

    public static boolean around(Level level, BlockPos from, BlockPos to, int reach) {
        return may(level, from, to) && may(level, from, to.offset(reach, 0, reach)) && may(level, from, to.offset(-reach, 0, reach)) && may(level, from, to.offset(reach, 0, -reach)) && may(level, from, to.offset(-reach, 0, -reach));
    }
}
