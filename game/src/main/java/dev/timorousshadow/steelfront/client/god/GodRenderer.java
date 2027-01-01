package dev.timorousshadow.steelfront.client.god;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.client.MeshModel;
import dev.timorousshadow.steelfront.client.Quality;
import dev.timorousshadow.steelfront.client.Vault;
import dev.timorousshadow.steelfront.god.GodEntity;
import dev.timorousshadow.steelfront.god.Pose;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;

public class GodRenderer extends EntityRenderer<GodEntity> {
    static final RenderType SAND = RenderType.entityCutoutNoCull(new ResourceLocation("textures/block/sand.png"));
    private static final RenderType SKIN = layer("osiris"), CRACK = RenderType.eyes(picture("osiris_crack")), BURN = RenderType.eyes(picture("osiris_burn"));
    private static final ResourceLocation SHIMMER = picture("god_shield");
    private final Map<GodEntity, GodMotion.Mind> minds = new WeakHashMap<>();
    private final GodMotion.Input in = new GodMotion.Input();

    public GodRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 3.4f;
    }

    static ResourceLocation picture(String id) {
        return Steelfront.id("textures/mesh/" + id + ".png");
    }

    static RenderType layer(String id) {
        return RenderType.entityCutoutNoCull(picture(id));
    }

    static float detail(Vec3 at) {
        double far = net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(at);
        return (float) (Quality.pixel() * Math.max(0, far - 12) / MeshModel.zoom / 32);
    }

    private void read(GodEntity e, float partial) {
        Vec3 at = e.getPosition(partial);
        in.pose = e.pose();
        in.mark = e.since;
        in.age = Math.max(0, e.tickCount - e.since + partial);
        in.time = e.tickCount + partial;
        in.x = at.x;
        in.y = at.y;
        in.z = at.z;
        in.walk = Mth.lerp(partial, e.walkOld, e.walk);
        in.speed = e.walk - e.walkOld;
        in.yaw = Mth.rotLerp(partial, e.yRotO, e.getYRot());
        double dx = e.getX() - e.xo, dz = e.getZ() - e.zo;
        if (in.speed > 0.01f) {
            in.course = Mth.wrapDegrees((float) Math.toDegrees(Mth.atan2(-dx, dz)) - in.yaw);
        }
        in.phase = e.phase();
        in.shield = e.shield();
        in.speaking = GodHud.speaking;
        Player near = e.level().getNearestPlayer(e, 90);
        in.seeX = in.seeY = 0;
        if (near != null) {
            Vec3 to = near.getEyePosition(partial).subtract(at.x, at.y + 16.6, at.z);
            in.seeX = Mth.clamp((float) Math.toDegrees(Mth.atan2(to.y, to.horizontalDistance())), -34, 26);
            float side = Mth.wrapDegrees((float) Math.toDegrees(Mth.atan2(-to.x, to.z)) - in.yaw);
            in.seeY = Math.abs(side) > 130 ? 0 : Mth.clamp(-side, -52, 52);
        }
    }

    @Override
    public void render(GodEntity e, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        if (Vault.sealed()) {
            return;
        }
        GodRig rig = GodRig.get("osiris");
        GodMotion.Mind mind = minds.computeIfAbsent(e, k -> new GodMotion.Mind());
        read(e, partial);
        GodMotion.pose(rig, mind, in);
        float crust = 0, fall = 0, age = in.age, time = in.time;
        if (in.pose == Pose.RISE) {
            crust = 1.05f - Mth.clamp((age - 62) / 27, 0, 1) * 1.1f;
        } else if (in.pose == Pose.DEATH) {
            crust = Mth.clamp((age - 82) / 74, 0, 1) * 1.05f;
            fall = Mth.clamp((age - 106) / 92, 0, 1) * 1.36f;
        }
        float detail = detail(new Vec3(in.x, in.y + 11, in.z)), glow = Mth.clamp(mind.shown[GodMotion.E], 0.12f, 1);
        int over = OverlayTexture.NO_OVERLAY;
        stack.pushPose();
        stack.mulPose(Axis.YP.rotationDegrees(180 - mind.yaw));
        stack.scale(1 / 16f, 1 / 16f, 1 / 16f);
        if (crust > 0 || fall > 0) {
            rig.melt(stack, buffers.getBuffer(SKIN), light, over, detail, glow, crust, fall, 0, false);
            rig.melt(stack, buffers.getBuffer(SAND), light, over, detail, glow, crust, fall, 0, true);
            stack.popPose();
            return;
        }
        rig.draw(stack, buffers.getBuffer(SKIN), light, over, detail, glow);
        float worn = Mth.clamp(mind.heat, 0, 1), burn = Mth.clamp(mind.heat - 1, 0, 1), rage = Mth.clamp(mind.shown[GodMotion.E] - 1, 0, 1);
        float beat = 0.72f + 0.2f * Mth.sin(time * 0.13f) + 0.08f * Mth.sin(time * 0.57f) + rage * 0.3f;
        if (worn * (1 - burn) > 0.03f) {
            float k = Math.min(1, worn * (1 - burn) * beat);
            rig.tint(stack, buffers.getBuffer(CRACK), over, Math.max(detail, 2), k, k, k);
        }
        if (burn > 0.03f) {
            float k = Math.min(1, burn * (beat + 0.12f));
            rig.tint(stack, buffers.getBuffer(BURN), over, Math.max(detail, 2), k, k * 0.94f, k * 0.82f);
        }
        if (mind.guard > 0.03f) {
            float k = mind.guard * (0.42f + 0.14f * Mth.sin(time * 0.21f));
            rig.skin(stack, buffers.getBuffer(RenderType.energySwirl(SHIMMER, time * 0.0016f % 1, time * 0.006f % 1)), over, Math.max(detail, Quality.now() == Quality.LOW ? 16 : 7), 1.3f + 0.5f * Mth.sin(time * 0.16f), 72, k, k * 0.86f, k * 0.5f);
        }
        stack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(GodEntity e) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
