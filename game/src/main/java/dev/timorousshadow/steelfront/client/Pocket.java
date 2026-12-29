package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.music.Equalizer;
import dev.timorousshadow.steelfront.net.MusicPackets;
import dev.timorousshadow.steelfront.net.MusicPackets.Act;
import dev.timorousshadow.steelfront.net.MusicPackets.Song;
import dev.timorousshadow.steelfront.net.Net;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public final class Pocket {
    private static final List<Song> queue = new ArrayList<>(), past = new ArrayList<>();
    private static final RandomSource RANDOM = RandomSource.create();
    private static Song song;
    private static boolean paused, told, casting;
    private static long lastCast;
    private static int mode, missing;
    private static long held;

    private Pocket() {
    }

    public static boolean on() {
        return song != null && !paused;
    }

    static boolean worn() {
        return song != null && !speaker();
    }

    private static List<Integer> tone() {
        List<Integer> t = Settings.get().pocketTone;
        return t.size() == Equalizer.FLAT.size() ? List.copyOf(t) : Equalizer.FLAT;
    }

    private static long elapsed() {
        var v = Jukebox.DECKS.get(MusicPackets.POCKET);
        return v == null || v.deck.song().isEmpty() ? held : (long) (v.elapsed() * 1000);
    }

    public static boolean speaker() {
        return Settings.get().pocketSpeaker;
    }

    static void speaker(boolean on) {
        Settings.get().pocketSpeaker = on;
        Settings.save();
        cast(elapsed());
    }

    private static void cast(long at) {
        boolean on = speaker() && on();
        if (on || casting) {
            casting = on;
            lastCast = net.minecraft.Util.getMillis();
            Net.toServer(new MusicPackets.Cast(on ? song.id() : "", (int) Math.max(0, at), Settings.get().pocketVolume, tone()));
        }
    }

    static void push(long at) {
        held = at;
        cast(at);
        Jukebox.receive(new MusicPackets.Deck(MusicPackets.POCKET, song == null ? "" : song.id(), song == null ? "" : song.title(), song == null ? "" : song.artist(), song == null ? 0 : song.length(), at, paused, mode, Settings.get().pocketVolume, true, List.of(), queue.stream().map(Song::id).toList(), song != null && song.cover(), queue.isEmpty() ? "" : queue.get(0).title(), tone(), 0));
    }

    private static void start(Song next, boolean keep) {
        if (keep && song != null && next != song) {
            past.add(song);
        }
        song = next;
        paused = false;
        push(0);
    }

    private static void next(boolean skipped) {
        if (mode == 1 && !skipped && song != null) {
            Jukebox.hush(MusicPackets.POCKET);
            push(0);
        } else if (!queue.isEmpty()) {
            start(queue.remove(0), true);
        } else if (mode == 2 && !Jukebox.songs.isEmpty()) {
            Song old = song;
            List<Song> all = Jukebox.songs.stream().filter(s -> old == null || Jukebox.songs.size() == 1 || !s.id().equals(old.id())).toList();
            start(all.get(RANDOM.nextInt(all.size())), true);
        } else {
            start(null, true);
        }
    }

    public static void batch(List<Song> all) {
        if (!all.isEmpty()) {
            queue.clear();
            queue.addAll(all.subList(1, all.size()));
            start(all.get(0), true);
        }
    }

    public static void order(Act act, String id, int value) {
        Settings kept = Settings.get();
        Song pick = Jukebox.songs.stream().filter(s -> s.id().equals(id)).findFirst().orElse(null);
        long at = elapsed();
        switch (act) {
            case PLAY -> {
                if (pick != null) {
                    start(pick, true);
                }
            }
            case ADD -> {
                if (pick != null && song == null) {
                    start(pick, true);
                } else if (pick != null) {
                    queue.add(pick);
                    push(at);
                }
            }
            case SKIP -> next(true);
            case BACK -> {
                if (at > 4000 || past.isEmpty()) {
                    push(0);
                } else {
                    start(past.remove(past.size() - 1), false);
                }
            }
            case PAUSE -> {
                if (song != null) {
                    paused = !paused;
                    push(at);
                }
            }
            case SEEK -> push(song == null ? 0 : Mth.clamp(value, 0, Math.max(0, (int) (song.length() * 1000) - 500)));
            case MODE -> {
                mode = Math.floorMod(value, 3);
                push(at);
            }
            case VOLUME -> {
                kept.pocketVolume = Mth.clamp(value, 0, 100);
                Settings.save();
                push(at);
            }
            case TONE -> {
                List<Integer> t = new ArrayList<>(tone());
                int band = value >> 11;
                if (band >= 0 && band < t.size()) {
                    t.set(band, Mth.clamp((value & 2047) - Equalizer.MOST, -Equalizer.MOST, Equalizer.MOST));
                }
                kept.pocketTone = t;
                Settings.save();
                push(at);
            }
            case PRESET -> {
                kept.pocketTone = new ArrayList<>(Equalizer.PRESETS.get(value));
                Settings.save();
                push(at);
            }
            case STOP -> {
                queue.clear();
                start(null, true);
            }
            case DROP -> {
                if (value >= 0 && value < queue.size()) {
                    queue.remove(value);
                    push(at);
                }
            }
            default -> {
            }
        }
    }

    public static void toggle() {
        Minecraft mc = Minecraft.getInstance();
        order(Act.PAUSE, "", 0);
        mc.gui.setOverlayMessage(Component.literal(song == null ? "Nothing is playing. Use the player to choose a song" : paused ? "Paused" : song.title()), false);
    }

    static void clear() {
        song = null;
        queue.clear();
        past.clear();
        paused = told = casting = false;
        mode = missing = 0;
        held = 0;
    }

    static void tick(Minecraft mc) {
        var item = Content.item("music_player");
        boolean has = mc.player.getInventory().countItem(item) > 0 || mc.player.containerMenu.getCarried().is(item);
        missing = has ? 0 : missing + 1;
        if (song != null) {
            var v = Jukebox.DECKS.get(MusicPackets.POCKET);
            if (missing > 20) {
                order(Act.STOP, "", 0);
            } else if (v == null) {
                push(held);
            } else if (!paused) {
                held = (long) (v.elapsed() * 1000);
                if (v.elapsed() > song.length() + 0.4f) {
                    next(false);
                }
            }
        }
        if (casting && net.minecraft.Util.getMillis() - lastCast > 3000) {
            cast(elapsed());
        }
        boolean ears = song != null && !speaker();
        if (told != ears && (has || told)) {
            told = ears;
            Net.toServer(new MusicPackets.Order(MusicPackets.POCKET, Act.WEAR, "", told ? 1 : 0));
        }
    }
}
