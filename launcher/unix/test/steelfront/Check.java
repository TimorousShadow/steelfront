package steelfront;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class Check {
    interface Act {
        void run() throws Exception;
    }

    static void refused(String what, Act act) throws Exception {
        try {
            act.run();
        } catch (Trouble e) {
            return;
        }
        throw new AssertionError("accepted " + what);
    }

    public static void main(String[] a) throws Exception {
        byte[] body = Files.readAllBytes(Path.of(a[0], "manifest.json")), mark = Files.readAllBytes(Path.of(a[0], "manifest.sig"));
        Net.Manifest m = Net.check(body, mark);
        for (int at : new int[]{0, 20, body.length / 2, body.length - 1}) {
            byte[] other = body.clone();
            other[at] ^= 1;
            refused("changed body " + at, () -> Net.check(other, mark));
        }
        byte[] wrong = mark.clone();
        wrong[3] ^= 1;
        refused("changed signature", () -> Net.check(body, wrong));
        refused("no signature", () -> Net.check(body, new byte[0]));
        Path root = Path.of("game");
        Net.inside(root, "mods/a.jar");
        for (String bad : new String[]{"", "../a", "mods/../../a", "C:/a", "/a", "\\\\host\\a", "a//b", "./a"}) {
            refused(bad, () -> Net.inside(root, bad));
        }
        refused("http", () -> Net.fetch(new Net.Remote("a", "http://example.com/a", "00", 1), Files.createTempDirectory("sf").resolve("a"), n -> { }));
        String odd = "{\"a\\\"\\n\\u00e9\":[1,-2.50,true,null,{},[]],\"b\":{\"c\":\"x\\\\y\"}}";
        if (!Json.read(Json.write(Json.read(odd))).equals(Json.read(odd))) {
            throw new AssertionError("json");
        }
        for (String bad : new String[]{"{", "[1,]", "{\"a\"}", "1 2", "\"\\x\"", ""}) {
            try {
                Json.read(bad);
            } catch (IllegalArgumentException e) {
                continue;
            }
            throw new AssertionError("json accepted " + bad);
        }
        System.out.println("all good, version " + m.version() + ", " + m.files().size() + " files");
    }
}
