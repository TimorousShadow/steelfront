package dev.timorousshadow.steelfront.client.god;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.client.Vault;
import dev.timorousshadow.steelfront.god.PillarEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;

public class PillarRenderer extends EntityRenderer<PillarEntity> {
    private static final RenderType SKIN = GodRenderer.layer("god_pillar"), GLOW = RenderType.eyes(GodRenderer.picture("god_pillar_glow"));
    private static final RenderType[] CRACKS = {GodRenderer.layer("god_pillar_crack1"), GodRenderer.layer("god_pillar_crack2"), GodRenderer.layer("god_pillar_crack3")};
    private final Map<PillarEntity, float[]> knocks = new WeakHashMap<>();

    public PillarRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 1.5f;
    }

    @Override
    public void render(PillarEntity e, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        if (Vault.sealed()) {
            return;
        }
        GodRig rig = GodRig.get("god_pillar");
        float time = e.tickCount + partial, life = Mth.clamp(e.getHealth() / Math.max(1, e.getMaxHealth()), 0, 1);
        float[] seen = knocks.computeIfAbsent(e, k -> new float[]{life, -99});
        if (life < seen[0] - 1e-4f) {
            seen[1] = time;
        }
        seen[0] = life;
        float knock = Mth.clamp(1 - (time - seen[1]) / 7, 0, 1);
        GodMotion.pillar(rig, time, life, knock * knock, e.getId());
        float detail = GodRenderer.detail(e.position().add(0, 4.5, 0)), beat = 0.66f + 0.3f * Mth.sin(time * 0.12f + e.getId()) * life;
        int over = OverlayTexture.NO_OVERLAY;
        stack.pushPose();
        stack.mulPose(Axis.YP.rotationDegrees(180 - e.getYRot()));
        stack.scale(1 / 16f, 1 / 16f, 1 / 16f);
        rig.draw(stack, buffers.getBuffer(SKIN), light, over, detail, 0.7f + 0.3f * life);
        int worn = life < 0.3f ? 2 : life < 0.6f ? 1 : life < 0.88f ? 0 : -1;
        if (worn >= 0) {
            rig.draw(stack, buffers.getBuffer(CRACKS[worn]), light, over, Math.max(detail, 2), 0);
        }
        float k = Math.min(1, Mth.clamp((time - GodMotion.LIFT * 0.5f) / 18, 0, 1) * beat * (0.35f + 0.65f * life) + knock * 0.6f);
        rig.tint(stack, buffers.getBuffer(GLOW), over, Math.max(detail, 6), k, k, k);
        stack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(PillarEntity e) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
