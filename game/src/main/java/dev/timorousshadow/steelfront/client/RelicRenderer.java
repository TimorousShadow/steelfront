package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.relic.RelicEntity;
import net.minecraft.Util;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class RelicRenderer extends EntityRenderer<RelicEntity> {
    public RelicRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static void mesh(String id, PoseStack stack, MultiBufferSource buffers, int light, float scale) {
        MeshModel mesh = MeshModel.get(id);
        stack.scale(scale / 16, scale / 16, scale / 16);
        stack.translate(-mesh.centre[0], -mesh.centre[1], -mesh.centre[2]);
        mesh.render(mesh.root, stack, buffers.getBuffer(mesh.layer), light, OverlayTexture.NO_OVERLAY, 1, (p, pose) -> {
        });
    }

    @Override
    public void render(RelicEntity e, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        if (Vault.sealed()) {
            return;
        }
        float age = e.tickCount + partial, size = e.size();
        double time = Util.getMillis() % 1000000 / 1000.0;
        stack.pushPose();
        Vec3 x = new Vec3(1, 0, 0), y = new Vec3(0, 1, 0), z = new Vec3(0, 0, 1);
        switch (e.kind()) {
            case HAMMER -> {
                stack.translate(0, 0.3, 0);
                stack.mulPose(Axis.YP.rotationDegrees(180 - e.getYRot()));
                stack.mulPose(Axis.XP.rotationDegrees(-age * 46));
                mesh("mjolnir", stack, buffers, LightTexture.FULL_BRIGHT, 1.1f);
            }
            case REST -> {
                stack.mulPose(Axis.YP.rotationDegrees(180 - e.getYRot()));
                stack.mulPose(Axis.ZP.rotationDegrees(180));
                MeshModel mesh = MeshModel.get("mjolnir");
                stack.scale(1.1f / 16, 1.1f / 16, 1.1f / 16);
                stack.translate(-mesh.centre[0], -MeshTop.of("mjolnir"), -mesh.centre[2]);
                mesh.render(mesh.root, stack, buffers.getBuffer(mesh.layer), light, OverlayTexture.NO_OVERLAY, 1, (p, pose) -> {
                });
            }
            case SPEAR -> {
                stack.mulPose(Axis.YP.rotationDegrees(180 - e.getYRot()));
                stack.mulPose(Axis.XP.rotationDegrees(-e.getXRot() - 90));
                mesh("gungnir", stack, buffers, LightTexture.FULL_BRIGHT, 1.3f);
            }
            case METEOR -> {
                stack.mulPose(Axis.YP.rotationDegrees(age * 17));
                stack.mulPose(Axis.XP.rotationDegrees(age * 23));
                mesh("meteor", stack, buffers, LightTexture.FULL_BRIGHT, size);
            }
            default -> {
            }
        }
        stack.popPose();
        Matrix4f m = stack.last().pose();
        switch (e.kind()) {
            case HOLE -> {
                Vec3 to = entityRenderDispatcher.camera.getPosition().subtract(e.getPosition(partial)).normalize(), u = to.cross(y).normalize(), v = to.cross(u);
                RelicFx.ball(buffers.getBuffer(RelicFx.Light.SOLID), m, Vec3.ZERO, size, 0x000000, 1, false);
                VertexConsumer disc = buffers.getBuffer(RelicFx.Light.SOLID);
                Vec3 tilt = new Vec3(0, 0.28, 1).normalize();
                RelicFx.ring(disc, m, Vec3.ZERO, x, tilt, size * 1.35, size * 2.1, 0xFFC070, 0.95f, 0.8f);
                RelicFx.ring(disc, m, Vec3.ZERO, x, tilt, size * 2.1, size * 2.9, 0xE0602A, 0.8f, 0.45f);
                RelicFx.ring(disc, m, Vec3.ZERO, x, tilt, size * 2.9, size * 3.8, 0x7A2FB8, 0.45f, 0);
                VertexConsumer out = buffers.getBuffer(RelicFx.Light.GLOW);
                RelicFx.ring(out, m, Vec3.ZERO, u, v, size * 1.01, size * 1.12, 0xFFC890, 0.9f, 0);
                RelicFx.ring(out, m, Vec3.ZERO, u, v, size * 1.1, size * 1.9, 0x6A30B0, 0.35f, 0);
                for (int i = 0; i < 4; i++) {
                    double beat = (time * 0.7 + i / 4.0) % 1, r = size * (3.6 - 2.2 * beat);
                    RelicFx.ring(out, m, new Vec3(0, 0.02, 0), x, tilt, r - size * 0.12, r, 0xFF9A50, 0, (float) (0.45 * Math.sin(beat * Math.PI)));
                }
            }
            case LIGHT -> {
                VertexConsumer out = buffers.getBuffer(RelicFx.Light.GLOW);
                Vec3 side = Vec3.directionFromRotation(0, e.getYRot() + 90), way = Vec3.directionFromRotation(e.getXRot(), e.getYRot()), up = side.cross(way);
                Vec3 across = side.scale(0.92).add(up.scale(0.4));
                for (int i = 0; i < 22; i++) {
                    double a = (i / 22.0 - 0.5) * 2.5, b = ((i + 1) / 22.0 - 0.5) * 2.5;
                    double fa = Math.cos(a / 2.5 * Math.PI), fb = Math.cos(b / 2.5 * Math.PI);
                    Vec3 p = across.scale(Math.sin(a) * size).add(way.scale(Math.cos(a) * size - size)), q = across.scale(Math.sin(b) * size).add(way.scale(Math.cos(b) * size - size));
                    RelicFx.dot(out, m, p, 0xFFFFFF, (float) fa);
                    RelicFx.dot(out, m, q, 0xFFFFFF, (float) fb);
                    RelicFx.dot(out, m, q.subtract(way.scale(1.5 * fb)), 0xFFC850, 0);
                    RelicFx.dot(out, m, p.subtract(way.scale(1.5 * fa)), 0xFFC850, 0);
                    RelicFx.dot(out, m, p.add(up.scale(0.28 * fa)), 0xFFE08A, 0);
                    RelicFx.dot(out, m, q.add(up.scale(0.28 * fb)), 0xFFE08A, 0);
                    RelicFx.dot(out, m, q.subtract(up.scale(0.02)), 0xFFE08A, (float) fb);
                    RelicFx.dot(out, m, p.subtract(up.scale(0.02)), 0xFFE08A, (float) fa);
                }
            }
            case TIDE -> wave(e, m, stack.last().normal(), buffers.getBuffer(net.minecraft.client.renderer.Sheets.translucentCullBlockSheet()), size, time, light);
            case METEOR -> {
                VertexConsumer out = buffers.getBuffer(RelicFx.Light.GLOW);
                Vec3 tail = e.getDeltaMovement().lengthSqr() > 0.01 ? e.getDeltaMovement() : e.position().subtract(new Vec3(e.xo, e.yo, e.zo));
                tail = tail.lengthSqr() < 0.01 ? new Vec3(0, 1, 0) : tail.normalize().scale(-1);
                RelicFx.ball(out, m, Vec3.ZERO, size * 0.62, 0xFF7A30, 0.55f, true);
                Vec3 to = entityRenderDispatcher.camera.getPosition().subtract(e.getPosition(partial)), side = tail.cross(to).normalize();
                for (int i = 0; i < 3; i++) {
                    double w = size * (0.62 - i * 0.18), len = size * (7 - i * 1.6);
                    int c = i == 0 ? 0xFF4A18 : i == 1 ? 0xFF9A30 : 0xFFF0B0;
                    for (int s = -1; s <= 1; s += 2) {
                        RelicFx.dot(out, m, side.scale(w * s), c, 0);
                        RelicFx.dot(out, m, Vec3.ZERO, c, 0.8f);
                        RelicFx.dot(out, m, tail.scale(len), c, 0);
                        RelicFx.dot(out, m, tail.scale(len), c, 0);
                    }
                }
            }
            case PORTAL -> {
                float open = Math.min(1, age / 10f) * Math.min(1, Math.max(0, (1200 - age) / 10f));
                Vec3 side = Vec3.directionFromRotation(0, e.getYRot() + 90).scale(1.05 * open), up = y.scale(1.45 * open), mid = new Vec3(0, 1.62, 0);
                VertexConsumer sky = buffers.getBuffer(net.minecraft.client.renderer.RenderType.endPortal());
                for (int i = 0; i < 48; i++) {
                    Vec3 a = mid.add(side.scale(Math.cos(Math.PI * i / 24))).add(up.scale(Math.sin(Math.PI * i / 24))), b = mid.add(side.scale(Math.cos(Math.PI * (i + 1) / 24))).add(up.scale(Math.sin(Math.PI * (i + 1) / 24)));
                    for (Vec3 v : new Vec3[]{mid, a, b, b, mid, b, a, a}) {
                        sky.vertex(m, (float) v.x, (float) v.y, (float) v.z).endVertex();
                    }
                }
                VertexConsumer out = buffers.getBuffer(RelicFx.Light.GLOW);
                Vec3 toward = entityRenderDispatcher.camera.getPosition().subtract(e.getPosition(partial)), face = Vec3.directionFromRotation(0, e.getYRot());
                Vec3 front = mid.add(face.scale(toward.dot(face) > 0 ? 0.06 : -0.06));
                RelicFx.ring(out, m, front, side, up, 0.92, 1, 0xFFB050, 0.2f, 1);
                RelicFx.ring(out, m, front, side, up, 1, 1.18, 0xFF7A20, 0.9f, 0);
                for (int arm = 0; arm < 5; arm++) {
                    for (int i = 0; i < 18; i++) {
                        double a = arm * Math.PI * 0.4 + i * 0.16 - time * 2.4, b = a + 0.16, p = 0.95 - i * 0.05, q = p - 0.05;
                        Vec3 u = front.add(side.scale(Math.cos(a) * p)).add(up.scale(Math.sin(a) * p)), v = front.add(side.scale(Math.cos(b) * q)).add(up.scale(Math.sin(b) * q));
                        Vec3 u2 = front.add(side.scale(Math.cos(a) * (p - 0.12))).add(up.scale(Math.sin(a) * (p - 0.12))), v2 = front.add(side.scale(Math.cos(b) * (q - 0.12))).add(up.scale(Math.sin(b) * (q - 0.12)));
                        float glow = 0.6f * (1 - i / 18f);
                        RelicFx.dot(out, m, u, 0xFFA040, glow);
                        RelicFx.dot(out, m, v, 0xFFA040, glow * 0.94f);
                        RelicFx.dot(out, m, v2, 0xB060FF, 0);
                        RelicFx.dot(out, m, u2, 0xB060FF, 0);
                    }
                }
            }
            default -> {
            }
        }
        super.render(e, yaw, partial, stack, buffers, light);
    }

    private static double height(float size, double across, double along, double time) {
        double wide = 1 - across * across / (size * size + 0.01);
        if (wide <= 0) {
            return 0;
        }
        double back = along > 0 ? 1 : Math.max(0, 1 + along / 7);
        return RelicShow.tall(size) * Math.sqrt(wide) * back * (0.94 + 0.06 * Math.sin(across * 1.1 + time * 9) + 0.05 * Math.sin(along * 1.7 - time * 7));
    }

    private static void face(VertexConsumer out, Matrix4f m, org.joml.Matrix3f n, net.minecraft.client.renderer.texture.TextureAtlasSprite sprite, Vec3 a, Vec3 b, Vec3 c, Vec3 d, Vec3 normal, int colour, float alpha, double rise, int light) {
        Vec3[] at = {a, b, c, d};
        double[][] uv = {{0, 8 * rise}, {8, 8 * rise}, {8, 0}, {0, 0}};
        for (int i = 0; i < 4; i++) {
            out.vertex(m, (float) at[i].x, (float) at[i].y, (float) at[i].z).color(colour >> 16 & 255, colour >> 8 & 255, colour & 255, (int) (alpha * 255))
                .uv(sprite.getU(uv[i][0]), sprite.getV(uv[i][1])).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, (float) normal.x, (float) normal.y, (float) normal.z).endVertex();
        }
    }

    private static void both(VertexConsumer out, Matrix4f m, org.joml.Matrix3f n, net.minecraft.client.renderer.texture.TextureAtlasSprite sprite, Vec3 a, Vec3 b, Vec3 c, Vec3 d, Vec3 normal, int colour, float alpha, double rise, int light) {
        face(out, m, n, sprite, a, b, c, d, normal, colour, alpha, rise, light);
        face(out, m, n, sprite, b, a, d, c, normal, colour, alpha, rise, light);
    }

    private static void wave(RelicEntity e, Matrix4f m, org.joml.Matrix3f n, VertexConsumer out, float size, double time, int light) {
        var atlas = net.minecraft.client.Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        var flow = atlas.apply(new ResourceLocation("block/water_flow"));
        var foam = atlas.apply(new ResourceLocation("block/powder_snow"));
        int tint = e.level().getBiome(e.blockPosition()).value().getWaterColor();
        Vec3 way = Vec3.directionFromRotation(0, e.getYRot()), side = new Vec3(-way.z, 0, way.x), up = new Vec3(0, 1, 0);
        int reach = (int) Math.ceil(size);
        for (int i = -reach; i < reach; i++) {
            double mid = i + 0.5;
            for (int j = -7; j <= 2; j++) {
                double h = height(size, mid, j, time), low = 0;
                if (h < 0.15) {
                    continue;
                }
                if (j > 0) {
                    low = h * (j == 1 ? 0.5 : 0.74);
                    h *= j == 1 ? 1 : 0.95;
                }
                Vec3 c00 = side.scale(i).add(way.scale(j)), c10 = c00.add(side), c01 = c00.add(way), c11 = c10.add(way);
                boolean crest = j >= 0;
                Vec3 y1 = up.scale(h), y0 = up.scale(low);
                both(out, m, n, crest ? foam : flow, c00.add(y1), c10.add(y1), c11.add(y1), c01.add(y1), up, crest ? 0xFFFFFF : tint, crest ? 0.95f : 0.8f, 1, light);
                if (j > 0) {
                    both(out, m, n, flow, c00.add(y0), c10.add(y0), c11.add(y0), c01.add(y0), up, tint, 0.85f, 1, light);
                }
                double[] near = {height(size, mid + 1, j, time), height(size, mid - 1, j, time), j == 2 ? 0 : j == 1 ? h * 0.74 : j == 0 ? h * 0.5 : h, j == -7 ? 0 : height(size, mid, j - 1, time)};
                Vec3[][] walls = {{c10, c11, side}, {c01, c00, side.scale(-1)}, {c11, c01, way}, {c00, c10, way.scale(-1)}};
                for (int w = 0; w < 4; w++) {
                    double from = Math.max(low, w == 2 && j < 2 ? 0 : Math.min(near[w], h));
                    double to = w == 2 && j < 2 ? near[2] : h;
                    if (w == 2 && j < 0) {
                        continue;
                    }
                    for (double y = from; y < to - 0.01; ) {
                        double next = Math.min(to, Math.floor(y + 1.0001));
                        boolean white = w == 2 && next > h - 0.9 || crest && next >= h - 0.3;
                        both(out, m, n, white ? foam : flow, walls[w][0].add(0, y, 0), walls[w][1].add(0, y, 0), walls[w][1].add(0, next, 0), walls[w][0].add(0, next, 0), walls[w][2], white ? 0xFFFFFF : tint, white ? 0.9f : 0.82f, next - y, light);
                        y = next;
                    }
                }
            }
        }
    }

    static final class MeshTop {
        private MeshTop() {
        }

        static float of(String id) {
            MeshModel mesh = MeshModel.get(id);
            return mesh.centre[1] * 2;
        }
    }

    @Override
    public ResourceLocation getTextureLocation(RelicEntity e) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
