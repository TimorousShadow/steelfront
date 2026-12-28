package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.robot.RobotEntity;
import java.util.Locale;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class RobotRenderer extends MobRenderer<RobotEntity, RobotModel> {
    public RobotRenderer(EntityRendererProvider.Context context) {
        super(context, new RobotModel(context.bakeLayer(RobotModel.LAYER)), 0.45f);
        addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(RobotEntity r) {
        return Steelfront.id("textures/robot/" + (r.trade() == null ? "blank" : r.trade().name().toLowerCase(Locale.ROOT)) + ".png");
    }
}
