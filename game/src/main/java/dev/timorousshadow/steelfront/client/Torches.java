package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Content;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;

final class Torches {
    private static final Map<UUID, BlockPos> LIT = new HashMap<>();
    private static ClientLevel world;

    private Torches() {
    }

    private static boolean wears(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(Content.item("head_torch")) && !player.isInvisible() && !player.isSpectator();
    }

    static void tick(Minecraft mc) {
        if (mc.level != world) {
            LIT.clear();
            world = mc.level;
        }
        if (world == null || mc.player == null || world.getGameTime() % 2 != 0) {
            return;
        }
        LIT.entrySet().removeIf(e -> {
            Player player = world.getPlayerByUUID(e.getKey());
            if (player != null && wears(player) && e.getValue().closerToCenterThan(player.getEyePosition(), 1.8)) {
                return false;
            }
            if (world.getBlockState(e.getValue()).is(Blocks.LIGHT)) {
                world.setBlock(e.getValue(), Blocks.AIR.defaultBlockState(), 18);
            }
            return true;
        });
        for (Player player : world.players()) {
            if (LIT.size() < 12 && !LIT.containsKey(player.getUUID()) && wears(player) && player.distanceToSqr(mc.player) < 2304) {
                BlockPos at = BlockPos.containing(player.getEyePosition());
                if (world.getBlockState(at).isAir()) {
                    world.setBlock(at, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 14), 18);
                    LIT.put(player.getUUID(), at);
                }
            }
        }
    }
}
