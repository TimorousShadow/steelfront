package dev.timorousshadow.steelfront.client;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.platform.NativeImage;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.net.FactionPacket;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.LoggerFactory;

public final class Atlas {
    public static final int SIDE = 512;
    private static final int KEEP = 20;

    public static class Point {
        public String name = "Waypoint", world = "";
        public int x, y, z, colour;
        public boolean shown = true;
    }

    static final class Tile {
        final int x, z;
        final Path file;
        final ResourceLocation id;
        final DynamicTexture texture;
        boolean dirty, changed;
        long used;

        Tile(int x, int z, Path file, NativeImage image) {
            this.x = x;
            this.z = z;
            this.file = file;
            this.id = Steelfront.id("atlas/" + (x + "_" + z).replace('-', 'm'));
            this.texture = new DynamicTexture(image);
            Minecraft.getInstance().getTextureManager().register(id, texture);
        }

        void save() {
            if (!dirty) {
                return;
            }
            dirty = false;
            try {
                Files.createDirectories(file.getParent());
                texture.getPixels().writeToFile(file);
            } catch (IOException e) {
                LoggerFactory.getLogger("steelfront").warn("Could not save the map", e);
            }
        }
    }

    public static final class Grave extends Point {
        long until;

        public int minutes() {
            return (int) Math.max(1, (until - net.minecraft.Util.getMillis() + 59_999) / 60_000);
        }
    }

    public static final List<Point> POINTS = new ArrayList<>();
    private static final List<Grave> GRAVES = new ArrayList<>();

    public static void graves(dev.timorousshadow.steelfront.net.GravePacket packet) {
        List<Grave> old = List.copyOf(GRAVES);
        GRAVES.clear();
        for (var s : packet.graves()) {
            Grave g = new Grave();
            g.world = s.world();
            g.x = s.at().getX();
            g.y = s.at().getY();
            g.z = s.at().getZ();
            g.colour = 0xE8E4D8;
            g.until = net.minecraft.Util.getMillis() + s.seconds() * 1000L;
            old.stream().filter(o -> o.x == g.x && o.y == g.y && o.z == g.z && o.world.equals(g.world)).findFirst().ifPresent(o -> {
                g.shown = o.shown;
                g.colour = o.colour;
            });
            GRAVES.add(g);
        }
    }

    public static List<Grave> graves() {
        GRAVES.removeIf(g -> net.minecraft.Util.getMillis() > g.until);
        GRAVES.forEach(g -> g.name = "Grave, " + g.minutes() + " min");
        return GRAVES;
    }

    public static List<Point> all() {
        List<Point> out = new ArrayList<>(graves());
        out.addAll(POINTS);
        return out;
    }
    static final Map<Long, Integer> LAND = new HashMap<>();
    private static final Map<Long, Tile> TILES = new HashMap<>();
    private static Path home;
    private static String world = "";
    private static FactionPacket known;
    private static int step;

    private Atlas() {
    }

    public static String world() {
        return world;
    }

    private static Path open(Minecraft mc) {
        if (home == null) {
            String server = mc.getCurrentServer() == null ? "single" : mc.getCurrentServer().ip.replaceFirst("^(play\\.)?steelfront\\.xyz", "mc.timorousshadow.xyz");
            BlockPos spawn = mc.level.getSharedSpawnPos();
            home = FMLPaths.GAMEDIR.get().resolve("steelfront-map").resolve((server + "_" + spawn.getX() + "_" + spawn.getZ()).replaceAll("[^A-Za-z0-9_-]", "-"));
            POINTS.clear();
            Path file = home.resolve("waypoints.json");
            if (Files.exists(file)) {
                try {
                    List<Point> read = new Gson().fromJson(Files.readString(file), new TypeToken<List<Point>>() {}.getType());
                    if (read != null) {
                        read.stream().filter(p -> p != null && p.name != null && p.world != null).forEach(POINTS::add);
                    }
                } catch (IOException | com.google.gson.JsonParseException e) {
                    LoggerFactory.getLogger("steelfront").warn("Could not read waypoints", e);
                }
            }
        }
        return home;
    }

    public static void keep() {
        if (home == null) {
            return;
        }
        try {
            Files.createDirectories(home);
            Files.writeString(home.resolve("waypoints.json"), new Gson().toJson(POINTS));
        } catch (IOException e) {
            LoggerFactory.getLogger("steelfront").warn("Could not save waypoints", e);
        }
    }

