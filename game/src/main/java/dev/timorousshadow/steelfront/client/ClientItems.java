package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.item.GunItem;
import dev.timorousshadow.steelfront.item.VehicleKitItem;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class ClientItems {
    private static BlockEntityWithoutLevelRenderer renderer;

    private ClientItems() {
    }

    public static void attach(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new Renderer();
                }
                return renderer;
            }

            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
                return stack.getItem() instanceof GunItem ? HumanoidModel.ArmPose.BOW_AND_ARROW : null;
            }

            @Override
            public boolean applyForgeHandTransform(PoseStack stack, LocalPlayer player, HumanoidArm arm, ItemStack item, float partial, float equip, float swing) {
                if (!(item.getItem() instanceof GunItem gun)) {
                    return false;
                }
                float aim = GunControl.aim(partial);
                float kick = GunControl.kick(partial);
                float run = GunControl.sprint(partial) * (1 - aim);
                float reload = GunControl.reload(item, gun, partial);
                float tilt = Mth.sin(Math.min(1, reload * 1.6f) * Mth.PI * 0.5f) * Mth.clamp((1 - reload) * 5, 0, 1);
                float side = arm == HumanoidArm.RIGHT ? 1 : -1;
                float breathe = Mth.sin((player.tickCount + partial) * 0.07f) * 0.004f * (1 - aim * 0.8f);
                stack.translate(Mth.lerp(aim, 0.24f, 0) * side, Mth.lerp(aim, -0.33f, -gun.spec.aim[1] / 32) + breathe - equip * 0.7f, Mth.lerp(aim, -0.5f, -0.34f));
                stack.translate(-0.06f * run * side, -0.05f * run, 0.04f * run);
                stack.mulPose(Axis.YP.rotationDegrees((2.5f * (1 - aim) + 38 * run + 14 * tilt) * side));
                stack.mulPose(Axis.XP.rotationDegrees(-14 * run + 16 * tilt));
                stack.mulPose(Axis.ZP.rotationDegrees((24 * tilt + 8 * run) * side));
                stack.translate(-0.1f * tilt * side, 0.21f * tilt, -0.16f * tilt);
                stack.translate(0, 0, kick * Mth.lerp(aim, 0.055f, 0.03f));
                stack.mulPose(Axis.XP.rotationDegrees(kick * Mth.lerp(aim, 3.2f, 0.7f)));
                return true;
            }
        });
    }

    private static class Renderer extends BlockEntityWithoutLevelRenderer {
        Renderer() {
            super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        }

        @Override
        public void renderByItem(ItemStack item, ItemDisplayContext context, PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
            if (Vault.sealed() || item.hasTag() && item.getTag().getBoolean("Away") && context != ItemDisplayContext.GUI) {
                return;
            }
            String id = ForgeRegistries.ITEMS.getKey(item.getItem()).getPath();
            MeshModel mesh = MeshModel.get(id);
            VertexConsumer out = buffers.getBuffer(mesh.layer);
            stack.pushPose();
            stack.translate(0.5, 0.5, 0.5);
            if (item.getItem() instanceof VehicleKitItem) {
                float s = Math.min(1, Specs.VEHICLES.get(id).plan * 1.7f) / 104f;
                stack.scale(s, s, s);
                stack.translate(0, -24, -6);
                VehicleRenderer.draw(mesh, stack, out, light, 1, 0, 0, 0, 0, 0);
                if (mesh.track != null) {
                    mesh.renderTrack(-1, 0, stack, out, light, overlay, 1);
                    mesh.renderTrack(1, 0, stack, out, light, overlay, 1);
                }
            } else if (mesh.gun && context.firstPerson()) {
                firstPerson((GunItem) item.getItem(), item, mesh, stack, out, buffers, light, overlay);
            } else if (mesh.gun && (context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)) {
                stack.scale(1 / 26f, 1 / 26f, 1 / 26f);
                mesh.render("root", stack, out, light, overlay, 1, (part, pose) -> {
                });
            } else {
                float s = mesh.scale * (context.firstPerson() ? 0.6f : 1);
                stack.scale(s, s, s);
                stack.translate(-mesh.centre[0], -mesh.centre[1], -mesh.centre[2]);
                boolean third = context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
                boolean worn = third || context.firstPerson() && Pocket.worn();
                mesh.render("root", stack, out, light, overlay, 1, (part, pose) -> {
                    if (worn && part.equals("loose")) {
                        pose.scale(0, 0, 0);
                    }
                });
            }
            stack.popPose();
        }

        private void firstPerson(GunItem gun, ItemStack item, MeshModel mesh, PoseStack stack, VertexConsumer out, MultiBufferSource buffers, int light, int overlay) {
            float partial = Minecraft.getInstance().getFrameTime();
            float reload = GunControl.reload(item, gun, partial);
            float kick = GunControl.kick(partial);
            float drop = reload <= 0 || reload >= 1 ? 0 : reload < 0.3f ? reload / 0.3f : reload < 0.66f ? 1 - (reload - 0.3f) / 0.36f : 0;
            float smooth = drop * drop * (3 - 2 * drop);
            stack.scale(1 / 32f, 1 / 32f, 1 / 32f);
            mesh.render("root", stack, out, light, overlay, 1, (part, pose) -> {
                if (part.equals("mag")) {
                    pose.translate(-1.5f * smooth, -15 * smooth, 2 * smooth);
                } else if (part.equals("bolt")) {
                    float pull = reload > 0.76f && reload < 0.94f ? Mth.sin((reload - 0.76f) / 0.18f * Mth.PI) * 2.6f : kick * 1.2f;
                    pose.translate(0, 0, pull);
                }
            });
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null || player.isInvisible()) {
                return;
            }
            PlayerRenderer body = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
            arm(stack, new Vector3f(0.2f, -1.2f, 4.6f), new Vector3f(0.32f, -0.42f, 0.85f), 6 / 16f, () -> {
                body.renderRightHand(stack, buffers, light, player);
                GearLayer.arm(stack, buffers, light, player, true);
            });
            float reach = Mth.clamp(reload * 8, 0, 1) * Mth.clamp((1 - reload) * 8, 0, 1);
            Vector3f grip = new Vector3f(-0.3f, 2.2f, -7.5f).lerp(new Vector3f(-0.8f - 1.5f * smooth, -2.6f - 15 * smooth, -0.4f + 2 * smooth), reach);
            arm(stack, grip, new Vector3f(-0.42f, -0.62f, 0.66f), -6 / 16f, () -> {
                body.renderLeftHand(stack, buffers, light, player);
                GearLayer.arm(stack, buffers, light, player, false);
            });
        }

        private static void arm(PoseStack stack, Vector3f hand, Vector3f toShoulder, float x, Runnable draw) {
            stack.pushPose();
            stack.translate(hand.x, hand.y, hand.z);
            stack.mulPose(new Quaternionf().rotationTo(new Vector3f(0, -1, 0), toShoulder.normalize()));
            stack.scale(11, 14, 11);
            stack.translate(x, -11.5f / 16, 0);
            draw.run();
            stack.popPose();
        }
    }
}
