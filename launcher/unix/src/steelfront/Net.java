package steelfront;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.function.LongConsumer;

final class Net {
    static final String HOST = "mc.timorousshadow.xyz";
    private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(12)).followRedirects(HttpClient.Redirect.NORMAL).build();

    record Remote(String path, String url, String sha256, long size) {
        static Remote of(Object o) {
            Map<String, Object> m = Json.map(o);
            return new Remote((String) m.getOrDefault("path", ""), (String) m.get("url"), (String) m.get("sha256"), (Long) m.get("size"));
        }
    }

    record Seed(String path, String text) {
    }

    record Manifest(String version, String forge, Remote installer, List<Remote> files, List<Seed> seeds, String shaders, String textures, String icon) {
    }

    private Net() {
    }

    private static HttpRequest get(String url) throws Trouble {
        URI uri = URI.create(url);
        if (!"https".equals(uri.getScheme())) {
            throw new Trouble("Refused a download that isn't encrypted.");
        }
        return HttpRequest.newBuilder(uri).header("User-Agent", "SteelfrontLauncher/0.1").timeout(Duration.ofSeconds(30)).build();
    }

    private static byte[] small(String name) throws Trouble {
        try {
            HttpResponse<InputStream> reply = CLIENT.send(get("https://" + HOST + "/launcher/" + name), HttpResponse.BodyHandlers.ofInputStream());
            try (InputStream in = reply.body()) {
                if (reply.statusCode() != 200) {
                    throw new IOException();
                }
                return in.readNBytes(4 << 20);
            }
        } catch (IOException | InterruptedException e) {
            throw new Trouble("Can't reach the Steelfront server. Check your internet connection.");
        }
    }

    static Manifest manifest() throws Trouble {
        return check(small("manifest.json"), small("manifest.sig"));
    }

    static Manifest check(byte[] body, byte[] mark) throws Trouble {
        boolean good = false;
        try (InputStream in = Net.class.getResourceAsStream("/release.pub")) {
            byte[] key = HexFormat.of().parseHex("302a300506032b6570032100" + HexFormat.of().formatHex(in.readAllBytes()));
            Signature check = Signature.getInstance("Ed25519");
            check.initVerify(KeyFactory.getInstance("Ed25519").generatePublic(new X509EncodedKeySpec(key)));
            check.update(body);
            good = check.verify(mark);
        } catch (Exception ignored) {
        }
        if (!good) {
            throw new Trouble("The update isn't signed by Steelfront, so it was not installed.");
        }
        try {
            Map<String, Object> m = Json.map(Json.read(new String(body, StandardCharsets.UTF_8)));
            List<Remote> files = new ArrayList<>();
            ((List<?>) m.get("files")).forEach(f -> files.add(Remote.of(f)));
            List<Seed> seeds = new ArrayList<>();
            ((List<?>) m.get("seeds")).forEach(f -> seeds.add(new Seed((String) Json.map(f).get("path"), (String) Json.map(f).get("text"))));
            return new Manifest((String) m.get("version"), (String) m.get("forge"), Remote.of(m.get("installer")), files, seeds, (String) m.get("shaders"), (String) m.get("textures"), (String) m.get("icon"));
        } catch (RuntimeException e) {
            throw new Trouble("This launcher is too old. Install the new one.");
        }
    }

    static Path inside(Path root, String path) throws Trouble {
        boolean bad = path.isEmpty() || path.startsWith("/") || path.contains("\\") || path.contains(":");
        for (String part : path.split("/", -1)) {
            bad |= part.isEmpty() || part.equals(".") || part.equals("..");
        }
        if (bad) {
            throw new Trouble("Refused a file outside the game folder: " + path);
        }
        return root.resolve(path);
    }

    static boolean matches(Path path, Remote want) {
        try {
            if (!Files.isRegularFile(path) || Files.size(path) != want.size()) {
                return false;
            }
            MessageDigest hash = MessageDigest.getInstance("SHA-256");
            try (InputStream in = Files.newInputStream(path)) {
                byte[] buffer = new byte[1 << 16];
                for (int n; (n = in.read(buffer)) > 0; ) {
                    hash.update(buffer, 0, n);
                }
            }
            return HexFormat.of().formatHex(hash.digest()).equals(want.sha256());
        } catch (Exception e) {
            return false;
        }
    }

    static void fetch(Remote want, Path to, LongConsumer seen) throws Trouble {
        Path part = to.resolveSibling(to.getFileName() + ".part");
        Trouble last = null;
        for (int i = 0; i < 3; i++) {
            try {
                Files.createDirectories(to.getParent());
                attempt(want, part, seen);
                Files.move(part, to, StandardCopyOption.REPLACE_EXISTING);
                return;
            } catch (Trouble e) {
                last = e;
            } catch (IOException e) {
                last = new Trouble("Can't write " + to + ": " + e.getMessage());
            }
        }
        try {
            Files.deleteIfExists(part);
        } catch (IOException ignored) {
        }
        throw last;
    }

    private static void attempt(Remote want, Path part, LongConsumer seen) throws Trouble, IOException {
        String name = java.net.URLDecoder.decode(want.url().substring(want.url().lastIndexOf('/') + 1).replace("+", "%2B"), StandardCharsets.UTF_8);
        HttpResponse<InputStream> reply;
        try {
            reply = CLIENT.send(get(want.url()), HttpResponse.BodyHandlers.ofInputStream());
        } catch (IOException | InterruptedException e) {
            throw new Trouble("Couldn't download " + name + ".");
        }
        try (InputStream in = reply.body(); OutputStream out = Files.newOutputStream(part)) {
            if (reply.statusCode() != 200) {
                throw new Trouble("Couldn't download " + name + ".");
            }
            byte[] buffer = new byte[1 << 16];
            long done = 0;
            while (true) {
                int n;
                try {
                    n = in.read(buffer);
                } catch (IOException e) {
                    throw new Trouble("The download of " + name + " was cut off.");
                }
                if (n < 0) {
                    break;
                }
                done += n;
                if (done > want.size()) {
                    throw new Trouble(name + " is not the expected file.");
                }
                out.write(buffer, 0, n);
                seen.accept(done);
            }
        }
        if (!matches(part, want)) {
            throw new Trouble(name + " is not the expected file.");
        }
    }

    private static void number(int n, java.io.ByteArrayOutputStream out) {
        while ((n & ~127) != 0) {
            out.write(n & 127 | 128);
            n >>>= 7;
        }
        out.write(n);
    }

    private static int number(InputStream in) throws IOException {
        int value = 0;
        for (int i = 0; i < 5; i++) {
            int b = in.read();
            if (b < 0) {
                throw new IOException();
            }
            value |= (b & 127) << 7 * i;
            if ((b & 128) == 0) {
                return value;
            }
        }
        throw new IOException();
    }

    static long[] players() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(HOST, 25565), 4000);
            socket.setSoTimeout(4000);
            var hello = new java.io.ByteArrayOutputStream();
            hello.write(0);
            number(763, hello);
            number(HOST.length(), hello);
            hello.writeBytes(HOST.getBytes(StandardCharsets.US_ASCII));
            hello.write(25565 >> 8);
            hello.write(25565 & 255);
            hello.write(1);
            var out = new java.io.ByteArrayOutputStream();
            number(hello.size(), out);
            out.writeBytes(hello.toByteArray());
            out.write(1);
            out.write(0);
            socket.getOutputStream().write(out.toByteArray());
            DataInputStream in = new DataInputStream(socket.getInputStream());
            number(in);
            number(in);
            byte[] body = new byte[Math.min(number(in), 1 << 20)];
            in.readFully(body);
            Map<String, Object> p = Json.map(Json.map(Json.read(new String(body, StandardCharsets.UTF_8))).get("players"));
            return new long[]{(Long) p.get("online"), (Long) p.get("max")};
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }
}
