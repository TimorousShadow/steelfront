package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.net.Emotes;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadataNode;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.LoggerFactory;

public final class WebGif {
    private static final int BYTES = 6 << 20, SIDE = 1000, FRAMES = 80, WIDE = 160, KEEP = 10;
    private static final Map<String, WebGif> ALL = new LinkedHashMap<>(16, 0.75f, true);
    private static final ExecutorService WORK = Executors.newFixedThreadPool(3, r -> {
        Thread t = new Thread(r, "Steelfront GIFs");
        t.setDaemon(true);
        return t;
    });
    private static final String FROM = System.getProperty("steelfront.media", "https://mc.timorousshadow.xyz/media/");
    private static int next;

    private record Film(int w, int h, int across, int down, int[] ends, BufferedImage sheet) {
    }

    private Film film;
    private ResourceLocation at;
    private boolean failed;

    private WebGif() {
    }

    public static boolean shows(String url) {
        if (url == null || !Settings.get().gifs) {
            return false;
        }
        WebGif gif = ALL.get(url);
        return gif == null || !gif.failed;
    }

    private static WebGif of(String url) {
        return of(url, false);
    }

    private static WebGif of(String url, boolean big) {
        String name = big ? url + "#big" : url;
        WebGif have = ALL.get(name);
        if (have != null) {
            return have;
        }
        WebGif made = new WebGif();
        ALL.put(name, made);
        trim();
        WORK.execute(() -> {
            try {
                made.ready(decode(fetch(url, big), big ? 800 : WIDE));
            } catch (IOException | RuntimeException e) {
                LoggerFactory.getLogger("steelfront").info("GIF not shown: {}", e.toString());
                Minecraft.getInstance().execute(() -> made.failed = true);
            }
        });
        return made;
    }

    private static void trim() {
        var it = ALL.entrySet().iterator();
        while (ALL.size() > KEEP && it.hasNext()) {
            WebGif old = it.next().getValue();
            if (old.at != null) {
                Minecraft.getInstance().getTextureManager().release(old.at);
            }
            it.remove();
        }
    }

    public static void put(String url, byte[] data) throws IOException {
        WebGif made = new WebGif();
        ALL.put(url, made);
        made.ready(decode(data, WIDE));
        WebGif large = new WebGif();
        ALL.put(url + "#big", large);
        large.ready(decode(data, 800));
    }

    public static void clear() {
        ALL.values().forEach(g -> {
            if (g.at != null) {
                Minecraft.getInstance().getTextureManager().release(g.at);
            }
        });
        ALL.clear();
    }

