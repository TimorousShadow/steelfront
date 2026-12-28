package dev.timorousshadow.steelfront.client;

import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.timorousshadow.steelfront.Steelfront;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class MeshModel {
    public interface Poser {
        void pose(String part, PoseStack stack);
    }

    public static class Part {
        public String name, parent;
        public float[] pivot, rotation, quads;
        public transient float[] sizes;
        public transient List<Part> children = new ArrayList<>();
    }

    public static class Track {
        public float[][] path;
        public float x;
        public int count;
        public transient float[] lengths;
        public transient float total;
    }

    private static class Raw {
        List<Part> parts;
        Track track;
        Map<String, Float> wheels;
        float[] centre;
        float scale;
        boolean gun;
    }

    public static float zoom = 1;
    private static float detail;

    private static final Map<String, MeshModel> CACHE = new HashMap<>();

    public final Map<String, Part> parts = new LinkedHashMap<>();
    public final String root;
    public final Track track;
    public final Map<String, Float> wheels;
    public final float[] centre;
    public final float scale;
    public final boolean gun;
    public final RenderType layer;

    private MeshModel(String id, Raw raw) {
        raw.parts.forEach(MeshModel::sort);
        raw.parts.forEach(p -> parts.put(p.name, p));
        raw.parts.stream().filter(p -> p.parent != null).forEach(p -> parts.get(p.parent).children.add(p));
        root = raw.parts.get(0).name;
        track = raw.track;
        wheels = raw.wheels == null ? Map.of() : raw.wheels;
        centre = raw.centre;
        scale = raw.scale;
        gun = raw.gun;
        layer = RenderType.entityCutoutNoCull(Steelfront.id("textures/mesh/" + id + ".png"));
        if (track != null) {
            track.lengths = new float[track.path.length];
            for (int i = 0; i < track.path.length; i++) {
                float[] a = track.path[i];
                float[] b = track.path[(i + 1) % track.path.length];
                track.lengths[i] = (float) Math.hypot(b[0] - a[0], b[1] - a[1]);
                track.total += track.lengths[i];
            }
        }
    }

    private static void sort(Part part) {
        float[] q = part.quads;
        int n = q.length / 23;
        float[] size = new float[n];
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
            for (int axis = 0; axis < 3; axis++) {
                float lo = Float.MAX_VALUE;
                float hi = -Float.MAX_VALUE;
                for (int v = 0; v < 4; v++) {
                    float c = q[i * 23 + 3 + v * 5 + axis];
                    lo = Math.min(lo, c);
                    hi = Math.max(hi, c);
                }
                size[i] = Math.max(size[i], hi - lo);
            }
        }
        java.util.Arrays.sort(order, (a, b) -> Float.compare(size[b], size[a]));
        float[] sorted = new float[q.length];
        part.sizes = new float[n];
        for (int i = 0; i < n; i++) {
            System.arraycopy(q, order[i] * 23, sorted, i * 23, 23);
            part.sizes[i] = size[order[i]];
        }
        part.quads = sorted;
    }

    public static void near(double distance) {
        detail = (float) (Quality.pixel() * distance / zoom / 32);
    }

    public static void full() {
        detail = 0;
    }

    private static int shown(float[] sizes) {
        if (detail <= 0) {
            return sizes.length;
        }
        int lo = 0;
        int hi = sizes.length;
        while (lo < hi) {
            int mid = lo + hi >>> 1;
            if (sizes[mid] >= detail) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    public static MeshModel get(String id) {
        return CACHE.computeIfAbsent(id, key -> {
            ResourceLocation path = Steelfront.id("mesh/" + key + ".json");
            java.io.InputStream kept = Vault.mesh(key);
            try (Reader reader = kept != null ? new java.io.InputStreamReader(kept, java.nio.charset.StandardCharsets.UTF_8) : Minecraft.getInstance().getResourceManager().openAsReader(path)) {
                return new MeshModel(key, new Gson().fromJson(reader, Raw.class));
            } catch (java.io.IOException e) {
                throw new IllegalStateException(path.toString(), e);
            }
        });
    }

    public static void reload(ResourceManager manager) {
        Paint.clear();
        CACHE.clear();
    }

    public void render(String root, PoseStack stack, VertexConsumer out, int light, int overlay, float tint, Poser poser) {
        render(parts.get(root), stack, out, light, overlay, tint, poser);
    }

    private void render(Part part, PoseStack stack, VertexConsumer out, int light, int overlay, float tint, Poser poser) {
        stack.pushPose();
        stack.translate(part.pivot[0], part.pivot[1], part.pivot[2]);
        float[] r = part.rotation;
        if (r[0] != 0 || r[1] != 0 || r[2] != 0) {
            stack.mulPose(new Quaternionf().rotationZYX((float) Math.toRadians(r[2]), (float) Math.toRadians(r[1]), (float) Math.toRadians(r[0])));
        }
        poser.pose(part.name, stack);
        stack.translate(-part.pivot[0], -part.pivot[1], -part.pivot[2]);
        emit(part, stack, out, light, overlay, tint);
        for (Part child : part.children) {
            render(child, stack, out, light, overlay, tint, poser);
        }
        stack.popPose();
    }

    private static void emit(Part part, PoseStack stack, VertexConsumer out, int light, int overlay, float tint) {
        Matrix4f pose = stack.last().pose();
        Matrix3f normal = stack.last().normal();
        float[] q = part.quads;
        int end = shown(part.sizes) * 23;
        for (int i = 0; i < end; i += 23) {
            for (int v = 0; v < 4; v++) {
                int k = i + 3 + v * 5;
                out.vertex(pose, q[k], q[k + 1], q[k + 2]).color(tint, tint, tint, 1).uv(q[k + 3], q[k + 4]).overlayCoords(overlay).uv2(light).normal(normal, q[i], q[i + 1], q[i + 2]).endVertex();
            }
        }
    }

    public void renderTrack(float side, float travel, PoseStack stack, VertexConsumer out, int light, int overlay, float tint) {
        float spacing = track.total / track.count;
        float offset = ((-travel % spacing) + spacing) % spacing;
        int segment = 0;
        float start = 0;
        Part link = parts.get("link");
        for (int i = 0; i < track.count; i++) {
            float at = i * spacing + offset;
            while (segment < track.lengths.length - 1 && at > start + track.lengths[segment]) {
                start += track.lengths[segment++];
            }
            float[] a = track.path[segment];
            float[] b = track.path[(segment + 1) % track.path.length];
            float f = (at - start) / track.lengths[segment];
            stack.pushPose();
            stack.translate(track.x * side, a[1] + (b[1] - a[1]) * f, a[0] + (b[0] - a[0]) * f);
            stack.mulPose(new Quaternionf().rotationX((float) Math.atan2(b[1] - a[1], a[0] - b[0])));
            emit(link, stack, out, light, overlay, tint);
            stack.popPose();
        }
    }
}
