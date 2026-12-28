package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.tech.ComputerEntity;
import dev.timorousshadow.steelfront.tech.DecorBlock;
import dev.timorousshadow.steelfront.tech.ScreenEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.joml.Matrix4f;

public class ScreenRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {
    private final Font font;

    public ScreenRenderer(BlockEntityRendererProvider.Context context) {
        font = context.getFont();
    }

    private void text(String text, float x, float y, float size, int colour, PoseStack stack, MultiBufferSource buffers) {
        stack.pushPose();
        stack.translate(x, y, 0.5);
        stack.scale(size, size, 1);
        font.drawInBatch(text, 0, 0, colour, false, stack.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        stack.popPose();
    }

    private static void face(BlockEntity be, PoseStack stack, float up, float out, float wide, float units, float high) {
        stack.translate(0.5, 0.5 + up, 0.5);
        stack.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(DecorBlock.FACING).toYRot()));
        stack.translate(0, 0, out);
        float s = wide / units;
        stack.scale(s, -s, s);
        stack.translate(-units / 2, -high / 2, 0);
    }

    private void flag(ScreenEntity screen, PoseStack stack, MultiBufferSource buffers) {
        stack.translate(0.5, 1.95, 0.5);
        stack.mulPose(Axis.YP.rotationDegrees(-screen.getBlockState().getValue(DecorBlock.FACING).toYRot()));
        stack.translate(0.07, 0, 0);
        stack.scale(1 / 48f, -1 / 48f, 1 / 48f);
        float time = (System.currentTimeMillis() % 100000) / 260f;
        VertexConsumer out = buffers.getBuffer(RenderType.textBackground());
        for (int side = 0; side < 2; side++) {
            Matrix4f m = stack.last().pose();
            for (int i = 0; i < 12; i++) {
                float wave = (float) Math.sin(time - i * 0.6f) * i * 0.35f;
                float shade = 0.86f + 0.14f * (float) Math.cos(time - i * 0.6f);
                int r = (int) ((screen.tint >> 16 & 255) * shade), g = (int) ((screen.tint >> 8 & 255) * shade), b = (int) ((screen.tint & 255) * shade);
                DisplayRenderer.quad(out, m, side == 0 ? i * 4 : -i * 4 - 4, 0, 4.02f, 30, side == 0 ? wave : -wave, 0xFF000000 | r << 16 | g << 8 | b);
            }
            stack.mulPose(Axis.YP.rotationDegrees(180));
        }
        String tag = screen.text[0];
        if (!tag.isEmpty()) {
            float size = Math.min(1.6f, 36f / Math.max(1, font.width(tag)));
            stack.translate(0, 0, 4.4);
            text(tag, 24 - font.width(tag) * size / 2, 15 - 4 * size, size, 0xFFFFFFFF, stack, buffers);
            stack.translate(0, 0, -8.8);
            stack.mulPose(Axis.YP.rotationDegrees(180));
            text(tag, -24 - font.width(tag) * size / 2, 15 - 4 * size, size, 0xFFFFFFFF, stack, buffers);
        }
    }

    @Override
    public void render(T be, float partial, PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
        stack.pushPose();
        if (be instanceof ScreenEntity screen && screen.getBlockState().getBlock() instanceof dev.timorousshadow.steelfront.build.SignBlock sign) {
            if (sign.flag) {
                flag(screen, stack, buffers);
            } else {
                face(be, stack, 0, -0.36f, 1, 84, 72);
                for (int i = 0; i < ScreenEntity.LINES; i++) {
                    String line = screen.text[i];
                    float size = Math.min(1.5f, 80f / Math.max(1, font.width(line)));
                    text(line, 42 - font.width(line) * size / 2, 10 + i * 17 - 4 * size, size, 0xFF000000 | screen.tint, stack, buffers);
                }
            }
        } else if (be instanceof ScreenEntity screen) {
            face(be, stack, 0, -0.37f, 14 / 16f, 84, 72);
            Matrix4f m = stack.last().pose();
            VertexConsumer out = buffers.getBuffer(RenderType.textBackground());
            DisplayRenderer.quad(out, m, 0, 0, 84, 72, 0, 0xFF111318);
            DisplayRenderer.quad(out, m, 0, 0, 84, 17, 0.1f, ScreenEntity.COLOURS[screen.colour]);
            DisplayRenderer.quad(out, m, 0, 70, 84, 2, 0.1f, ScreenEntity.COLOURS[screen.colour]);
            for (int i = 0; i < ScreenEntity.LINES; i++) {
                String line = screen.text[i];
                float size = Math.min(1, 78f / Math.max(1, font.width(line)));
                text(line, 42 - font.width(line) * size / 2, (i == 0 ? 9 : 14 + i * 14) - 4 * size, size, i == 0 ? 0xFFFFFFFF : 0xFFD6D5DE, stack, buffers);
            }
        } else if (be instanceof ComputerEntity c) {
            face(be, stack, 0.0469f, 0.012f, 12 / 16f, 104, 73.7f);
            Matrix4f m = stack.last().pose();
            VertexConsumer out = buffers.getBuffer(RenderType.textBackground());
            int accent = c.alert ? 0xFFE23022 : 0xFF4257E8;
            DisplayRenderer.quad(out, m, 0, 0, 104, 73.7f, 0, 0xFF111318);
            DisplayRenderer.quad(out, m, 0, 0, 104, 13, 0.1f, c.alert ? 0xFF7A1A12 : 0xFF23262F);
            DisplayRenderer.quad(out, m, 0, 13, 104, 1, 0.1f, accent);
            int n = c.past.length;
            for (int i = 0; i < n; i++) {
                float high = 1 + c.past[i] / 1000f * 20;
                DisplayRenderer.quad(out, m, 102 - (n - i) * 98f / ComputerEntity.PAST, 70 - high, 98f / ComputerEntity.PAST, high, 0.1f, 0xFF2C3E9E);
                DisplayRenderer.quad(out, m, 102 - (n - i) * 98f / ComputerEntity.PAST, 70 - high, 98f / ComputerEntity.PAST, 1, 0.2f, 0xFF7F91FF);
            }
            text(c.alert ? "ALARM" : "Control", 5, 3, 1, 0xFFFFFFFF, stack, buffers);
            String share = c.room == 0 ? "" : Math.round(c.charge() * 100) + "%";
            text(share, 99 - font.width(share), 3, 1, 0xFFFFFFFF, stack, buffers);
            String[][] lines = {{"Made", c.made + " FE/t"}, {"Used", c.used + " FE/t"}, {c.units > 0 ? "Core" : "Running", c.units > 0 ? c.heat + " \u00B0C" : c.running + "/" + c.machines}};
            for (int i = 0; i < 3; i++) {
                text(lines[i][0], 5, 18 + i * 10, 0.9f, 0xFF9A9BA6, stack, buffers);
                text(lines[i][1], 99 - font.width(lines[i][1]) * 0.9f, 18 + i * 10, 0.9f, c.alert ? 0xFFFF8A7A : 0xFFFFFFFF, stack, buffers);
            }
        }
        stack.popPose();
    }

    @Override
    public int getViewDistance() {
        return Quality.far(32);
    }
}
