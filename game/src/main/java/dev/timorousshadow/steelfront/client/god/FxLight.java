package dev.timorousshadow.steelfront.client.god;

import dev.timorousshadow.steelfront.Steelfront;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.util.Mth;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class FxLight extends DimensionSpecialEffects.OverworldEffects {
    @SubscribeEvent
    public static void register(RegisterDimensionSpecialEffectsEvent event) {
        event.register(BuiltinDimensionTypes.OVERWORLD_EFFECTS, new FxLight());
    }

    @Override
    public void adjustLightmapColors(ClientLevel level, float partial, float day, float sky, float block, int pixelX, int pixelY, Vector3f colours) {
        float k = GodSky.strength(partial), s = pixelY / 15f, lit = s / (4 - 3 * s);
        if (k <= 0.001f) {
            return;
        }
        float dusk = GodSky.dusk(partial), blood = GodSky.blood(partial);
        float power = 0.97f - 0.3f * dusk - 0.17f * blood;
        float g = 0.92f - 0.04f * dusk - 0.16f * blood, b = 0.74f + 0.02f * dusk - 0.2f * blood;
        colours.set(tone(colours.x, lit, k, s, power), tone(colours.y, lit, k, s, power * g), tone(colours.z, lit, k, s, power * b));
    }

    private static float tone(float now, float lit, float k, float s, float tint) {
        return Mth.lerp(k, now, Math.max(now, lit) * Mth.lerp(s, 1, tint));
    }
}
