package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.music.Equalizer;
import dev.timorousshadow.steelfront.music.Speakers;
import dev.timorousshadow.steelfront.net.ScreenPackets;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

public final class Cinema {
    static final String FROM = System.getProperty("steelfront.video", "https://songs.steelfront.xyz/video/file/");
    private static final String[] SIZES = {"", "low", "medium", "high"};
    private static final int SEE = 96, HEAD = 65536, POSTERS = 60;
    private static final ExecutorService NET = pool(3, "Steelfront video"), DECODE = pool(2, "Steelfront frames");
    public static final Map<BlockPos, View> VIEWS = new HashMap<>();
    private static final Map<String, Poster> ALL = new LinkedHashMap<>(16, 0.75f, true);
    private static Level level;
    private static int names;

    private static final class Poster {
        ResourceLocation at;
        int wide, high;
        long again = Long.MAX_VALUE;
    }

    public static final class View {
        public ScreenPackets.Show show;
        long start, changed;
        Film film;
        public Jukebox.Voice voice;
        long tried = -5000;

        public float elapsed() {
            return Math.max(0, show.paused() ? show.elapsed() / 1000f : (Util.getMillis() - start) / 1000f);
        }

        void hush() {
            if (voice != null) {
                voice.quit();
            }
            voice = null;
            tried = -5000;
        }

        void drop() {
            hush();
            if (film != null) {
                film.close();
            }
            film = null;
        }

