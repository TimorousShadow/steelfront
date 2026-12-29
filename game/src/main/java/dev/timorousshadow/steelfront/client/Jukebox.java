package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.audio.OggAudioStream;
import dev.timorousshadow.steelfront.music.Equalizer;
import dev.timorousshadow.steelfront.music.Speakers;
import dev.timorousshadow.steelfront.net.MusicPackets;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class Jukebox {
    private static final String FROM = System.getProperty("steelfront.music", "https://songs.steelfront.xyz/music/file/");
    private static final long MOST = 12 << 20, KEEP = 300L << 20;
    private static final int NEAR = 52, FAR = 60;
    private static final ExecutorService WORK = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Steelfront music");
        t.setDaemon(true);
        return t;
    });
    public static final Map<BlockPos, View> DECKS = new HashMap<>();
    public static List<MusicPackets.Song> songs = List.of();
    private static final Map<String, Long> STATE = new ConcurrentHashMap<>();
    private static Level level;

    public static final class View {
        public MusicPackets.Deck deck;
        long start;
        Voice voice;
        long tried = -5000;

        public float elapsed() {
            return deck.paused() ? deck.elapsed() / 1000f : (Util.getMillis() - start) / 1000f;
        }

        boolean pocket() {
            return deck.pos().equals(MusicPackets.POCKET);
        }

        void hush() {
            if (voice != null) {
                voice.quit();
            }
            voice = null;
            tried = -5000;
        }
    }

    private static final class Voice extends AbstractTickableSoundInstance {
        private final View view;
        private final Path file;

        Voice(View view, Path file) {
            super(SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.RECORDS, SoundInstance.createUnseededRandom());
            this.view = view;
            this.file = file;
            attenuation = SoundInstance.Attenuation.NONE;
            relative = view.pocket();
            tick();
        }

        void quit() {
            stop();
        }

        @Override
        public void tick() {
            if (view.pocket()) {
                volume = view.deck.volume() / 100f;
                return;
            }
            var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
            Speakers.Mix mix = Speakers.mix(camera.getPosition(), new Vec3(camera.getLookVector()), spots(view).stream().map(BlockPos::getCenter).toList());
            x = mix.from().x;
            y = mix.from().y;
            z = mix.from().z;
            volume = mix.volume() * view.deck.volume() / 100f * (Pocket.on() ? 0.2f : 1);
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public WeighedSoundEvents resolve(SoundManager manager) {
            sound = new Sound("steelfront:music", ConstantFloat.of(1), ConstantFloat.of(1), 1, Sound.Type.FILE, true, false, 48);
            return new WeighedSoundEvents(getLocation(), null);
        }

        @Override
        public CompletableFuture<AudioStream> getStream(SoundBufferLibrary library, Sound sound, boolean loop) {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    OggAudioStream stream = new OggAudioStream(new BufferedInputStream(Files.newInputStream(file)));
                    var form = stream.getFormat();
                    long done = 0;
                    while (done < (long) (view.elapsed() * form.getFrameRate()) * form.getFrameSize()) {
                        int got = stream.read(4096).remaining();
                        if (got == 0) {
                            break;
                        }
                        done += got;
                    }
                    Equalizer tone = new Equalizer(form.getSampleRate(), form.getChannels());
                    return new AudioStream() {
                        @Override
                        public javax.sound.sampled.AudioFormat getFormat() {
                            return form;
                        }

                        @Override
                        public java.nio.ByteBuffer read(int size) throws IOException {
                            java.nio.ByteBuffer sound = stream.read(Math.min(size, (int) (form.getFrameRate() * 0.35f) * form.getFrameSize()));
                            if (sound != null) {
                                tone.apply(sound, view.deck.tone());
                            }
                            return sound;
                        }

                        @Override
                        public void close() throws IOException {
                            stream.close();
                        }
                    };
                } catch (IOException e) {
                    throw new CompletionException(e);
                }
            }, Util.backgroundExecutor());
        }
    }

    private Jukebox() {
    }

    public static void load() {
        MusicPackets.Deck.listener = Jukebox::receive;
        dev.timorousshadow.steelfront.music.PocketItem.toggle = Pocket::toggle;
        MusicPackets.Library.listener = p -> {
            songs = p.songs();
            if (p.show()) {
                Minecraft.getInstance().setScreen(new MusicScreen(p.open()));
            }
        };
    }

    static void hush(BlockPos pos) {
        View v = DECKS.get(pos);
        if (v != null) {
            v.hush();
        }
    }

    private static void world() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != level) {
            level = mc.level;
            DECKS.values().forEach(View::hush);
            DECKS.clear();
        }
    }

    static void receive(MusicPackets.Deck d) {
        world();
        View v = DECKS.computeIfAbsent(d.pos(), p -> new View());
        MusicPackets.Deck old = v.deck;
        long start = Util.getMillis() - d.elapsed();
        boolean same = old != null && old.song().equals(d.song()) && old.paused() == d.paused() && Math.abs(start - v.start) < 700;
        v.deck = d;
        if (!same) {
            v.start = start;
            v.hush();
        }
        if (!d.song().isEmpty() && !d.paused() && (old == null || !old.song().equals(d.song())) && heard(v)) {
            Minecraft.getInstance().gui.setNowPlaying(Component.literal(d.title() + ", " + d.artist()));
        }
    }

    private static boolean heard(View v) {
        var p = Minecraft.getInstance().player;
        return p != null && (v.pocket() || spots(v).stream().anyMatch(b -> b.getCenter().distanceToSqr(p.position()) < NEAR * NEAR));
    }

    private static List<BlockPos> spots(View v) {
        List<BlockPos> all = new ArrayList<>(v.deck.speakers());
        all.add(v.deck.pos());
        return all;
    }

    private static Path folder() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("steelfront-music");
    }

    private static Path file(String id) {
        if (!id.matches("[0-9a-f]{32}")) {
            return null;
        }
        Path to = folder().resolve(id + ".ogg");
        Long state = STATE.get(id);
        if (state != null && state == 0) {
            return to;
        }
        if (state == null || state > 0 && Util.getMillis() > state) {
            STATE.put(id, -1L);
            WORK.execute(() -> {
                try {
                    fetch(id, to);
                    STATE.put(id, 0L);
                } catch (IOException | RuntimeException e) {
                    org.slf4j.LoggerFactory.getLogger("steelfront").warn("Song not loaded: {}", e.toString());
                    STATE.put(id, Util.getMillis() + 20_000);
                }
            });
        }
        return null;
    }

    private static void fetch(String id, Path to) throws IOException {
        Files.createDirectories(folder());
        if (Files.exists(to)) {
            Files.setLastModifiedTime(to, FileTime.fromMillis(System.currentTimeMillis()));
            return;
        }
        HttpURLConnection c = (HttpURLConnection) URI.create(FROM + id + ".ogg").toURL().openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(12000);
        c.setInstanceFollowRedirects(false);
        c.setRequestProperty("User-Agent", "Steelfront");
        Path part = to.resolveSibling(id + ".part");
        try (var in = c.getInputStream(); var out = Files.newOutputStream(part)) {
            if (c.getResponseCode() != 200) {
                throw new IOException("answer " + c.getResponseCode());
            }
            byte[] some = new byte[65536];
            long total = 0;
            for (int n; (n = in.read(some)) > 0; ) {
                total += n;
                if (total > MOST) {
                    throw new IOException("too large");
                }
                out.write(some, 0, n);
            }
        } finally {
            c.disconnect();
        }
        Files.move(part, to, StandardCopyOption.REPLACE_EXISTING);
        trim(to);
    }

    private static void trim(Path newest) throws IOException {
        List<Path> all;
        try (var list = Files.list(folder())) {
            all = new ArrayList<>(list.filter(p -> p.getFileName().toString().matches("[0-9a-f]{32}\\.ogg")).toList());
        }
        all.sort(Comparator.comparingLong(p -> p.toFile().lastModified()));
        long total = all.stream().mapToLong(p -> p.toFile().length()).sum();
        for (Path p : all) {
            if (total <= KEEP || p.equals(newest)) {
                break;
            }
            long size = p.toFile().length();
            if (p.toFile().delete()) {
                total -= size;
                STATE.remove(p.getFileName().toString().substring(0, 32));
            }
        }
    }

    public static boolean loading(String id) {
        Long state = STATE.get(id);
        return state != null && state < 0;
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        world();
        if (mc.player == null) {
            Pocket.clear();
            return;
        }
        Pocket.tick(mc);
        long now = Util.getMillis();
        for (View v : DECKS.values()) {
            float left = v.deck.length() - v.elapsed();
            if (v.deck.song().isEmpty() || v.deck.paused() || left < 0) {
                v.hush();
                continue;
            }
            int reach = v.voice == null ? NEAR : FAR;
            if (!v.pocket() && spots(v).stream().noneMatch(b -> b.getCenter().distanceToSqr(mc.player.position()) < reach * reach)) {
                v.hush();
                continue;
            }
            mc.getMusicManager().stopPlaying();
            Path file = file(v.deck.song());
            if (file != null && (v.voice == null || !mc.getSoundManager().isActive(v.voice)) && now - v.tried > 3000 && left > 1.5f) {
                if (v.voice != null) {
                    v.voice.quit();
                }
                v.tried = now;
                v.voice = new Voice(v, file);
                mc.getSoundManager().play(v.voice);
            }
        }
    }

    public static String describe() {
        return DECKS.values().stream().map(v -> v.deck.title() + " " + v.elapsed() + " voices " + (v.voice != null && Minecraft.getInstance().getSoundManager().isActive(v.voice) ? 1 : 0) + "/" + (v.voice == null ? 0 : 1) + (v.voice == null ? "" : String.format(java.util.Locale.ROOT, " volume %.2f", v.voice.getVolume()))).toList().toString();
    }
}
