package dev.timorousshadow.steelfront.client.fx;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.timorousshadow.steelfront.Steelfront;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class Puff extends Particle {
    public static final int SMOKE = 0, FIRE = 4, STAR = 8, RING = 9, STREAK = 10, SQUARE = 11, CHUNK = 12, DUST = 13, GLOW = 14, BEAM = 15;
    private static final ResourceLocation SHEET = Steelfront.id("textures/fx/fx.png");
    private static final ParticleRenderType SOFT = type(false);
    private static final ParticleRenderType BRIGHT = type(true);
    private static final int FULL = 0xF000F0;

    private static int live;
    private int sprite, glow = -1;
    private float from = 1, to = 1, alpha0 = 1, in = 0.05f, drag = 0.96f, lift, spin, angle, angleO;
    private int c0 = 0xFFFFFF, c1 = 0xFFFFFF, c2 = 0xFFFFFF;
    private boolean bright, lit, flat, streak, bounce;

    private Puff(ClientLevel level, Vec3 at) {
        super(level, at.x, at.y, at.z);
        hasPhysics = false;
        lifetime = 20;
        angle = angleO = random.nextInt(4) * Mth.HALF_PI;
    }

    private static ParticleRenderType type(boolean add) {
        return new ParticleRenderType() {
            @Override
            public void begin(BufferBuilder builder, TextureManager textures) {
                RenderSystem.depthMask(false);
                RenderSystem.setShaderTexture(0, SHEET);
                RenderSystem.enableBlend();
                RenderSystem.disableCull();
                if (add) {
                    RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
                } else {
                    RenderSystem.defaultBlendFunc();
                }
                builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
            }

            @Override
            public void end(Tesselator tesselator) {
                if (add) {
                    tesselator.end();
                } else {
                    solid(tesselator.getBuilder().end());
                }
                RenderSystem.enableCull();
                RenderSystem.defaultBlendFunc();
            }

            @Override
            public String toString() {
                return add ? "STEELFRONT_BRIGHT" : "STEELFRONT_SOFT";
            }
        };
    }

    private static com.mojang.blaze3d.vertex.VertexBuffer smoke;
    private static org.joml.Matrix4f pose;

    private static void solid(BufferBuilder.RenderedBuffer built) {
        if (smoke == null) {
            smoke = new com.mojang.blaze3d.vertex.VertexBuffer(com.mojang.blaze3d.vertex.VertexBuffer.Usage.DYNAMIC);
        }
        boolean any = !built.isEmpty();
        smoke.bind();
        smoke.upload(built);
        if (any) {
            pose = new org.joml.Matrix4f(RenderSystem.getModelViewMatrix());
            smoke.drawWithShader(pose, RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
        }
        com.mojang.blaze3d.vertex.VertexBuffer.unbind();
    }

    public static void depth() {
        if (pose == null || dev.timorousshadow.steelfront.client.Quality.now() == 0) {
            pose = null;
            return;
        }
        RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getParticleShader);
        RenderSystem.setShaderTexture(0, SHEET);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        Minecraft.getInstance().gameRenderer.lightTexture().turnOnLightLayer();
        RenderSystem.enableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.colorMask(false, false, false, false);
        RenderSystem.depthMask(true);
        smoke.bind();
        smoke.drawWithShader(pose, RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
        com.mojang.blaze3d.vertex.VertexBuffer.unbind();
        RenderSystem.colorMask(true, true, true, true);
        RenderSystem.enableCull();
        Minecraft.getInstance().gameRenderer.lightTexture().turnOffLightLayer();
        pose = null;
    }

    public static Puff at(Vec3 at, int sprite) {
        Puff puff = new Puff(Minecraft.getInstance().level, at);
        puff.sprite = sprite == SMOKE || sprite == FIRE ? sprite + puff.random.nextInt(4) : sprite;
        return puff;
    }

    public Puff move(Vec3 v) {
        xd = v.x;
        yd = v.y;
        zd = v.z;
        return this;
    }

    public Puff life(int ticks) {
        lifetime = Math.max(1, (int) (ticks * (0.75f + random.nextFloat() * 0.5f)));
        return this;
    }

    public Puff size(float a, float b) {
        float k = 0.85f + random.nextFloat() * 0.3f;
        from = a * k;
        to = b * k;
        return this;
    }

    public Puff ramp(int a, int b, int c) {
        c0 = a;
        c1 = b;
        c2 = c;
        return this;
    }

    public Puff colour(int c) {
        return ramp(c, c, c);
    }

    public Puff alpha(float a, float fadeIn) {
        alpha0 = a;
        in = fadeIn;
        return this;
    }

    public Puff forces(float dragPerTick, float rise) {
        drag = dragPerTick;
        lift = rise;
        return this;
    }

    public Puff spin(float speed) {
        spin = (random.nextFloat() - 0.5f) * speed;
        return this;
    }

    public Puff bright() {
        bright = true;
        lit = true;
        return this;
    }

    public Puff hot() {
        lit = true;
        return this;
    }

    public Puff flat() {
        flat = true;
        return this;
    }

    public Puff streak() {
        streak = true;
        return this;
    }

    public Puff bounce() {
        bounce = true;
        hasPhysics = true;
        setSize(0.1f, 0.1f);
        return this;
    }

    public void add() {
        int quality = dev.timorousshadow.steelfront.client.Quality.now();
        if (live >= dev.timorousshadow.steelfront.client.Quality.puffs() || quality == 0 && random.nextInt(5) < 2) {
            return;
        }
        int skip = switch (Minecraft.getInstance().options.particles().get()) {
            case ALL -> 0;
            case DECREASED -> 1;
            case MINIMAL -> 2;
        };
        if (random.nextInt(3) < skip) {
            return;
        }
        if (quality == 0) {
            from *= 1.2f;
            to *= 1.2f;
        }
        live++;
        Minecraft.getInstance().particleEngine.add(this);
    }

    public static void clear() {
        live = 0;
    }

    @Override
    public void remove() {
        if (isAlive()) {
            live = Math.max(0, live - 1);
        }
        super.remove();
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        angleO = angle;
        if (age++ >= lifetime) {
            remove();
            return;
        }
        if (age % 4 == 0) {
            glow = -1;
        }
        angle += spin;
        yd += lift;
        double fall = yd;
        move(xd, yd, zd);
        if (bounce && onGround) {
            yd = Math.abs(fall) > 0.08 ? -fall * 0.35 : 0;
            xd *= 0.6;
            zd *= 0.6;
        }
        xd *= drag;
        yd *= drag;
        zd *= drag;
    }

    @Override
    public void render(VertexConsumer out, Camera camera, float partial) {
        float t = Mth.clamp((age + partial) / lifetime, 0, 1);
        float grow = 1 - (1 - t) * (1 - t);
        float s = Mth.lerp(streak ? t : grow, from, to) * 0.5f;
        float a = alpha0 * Math.min(1, t / in) * (t > 0.55f ? 1 - (t - 0.55f) / 0.45f : 1);
        if (a <= 0.01f) {
            return;
        }
        int c = t < 0.35f ? mix(c0, c1, t / 0.35f) : mix(c1, c2, Math.min(1, (t - 0.35f) / 0.4f));
        float r = (c >> 16 & 255) / 255f;
        float g = (c >> 8 & 255) / 255f;
        float b = (c & 255) / 255f;
        int light = FULL;
        if (!bright && !(lit && t < 0.5f)) {
            light = glow = glow < 0 ? getLightColor(partial) : glow;
        }
        Vec3 eye = camera.getPosition();
        float px = (float) (Mth.lerp(partial, xo, x) - eye.x);
        float py = (float) (Mth.lerp(partial, yo, y) - eye.y);
        float pz = (float) (Mth.lerp(partial, zo, z) - eye.z);
        float u = (sprite % 4) / 4f;
        float v = (sprite / 4) / 4f;
        float e = 0.002f;
        Vector3f right;
        Vector3f up;
        if (streak) {
            Vector3f d = new Vector3f((float) xd, (float) yd, (float) zd);
            float length = Math.max(s * 1.5f, d.length() * 1.6f);
            if (d.lengthSquared() < 1e-6f) {
                d.set(0, 1, 0);
            }
            up = d.normalize(length);
            right = new Vector3f(up).cross(px, py, pz).normalize(s);
        } else {
            Quaternionf q = flat ? new Quaternionf().rotationX(-Mth.HALF_PI) : new Quaternionf().rotationYXZ(-camera.getYRot() * Mth.DEG_TO_RAD, camera.getXRot() * Mth.DEG_TO_RAD, 0);
            q.rotateZ(Mth.lerp(partial, angleO, angle));
            right = new Vector3f(s, 0, 0).rotate(q);
            up = new Vector3f(0, s, 0).rotate(q);
        }
        put(out, px - right.x - up.x, py - right.y - up.y, pz - right.z - up.z, u + 0.25f - e, v + 0.25f - e, r, g, b, a, light);
        put(out, px - right.x + up.x, py - right.y + up.y, pz - right.z + up.z, u + 0.25f - e, v + e, r, g, b, a, light);
        put(out, px + right.x + up.x, py + right.y + up.y, pz + right.z + up.z, u + e, v + e, r, g, b, a, light);
        put(out, px + right.x - up.x, py + right.y - up.y, pz + right.z - up.z, u + e, v + 0.25f - e, r, g, b, a, light);
    }

    private static void put(VertexConsumer out, float x, float y, float z, float u, float v, float r, float g, float b, float a, int light) {
        out.vertex(x, y, z).uv(u, v).color(r, g, b, a).uv2(light).endVertex();
    }

    private static int mix(int a, int b, float t) {
        int r = (int) Mth.lerp(t, a >> 16 & 255, b >> 16 & 255);
        int g = (int) Mth.lerp(t, a >> 8 & 255, b >> 8 & 255);
        int l = (int) Mth.lerp(t, a & 255, b & 255);
        return r << 16 | g << 8 | l;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return bright ? BRIGHT : SOFT;
    }

    @Override
    public boolean shouldCull() {
        return false;
    }
}