        Vec3 middle() {
            BlockPos c = show.corner();
            var state = Minecraft.getInstance().level.getBlockState(c);
            var right = state.hasProperty(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING) ? state.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING).getCounterClockWise() : net.minecraft.core.Direction.EAST;
            return c.getCenter().add(right.getStepX() * (show.wide() - 1) / 2.0, -(show.high() - 1) / 2.0, right.getStepZ() * (show.wide() - 1) / 2.0);
        }
    }

    static final class Film {
        final String address, id;
        final int quality;
        private volatile int rate, count, base;
        private volatile int[] ends;
        private volatile boolean closed;
        private volatile long again;
        private volatile boolean opening;
        private final Map<Integer, byte[]> parts = new ConcurrentHashMap<>();
        private final Map<Integer, Long> asked = new ConcurrentHashMap<>();
        private final AtomicReference<NativeImage> fresh = new AtomicReference<>();
        private volatile boolean decoding;
        private DynamicTexture texture;
        ResourceLocation at;
        int wide, high, shown = -1, late, drawn;

        Film(String id, int quality) {
            this.id = id;
            this.quality = quality;
            address = FROM + id + "-" + SIZES[quality] + ".sfv";
        }

        private void open() {
            if (opening || Util.getMillis() < again) {
                return;
            }
            opening = true;
            NET.execute(() -> {
                try {
                    ByteBuffer b = ByteBuffer.wrap(read(address, 0, HEAD - 1));
                    if (b.remaining() < 22 || b.getInt() != 0x53465631) {
                        throw new IOException("not a video");
                    }
                    b.getInt();
                    int fps = b.getShort(), all = b.getInt();
                    if (fps < 1 || fps > 60 || all < 1 || all > 16000 || b.remaining() < (all + 1) * 4) {
                        throw new IOException("bad video");
                    }
                    int[] at = new int[all + 1];
                    for (int i = 0; i <= all; i++) {
                        at[i] = b.getInt();
                        if (at[i] < 0 || i > 0 && (at[i] <= at[i - 1] || at[i] - at[i - 1] > 1 << 20)) {
                            throw new IOException("bad video");
                        }
                    }
                    rate = fps;
                    count = all;
                    base = 14 + 4 * (all + 1);
                    ends = at;
                } catch (IOException | RuntimeException e) {
                    org.slf4j.LoggerFactory.getLogger("steelfront").info("Video not opened: {}", e.toString());
                    again = Util.getMillis() + 4000;
                    opening = false;
                }
            });
        }

        void want(float seconds) {
            int[] at = ends;
            if (at == null) {
                open();
                return;
            }
            int size = rate * 2, frame = Math.min(count - 1, (int) (seconds * rate)), part = frame / size;
            long now = Util.getMillis();
            parts.keySet().removeIf(k -> k < part - 1 || k > part + 4);
            for (int i = part; i <= part + 3 && i * size < count; i++) {
                int n = i;
                if (parts.containsKey(n) || now < asked.getOrDefault(n, 0L)) {
                    continue;
                }
                asked.put(n, now + 15_000);
                NET.execute(() -> {
                    if (closed) {
                        return;
                    }
                    int from = at[n * size], to = at[Math.min(count, (n + 1) * size)];
                    try {
                        byte[] data = read(address, base + from, base + to - 1);
                        if (data.length != to - from) {
                            throw new IOException("short answer");
                        }
                        parts.put(n, data);
                        asked.remove(n);
                    } catch (IOException | RuntimeException e) {
                        asked.put(n, Util.getMillis() + 1500);
                    }
                });
            }
            NativeImage ready = fresh.getAndSet(null);
            if (ready != null) {
                put(ready);
            }
            byte[] data = parts.get(part);
            if (frame != shown && !decoding && data != null) {
                decoding = true;
                shown = frame;
                int from = at[frame] - at[part * size], long1 = at[frame + 1] - at[frame];
                DECODE.execute(() -> {
                    try {
                        NativeImage old = fresh.getAndSet(decode(data, from, long1));
                        if (old != null) {
                            old.close();
                        }
                        if (closed) {
                            old = fresh.getAndSet(null);
                            if (old != null) {
                                old.close();
                            }
                        }
                    } catch (IOException | RuntimeException e) {
                        late++;
                    } finally {
                        decoding = false;
                    }
                });
            }
        }

        private void put(NativeImage image) {
            drawn++;
            if (texture != null && (image.getWidth() != wide || image.getHeight() != high)) {
                Minecraft.getInstance().getTextureManager().release(at);
                texture = null;
            }
            if (texture == null) {
                wide = image.getWidth();
                high = image.getHeight();
                texture = new DynamicTexture(image);
                texture.setFilter(true, false);
                at = new ResourceLocation(Steelfront.ID, "film/" + names++);
                Minecraft.getInstance().getTextureManager().register(at, texture);
            } else {
                texture.setPixels(image);
                texture.upload();
            }
        }

        void close() {
            closed = true;
            parts.clear();
            NativeImage left = fresh.getAndSet(null);
            if (left != null) {
                left.close();
            }
            if (texture != null) {
                Minecraft.getInstance().getTextureManager().release(at);
            }
            texture = null;
            at = null;
        }
    }

    private Cinema() {
    }

    private static ExecutorService pool(int n, String name) {
        return Executors.newFixedThreadPool(n, r -> {
            Thread t = new Thread(r, name);
            t.setDaemon(true);
            t.setPriority(Thread.NORM_PRIORITY - 1);
            return t;
        });
    }

    static byte[] read(String address, int from, int to) throws IOException {
        HttpURLConnection c = (HttpURLConnection) URI.create(address).toURL().openConnection();
        c.setConnectTimeout(6000);
        c.setReadTimeout(8000);
        c.setInstanceFollowRedirects(false);
        c.setRequestProperty("User-Agent", "Steelfront");
        c.setRequestProperty("Range", "bytes=" + from + "-" + to);
        int code = c.getResponseCode();
        if (code != 206) {
            c.disconnect();
            throw new IOException("answer " + code);
        }
        try (var in = c.getInputStream()) {
            return in.readNBytes(to - from + 1);
        }
    }

    static NativeImage decode(byte[] data, int from, int size) throws IOException {
        if (size < 4 || (data[from] & 255) != 0xFF || (data[from + 1] & 255) != 0xD8) {
            throw new IOException("not a picture");
        }
        ByteBuffer raw = MemoryUtil.memAlloc(size);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            raw.put(data, from, size).flip();
            var w = stack.mallocInt(1);
            var h = stack.mallocInt(1);
            var n = stack.mallocInt(1);
            if (!STBImage.stbi_info_from_memory(raw, w, h, n) || w.get(0) < 1 || h.get(0) < 1 || w.get(0) > 640 || h.get(0) > 360) {
                throw new IOException("bad picture size");
            }
            return NativeImage.read(NativeImage.Format.RGBA, raw);
        } finally {
            MemoryUtil.memFree(raw);
        }
    }

    static boolean poster(net.minecraft.client.gui.GuiGraphics g, String id, float x, float y, float w, float h) {
        Poster p = ALL.get(id);
        if (p == null || Util.getMillis() > p.again) {
            Poster made = new Poster();
            ALL.put(id, made);
            var it = ALL.values().iterator();
            while (ALL.size() > POSTERS) {
                Poster old = it.next();
                if (old.at != null) {
                    Minecraft.getInstance().getTextureManager().release(old.at);
                }
                it.remove();
            }
            NET.execute(() -> {
                try {
                    byte[] data = read(FROM + id + ".jpg", 0, 200_000);
                    NativeImage image = decode(data, 0, data.length);
                    Minecraft.getInstance().execute(() -> {
                        if (ALL.get(id) != made) {
                            image.close();
                            return;
                        }
                        made.wide = image.getWidth();
                        made.high = image.getHeight();
                        DynamicTexture t = new DynamicTexture(image);
                        t.setFilter(true, false);
                        ResourceLocation at = new ResourceLocation(Steelfront.ID, "poster/" + id);
                        Minecraft.getInstance().getTextureManager().register(at, t);
                        made.at = at;
                    });
                } catch (IOException | RuntimeException e) {
                    Minecraft.getInstance().execute(() -> made.again = Util.getMillis() + 30_000);
                }
            });
            return false;
        }
        if (p.at == null) {
            return false;
        }
        float k = Math.min(w / p.wide, h / p.high);
        g.flush();
        g.pose().pushPose();
        g.pose().translate(x + (w - p.wide * k) / 2, y + (h - p.high * k) / 2, 0);
        g.pose().scale(k, k, 1);
        g.blit(p.at, 0, 0, 0, 0, p.wide, p.high, p.wide, p.high);
        g.pose().popPose();
        return true;
    }

    public static void load() {
        ScreenPackets.Show.listener = Cinema::receive;
        ScreenPackets.Shelf.listener = VideoScreen::receive;
        ScreenPackets.Door.listener = VideoScreen::door;
        Picture.source = Cinema::picture;
    }

    static void receive(ScreenPackets.Show s) {
        world();
        View v = VIEWS.computeIfAbsent(s.corner(), c -> new View());
        ScreenPackets.Show old = v.show;
        long start = Util.getMillis() - s.elapsed();
        boolean same = old != null && old.id().equals(s.id());
        boolean steady = same && old.paused() == s.paused() && Math.abs(start - v.start) < 120;
        v.show = s;
        if (!steady) {
            v.start = start;
            v.changed = Util.getMillis();
            v.hush();
        }
        if (!same) {
            v.drop();
        }
        if (s.id().isEmpty()) {
            v.drop();
            VIEWS.remove(s.corner());
        }
    }

    private static Picture picture(BlockPos corner) {
        View v = VIEWS.get(corner);
        if (v == null) {
            return null;
        }
        if (Settings.get().video == 0) {
            return new Picture(null, 16, 9, v.show.title(), "Videos are off in your display settings", -1);
        }
        if (v.film == null || v.film.at == null) {
            return new Picture(null, 16, 9, v.show.title(), "Loading", -1);
        }
        boolean bar = v.show.paused() || Util.getMillis() - v.changed < 5000;
        return new Picture(v.film.at, v.film.wide, v.film.high, v.show.title(), "", bar ? Math.min(1, v.elapsed() / Math.max(1, v.show.length())) : -1);
    }

    private static void world() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != level) {
            level = mc.level;
            VIEWS.values().forEach(View::drop);
            VIEWS.clear();
        }
    }

    public static void frame() {
        Minecraft mc = Minecraft.getInstance();
        world();
        if (mc.player == null) {
            return;
        }
        int quality = Settings.get().video;
        Vec3 eye = mc.player.position();
        for (View v : VIEWS.values()) {
            boolean near = v.show.corner().getCenter().distanceToSqr(eye) < SEE * SEE;
            if (v.film != null && (!near || quality == 0 || v.film.quality != quality)) {
                v.film.close();
                v.film = null;
            }
            if (near && quality > 0) {
                if (v.film == null) {
                    v.film = new Film(v.show.id(), quality);
                }
                v.film.want(v.elapsed());
            }
        }
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        world();
        if (mc.player == null) {
            return;
        }
        long now = Util.getMillis();
        for (View v : VIEWS.values()) {
            float left = v.show.length() - v.elapsed();
            boolean heard = v.middle().distanceToSqr(mc.player.position()) < (v.voice == null ? 46 * 46 : 50 * 50);
            if (Settings.get().video == 0 || !v.show.sound() || v.show.paused() || left < 0.3f || !heard) {
                v.hush();
                continue;
            }
            mc.getMusicManager().stopPlaying();
            Path file = Jukebox.file(v.show.id(), FROM);
            if (file == null || now < v.start || v.voice != null && mc.getSoundManager().isActive(v.voice) || now - v.tried < 3000) {
                continue;
            }
            if (v.voice != null) {
                v.voice.quit();
            }
            v.tried = now;
            v.voice = new Jukebox.Voice(file, false) {
                @Override
                float at() {
                    return v.elapsed();
                }

                @Override
                List<Integer> tone() {
                    return Equalizer.FLAT;
                }

                @Override
                public void tick() {
                    var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
                    Speakers.Mix mix = Speakers.mix(camera.getPosition(), new Vec3(camera.getLookVector()), List.of(v.middle()));
                    x = mix.from().x;
                    y = mix.from().y;
                    z = mix.from().z;
                    volume = mix.volume() * v.show.volume() / 100f * (Pocket.on() ? 0.2f : 1);
                }
            };
            mc.getSoundManager().play(v.voice);
        }
    }

    public static String describe() {
        StringBuilder all = new StringBuilder();
        for (View v : VIEWS.values()) {
            all.append(v.show.title()).append(" at ").append(v.elapsed()).append(" frame ").append(v.film == null ? -1 : v.film.shown).append(" of ").append(v.film == null ? 0 : v.film.rate).append(" fps, drawn ").append(v.film == null ? 0 : v.film.drawn).append(", bad ").append(v.film == null ? 0 : v.film.late)
                .append(", voice ").append(v.voice != null && Minecraft.getInstance().getSoundManager().isActive(v.voice)).append("; ");
        }
        return all.toString();
    }
}
