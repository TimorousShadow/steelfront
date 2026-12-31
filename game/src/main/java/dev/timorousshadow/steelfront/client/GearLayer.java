package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.economy.Look;
import dev.timorousshadow.steelfront.gear.Gear;
import dev.timorousshadow.steelfront.net.CardPacket;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;

public class GearLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public static String[] preview;

    public GearLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack stack, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limb, float amount, float partial, float age, float yaw, float pitch) {
        if (Vault.sealed()) {
            return;
        }
        if (player.isInvisible() || player.isSpectator()) {
            return;
        }
        PlayerModel<AbstractClientPlayer> model = getParentModel();
        int overlay = OverlayTexture.pack(0, player.hurtTime > 0);
        String[] ids = preview != null && player == net.minecraft.client.Minecraft.getInstance().player ? preview : Gear.worn(player);
        if (preview == null) {
            ids = Gear.state(player, Gear.PLAIN) || dev.timorousshadow.steelfront.relic.RelicState.has(player, dev.timorousshadow.steelfront.relic.RelicState.SUIT) ? new String[0] : dressed(player, ids);
        }
        float sway = 5 + Math.min(1, amount) * 30 + Mth.sin(age * 0.08f) * 1.5f;
        MeshModel.near(preview != null ? 0 : Math.sqrt(net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().distanceToSqr(player)) - 2);
        for (String id : ids) {
            if (id.isEmpty()) {
                continue;
            }
            MeshModel mesh = MeshModel.get(id);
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
                draw(mesh, part, stack, buffers, light, overlay, sway);
                stack.popPose();
            }
        }
        if (Gear.state(player, Gear.MUSIC) && preview == null) {
            Earphones.draw(model, player, stack, buffers, light, overlay);
        }
        if (Gear.state(player, Gear.CHUTE) && preview == null) {
            MeshModel mesh = MeshModel.get("parachute");
            float swing = Mth.sin(age * 0.09f) * 5;
            stack.pushPose();
            stack.mulPose(Axis.ZP.rotationDegrees(180 + swing));
            stack.mulPose(Axis.XP.rotationDegrees(Mth.cos(age * 0.07f) * 4));
            stack.scale(1 / 16f, 1 / 16f, 1 / 16f);
            stack.translate(0, -24, 0);
            mesh.render(mesh.root, stack, buffers.getBuffer(mesh.layer), light, OverlayTexture.NO_OVERLAY, 1, (p, pose) -> {
            });
            stack.popPose();
        }
        MeshModel.full();
    }

    static boolean covers(net.minecraft.world.entity.player.Player player) {
        if (!(player instanceof AbstractClientPlayer who)) {
            return false;
        }
        String[] ids = Gear.worn(who);
        if (!ids[Gear.Slot.BACK.ordinal()].isEmpty()) {
            return true;
        }
        String[] all = dressed(who, ids);
        return all.length > ids.length && !all[all.length - 1].isEmpty();
    }

    static float tall(net.minecraft.world.entity.player.Player player) {
        if (!(player instanceof AbstractClientPlayer who)) {
            return 0;
        }
        float most = 0;
        for (String id : dressed(who, Gear.worn(who))) {
            Look look = Look.ALL.get(id);
            most = look == null ? most : Math.max(most, look.tall);
        }
        return most * 0.0586f;
    }

    private static String[] dressed(AbstractClientPlayer player, String[] ids) {
        CardPacket.Card card = CardPacket.KNOWN.get(player.getUUID());
        if (card == null || card.looks().isEmpty()) {
            return ids;
        }
        Look hat = ids[Gear.Slot.HEAD.ordinal()].isEmpty() && player.getItemBySlot(EquipmentSlot.HEAD).isEmpty() ? Look.find(card.looks(), Look.Kind.HAT) : null;
        Look back = ids[Gear.Slot.BACK.ordinal()].isEmpty() && !player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA) && !Gear.state(player, Gear.CHUTE) ? Look.find(card.looks(), Look.Kind.BACK) : null;
        if (hat == null && back == null) {
            return ids;
        }
        String[] all = java.util.Arrays.copyOf(ids, ids.length + 2);
        all[ids.length] = hat == null ? "" : hat.id;
        all[ids.length + 1] = back == null ? "" : back.id;
        return all;
    }

    static void draw(MeshModel mesh, MeshModel.Part part, PoseStack stack, MultiBufferSource buffers, int light, int overlay, float sway) {
        stack.mulPose(Axis.ZP.rotationDegrees(180));
        stack.scale(1 / 16f, 1 / 16f, 1 / 16f);
        stack.translate(-part.pivot[0], -part.pivot[1], -part.pivot[2]);
        mesh.render(part.name, stack, buffers.getBuffer(mesh.layer), light, overlay, 1, (p, pose) -> {
            if (p.equals("cape")) {
                pose.mulPose(Axis.XP.rotationDegrees(-sway));
            }
        });
    }

    public static void arm(PoseStack stack, MultiBufferSource buffers, int light, AbstractClientPlayer player, boolean right) {
        if (Vault.sealed()) {
            return;
        }
        if (Gear.state(player, Gear.PLAIN)) {
            return;
        }
        String name = right ? "right_arm" : "left_arm";
        for (String id : Gear.worn(player)) {
            MeshModel mesh = id.isEmpty() ? null : MeshModel.get(id);
            if (mesh != null && mesh.parts.containsKey(name)) {
                stack.pushPose();
                stack.translate((right ? -5 : 5) / 16f, 2 / 16f, 0);
                stack.mulPose(Axis.ZP.rotation(right ? 0.1f : -0.1f));
                draw(mesh, mesh.parts.get(name), stack, buffers, light, OverlayTexture.NO_OVERLAY, 0);
                stack.popPose();
            }
        }
    }
}
