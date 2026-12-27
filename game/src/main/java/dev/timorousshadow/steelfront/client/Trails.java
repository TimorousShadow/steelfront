package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.economy.Look;
import dev.timorousshadow.steelfront.net.CardPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.CLIENT)
public final class Trails {
    private Trails() {
    }

    private static ParticleOptions of(String style) {
        return switch (style) {
            case "petals" -> ParticleTypes.CHERRY_LEAVES;
            case "frost" -> ParticleTypes.SNOWFLAKE;
            case "sparks" -> ParticleTypes.ELECTRIC_SPARK;
            case "embers" -> ParticleTypes.SMALL_FLAME;
            case "souls" -> ParticleTypes.SOUL;
            case "notes" -> ParticleTypes.NOTE;
            case "gold" -> new DustParticleOptions(new Vector3f(1, 0.76f, 0.18f), 0.9f);
            default -> new DustParticleOptions(new Vector3f(0.7f, 0.63f, 0.52f), 1.1f);
        };
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.level == null || mc.player == null || mc.isPaused()) {
            return;
        }
        for (Player player : mc.level.players()) {
            CardPacket.Card card = CardPacket.KNOWN.get(player.getUUID());
            Look look = card == null ? null : Look.find(card.looks(), Look.Kind.TRAIL);
            if (look == null || player.tickCount % (look.style.equals("notes") ? 6 : 2) != 0 || player.isDiscrete() || player.isInvisible() || player.isSpectator() || player.isPassenger() || player.distanceToSqr(mc.player) > 40 * 40) {
                continue;
            }
            double dx = player.getX() - player.xo;
            double dz = player.getZ() - player.zo;
            if (dx * dx + dz * dz < 0.0025) {
                continue;
            }
            var r = player.getRandom();
            boolean note = look.style.equals("notes");
            mc.level.addParticle(of(look.style), player.getX() - dx * 2 + (r.nextDouble() - 0.5) * 0.5, player.getY() + (note ? 0.5 : 0.12) + r.nextDouble() * 0.3, player.getZ() - dz * 2 + (r.nextDouble() - 0.5) * 0.5, note ? r.nextDouble() : 0, 0.01, 0);
        }
    }
}
