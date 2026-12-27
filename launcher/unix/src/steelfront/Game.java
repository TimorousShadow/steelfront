package steelfront;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

final class Game {
    static final boolean MAC = System.getProperty("os.name").startsWith("Mac");
    private static final Path USER = Path.of(System.getProperty("user.home"));
    private static final Path FLATPAK = USER.resolve(".var/app/com.mojang.Minecraft");

    interface Tell {
        void step(String text, double part);
    }

    static final class Choice {
        int memory = 4;
        boolean shaders = !MAC, textures = true, lite;
    }

    private Game() {
    }

    private static boolean boxed() {
        return !MAC && !Files.isDirectory(USER.resolve(".minecraft")) && Files.isDirectory(FLATPAK);
    }

    static Path minecraft() {
        String set = System.getenv("STEELFRONT_MINECRAFT");
        return set != null ? Path.of(set) : MAC ? USER.resolve("Library/Application Support/minecraft") : boxed() ? FLATPAK.resolve(".minecraft") : USER.resolve(".minecraft");
    }

    static Path home() {
        String set = System.getenv("STEELFRONT_HOME");
        return set != null ? Path.of(set) : MAC ? USER.resolve("Library/Application Support/steelfront") : boxed() ? FLATPAK.resolve(".minecraft/steelfront") : USER.resolve(".steelfront");
    }

    private static String seenFromGame() {
        return System.getenv("STEELFRONT_HOME") == null && boxed() ? USER.resolve(".minecraft/steelfront").toString() : home().toString();
    }

    private static Trouble say(IOException e) {
        return new Trouble("Can't write to the game folder: " + e.getMessage());
    }

    private static String text(Path path) {
        try {
            return Files.readString(path);
        } catch (IOException e) {
            return "";
        }
    }

