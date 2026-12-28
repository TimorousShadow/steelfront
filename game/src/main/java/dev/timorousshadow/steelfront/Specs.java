package dev.timorousshadow.steelfront;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class Specs {
    public static final Gson GSON = new GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).create();
    public static final Map<String, Round> ROUNDS = read("rounds.json", new TypeToken<LinkedHashMap<String, Round>>() {}.getType());
    public static final Map<String, Bomb> BOMBS = read("bombs.json", new TypeToken<LinkedHashMap<String, Bomb>>() {}.getType());
    public static final Map<String, Vehicle> VEHICLES = new LinkedHashMap<>();
    public static final Map<String, Gun> GUNS = new LinkedHashMap<>();

    static {
        List<String> fleet = new java.util.ArrayList<>(List.of("vt2a1", "uh1", "ah1", "a10"));
        for (String file : List.of("ground.json", "sea.json", "air.json")) {
            fleet.addAll(Specs.<List<String>>read(file, new TypeToken<List<String>>() {}.getType()));
        }
        for (String id : fleet) {
            VEHICLES.put(id, read("vehicles/" + id + ".json", Vehicle.class));
        }
        for (String id : List.of("m16a2")) {
            GUNS.put(id, read("guns/" + id + ".json", Gun.class));
        }
    }

    private Specs() {
    }

    public static <T> T read(String path, Type type) {
        try (Reader reader = new InputStreamReader(Objects.requireNonNull(Specs.class.getResourceAsStream("/steelfront/" + path), path), StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, type);
        } catch (java.io.IOException e) {
            throw new IllegalStateException(path, e);
        }
    }

    public static Map<String, Object> sounds() {
        try (Reader reader = new InputStreamReader(Objects.requireNonNull(Specs.class.getResourceAsStream("/assets/steelfront/sounds.json")), StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, new TypeToken<LinkedHashMap<String, Object>>() {}.getType());
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public static class Round {
        public String name, kind, item;
        public float calibre, velocity, gravity, pen, penLoss, damage, blast;
        public int interval;
        public boolean trail;
        public String bomb, tag;

        public float penetrationAt(double distance) {
            return (float) Math.max(pen * 0.35, pen - penLoss * distance);
        }
    }

    public static class Vehicle {
        public String id, name, mesh, info, job = "";
        public boolean wheeled, open, towed, boat, hover, sub, rail, electric;
        public int cargo, tank, stock, decks = 1;
        public float road = 1, deck, hitch, nose, half, draft;
        @com.google.gson.annotations.SerializedName("class")
        public String type;
        public float width, height, wheelbase, track, mass, power, maxSpeed, maxReverse, turnRate, fuel, fuelBurn, cameraDistance, plan = 1;
        public Air flight;
        public Turret turret;
        public Cannon gun;
        public Coax coax;
        public List<Seat> seats;
        public List<Zone> armor;
        public List<Zone> modules;

        public boolean armed() {
            return gun != null;
        }

        public float moduleHp(String module) {
            for (Zone zone : modules) {
                if (zone.name.equals(module)) {
                    return zone.hp;
                }
            }
            return 100;
        }
    }

    public static class Air {
        public String type;
        public float climb, radius, stall, thrust;
        public float[] rotor;
        public boolean water, glide;

        public boolean heli() {
            return !type.equals("PLANE");
        }

        public boolean balloon() {
            return type.equals("BALLOON");
        }
    }

    public static class Bomb {
        public String name, info, kind, mesh;
        public int fuse, smoke, cluster, nuclear, purity, stack = 16;
        public float blast, shrapnel, pen, fire;
        public boolean hidden;
    }

    public static class Turret {
        public float[] pivot, gunPivot, muzzle, coax, sight;
        public float rate, gunRate, elevation, depression;
    }

    public static class Cannon {
        public String name;
        public float reload;
        public List<String> shells;
        public int[] stowage;
        public float[][] points;
    }

    public static class Coax {
        public String name, round, sound = "coax";
        public int rpm, stowage;
        public float[][] points;
    }

    public static class Seat {
        public String role;
        public float[] pos, eye;
        public boolean turret;
    }

    public static class Zone {
        public String name, module;
        public float[] from, to;
        public boolean turret;
        public float front, side, rear, top, bottom, slope, hp;
    }

    public static class Gun {
        public String id, name, mesh, round;
        @com.google.gson.annotations.SerializedName("class")
        public String type;
        public int magazine, rpm, reload;
        public List<String> modes;
        public float spreadHip, spreadAim, recoilUp, recoilSide, zoom, weight;
        public float[] aim, muzzle;
    }
}
