package dev.timorousshadow.steelfront.client.god;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.timorousshadow.steelfront.client.MeshModel;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class GodRig {
    static final class Bone {
        final String name;
        final int parent;
        final Vector3f pivot;
        final float[] quads, sizes, middles;
        final boolean lit, round;
        final Quaternionf turn = new Quaternionf();
        final Vector3f shift = new Vector3f();
        final Matrix4f at = new Matrix4f();
        float grow = 1;

        Bone(MeshModel.Part part, int parent) {
            name = part.name;
            this.parent = parent;
            pivot = new Vector3f(part.pivot[0], part.pivot[1], part.pivot[2]);
            quads = part.quads;
            lit = name.endsWith("_lit");
            round = name.equals("disc");
            int n = quads.length / 23;
            sizes = new float[n];
            middles = new float[n * 3];
            group(n);
        }

        private void group(int n) {
            int[] root = new int[n];
            Map<List<Integer>, Integer> seen = new HashMap<>();
            for (int i = 0; i < n; i++) {
                root[i] = i;
                for (int axis = 0; axis < 3; axis++) {
                    float lo = Float.MAX_VALUE, hi = -Float.MAX_VALUE;
                    for (int v = 0; v < 4; v++) {
                        float c = quads[i * 23 + 3 + v * 5 + axis];
                        lo = Math.min(lo, c);
                        hi = Math.max(hi, c);
                    }
                    sizes[i] = Math.max(sizes[i], hi - lo);
                }
            }
            for (int i = 0; i < n; i++) {
                for (int v = 0; v < 4; v++) {
                    int k = i * 23 + 3 + v * 5;
                    Integer other = seen.putIfAbsent(List.of(Math.round(quads[k] * 50), Math.round(quads[k + 1] * 50), Math.round(quads[k + 2] * 50)), i);
                    if (other != null) {
                        root[find(root, i)] = find(root, other);
                    }
                }
            }
            float[] sum = new float[n * 4];
            for (int i = 0; i < n; i++) {
                int r = find(root, i) * 4;
                for (int v = 0; v < 4; v++) {
                    int k = i * 23 + 3 + v * 5;
                    sum[r] += quads[k];
                    sum[r + 1] += quads[k + 1];
                    sum[r + 2] += quads[k + 2];
                    sum[r + 3]++;
                }
            }
            for (int i = 0; i < n; i++) {
                int r = find(root, i) * 4;
                for (int axis = 0; axis < 3; axis++) {
                    middles[i * 3 + axis] = sum[r + axis] / sum[r + 3];
                }
            }
        }

        private static int find(int[] root, int i) {
            while (root[i] != i) {
                i = root[i] = root[root[i]];
            }
            return i;
        }
    }

    private static final Map<String, GodRig> KNOWN = new HashMap<>();

    final Bone[] bones;
    final float tall;
    private final Map<String, Integer> index = new HashMap<>();
    private final Object source;
    float red = 1, green = 1, blue = 1;

    GodRig(Collection<MeshModel.Part> parts, Object source) {
        this.source = source;
        List<Bone> made = new ArrayList<>();
        float top = 1;
        for (MeshModel.Part part : parts) {
            index.put(part.name, made.size());
            made.add(new Bone(part, part.parent == null ? -1 : index.get(part.parent)));
            for (int i = 4; i < part.quads.length; i += 23) {
                top = Math.max(top, part.quads[i]);
            }
        }
        bones = made.toArray(new Bone[0]);
        tall = top;
    }

    static GodRig get(String id) {
        MeshModel mesh = MeshModel.get(id);
        GodRig rig = KNOWN.get(id);
        if (rig == null || rig.source != mesh) {
            rig = new GodRig(mesh.parts.values(), mesh);
            KNOWN.put(id, rig);
        }
        return rig;
    }

    Bone bone(String name) {
        return bones[index.get(name)];
    }

    void rest() {
        for (Bone b : bones) {
            b.turn.identity();
            b.shift.zero();
            b.grow = 1;
        }
        red = green = blue = 1;
    }

    void turn(String name, float x, float y, float z) {
        bone(name).turn.rotationYXZ(y * Mth.DEG_TO_RAD, x * Mth.DEG_TO_RAD, z * Mth.DEG_TO_RAD);
    }

    void solve() {
        for (Bone b : bones) {
            solve(b);
        }
    }

    void solve(Bone b) {
        if (b.parent < 0) {
            b.at.identity();
        } else {
            b.at.set(bones[b.parent].at);
        }
        b.at.translate(b.pivot.x + b.shift.x, b.pivot.y + b.shift.y, b.pivot.z + b.shift.z).rotate(b.turn);
        if (b.grow != 1) {
            b.at.scale(b.grow);
        }
        b.at.translate(-b.pivot.x, -b.pivot.y, -b.pivot.z);
    }

    static float hash(float x, float y, float z) {
        int h = Math.round(x * 7) * 73856093 ^ Math.round(y * 7) * 19349663 ^ Math.round(z * 7) * 83492791;
        h = (h ^ h >>> 13) * 1274126177;
        return ((h ^ h >>> 16) & 0xFFFF) / 65535f;
    }

    void draw(PoseStack stack, VertexConsumer out, int light, int overlay, float detail, float glow) {
        for (Bone b : bones) {
            if (b.quads.length > 0) {
                plain(b, stack, out, b.lit ? 15728880 : light, overlay, detail, b.lit ? glow : red, b.lit ? glow : green, b.lit ? glow : blue);
            }
        }
    }

    void tint(PoseStack stack, VertexConsumer out, int overlay, float detail, float r, float g, float b) {
        for (Bone bone : bones) {
            if (!bone.lit && bone.quads.length > 0) {
                plain(bone, stack, out, 15728880, overlay, detail, r, g, b);
            }
        }
    }

    private static void plain(Bone b, PoseStack stack, VertexConsumer out, int light, int overlay, float detail, float red, float green, float blue) {
        Matrix4f pose = new Matrix4f(stack.last().pose()).mul(b.at);
        Matrix3f normal = new Matrix3f(stack.last().normal()).mul(new Matrix3f(b.at));
        float[] q = b.quads;
        for (int i = 0, n = 0; i < q.length; i += 23, n++) {
            if (b.sizes[n] < detail) {
                continue;
            }
            for (int k = i + 3; k < i + 23; k += 5) {
                out.vertex(pose, q[k], q[k + 1], q[k + 2]).color(red, green, blue, 1).uv(q[k + 3], q[k + 4]).overlayCoords(overlay).uv2(light).normal(normal, q[i], q[i + 1], q[i + 2]).endVertex();
            }
        }
    }

    void skin(PoseStack stack, VertexConsumer out, int overlay, float least, float lift, float grid, float r, float g, float b) {
        Vector3f p = new Vector3f(), o = new Vector3f();
        for (Bone bone : bones) {
            Matrix4f pose = new Matrix4f(stack.last().pose()).mul(bone.at);
            Matrix3f normal = new Matrix3f(stack.last().normal()).mul(new Matrix3f(bone.at));
            float[] q = bone.quads;
            for (int i = 0, n = 0; i < q.length; i += 23, n++) {
                if (bone.sizes[n] < least) {
                    continue;
                }
                o.set(q[i], q[i + 1], q[i + 2]);
                for (int k = i + 3; k < i + 23; k += 5) {
                    p.set(q[k], q[k + 1], q[k + 2]);
                    float u = (Math.abs(o.x) > 0.7f ? p.z : p.x) / grid, v = (Math.abs(o.y) > 0.7f ? p.z : -p.y) / grid;
                    out.vertex(pose, p.x + o.x * lift, p.y + o.y * lift, p.z + o.z * lift).color(r, g, b, 1).uv(u, v).overlayCoords(overlay).uv2(15728880).normal(normal, o.x, o.y, o.z).endVertex();
                }
            }
        }
    }

    void melt(PoseStack stack, VertexConsumer out, int light, int overlay, float detail, float glow, float crust, float fall, float floor, boolean sand) {
        Matrix4f pose = stack.last().pose();
        Matrix3f face = stack.last().normal();
        Vector3f c = new Vector3f(), p = new Vector3f(), o = new Vector3f();
        for (Bone b : bones) {
            Matrix3f spin = new Matrix3f(b.at);
            float[] q = b.quads;
            for (int i = 0, n = 0; i < q.length; i += 23, n++) {
                if (b.sizes[n] < detail) {
                    continue;
                }
                float mx = b.middles[n * 3], my = b.middles[n * 3 + 1], mz = b.middles[n * 3 + 2], odd = hash(mx, my, mz);
                b.at.transformPosition(mx, my, mz, c);
                float key = 1 - Mth.clamp((c.y - floor) / (tall - floor), 0, 1), mine = key * 0.78f + odd * 0.22f;
                boolean dry = mine < crust && !(b.round && b.sizes[n] > 55);
                if (dry != sand) {
                    continue;
                }
                float t = Mth.clamp((fall - mine) / 0.34f, 0, 1);
                if (t >= 1) {
                    continue;
                }
                float small = 1 - t * t * 0.9f, drop = Math.min(t * t * tall * 1.5f, Math.max(0, c.y - floor - b.sizes[n] * 0.1f));
                float away = t * tall * 0.1f, ang = odd * 40 + mx, dx = Mth.cos(ang) * away, dz = Mth.sin(ang) * away;
                spin.transform(q[i], q[i + 1], q[i + 2], o).normalize();
                float shade = sand ? 0.86f + odd * 0.14f : 1;
                int bright = b.lit && !sand ? 15728880 : light;
                float r = sand ? shade : b.lit ? glow : red, g = sand ? shade : b.lit ? glow : green, l = sand ? shade : b.lit ? glow : blue;
                int v = 0;
                for (int k = i + 3; k < i + 23; k += 5, v++) {
                    b.at.transformPosition(q[k], q[k + 1], q[k + 2], p).sub(c).mul(small).add(c);
                    float u0 = q[k + 3], v0 = q[k + 4];
                    if (sand) {
                        float wide = Math.min(4, 1 + b.sizes[n] / 24);
                        u0 = odd + (v == 1 || v == 2 ? wide : 0);
                        v0 = odd * 3 + (v > 1 ? wide : 0);
                    }
                    out.vertex(pose, p.x + dx, p.y - drop, p.z + dz).color(r, g, l, 1).uv(u0, v0).overlayCoords(overlay).uv2(bright).normal(face, o.x, o.y, o.z).endVertex();
                }
            }
        }
    }
}
