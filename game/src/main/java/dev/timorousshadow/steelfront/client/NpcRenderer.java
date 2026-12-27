package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.world.NpcEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;

public class NpcRenderer extends LivingEntityRenderer<NpcEntity, PlayerModel<NpcEntity>> {
    public NpcRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
    }

    @Override
    protected boolean shouldShowName(NpcEntity npc) {
        return false;
    }

    @Override
    public ResourceLocation getTextureLocation(NpcEntity npc) {
        return Steelfront.id("textures/npc/" + npc.role().skin + ".png");
    }
}
