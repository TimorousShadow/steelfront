package dev.timorousshadow.steelfront.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import dev.timorousshadow.steelfront.Steelfront;
import io.netty.handler.timeout.ReadTimeoutHandler;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.GZIPOutputStream;

@Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.CLIENT)
public final class Report {
    private static final String TO = System.getProperty("steelfront.report", "https://steelfront.xyz/logs/send");
    private static final int LOG = 380_000, CRASH = 160_000;
    private static final List<String> DROP = List.of("[CHAT]", "accesstoken", "session id", "sessionid", "clientsecret", "authorization:", "password", "setting user:", "--uuid", "--xuid");
    private static final Pattern HOME = Pattern.compile("(?i)([a-z]:[\\\\/]+users[\\\\/]+|/users/|/home/|%5cusers%5c|/users%2f)[^\\\\/\\s\"':;,)\\]%]+(?: [^\\\\/\\s\"':;,)\\]]+(?=[\\\\/]))*");
    private static final Pattern MAIL = Pattern.compile("[\\w.+-]+@[\\w-]+\\.[\\w.-]*[A-Za-z]");
    private static final Pattern FOUR = Pattern.compile("(?<![\\w.])(?:\\d{1,3}\\.){3}\\d{1,3}(?![\\w.]*\\.jar)(?!\\w)");
    private static final Pattern SIX = Pattern.compile("(?i)(?<![\\w:])(?:[0-9a-f]{1,4}:){4,7}[0-9a-f]{1,4}(?![\\w:])|(?<![\\w:])(?:[0-9a-f]{1,4}:){1,6}:(?:[0-9a-f]{1,4}:){0,5}[0-9a-f]{1,4}(?![\\w:])");
    private static final Pattern IDS = Pattern.compile("(?i)\\b[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}\\b|\\b[0-9a-f]{32}\\b");
    private static final Pattern SECRET = Pattern.compile("\\beyJ[\\w-]+(?:\\.[\\w-]+)*|(?<![\\w/.$])[A-Za-z0-9_-]{48,}(?![\\w/.$])");
    private static final Pattern QUERY = Pattern.compile("(https?://[^\\s?#\"']+)[?#][^\\s\"']+");
    private static final Pattern DOOR = Pattern.compile("(?i)(steelfront\\.xyz/(?:link|panel|music|video)/)[^\\s\"']+");
    private static volatile long beat = System.nanoTime();
    private static volatile boolean playing;
    private static String freezes = "";

    private Report() {
    }

    public static String scrub(String raw) {
        StringBuilder out = new StringBuilder(raw.length());
        List<String> own = new ArrayList<>();
        for (String s : new String[]{System.getProperty("user.name"), System.getenv("COMPUTERNAME"), System.getenv("USERDOMAIN"), System.getenv("HOSTNAME")}) {
            if (s != null && s.length() >= 3) {
                own.add(s);
            }
        }
        Pattern mine = own.isEmpty() ? null : Pattern.compile("(?i)(?<![A-Za-z0-9])(?:" + String.join("|", own.stream().map(Pattern::quote).toList()) + ")(?![A-Za-z0-9])");
        for (String line : raw.split("\\R")) {
            String low = line.toLowerCase(Locale.ROOT);
            if (DROP.stream().anyMatch(d -> low.contains(d.toLowerCase(Locale.ROOT)))) {
                continue;
            }
            line = HOME.matcher(line).replaceAll("$1player");
            line = DOOR.matcher(line).replaceAll("$1<hidden>");
            line = QUERY.matcher(line).replaceAll("$1?<hidden>");
            line = MAIL.matcher(line).replaceAll("<email>");
            line = IDS.matcher(line).replaceAll("<id>");
            line = SECRET.matcher(line).replaceAll("<hidden>");
            line = FOUR.matcher(line).replaceAll("<address>");
            line = SIX.matcher(line).replaceAll("<address>");
            if (mine != null) {
                line = mine.matcher(line).replaceAll("player");
            }
            line = line.replace("\t", "    ");
            out.append(line, 0, Math.min(line.length(), 1200)).append('\n');
        }
        return out.toString();
    }