    private static void write(Path path, String text) throws Trouble {
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, text);
        } catch (IOException e) {
            throw say(e);
        }
    }

    private static long ram() {
        return java.lang.management.ManagementFactory.getOperatingSystemMXBean() instanceof com.sun.management.OperatingSystemMXBean os ? os.getTotalMemorySize() : 0;
    }

    static Choice choice() {
        Choice c = new Choice();
        Path file = home().resolve("launcher.json");
        if (Files.exists(file)) {
            try {
                Map<String, Object> m = Json.map(Json.read(text(file)));
                c.memory = (int) Math.max(2, Math.min(16, m.get("memory") instanceof Long n ? n : 4));
                c.shaders = m.get("shaders") instanceof Boolean b ? b : c.shaders;
                c.textures = m.get("textures") instanceof Boolean b ? b : c.textures;
                c.lite = m.get("lite") instanceof Boolean b && b;
            } catch (RuntimeException ignored) {
            }
        } else if (ram() > 0 && ram() < 9L << 30) {
            low(c, true);
        }
        return c;
    }

    static void low(Choice c, boolean on) {
        c.lite = on;
        c.shaders = !on && !MAC;
        c.textures = !on;
        c.memory = on ? Math.min(c.memory, 3) : Math.max(c.memory, 4);
    }

    static void keep(Choice c) throws Trouble {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("memory", (long) c.memory);
        m.put("shaders", c.shaders);
        m.put("textures", c.textures);
        m.put("lite", c.lite);
        write(home().resolve("launcher.json"), Json.write(m));
    }

    static String installed() {
        String v = text(home().resolve("version.txt")).trim();
        return v.isEmpty() ? null : v;
    }

    static void play(Choice c, Tell tell) throws Trouble {
        keep(c);
        tell.step("Checking for updates", 0.02);
        Net.Manifest m = Net.manifest();
        if (!Files.isDirectory(minecraft())) {
            throw new Trouble("Install the official Minecraft launcher first, and sign in once.");
        }
        files(m, tell);
        forge(m, tell);
        tell.step("Adding the Steelfront profile", 0.96);
        seeds(m, c);
        profile(m, c);
        write(home().resolve("version.txt"), m.version());
        if (System.getenv("STEELFRONT_STAY") == null) {
            tell.step("Opening the Minecraft launcher", 1);
            open();
        }
    }

    private static void download(Map<Path, Net.Remote> list, String label, double from, double to, Tell tell) throws Trouble {
        long total = Math.max(1, list.values().stream().mapToLong(Net.Remote::size).sum());
        long before = 0;
        for (Map.Entry<Path, Net.Remote> e : list.entrySet()) {
            long start = before;
            Net.fetch(e.getValue(), e.getKey(), n -> tell.step(label + ", " + (start + n >> 20) + " of " + Math.max(1, total >> 20) + " MB", from + (to - from) * (start + n) / total));
            before += e.getValue().size();
        }
    }

    private static void files(Net.Manifest m, Tell tell) throws Trouble {
        Map<Path, Net.Remote> missing = new LinkedHashMap<>();
        for (Net.Remote file : m.files()) {
            Path path = Net.inside(home(), file.path());
            if (!Net.matches(path, file)) {
                missing.put(path, file);
            }
        }
        download(missing, "Downloading game files", 0.05, 0.6, tell);
        Path mods = home().resolve("mods");
        if (!Files.isDirectory(mods)) {
            return;
        }
        try (var list = Files.list(mods)) {
            for (Path p : list.filter(Files::isRegularFile).toList()) {
                if (m.files().stream().noneMatch(f -> f.path().equals("mods/" + p.getFileName()))) {
                    Path aside = Files.createDirectories(home().resolve("removed mods"));
                    Files.move(p, aside.resolve(p.getFileName()), StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException e) {
            throw say(e);
        }
    }

    private static void forge(Net.Manifest m, Tell tell) throws Trouble {
        Path root = minecraft();
        Path id = root.resolve("versions").resolve(m.forge()).resolve(m.forge() + ".json");
        Path done = home().resolve("forge.txt");
        if (Files.exists(id) && (text(done).equals(m.forge()) || Files.isDirectory(root.resolve("libraries/net/minecraftforge/forge")))) {
            return;
        }
        Path profiles = root.resolve("launcher_profiles.json");
        if (!Files.exists(profiles)) {
            write(profiles, "{\"profiles\":{},\"settings\":{},\"version\":3}");
        }
        Path jar = home().resolve("forge-installer.jar");
        download(Map.of(jar, m.installer()), "Downloading Forge", 0.6, 0.65, tell);
        tell.step("Installing Forge, this takes a minute or two", 0.7);
        Path java = Path.of(System.getProperty("java.home"), "bin", System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java");
        Path log = home().resolve("forge-install.log");
        try {
            int code = new ProcessBuilder(java.toString(), "-Djava.awt.headless=true", "-jar", jar.toString(), "--installClient", root.toString()).directory(home().toFile()).redirectErrorStream(true).redirectOutput(log.toFile()).start().waitFor();
            if (code != 0 || !Files.exists(id)) {
                throw new Trouble("Forge didn't install. The details are in forge-install.log in the game folder.");
            }
            Files.deleteIfExists(jar);
            Files.deleteIfExists(home().resolve("forge-installer.jar.log"));
        } catch (IOException | InterruptedException e) {
            throw new Trouble("Couldn't start the Forge installer: " + e.getMessage());
        }
        write(done, m.forge());
    }

    private static void line(Path path, String key, char mark, String value) throws Trouble {
        List<String> lines = new ArrayList<>(text(path).lines().filter(l -> !l.startsWith(key + mark)).toList());
        lines.add(key + mark + value);
        write(path, String.join("\n", lines) + "\n");
    }

    private static void seeds(Net.Manifest m, Choice c) throws Trouble {
        for (Net.Seed seed : m.seeds()) {
            Path path = Net.inside(home(), seed.path());
            if (!Files.exists(path)) {
                write(path, seed.text());
            }
        }
        Path oculus = home().resolve("config/oculus.properties");
        line(oculus, "shaderPack", '=', m.shaders());
        line(oculus, "enableShaders", '=', String.valueOf(c.shaders));
        Path options = home().resolve("options.txt");
        List<Object> packs = new ArrayList<>(List.of("vanilla", "mod_resources"));
        try {
            packs = text(options).lines().filter(l -> l.startsWith("resourcePacks:")).findFirst().map(l -> new ArrayList<Object>((List<?>) Json.read(l.substring(14)))).orElse(new ArrayList<>(packs));
        } catch (RuntimeException ignored) {
        }
        String ours = "file/" + m.textures();
        packs.remove(ours);
        if (c.textures) {
            packs.add(ours);
        }
        line(options, "resourcePacks", ':', Json.write(packs));
        lite(c, options);
    }

    private static void lite(Choice c, Path options) throws Trouble {
        Path mark = home().resolve("lite.txt");
        if (text(mark).equals("on") == c.lite) {
            return;
        }
        String[][] values = {{"renderDistance", "6", "10"}, {"simulationDistance", "5", "8"}, {"graphicsMode", "0", "1"}, {"ao", "false", "true"}, {"renderClouds", "\"false\"", "\"true\""}, {"particles", "1", "0"}, {"entityShadows", "false", "true"}, {"entityDistanceScaling", "0.5", "1.0"}, {"biomeBlendRadius", "0", "2"}, {"mipmapLevels", "2", "4"}};
        for (String[] v : values) {
            line(options, v[0], ':', v[c.lite ? 1 : 2]);
        }
        Path display = home().resolve("config/steelfront-display.json");
        Map<String, Object> now = new LinkedHashMap<>();
        try {
            now = Json.map(Json.read(text(display)));
        } catch (RuntimeException ignored) {
        }
        now.put("quality", c.lite ? 0L : 2L);
        now.remove("before");
        write(display, Json.write(now));
        write(mark, c.lite ? "on" : "off");
    }

    private static boolean running() {
        return ProcessHandle.allProcesses().map(p -> p.info().command().orElse("")).anyMatch(p -> p.contains("Minecraft.app/Contents/") || p.endsWith("/minecraft-launcher") || p.contains("com.mojang.Minecraft"));
    }

    private static void profile(Net.Manifest m, Choice c) throws Trouble {
        String now = Instant.now().truncatedTo(ChronoUnit.SECONDS).toString().replace("Z", ".000Z");
        for (String name : new String[]{"launcher_profiles.json", "launcher_profiles_microsoft_store.json"}) {
            Path path = minecraft().resolve(name);
            if (!Files.exists(path)) {
                continue;
            }
            String text = text(path);
            Map<String, Object> all;
            try {
                all = Json.map(Json.read(text));
            } catch (RuntimeException e) {
                throw new Trouble("Minecraft's " + name + " is damaged. Open the Minecraft launcher once to repair it.");
            }
            if (!(all.get("profiles") instanceof Map)) {
                all.put("profiles", new LinkedHashMap<String, Object>());
            }
            Map<String, Object> profiles = Json.map(all.get("profiles"));
            Map<String, Object> old = profiles.get("steelfront") instanceof Map<?, ?> o ? Json.map(o) : Map.of();
            Map<String, Object> fresh = new LinkedHashMap<>();
            fresh.put("created", old.getOrDefault("created", now));
            fresh.put("gameDir", seenFromGame());
            fresh.put("icon", m.icon());
            fresh.put("javaArgs", "-Xmx" + c.memory + "G -XX:+UseG1GC -XX:MaxGCPauseMillis=50");
            fresh.put("lastUsed", now);
            fresh.put("lastVersionId", m.forge());
            fresh.put("name", "Steelfront");
            fresh.put("type", "custom");
            boolean same = fresh.keySet().stream().allMatch(k -> k.equals("lastUsed") || Objects.equals(fresh.get(k), old.get(k)));
            if (!same && System.getenv("STEELFRONT_STAY") == null && running()) {
                throw new Trouble("Close the Minecraft launcher, then press Play again.");
            }
            profiles.put("steelfront", fresh);
            Path backup = minecraft().resolve(name + ".before-steelfront");
            if (!Files.exists(backup)) {
                write(backup, text);
            }
            Path part = minecraft().resolve(name + ".steelfront-part");
            write(part, Json.write(all));
            try {
                Files.move(part, path, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw say(e);
            }
        }
    }

    static void folder() throws Trouble {
        try {
            Files.createDirectories(home());
            start(MAC ? "open" : "xdg-open", home().toString());
        } catch (IOException e) {
            throw new Trouble("The game folder is " + home());
        }
    }

    private static void start(String... command) throws IOException {
        new ProcessBuilder(command).redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(ProcessBuilder.Redirect.DISCARD).start();
    }

    private static void open() throws Trouble {
        String[][] ways = MAC ? new String[][]{{"open", "-a", "Minecraft"}} : boxed() ? new String[][]{{"flatpak", "run", "com.mojang.Minecraft"}} : new String[][]{{"minecraft-launcher"}, {"/opt/minecraft-launcher/minecraft-launcher"}, {"flatpak", "run", "com.mojang.Minecraft"}};
        for (String[] way : ways) {
            try {
                if (MAC && new ProcessBuilder(way).start().waitFor() != 0) {
                    continue;
                }
                if (!MAC) {
                    start(way);
                }
                return;
            } catch (IOException | InterruptedException ignored) {
            }
        }
        throw new Trouble("Steelfront is installed. Now open the Minecraft launcher yourself and choose the Steelfront profile.");
    }
}