    public static void close() {
        TILES.values().forEach(t -> {
            t.save();
            Minecraft.getInstance().getTextureManager().release(t.id);
        });
        TILES.clear();
        LAND.clear();
        POINTS.clear();
        home = null;
        known = null;
        world = "";
    }

    static Tile tile(int tx, int tz, boolean make) {
        long key = ChunkPos.asLong(tx, tz);
        Tile tile = TILES.get(key);
        if (tile == null) {
            Path file = home.resolve(world.replace(':', '_').replace('/', '_')).resolve(tx + "." + tz + ".png");
            NativeImage image = null;
            if (Files.exists(file)) {
                try (InputStream in = Files.newInputStream(file)) {
                    image = NativeImage.read(in);
                    if (image.getWidth() != SIDE || image.getHeight() != SIDE) {
                        image.close();
                        image = null;
                    }
                } catch (IOException e) {
                    LoggerFactory.getLogger("steelfront").warn("Could not read a map tile, starting it again", e);
                }
            }
            if (image == null) {
                if (!make) {
                    return null;
                }
                image = new NativeImage(SIDE, SIDE, true);
            }
            if (TILES.size() >= KEEP) {
                Tile old = TILES.values().stream().min(java.util.Comparator.comparingLong(t -> t.used)).orElseThrow();
                old.save();
                Minecraft.getInstance().getTextureManager().release(old.id);
                TILES.values().remove(old);
            }
            tile = new Tile(tx, tz, file, image);
            TILES.put(key, tile);
        }
        tile.used = System.nanoTime();
        return tile;
    }

    static void ready(Tile tile) {
        if (tile.changed) {
            tile.changed = false;
            tile.texture.upload();
        }
    }

    public static void tick(Minecraft mc, LocalPlayer player) {
        String now = mc.level.dimension().location().toString();
        open(mc);
        if (!now.equals(world)) {
            TILES.values().forEach(t -> {
                t.save();
                mc.getTextureManager().release(t.id);
            });
            TILES.clear();
            LAND.clear();
            known = null;
            world = now;
        }
        if (known != FactionPacket.last) {
            known = FactionPacket.last;
            for (int i = 0; i < known.claims().length; i++) {
                long key = ChunkPos.asLong(known.cx() - FactionPacket.REACH + i % FactionPacket.SIDE, known.cz() - FactionPacket.REACH + i / FactionPacket.SIDE);
                if (known.claims()[i] == 0) {
                    LAND.remove(key);
                } else {
                    LAND.put(key, known.claims()[i]);
                }
            }
        }
        boolean roof = mc.level.dimensionType().hasCeiling();
        int reach = Math.min(roof ? 3 : 8, mc.options.getEffectiveRenderDistance());
        int across = reach * 2 + 1;
        for (int n = 0; n < (Quality.now() == Quality.LOW ? 1 : 2); n++) {
            step = (step + 1) % (across * across);
            chunk(mc, (player.getBlockX() >> 4) - reach + step % across, (player.getBlockZ() >> 4) - reach + step / across, roof ? player.getBlockY() : Integer.MAX_VALUE);
        }
        if (player.tickCount % 200 == 0) {
            TILES.values().stream().filter(t -> t.dirty).findFirst().ifPresent(Tile::save);
        }
    }

    private static void chunk(Minecraft mc, int cx, int cz, int top) {
        if (!mc.level.getChunkSource().hasChunk(cx, cz)) {
            return;
        }
        Tile tile = tile(cx >> 5, cz >> 5, true);
        NativeImage image = tile.texture.getPixels();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        boolean north = mc.level.getChunkSource().hasChunk(cx, cz - 1);
        boolean changed = false;
        for (int i = 0; i < 16; i++) {
            int before = Integer.MIN_VALUE;
            for (int j = north ? -1 : 0; j < 16; j++) {
                int colour = Radar.column(mc.level, p, cx * 16 + i, cz * 16 + j, top, before);
                before = p.getY();
                int u = (cx & 31) * 16 + i;
                int v = (cz & 31) * 16 + j;
                if (j >= 0 && image.getPixelRGBA(u, v) != colour && (top == Integer.MAX_VALUE || colour != Radar.VOID)) {
                    image.setPixelRGBA(u, v, colour);
                    changed = true;
                }
            }
        }
        tile.dirty |= changed;
        tile.changed |= changed;
    }
}