    private static String read(Path file, int most) {
        try {
            byte[] all = Files.readAllBytes(file);
            if (all.length <= most) {
                return new String(all, StandardCharsets.UTF_8);
            }
            int head = most / 5;
            return new String(all, 0, head, StandardCharsets.UTF_8) + "\n... " + (all.length - most) / 1024 + " KB left out ...\n" + new String(all, all.length - most + head, most - head, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        }
    }

    private static Path newest(Path folder, String start) {
        try (Stream<Path> all = Files.list(folder)) {
            return all.filter(p -> p.getFileName().toString().startsWith(start) && Files.isRegularFile(p)).max(Comparator.comparingLong(p -> p.toFile().lastModified())).orElse(null);
        } catch (IOException e) {
            return null;
        }
    }

    private static List<Path> crashes() {
        Path game = Minecraft.getInstance().gameDirectory.toPath();
        List<Path> out = new ArrayList<>();
        for (Path p : new Path[]{newest(game.resolve("crash-reports"), "crash-"), newest(game, "hs_err_pid")}) {
            if (p != null && System.currentTimeMillis() - p.toFile().lastModified() < 3 * 86_400_000L) {
                out.add(p);
            }
        }
        return out;
    }

    public static boolean crashed() {
        long seen = Settings.get().crash;
        return crashes().stream().anyMatch(p -> p.toFile().lastModified() > seen);
    }

    public static void seen() {
        Settings.get().crash = System.currentTimeMillis();
        Settings.save();
    }

    public static String gather() {
        Runtime r = Runtime.getRuntime();
        Path logs = Minecraft.getInstance().gameDirectory.toPath().resolve("logs");
        List<Path> crash = crashes();
        StringBuilder s = new StringBuilder("Steelfront ").append(Steelfront.RELEASE).append("\nSystem: ").append(System.getProperty("os.name")).append(", Java ").append(Runtime.version().feature())
            .append(", ").append(r.availableProcessors()).append(" threads\nMemory: ").append((r.totalMemory() - r.freeMemory()) >> 20).append(" of ").append(r.maxMemory() >> 20).append(" MB\nFreezes this session: ")
            .append(freezes.isEmpty() ? "none" : freezes).append("\n\n");
        for (Path p : crash) {
            s.append("===== Crash report, ").append((System.currentTimeMillis() - p.toFile().lastModified()) / 60_000).append(" minutes old =====\n").append(read(p, CRASH)).append('\n');
        }
        if (crashed()) {
            Path old = logs.resolve("debug-1.log.gz");
            if (Files.isRegularFile(old)) {
                try (var in = new java.util.zip.GZIPInputStream(Files.newInputStream(old))) {
                    String text = new String(in.readNBytes(24 << 20), StandardCharsets.UTF_8);
                    s.append("===== End of the session before =====\n").append(text, Math.max(0, text.length() - CRASH), text.length()).append('\n');
                } catch (IOException e) {
                    s.append("The session before could not be read\n");
                }
            }
        }
        s.append("===== Game log =====\n").append(read(logs.resolve("latest.log"), LOG));
        return scrub(s.toString());
    }

    public static CompletableFuture<String> send(String text, String note) {
        JsonObject o = new JsonObject();
        o.addProperty("name", Minecraft.getInstance().getUser().getName());
        o.addProperty("release", Steelfront.RELEASE);
        o.addProperty("note", scrub(note).strip());
        o.addProperty("crash", crashed());
        o.addProperty("text", text);
        return CompletableFuture.supplyAsync(() -> {
            try {
                ByteArrayOutputStream raw = new ByteArrayOutputStream();
                try (GZIPOutputStream zip = new GZIPOutputStream(raw)) {
                    zip.write(o.toString().getBytes(StandardCharsets.UTF_8));
                }
                HttpURLConnection c = (HttpURLConnection) URI.create(TO).toURL().openConnection();
                c.setConnectTimeout(10_000);
                c.setReadTimeout(20_000);
                c.setInstanceFollowRedirects(false);
                c.setRequestMethod("POST");
                c.setRequestProperty("User-Agent", "Steelfront");
                c.setRequestProperty("Content-Type", "application/gzip");
                c.setDoOutput(true);
                c.setFixedLengthStreamingMode(raw.size());
                try (var out = c.getOutputStream()) {
                    raw.writeTo(out);
                }
                int code = c.getResponseCode();
                if (code == 429) {
                    return "-You sent a few logs already. Try again in an hour.";
                }
                if (code != 200) {
                    return "-The server refused it (" + code + ").";
                }
                try (var in = c.getInputStream()) {
                    String id = JsonParser.parseString(new String(in.readNBytes(400), StandardCharsets.UTF_8)).getAsJsonObject().get("id").getAsString();
                    return id.matches("[A-Z0-9]{6}") ? id : "-Unexpected answer.";
                }
            } catch (IOException | RuntimeException e) {
                LogUtils.getLogger().warn("Log not sent: {}", e.toString());
                return "-Could not reach the server. Check your internet.";
            }
        }, Util.ioPool());
    }

    @SubscribeEvent
    public static void enter(ClientPlayerNetworkEvent.LoggingIn event) {
        var pipe = event.getConnection().channel().pipeline();
        if (pipe.get("timeout") != null) {
            pipe.replace("timeout", "timeout", new ReadTimeoutHandler(90));
        }
    }

    private static long collected() {
        return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(GarbageCollectorMXBean::getCollectionTime).sum();
    }

    @SubscribeEvent
    public static void render(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            beat = System.nanoTime();
            playing = Minecraft.getInstance().level != null;
        }
    }

    public static void watch(Thread game) {
        Thread t = new Thread(() -> {
            long last = System.nanoTime(), gc = collected(), began = 0, gcThen = 0;
            while (true) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    return;
                }
                long now = System.nanoTime();
                double slept = (now - last) / 1e9;
                if (slept > 3 && playing) {
                    note(String.format(Locale.ROOT, "whole game paused %.1f s, %.1f s of it cleaning memory", slept, (collected() - gc) / 1000.0));
                }
                last = now;
                gc = collected();
                double still = (now - beat) / 1e9;
                if (playing && still > 5 && began == 0) {
                    began = beat;
                    gcThen = gc;
                    StringBuilder where = new StringBuilder();
                    StackTraceElement[] stack = game.getStackTrace();
                    for (int i = 0; i < Math.min(22, stack.length); i++) {
                        where.append("\n    at ").append(stack[i]);
                    }
                    LogUtils.getLogger().warn("Steelfront freeze, picture stopped for {} s at{}", Math.round(still), where);
                } else if (began != 0 && still < 1) {
                    note(String.format(Locale.ROOT, "picture frozen %.1f s, %.1f s of it cleaning memory", (beat - began) / 1e9, (gc - gcThen) / 1000.0));
                    began = 0;
                }
            }
        }, "Steelfront freeze watch");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    private static void note(String what) {
        LogUtils.getLogger().warn("Steelfront freeze: {}", what);
        if (freezes.length() < 600) {
            freezes += (freezes.isEmpty() ? "" : "; ") + what;
        }
    }
}
