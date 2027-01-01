package dev.timorousshadow.steelfront.client.god;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.client.Vault;
import dev.timorousshadow.steelfront.god.GuardEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;

public class GuardRenderer extends EntityRenderer<GuardEntity> {
    private static final RenderType SKIN = GodRenderer.layer("sand_guard");
    private static final float STEP = Mth.TWO_PI / (4 * 1.65f);
    private final Map<GuardEntity, float[]> minds = new WeakHashMap<>();

    public GuardRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.5f;
    }

    @Override
    public void render(GuardEntity e, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        if (Vault.sealed()) {
            return;
        }
        GodRig rig = GodRig.get("sand_guard");
        float time = e.tickCount + partial, anim = e.getAttackAnim(partial);
        float[] m = minds.computeIfAbsent(e, k -> new float[]{time, 0, -99, 0});
        float dt = Mth.clamp(time - m[0], 0, 4);
        m[0] = time;
        m[1] += ((e.isAggressive() ? 1 : 0) - m[1]) * (1 - (float) Math.exp(-0.25f * dt));
        if (anim > 0 && (m[3] == 0 || anim < m[3]) && time - m[2] > 5) {
            m[2] = time;
        }
        m[3] = anim;
        float body = Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot), head = Mth.wrapDegrees(Mth.rotLerp(partial, e.yHeadRotO, e.yHeadRot) - body);
        float pace = Math.min(1, e.walkAnimation.speed(partial) * 2.4f), dead = e.deathTime > 0 ? e.deathTime + partial : 0;
        GodMotion.guard(rig, time + e.getId() * 7, e.walkAnimation.position(partial) * STEP, pace, m[1], time - m[2], Mth.clamp(-Mth.lerp(partial, e.xRotO, e.getXRot()), -40, 40), Mth.clamp(-head, -60, 60), GodMotion.soft(time / 20));
        float crust = dead > 0 ? dead / 9 : 1.1f - Mth.clamp((time - 12) / 14, 0, 1) * 1.15f, fall = dead > 0 ? Mth.clamp((dead - 3) / 16, 0, 1) * 1.36f : 0;
        float detail = GodRenderer.detail(e.position().add(0, 1, 0));
        int over = LivingEntityRenderer.getOverlayCoords(e, 0);
        stack.pushPose();
        stack.mulPose(Axis.YP.rotationDegrees(180 - body));
        stack.scale(1 / 16f, 1 / 16f, 1 / 16f);
        if (crust > 0 || fall > 0) {
            rig.melt(stack, buffers.getBuffer(SKIN), light, over, detail, 1, crust, fall, 0, false);
            rig.melt(stack, buffers.getBuffer(GodRenderer.SAND), light, over, detail, 1, crust, fall, 0, true);
        } else {
            rig.draw(stack, buffers.getBuffer(SKIN), light, over, detail, 0.86f + 0.14f * Mth.sin(time * 0.2f));
        }
        stack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(GuardEntity e) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
