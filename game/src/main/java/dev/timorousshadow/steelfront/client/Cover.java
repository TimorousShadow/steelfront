package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.client.ui.Draw;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class Cover {
    private static final String FROM = System.getProperty("steelfront.music", "https://songs.steelfront.xyz/music/file/").replace("/file/", "/cover/");
    private static final int SIDE = 128, BYTES = 200_000, KEEP = 60;
    private static final List<Item> DISCS = List.of(Items.MUSIC_DISC_13, Items.MUSIC_DISC_CAT, Items.MUSIC_DISC_BLOCKS, Items.MUSIC_DISC_CHIRP, Items.MUSIC_DISC_FAR, Items.MUSIC_DISC_MALL, Items.MUSIC_DISC_MELLOHI, Items.MUSIC_DISC_STAL, Items.MUSIC_DISC_STRAD, Items.MUSIC_DISC_WAIT);
    private static final Map<String, Cover> ALL = new LinkedHashMap<>(16, 0.75f, true);
    private static final ExecutorService WORK = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "Steelfront covers");
        t.setDaemon(true);
        return t;
    });

    private ResourceLocation at;
    private long again = Long.MAX_VALUE;

    private Cover() {
    }

    static ItemStack disc(String id) {
        return new ItemStack(DISCS.get(Math.floorMod(id.hashCode(), DISCS.size())));
    }

    static ResourceLocation at(String id, boolean cover) {
        return cover && id.matches("[0-9a-f]{32}") ? of(id).at : null;
    }

    public static void draw(GuiGraphics g, String id, float x, float y, float size) {
        draw(g, id, Jukebox.songs.stream().anyMatch(s -> s.id().equals(id) && s.cover()), x, y, size);
    }

    public static void draw(GuiGraphics g, String id, boolean cover, float x, float y, float size) {
        ResourceLocation have = at(id, cover);
        Draw.rect(g, x, y, size, size, 0xFF0C0C10);
        if (have == null) {
            Draw.item(g, disc(id), x + size * 0.08f, y + size * 0.08f, size * 0.84f);
            return;
        }
        g.flush();
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(size / SIDE, size / SIDE, 1);
        g.blit(have, 0, 0, 0, 0, SIDE, SIDE, SIDE, SIDE);
        g.pose().popPose();
    }

    private static Cover of(String id) {
        Cover have = ALL.get(id);
        if (have != null && Util.getMillis() < have.again) {
            return have;
        }
        Cover made = have == null ? new Cover() : have;
        made.again = Long.MAX_VALUE;
        ALL.put(id, made);
        var it = ALL.entrySet().iterator();
        while (ALL.size() > KEEP) {
            Cover old = it.next().getValue();
            if (old.at != null) {
                Minecraft.getInstance().getTextureManager().release(old.at);
            }
            it.remove();
        }
        WORK.execute(() -> {
            try {
                NativeImage pixels = fetch(id);
                Minecraft.getInstance().execute(() -> {
                    if (ALL.get(id) != made) {
                        pixels.close();
                        return;
                    }
                    DynamicTexture texture = new DynamicTexture(pixels);
                    texture.setFilter(true, false);
                    made.at = new ResourceLocation(Steelfront.ID, "cover/" + id);
                    Minecraft.getInstance().getTextureManager().register(made.at, texture);
                });
            } catch (IOException | RuntimeException e) {
                org.slf4j.LoggerFactory.getLogger("steelfront").info("Cover not shown: {}", e.toString());
                Minecraft.getInstance().execute(() -> made.again = Util.getMillis() + 60_000);
            }
        });
        return made;
    }

    private static NativeImage fetch(String id) throws IOException {
        HttpURLConnection c = (HttpURLConnection) URI.create(FROM + id + ".png").toURL().openConnection();
        c.setConnectTimeout(6000);
        c.setReadTimeout(8000);
        c.setInstanceFollowRedirects(false);
        c.setRequestProperty("User-Agent", "Steelfront");
        try {
            if (c.getResponseCode() != 200) {
                throw new IOException("answer " + c.getResponseCode());
            }
            byte[] data;
            try (var in = c.getInputStream()) {
                data = in.readNBytes(BYTES + 1);
            }
            if (data.length > BYTES || data.length < 24 || data[1] != 'P' || data[2] != 'N' || data[3] != 'G') {
                throw new IOException("not a cover");
            }
            var head = java.nio.ByteBuffer.wrap(data);
            if (head.getInt(16) != SIDE || head.getInt(20) != SIDE) {
                throw new IOException("wrong size");
            }
            return NativeImage.read(new ByteArrayInputStream(data));
        } finally {
            c.disconnect();
        }
    }
}
