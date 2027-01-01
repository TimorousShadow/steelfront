package dev.timorousshadow.steelfront.tech;

import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.net.TechPackets;
import dev.timorousshadow.steelfront.nuclear.ReactorEntity;
import dev.timorousshadow.steelfront.robot.Fleet;
import dev.timorousshadow.steelfront.robot.Robots;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;

public final class Centre {
    private static final int MOST = 120;

    private Centre() {
    }

    static String act(ServerPlayer player, Faction land, TechPackets.Hack o) {
        return null;
    }

    static void view(ServerPlayer player, Faction land, List<MachineEntity> machines, int page, CompoundTag out) {
    }
}
