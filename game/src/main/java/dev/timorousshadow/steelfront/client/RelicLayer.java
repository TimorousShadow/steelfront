package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.relic.RelicState;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

public class RelicLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final int[] FLAGS = {RelicState.SUIT, RelicState.WINGS, RelicState.BOOTS, RelicState.HELM, RelicState.STORM, RelicState.GIANT | RelicState.TINY};
    private static final String[] MESHES = {"aegis_suit", "icarus_wings", "hermes_boots", "helm_of_hades", "storm_cloak", "titan_belt"};

    public RelicLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack stack, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limb, float amount, float partial, float age, float yaw, float pitch) {
        int mask = RelicState.mask(player);
        if (mask == 0 || Vault.sealed() || player.isInvisible() || player.isSpectator()) {
            return;
        }
        PlayerModel<AbstractClientPlayer> model = getParentModel();
        float up = (System.currentTimeMillis() - RelicState.SINCE.getOrDefault(player.getUUID(), 0L)) / 1000f;
        float beat = Mth.sin(age * (player.onGround() ? 0.08f : 0.42f)) * (player.onGround() ? 5 : 26), sway = 6 + Math.min(1, amount) * 34 + Mth.sin(age * 0.1f) * 2.5f;
        for (int i = 0; i < FLAGS.length; i++) {
            if ((mask & FLAGS[i]) == 0) {
                continue;
            }
            boolean suit = i == 0;
            MeshModel mesh = MeshModel.get(MESHES[i]);
            for (MeshModel.Part part : mesh.parts.get(mesh.root).children) {
                ModelPart bone = switch (part.name) {
                    case "head" -> model.head;
                    case "right_arm" -> model.rightArm;
                    case "left_arm" -> model.leftArm;
                    case "right_leg" -> model.rightLeg;
                    case "left_leg" -> model.leftLeg;
                    default -> model.body;
                };
                stack.pushPose();
                bone.translateAndRotate(stack);
                stack.mulPose(Axis.ZP.rotationDegrees(180));
                stack.scale(1 / 16f, 1 / 16f, 1 / 16f);
                stack.translate(-part.pivot[0], -part.pivot[1], -part.pivot[2]);
                mesh.render(part.name, stack, buffers.getBuffer(mesh.layer), light, OverlayTexture.pack(0, player.hurtTime > 0), 1, (p, pose) -> {
                    if (suit && p.startsWith("fit_")) {
                        int turn = p.charAt(4) - 'a';
                        float k = Mth.clamp((up - turn * 0.1f) / 0.32f, 0, 1), away = (1 - k) * (1 - k);
                        if (k <= 0) {
                            pose.scale(0, 0, 0);
                        } else if (away > 0) {
                            pose.translate((turn % 3 - 1) * 9 * away, (turn % 2 * 2 - 1) * 5 * away, (turn % 4 < 2 ? 16 : -16) * away);
                            pose.mulPose(Axis.YP.rotationDegrees(150 * away));
                        }
                    } else if (p.equals("cape")) {
                        pose.mulPose(Axis.XP.rotationDegrees(-sway));
                    } else if (p.equals("wing_l")) {
                        pose.mulPose(Axis.YP.rotationDegrees(-beat - 14));
                    } else if (p.equals("wing_r")) {
                        pose.mulPose(Axis.YP.rotationDegrees(beat + 14));
                    }
                });
                stack.popPose();
            }
        }
    }
}