    private static String key(String url) {
        try {
            return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(url.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] fetch(String url, boolean big) throws IOException {
        if (Emotes.web(url) == null) {
            throw new IOException("address not allowed");
        }
        long end = Util.getMillis() + 45000;
        for (int missing = 0; Util.getMillis() < end;) {
            HttpURLConnection c = (HttpURLConnection) URI.create(FROM + key(url) + (big ? "-big.gif" : ".gif")).toURL().openConnection();
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout(6000);
            c.setReadTimeout(8000);
            c.setRequestProperty("User-Agent", "Steelfront");
            try {
                int code = c.getResponseCode();
                if (code == 200) {
                    try (var in = c.getInputStream()) {
                        byte[] data = in.readNBytes(BYTES + 1);
                        if (data.length > BYTES) {
                            throw new IOException("too large");
                        }
                        return data;
                    }
                }
                if (code != 202 && (code != 404 || ++missing > (big ? 0 : 3))) {
                    throw new IOException("answer " + code);
                }
            } finally {
                c.disconnect();
            }
            try {
                Thread.sleep(1200);
            } catch (InterruptedException e) {
                throw new IOException("stopped");
            }
        }
        throw new IOException("took too long");
    }

    private static int number(org.w3c.dom.Node root, String name, String key) {
        var all = ((IIOMetadataNode) root).getElementsByTagName(name);
        return all.getLength() == 0 ? 0 : Integer.parseInt(((IIOMetadataNode) all.item(0)).getAttribute(key));
    }

    private static Film decode(byte[] data, int wide) throws IOException {
        if (data.length < 13 || data[0] != 'G' || data[1] != 'I' || data[2] != 'F') {
            throw new IOException("not a GIF");
        }
        int w = data[6] & 255 | (data[7] & 255) << 8;
        int h = data[8] & 255 | (data[9] & 255) << 8;
        if (w < 1 || h < 1 || w > SIDE || h > SIDE) {
            throw new IOException("size " + w + " x " + h);
        }
        float shrink = Math.min(1, wide / (float) Math.max(w, h));
        int sw = Math.max(1, Math.round(w * shrink));
        int sh = Math.max(1, Math.round(h * shrink));
        List<BufferedImage> frames = new ArrayList<>();
        List<Integer> ends = new ArrayList<>();
        ImageReader reader = ImageIO.getImageReadersByFormatName("gif").next();
        try (var in = new javax.imageio.stream.MemoryCacheImageInputStream(new ByteArrayInputStream(data))) {
            reader.setInput(in, false);
            int many = Math.min(FRAMES, reader.getNumImages(true));
            int limit = 4096 / (int) Math.ceil(Math.sqrt(Math.max(1, many)));
            if (Math.max(sw, sh) > limit) {
                float less = limit / (float) Math.max(sw, sh);
                sw = Math.max(1, (int) (sw * less));
                sh = Math.max(1, (int) (sh * less));
            }
            BufferedImage full = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            int time = 0;
            for (int i = 0; i < FRAMES; i++) {
                BufferedImage part;
                org.w3c.dom.Node meta;
                try {
                    if (reader.getWidth(i) > SIDE || reader.getHeight(i) > SIDE) {
                        throw new IOException("frame too large");
                    }
                    part = reader.read(i);
                    meta = reader.getImageMetadata(i).getAsTree("javax_imageio_gif_image_1.0");
                } catch (IndexOutOfBoundsException end) {
                    break;
                }
                var controls = ((IIOMetadataNode) meta).getElementsByTagName("GraphicControlExtension");
                String after = controls.getLength() == 0 ? "" : ((IIOMetadataNode) controls.item(0)).getAttribute("disposalMethod");
                int x = number(meta, "ImageDescriptor", "imageLeftPosition");
                int y = number(meta, "ImageDescriptor", "imageTopPosition");
                BufferedImage kept = null;
                if (after.equals("restoreToPrevious")) {
                    kept = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                    kept.setData(full.getData());
                }
                Graphics2D g = full.createGraphics();
                g.drawImage(part, x, y, null);
                BufferedImage small = new BufferedImage(sw, sh, BufferedImage.TYPE_INT_ARGB);
                Graphics2D s = small.createGraphics();
                s.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                s.drawImage(full, 0, 0, sw, sh, null);
                s.dispose();
                frames.add(small);
                int wait = number(meta, "GraphicControlExtension", "delayTime") * 10;
                time += wait < 20 ? 100 : wait;
                ends.add(time);
                if (after.equals("restoreToBackgroundColor")) {
                    g.setComposite(AlphaComposite.Clear);
                    g.fillRect(x, y, part.getWidth(), part.getHeight());
                }
                g.dispose();
                if (kept != null) {
                    full = kept;
                }
            }
        } finally {
            reader.dispose();
        }
        if (frames.isEmpty()) {
            throw new IOException("no frames");
        }
        int across = (int) Math.ceil(Math.sqrt(frames.size()));
        int down = (frames.size() + across - 1) / across;
        BufferedImage sheet = new BufferedImage(across * sw, down * sh, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        for (int i = 0; i < frames.size(); i++) {
            g.drawImage(frames.get(i), i % across * sw, i / across * sh, null);
        }
        g.dispose();
        return new Film(sw, sh, across, down, ends.stream().mapToInt(Integer::intValue).toArray(), sheet);
    }

    private void ready(Film made) {
        NativeImage pixels = new NativeImage(made.sheet.getWidth(), made.sheet.getHeight(), false);
        for (int y = 0; y < pixels.getHeight(); y++) {
            for (int x = 0; x < pixels.getWidth(); x++) {
                int c = made.sheet.getRGB(x, y);
                pixels.setPixelRGBA(x, y, c & 0xFF00FF00 | (c & 255) << 16 | c >> 16 & 255);
            }
        }
        Minecraft.getInstance().execute(() -> {
            if (!ALL.containsValue(this)) {
                pixels.close();
                return;
            }
            DynamicTexture texture = new DynamicTexture(pixels);
            texture.setFilter(true, false);
            at = new ResourceLocation("steelfront", "webgif/" + next++);
            Minecraft.getInstance().getTextureManager().register(at, texture);
            film = new Film(made.w, made.h, made.across, made.down, made.ends, null);
        });
    }

    static float wide(String url, float high) {
        WebGif gif = of(url);
        return gif.film == null ? high * 1.6f : Math.min(high * 2.4f, high * gif.film.w / gif.film.h);
    }

    static boolean ready(String url) {
        WebGif gif = ALL.get(url);
        return gif != null && gif.film != null;
    }

    static boolean large(GuiGraphics g, String url, float cx, float cy, float w, float h) {
        WebGif gif = of(url, true);
        if (gif.film == null || gif.at == null) {
            gif = of(url);
        }
        if (gif.film == null || gif.at == null) {
            return false;
        }
        float k = Math.min(w / gif.film.w, h / gif.film.h);
        float pw = gif.film.w * k;
        float ph = gif.film.h * k;
        Draw.rect(g, cx - pw / 2 - 2, cy - ph / 2 - 2, pw + 4, ph + 4, 0xFF3A3D49);
        show(g, gif, cx - pw / 2, cy - ph / 2, pw, ph, 0, 1, 1);
        SHOWN[0] = pw;
        SHOWN[1] = ph;
        return true;
    }

    static final float[] SHOWN = new float[2];

    static void drop(String url) {
        WebGif gif = ALL.remove(url + "#big");
        if (gif != null && gif.at != null) {
            Minecraft.getInstance().getTextureManager().release(gif.at);
        }
    }

    static void draw(GuiGraphics g, String url, float x, float y, float w, float h, float from, float part, float alpha) {
        WebGif gif = of(url);
        if (gif.film == null || gif.at == null) {
            Draw.rect(g, x, y, w, h, Draw.fade(0xFF1B1C22, alpha));
            if (from + part > 0.5f && from <= 0.5f) {
                Draw.centre(g, Draw.Face.TEXT, gif.failed ? "Not available" : "Loading", x + w / 2, y + h / 2 - Draw.half(Draw.Face.TEXT, 6), 6, Draw.fade(0xFF9A99A6, alpha));
            }
            return;
        }
        show(g, gif, x, y, w, h, from, part, alpha);
    }

    private static void show(GuiGraphics g, WebGif gif, float x, float y, float w, float h, float from, float part, float alpha) {
        Film f = gif.film;
        int time = (int) (Util.getMillis() % f.ends[f.ends.length - 1]);
        int n = 0;
        while (f.ends[n] <= time) {
            n++;
        }
        ChatText.picture(g, gif.at, x, y, w, h, n % f.across / (float) f.across, (n / f.across + from) / f.down, 1f / f.across, part / f.down, alpha);
    }
}
