package dev.timorousshadow.steelfront.client.god;

import dev.timorousshadow.steelfront.god.Pose;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;

final class GodMotion {
    private static final String[] NAMES = {"b", "p", "t", "h", "j", "rh", "lh", "re", "le", "rs", "ls", "d", "s", "e", "k", "rf", "lf", "q", "a"};
    private static final int[] WIDE = {3, 3, 3, 3, 1, 3, 3, 3, 3, 3, 3, 3, 1, 1, 1, 2, 2, 1, 1};
    static final int E = 35, LIFT = 26;
    private static final float SLASH = 11;
    private static final int B = 0, P = 3, T = 6, H = 9, J = 12, RH = 13, LH = 16, RE = 19, LE = 22, RS = 25, LS = 28, D = 31, S = 34, K = 36, RF = 37, LF = 39, Q = 41, A = 42, SIZE = 43;
    private static final float CYCLE = 122.6f, STANCE = 0.62f, REACH = 38, UPPER = 54, FORE = 53, THIGH = 68, SHIN = 68;
    private static final float[] BASE = new float[SIZE];
    private static final Map<Pose, float[][][]> CLIPS = new EnumMap<>(Pose.class);

    static {
        put(BASE, "b", 0, -3, 0);
        put(BASE, "rh", -19, 204, -45);
        put(BASE, "lh", 18, 194, -62);
        put(BASE, "re", 0.75f, -0.75f, 0.1f);
        put(BASE, "le", -0.8f, -0.7f, -0.1f);
        put(BASE, "rs", -0.5f, 1, -0.06f);
        put(BASE, "ls", 0.95f, 1, 0.1f);
        put(BASE, "d", 0, 1, 1);
        put(BASE, "e", 1);
        put(BASE, "k", 1);
        put(BASE, "a", 1);

        clip(Pose.RISE, "s 0 -372 | 18 -292 | 24 -286 | 46 -150 | 53 -142 | 78. 0",
            "h 0 -26 0 0 | 74 -26 0 0 | 86 -20 0 0 | 96 12 0 0 | 108 5 0 0 | 120 0 0 0", "t 0 -10 0 0 | 74 -12 0 0 | 94 9 0 0 | 106 4 0 0 | 120 0 0 0",
            "b 0 0 -3 0 | 70 0 -3 0 | 80 0 -15 2 | 96 0 -2 0", "e 0 0 | 82 0 | 86 1.5 | 96 1", "k 0 0 | 100 0 | 118 1", "q 0 1.4 | 68 1.2 | 80 0", "d 0 -60 0.2 0.1 | 76 -60 0.2 0.1 | 90 10 1.25 4 | 104 0 1 1.4 | 120 0 1 1",
            "rh 0 -19 204 -45 | 82 -19 204 -45 | 96 74 190 -62 | 106 70 186 -62 | 120 -19 204 -45", "lh 0 18 194 -62 | 82 18 194 -62 | 96 -76 190 -62 | 106 -72 186 -62 | 120 18 194 -62",
            "rs 0 -0.5 1 -0.06 | 82 -0.5 1 -0.06 | 96 0.3 1 -0.2 | 106 0.3 1 -0.2 | 120 -0.5 1 -0.06", "ls 0 0.95 1 0.1 | 82 0.95 1 0.1 | 96 -0.3 1 -0.3 | 106 -0.3 1 -0.3 | 120 0.95 1 0.1", "j 84 0 | 94 20 | 104 6 | 112 0");
        clip(Pose.SLAM, "rh 0 -19 204 -45 | 8 54 176 -62 | 19 72 300 4 | 25 66 304 14 | 30! 16 152 -94 | 32 16 156 -92 | 36 16 154 -92 | 44 -19 204 -45",
            "rs 0 -0.5 1 -0.06 | 9 0.3 0.8 -0.6 | 19 0.1 0.72 0.72 | 25 0.1 0.5 0.95 | 27.8! 0.06 1 -0.1 | 30= 0 -0.1 -1 | 36 0 -0.07 -1 | 44 -0.5 1 -0.06", "re 0 0.75 -0.75 0.1 | 16 1 0.1 0.4 | 25 1 0.1 0.6 | 31 0.9 0.2 0.3 | 44 0.75 -0.75 0.1",
            "lh 0 18 194 -62 | 12 -82 200 -66 | 24 -74 214 -74 | 31 -104 184 24 | 36 -102 180 20 | 44 18 194 -62", "ls 0 0.95 1 0.1 | 12 -0.5 0.9 -0.5 | 24 -0.4 0.8 -0.5 | 31 -0.8 0.7 0.4 | 44 0.95 1 0.1",
            "t 0 0 0 0 | 12 7 -10 0 | 24 15 -20 -4 | 30! -34 20 4 | 33 -37 20 4 | 37 -33 18 3 | 44 0 0 0", "p 0 0 0 0 | 24 4 -8 0 | 30! -9 10 0 | 37 -8 9 0 | 44 0 0 0", "b 0 0 -3 0 | 12 0 -10 4 | 24 0 -1 8 | 30! 0 -36 -14 | 33 0 -40 -14 | 38 0 -32 -10 | 44 0 -3 0",
            "h 0 0 0 0 | 24 -8 6 0 | 31 16 -8 0 | 44 0 0 0", "rf 0 0 0 | 24 0 20 | 44 0 0", "lf 0 0 0 | 18 0 0 | 24 20 -18 | 29! 0 -40 | 37 0 -40 | 41 9 -18 | 44 0 0", "j 18 0 | 28 20 | 36 6 | 42 0", "q 29 0 | 30 1.6 | 37 0", "d 0 0 1 1 | 22 5 1.08 2 | 44 0 1 1");
        clip(Pose.SWEEP, "lh 0 18 194 -62 | 8 -60 196 -58 | 17 -112 236 40 | 21 -112 238 46 | 25! -70 196 -84 | 28 6 180 -96 | 32. 62 196 -62 | 36 54 196 -60 | 40 18 194 -62",
            "ls 0 0.95 1 0.1 | 8 -0.3 0.9 -0.4 | 17 -0.55 0.5 0.75 | 21 -0.5 0.3 0.95 | 23.4! -1 0.15 0 | 25= -0.6 0 -0.8 | 28 0.3 -0.08 -1 | 32. 0.95 0.1 -0.2 | 36 0.9 0.4 -0.2 | 40 0.95 1 0.1", "le 0 -0.8 -0.7 -0.1 | 16 -0.7 -0.4 0.7 | 26 -0.6 0.5 0.2 | 34 -0.5 -0.6 -0.5 | 40 -0.8 -0.7 -0.1",
            "rh 0 -19 204 -45 | 12 46 196 -72 | 21 40 200 -76 | 28 88 178 10 | 34 92 180 12 | 40 -19 204 -45", "rs 0 -0.5 1 -0.06 | 12 0.2 1 -0.4 | 28 0.6 0.9 0.3 | 40 -0.5 1 -0.06",
            "t 0 0 0 0 | 17 5 42 3 | 21 5 47 4 | 26! -11 -6 -2 | 31. -9 -44 -5 | 35 -6 -36 -4 | 40 0 0 0", "p 0 0 0 0 | 20 0 15 0 | 27 -4 -4 0 | 32 -3 -14 0 | 40 0 0 0", "b 0 0 -3 0 | 18 -8 -14 4 | 27 4 -20 -8 | 33 10 -14 -5 | 40 0 -3 0",
            "h 0 0 0 0 | 18 0 -34 0 | 27 2 6 0 | 33 0 28 0 | 40 0 0 0", "rf 0 0 0 | 20 0 14 | 40 0 0", "lf 0 0 0 | 15 0 0 | 20 12 -10 | 25! 0 -24 | 36 0 -24 | 40 0 0", "j 20 0 | 26 16 | 34 0", "q 25 0 | 27 0.6 | 32 0");
        clip(Pose.BEAM, "rh 0 -19 204 -45 | 10 76 190 -40 | 18 70 206 -24 | 27! 26 214 -98 | 30 26 214 -93 | 72 26 214 -96 | 80 -19 204 -45", "rs 0 -0.5 1 -0.06 | 10 0.2 1 0 | 18 0.1 0.9 0.5 | 23.5! 0 1 -0.15 | 27= -0.1 -0.16 -1 | 72 -0.1 -0.16 -1 | 80 -0.5 1 -0.06", "re 0 0.75 -0.75 0.1 | 27 0.9 -0.6 0.2 | 72 0.9 -0.6 0.2 | 80 0.75 -0.75 0.1",
            "lh 0 18 194 -62 | 14 -88 216 -46 | 28 -84 250 20 | 72 -86 248 22 | 80 18 194 -62", "ls 0 0.95 1 0.1 | 16 -0.4 1 -0.1 | 28 -0.5 0.8 0.5 | 72 -0.5 0.8 0.5 | 80 0.95 1 0.1",
            "t 0 0 0 0 | 18 8 -14 0 | 27! -9 14 0 | 31 -5 12 0 | 72 -9 13 0 | 80 0 0 0", "b 0 0 -3 0 | 18 0 -6 6 | 27! 0 -18 -9 | 31 0 -16 -3 | 72 0 -18 -8 | 80 0 -3 0", "h 0 0 0 0 | 18 7 0 0 | 28 4 -6 0 | 72 4 -6 0 | 80 0 0 0", "k 0 1 | 18 0.3 | 72 0.3 | 80 1",
            "lf 0 0 0 | 21 0 0 | 24 9 -12 | 27! 0 -26 | 72 0 -26 | 76 9 -12 | 80 0 0", "rf 0 0 0 | 27 0 20 | 72 0 20 | 80 0 0", "d 0 0 1 1 | 26 26 1.42 7 | 70 28 1.5 9 | 80 0 1 1", "e 0 1 | 24 1.3 | 72 1.3 | 80 1", "q 26 0 | 29 0.8 | 70 0.9 | 75 0", "j 22 0 | 29 14 | 66 12 | 74 0");
        clip(Pose.SUMMON, "rh 0 -19 204 -45 | 10 66 146 -60 | 15 68 142 -62 | 30 92 268 -52 | 36 96 276 -46 | 46 94 272 -46 | 60 -19 204 -45", "lh 0 18 194 -62 | 10 -66 146 -60 | 15 -68 142 -62 | 31 -92 266 -52 | 37 -96 274 -46 | 46 -94 270 -46 | 60 18 194 -62",
            "rs 0 -0.5 1 -0.06 | 12 0.3 0.5 -0.9 | 30 0.2 1 -0.15 | 46 0.25 1 0 | 60 -0.5 1 -0.06", "ls 0 0.95 1 0.1 | 12 -0.3 0.5 -0.9 | 30 -0.2 1 -0.15 | 46 -0.25 1 0 | 60 0.95 1 0.1", "re 0 0.75 -0.75 0.1 | 30 0.8 -0.7 0.3 | 60 0.75 -0.75 0.1", "le 0 -0.8 -0.7 -0.1 | 30 -0.8 -0.7 0.3 | 60 -0.8 -0.7 -0.1",
            "t 0 0 0 0 | 14 -17 0 0 | 32 12 0 0 | 46 10 0 0 | 60 0 0 0", "b 0 0 -3 0 | 14 0 -24 0 | 32 0 0 0 | 46 0 -2 0 | 60 0 -3 0", "h 0 0 0 0 | 14 -8 0 0 | 34 14 0 0 | 46 13 0 0 | 60 0 0 0", "k 0 1 | 14 0.2 | 46 0.2 | 60 1", "j 16 0 | 24 16 | 44 12 | 52 0", "d 0 0 1 1 | 30 14 1.2 3 | 60 0 1 1", "q 18 0 | 26 0.5 | 44 0");
        clip(Pose.STILL, "rh 0 -19 204 -45 | 12 62 236 -70 | 23 60 262 -66 | 26 60 264 -66 | 30! 54 186 -78 | 33 54 192 -78 | 42 54 188 -78 | 50 -19 204 -45", "rs 0 -0.5 1 -0.06 | 12 0.05 1 -0.1 | 42 0 1 0 | 50 -0.5 1 -0.06", "re 0 0.75 -0.75 0.1 | 23 1 -0.1 0 | 42 1 -0.4 0.2 | 50 0.75 -0.75 0.1",
            "lh 0 18 194 -62 | 14 -58 204 -34 | 25 -60 210 -26 | 30! -62 232 -96 | 42 -62 230 -96 | 50 18 194 -62", "ls 0 0.95 1 0.1 | 14 -0.6 1 0 | 30 -0.9 0.5 0.15 | 42 -0.9 0.5 0.15 | 50 0.95 1 0.1", "le 0 -0.8 -0.7 -0.1 | 25 -0.9 -0.5 0.5 | 42 -0.9 -0.5 0.2 | 50 -0.8 -0.7 -0.1",
            "t 0 0 0 0 | 25 9 10 0 | 30! -9 -6 0 | 34 -6 -5 0 | 42 -7 -5 0 | 50 0 0 0", "b 0 0 -3 0 | 25 0 0 3 | 30! 0 -19 -4 | 34 0 -14 -3 | 42 0 -15 -3 | 50 0 -3 0", "h 0 0 0 0 | 25 9 0 0 | 31 -7 0 0 | 42 -6 0 0 | 50 0 0 0", "j 24 0 | 30 24 | 40 14 | 46 0", "e 0 1 | 28 1 | 30 1.6 | 42 1.2 | 50 1", "d 0 0 1 1 | 26 12 1.15 0.3 | 30 0 1.35 0 | 42 0 1.3 0 | 50 0 1 1", "q 29 0 | 30 1.8 | 36 0.3 | 42 0");
        clip(Pose.JUDGE, "rh 0 -19 204 -45 | 16 46 232 -94 | 22 42 228 -98 | 62 42 232 -97 | 72 70 296 -8 | 77 68 300 0 | 81! 30 170 -98 | 85 30 176 -94 | 90 -19 204 -45", "rs 0 -0.5 1 -0.06 | 16 0 0.25 -1 | 62 0 0.2 -1 | 72 0.1 0.9 0.5 | 77 0.1 0.8 0.7 | 79.2! 0.05 1 -0.1 | 81= 0 -0.3 -1 | 85 0 -0.2 -1 | 90 -0.5 1 -0.06", "re 0 0.75 -0.75 0.1 | 20 0.9 -0.6 0.2 | 74 1 0 0.4 | 90 0.75 -0.75 0.1",
            "lh 0 18 194 -62 | 20 -104 232 -42 | 34 -106 222 -44 | 48 -106 236 -44 | 62 -106 224 -44 | 77 -98 246 -30 | 82 -96 190 -46 | 90 18 194 -62", "ls 0 0.95 1 0.1 | 20 -1 0.25 -0.2 | 62 -1 0.25 -0.2 | 77 -1 0.5 -0.1 | 82 -1 0 -0.3 | 90 0.95 1 0.1", "le 0 -0.8 -0.7 -0.1 | 20 -0.3 -1 0.2 | 77 -0.3 -1 0.2 | 90 -0.8 -0.7 -0.1",
            "t 0 0 0 0 | 20 -4 -8 3 | 48 -6 -8 -3 | 62 -4 -8 2 | 77 9 -10 0 | 81! -17 8 0 | 85 -13 6 0 | 90 0 0 0", "b 0 0 -3 0 | 20 0 -8 0 | 77 0 -2 4 | 81! 0 -24 -8 | 90 0 -3 0", "h 0 0 0 0 | 20 -4 0 5 | 48 -4 0 -5 | 66 -2 0 4 | 77 4 0 0 | 90 0 0 0", "j 6 0 | 12 12 | 30 6 | 40 0 | 76 0 | 81 20 | 88 0", "e 0 1 | 40 1.2 | 80 1.5 | 90 1", "d 0 0 1 1 | 40 8 1.15 0.5 | 78 14 1.3 3 | 90 0 1 1", "q 80 0 | 81 1.4 | 87 0");
        clip(Pose.PILLARS, "rh 0 -19 204 -45 | 14 54 138 -70 | 20 52 130 -72 | 31 66 196 -84 | 42 84 288 -34 | 56 86 286 -30 | 70 -19 204 -45", "lh 0 18 194 -62 | 14 -54 138 -70 | 20 -52 130 -72 | 32 -66 194 -84 | 43 -84 286 -34 | 56 -86 284 -30 | 70 18 194 -62",
            "rs 0 -0.5 1 -0.06 | 15 0.7 -0.1 -0.8 | 31 0.5 0.4 -0.8 | 42 0.3 1 0.1 | 56 0.3 1 0.1 | 70 -0.5 1 -0.06", "ls 0 0.95 1 0.1 | 15 -0.7 -0.1 -0.8 | 31 -0.5 0.4 -0.8 | 42 -0.3 1 0.1 | 56 -0.3 1 0.1 | 70 0.95 1 0.1", "re 0 0.75 -0.75 0.1 | 20 1 -0.2 0.3 | 56 0.9 -0.5 0.3 | 70 0.75 -0.75 0.1", "le 0 -0.8 -0.7 -0.1 | 20 -1 -0.2 0.3 | 56 -0.9 -0.5 0.3 | 70 -0.8 -0.7 -0.1",
            "t 0 0 0 0 | 16 -30 0 0 | 21 -33 0 0 | 32 -12 0 0 | 43 15 0 0 | 56 13 0 0 | 70 0 0 0", "p 0 0 0 0 | 18 -10 0 0 | 43 3 0 0 | 70 0 0 0", "b 0 0 -3 0 | 16 0 -38 6 | 21 0 -42 6 | 32 0 -26 2 | 43 0 0 0 | 56 0 -2 0 | 70 0 -3 0", "h 0 0 0 0 | 20 14 0 0 | 43 14 0 0 | 56 12 0 0 | 70 0 0 0", "k 0 1 | 16 0.2 | 56 0.2 | 70 1",
            "q 16 0 | 24 0.8 | 32 1.3 | 44 0.2 | 50 0", "j 20 0 | 32 18 | 50 10 | 60 0", "d 0 0 1 1 | 20 -14 0.85 0.4 | 43 24 1.35 5 | 70 0 1 1", "e 0 1 | 30 1.5 | 70 1");
        clip(Pose.FURY, "rh 0 -19 204 -45 | 14 -26 196 -40 | 24 -28 194 -38 | 30! 98 250 -18 | 34 104 262 6 | 62 102 256 4 | 80 -19 204 -45", "lh 0 18 194 -62 | 14 24 188 -56 | 24 26 186 -54 | 30! -98 250 -18 | 34 -104 262 6 | 62 -102 256 4 | 80 18 194 -62",
            "rs 0 -0.5 1 -0.06 | 24 -0.6 0.9 -0.3 | 30 0.7 0.8 -0.4 | 62 0.6 1 0.1 | 80 -0.5 1 -0.06", "ls 0 0.95 1 0.1 | 24 0.6 0.9 -0.3 | 30 -0.7 0.8 -0.4 | 62 -0.6 1 0.1 | 80 0.95 1 0.1", "re 0 0.75 -0.75 0.1 | 34 0.5 -0.9 0.3 | 62 0.5 -0.9 0.3 | 80 0.75 -0.75 0.1", "le 0 -0.8 -0.7 -0.1 | 34 -0.5 -0.9 0.3 | 62 -0.5 -0.9 0.3 | 80 -0.8 -0.7 -0.1",
            "t 0 0 0 0 | 16 -27 0 0 | 25 -31 0 0 | 31! 17 0 0 | 36 20 0 0 | 62 16 0 0 | 80 0 0 0", "p 0 0 0 0 | 24 -7 0 0 | 32 5 0 0 | 62 5 0 0 | 80 0 0 0", "b 0 0 -3 0 | 16 0 -32 5 | 25 0 -36 5 | 31! 0 -4 0 | 62 0 -6 0 | 80 0 -3 0", "h 0 0 0 0 | 24 -22 0 0 | 31! 20 0 0 | 36 24 0 0 | 62 20 0 0 | 74 -6 0 0 | 80 0 0 0", "k 0 1 | 14 0 | 64 0 | 80 1",
            "j 26 0 | 31 30 | 60 24 | 68 0", "q 6 0 | 24 1.8 | 31 2.4 | 60 1.2 | 68 0", "e 0 1 | 24 0.3 | 30 1.8 | 62 1.5 | 80 1", "d 0 0 1 1 | 24 -18 0.6 0.2 | 32 20 1.6 10 | 62 18 1.5 8 | 80 0 1 1");
        clip(Pose.STAGGER, "t 0 0 0 0 | 5 17 12 5 | 16 -26 -6 -4 | 24 -31 -8 -5 | 42 -28 -6 -4 | 60 0 0 0", "p 0 0 0 0 | 5 6 6 0 | 18 -8 0 0 | 42 -8 0 0 | 60 0 0 0", "b 0 0 -3 0 | 5 0 -8 14 | 17 -6 -44 4 | 21 -6 -40 4 | 42 -6 -43 4 | 60 0 -3 0", "h 0 0 0 0 | 5 22 10 0 | 18 -24 0 -6 | 30 -28 6 -5 | 42 -22 -8 0 | 60 0 0 0", "k 0 1 | 5 0 | 46 0 | 60 1",
            "rh 0 -19 204 -45 | 6 84 206 -20 | 20 52 128 -66 | 24 52 132 -64 | 42 52 130 -64 | 60 -19 204 -45", "rs 0 -0.5 1 -0.06 | 6 0.6 1 0.2 | 20 0.15 1 -0.1 | 42 0.15 1 -0.1 | 60 -0.5 1 -0.06", "re 0 0.75 -0.75 0.1 | 20 1 0.1 0.4 | 42 1 0.1 0.4 | 60 0.75 -0.75 0.1", "lh 0 18 194 -62 | 6 -92 214 -10 | 20 -56 136 -34 | 42 -54 134 -36 | 60 18 194 -62", "ls 0 0.95 1 0.1 | 6 -0.8 0.6 0.3 | 20 -0.4 -0.5 -0.9 | 42 -0.4 -0.5 -0.9 | 60 0.95 1 0.1", "le 0 -0.8 -0.7 -0.1 | 20 -1 0 0.4 | 42 -1 0 0.4 | 60 -0.8 -0.7 -0.1",
            "rf 0 0 0 | 4 10 14 | 9 0 32 | 46 0 32 | 53 10 12 | 60 0 0", "lf 0 0 0 | 10 0 0 | 14 8 -12 | 18 0 -24 | 48 0 -24 | 60 0 0", "j 0 0 | 4 20 | 14 8 | 42 11 | 56 0", "e 0 1 | 4 1.6 | 14 0.35 | 20 0.7 | 24 0.3 | 40 0.5 | 60 1", "d 0 0 1 1 | 12 -26 0.8 -2 | 42 -22 0.82 0.2 | 60 0 1 1", "q 0 1.5 | 8 0.4 | 17 1.4 | 24 0.2 | 42 0.2 | 50 0");
        clip(Pose.TAUNT, "rh 0 -19 204 -45 | 16 72 178 -58 | 54 74 182 -56 | 70 -19 204 -45", "lh 0 18 194 -62 | 18 -76 182 -52 | 54 -78 186 -50 | 70 18 194 -62", "rs 0 -0.5 1 -0.06 | 16 0.35 1 -0.25 | 54 0.35 1 -0.25 | 70 -0.5 1 -0.06", "ls 0 0.95 1 0.1 | 18 -0.7 0.8 -0.4 | 54 -0.7 0.8 -0.4 | 70 0.95 1 0.1",
            "t 0 0 0 0 | 12 -9 0 0 | 20 11 0 0 | 25 7 0 0 | 30 12 0 0 | 35 7 0 0 | 40 11 0 0 | 45 7 0 0 | 50 10 0 0 | 58 -6 0 0 | 70 0 0 0", "h 0 0 0 0 | 12 -6 0 4 | 21 17 0 -4 | 26 11 0 -3 | 31 17 0 -4 | 36 11 0 -2 | 41 16 0 -3 | 50 12 0 0 | 60 -10 0 3 | 70 0 0 0", "b 0 0 -3 0 | 14 0 -9 0 | 22 0 -2 4 | 27 0 -6 4 | 32 0 -2 4 | 37 0 -6 4 | 42 0 -2 4 | 58 0 -7 -3 | 70 0 -3 0", "k 0 1 | 18 0.3 | 50 0.3 | 60 1", "d 0 0 1 1 | 24 6 1.1 2 | 70 0 1 1");
        clip(Pose.DEATH, "t 0 0 0 0 | 8 20 14 6 | 22 -12 -10 -6 | 34 8 4 3 | 52 -20 0 0 | 60 -24 0 0 | 84 -14 0 0 | 104 14 0 0 | 200 16 0 0", "p 0 0 0 0 | 8 6 8 0 | 24 -6 -6 0 | 50 -4 0 0 | 104 3 0 0", "h 0 0 0 0 | 8 24 10 0 | 24 -18 -12 4 | 36 6 8 -4 | 54 -28 0 0 | 82 -24 0 0 | 106 24 0 0 | 200 27 0 0", "k 0 1 | 6 0", "b 0 0 -3 0 | 8 0 -10 16 | 24 6 -22 -8 | 36 -4 -16 4 | 52! 0 -64 6 | 56 0 -60 6 | 62 0 -63 6",
            "rf 0 0 0 | 5 12 16 | 10 0 34 | 38 0 34 | 50 4 62", "lf 0 0 0 | 16 0 0 | 21 12 -14 | 26 0 -28 | 38 0 -28 | 44 10 20 | 52 4 62", "rh 0 -19 204 -45 | 8 88 222 -8 | 24 60 150 -70 | 38 76 190 -40 | 54 58 136 -50 | 84 60 138 -50 | 108 98 196 -40 | 200 102 204 -34", "rs 0 -0.5 1 -0.06 | 8 0.7 0.8 0.3 | 24 0.2 1 -0.3 | 54 0.5 0.9 -0.2 | 84 0.5 0.9 -0.2 | 108 0.8 0.5 -0.5", "re 0 0.75 -0.75 0.1 | 24 1 -0.1 0.4 | 108 0.3 -1 0.3",
            "lh 0 18 194 -62 | 8 -94 218 -4 | 24 -30 190 -52 | 38 -80 180 -44 | 54 -60 138 -44 | 84 -62 140 -44 | 108 -98 196 -40 | 200 -102 204 -34", "ls 0 0.95 1 0.1 | 8 -0.8 0.6 0.4 | 24 0.2 0.9 -0.5 | 54 -0.5 -0.3 -0.9 | 84 -0.5 -0.3 -0.9 | 108 -0.8 0.3 -0.6", "le 0 -0.8 -0.7 -0.1 | 24 -1 -0.1 0.4 | 108 -0.3 -1 0.3",
            "j 0 0 | 6 24 | 20 10 | 52 16 | 84 4 | 104 20 | 160 16", "e 0 1 | 5 1.8 | 16 0.5 | 24 1.2 | 40 0.5 | 54 0.25 | 84 0.3 | 106 1.7 | 130 1.2 | 170 0", "q 0 2 | 10 0.8 | 50 0.4 | 52 2.2 | 62 0.3 | 90 0.3 | 110 0.9 | 200 0.6", "d 0 0 1 1 | 10 -14 0.9 -3 | 54 -40 0.7 0.1 | 84 -36 0.7 0.1 | 108 6 1.35 3 | 200 30 1.6 8");
        clip(Pose.VICTORY, "rh 0 -19 204 -45 | 26 84 184 -58 | 56 92 282 -28 | 62 94 290 -22 | 116 94 288 -22 | 146 -19 204 -45", "lh 0 18 194 -62 | 28 -84 184 -58 | 58 -92 280 -28 | 64 -94 288 -22 | 116 -94 286 -22 | 148 18 194 -62", "rs 0 -0.5 1 -0.06 | 26 0.5 0.9 -0.3 | 58 0.25 1 0.05 | 116 0.25 1 0.05 | 146 -0.5 1 -0.06", "ls 0 0.95 1 0.1 | 28 -0.5 0.9 -0.3 | 60 -0.25 1 0.05 | 116 -0.25 1 0.05 | 148 0.95 1 0.1",
            "t 0 0 0 0 | 24 -7 0 0 | 60 13 0 0 | 116 12 0 0 | 146 -4 0 0 | 160 -4 0 0", "h 0 0 0 0 | 24 -8 0 0 | 62 18 0 0 | 116 17 0 0 | 142 -12 0 0 | 160 -14 0 0", "b 0 0 -3 0 | 24 0 -12 0 | 60 0 0 0 | 116 0 0 0 | 160 0 -3 0", "k 0 1 | 30 0 | 160 0", "j 30 0 | 46 10 | 100 8 | 116 0", "e 0 1 | 60 1.6 | 116 1.5 | 160 0.7", "d 0 0 1 1 | 62 34 1.7 6 | 116 36 1.75 9 | 160 0 1 1", "q 40 0 | 60 0.4 | 110 0.4 | 120 0");
    }

    static final class Mind {
        final float[] shown = BASE.clone(), from = BASE.clone(), want = new float[SIZE];
        final float[] spring = new float[10], pace = new float[10];
        final Vector3d one = new Vector3d(), oneOld = new Vector3d(), two = new Vector3d(), twoOld = new Vector3d(), air = new Vector3d(), tip = new Vector3d();
        int mark = Integer.MIN_VALUE;
        float clock = -1, step = 1, yaw, last, lookX, lookY, walk, shuffle, twist, heat, guard, way, spin, beat;
        boolean hung;
    }

    static final class Input {
        Pose pose = Pose.IDLE;
        int mark, phase = 1;
        float age, time, walk, speed, yaw, course, seeX, seeY;
        double x, y, z;
        boolean speaking, shield;
    }

    private GodMotion() {
    }

    private static int place(String name) {
        int at = 0;
        for (int i = 0; i < NAMES.length; i++) {
            if (NAMES[i].equals(name)) {
                return at;
            }
            at += WIDE[i];
        }
        throw new IllegalArgumentException(name);
    }

    private static int wide(String name) {
        for (int i = 0; i < NAMES.length; i++) {
            if (NAMES[i].equals(name)) {
                return WIDE[i];
            }
        }
        throw new IllegalArgumentException(name);
    }

    private static void put(float[] to, String name, float... v) {
        System.arraycopy(v, 0, to, place(name), v.length);
    }

    private static void clip(Pose pose, String... tracks) {
        float[][][] all = new float[tracks.length][][];
        for (int i = 0; i < tracks.length; i++) {
            int cut = tracks[i].indexOf(' ');
            String name = tracks[i].substring(0, cut);
            int n = wide(name);
            String[] keys = tracks[i].substring(cut + 1).split("\\|");
            float[][] track = new float[keys.length + 1][];
            track[0] = new float[]{place(name), n};
            for (int k = 0; k < keys.length; k++) {
                String[] w = keys[k].trim().split(" ");
                char ease = w[0].charAt(w[0].length() - 1);
                float[] key = new float[n + 2];
                key[0] = Float.parseFloat(Character.isDigit(ease) ? w[0] : w[0].substring(0, w[0].length() - 1));
                key[1] = ease == '!' ? 1 : ease == '.' ? 2 : ease == '=' ? 3 : 0;
                for (int c = 0; c < n; c++) {
                    key[c + 2] = Float.parseFloat(w[c + 1]);
                }
                track[k + 1] = key;
            }
            all[i] = track;
        }
        CLIPS.put(pose, all);
    }

    private static float slope(float[][] t, int k, int c) {
        if (k <= 1 || k >= t.length - 1) {
            return 0;
        }
        float a = (t[k][c] - t[k - 1][c]) / (t[k][0] - t[k - 1][0]), b = (t[k + 1][c] - t[k][c]) / (t[k + 1][0] - t[k][0]);
        return a * b <= 0 ? 0 : 2 * a * b / (a + b);
    }

    private static void sample(float[][] t, float age, float[] out) {
        int at = (int) t[0][0], n = (int) t[0][1], k = 1;
        while (k < t.length - 1 && age >= t[k + 1][0]) {
            k++;
        }
        float[] a = t[k], b = t[Math.min(k + 1, t.length - 1)];
        float span = b[0] - a[0], f = span <= 0 ? 0 : Mth.clamp((age - a[0]) / span, 0, 1);
        for (int c = 2; c < n + 2; c++) {
            float v;
            if (b[1] == 1) {
                v = Mth.lerp(f * f * f, a[c], b[c]);
            } else if (b[1] == 2) {
                v = Mth.lerp(1 - (1 - f) * (1 - f) * (1 - f), a[c], b[c]);
            } else if (b[1] == 3) {
                v = Mth.lerp(f, a[c], b[c]);
            } else {
                float f2 = f * f, f3 = f2 * f;
                v = (2 * f3 - 3 * f2 + 1) * a[c] + (f3 - 2 * f2 + f) * span * slope(t, k, c) + (3 * f2 - 2 * f3) * b[c] + (f3 - f2) * span * slope(t, Math.min(k + 1, t.length - 1), c);
            }
            out[at + c - 2] = v;
        }
    }

    static float soft(float t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    private static float ease(float rate, float dt) {
        return 1 - (float) Math.exp(-rate * dt);
    }

    private static float wave(float t, float shift) {
        return Mth.sin(t + shift) * 0.6f + Mth.sin(t * 2.3f + shift * 1.7f) * 0.4f;
    }

    private static float spring(Mind m, int i, float goal, float stiff, float damp, float dt) {
        int n = Math.max(1, Mth.ceil(dt / 0.34f));
        float h = dt / n;
        for (int s = 0; s < n; s++) {
            m.pace[i] += ((goal - m.spring[i]) * stiff - m.pace[i] * damp) * h;
            m.spring[i] += m.pace[i] * h;
        }
        return m.spring[i];
    }

    static void frame(Quaternionf out, Vector3f x, Vector3f y) {
        Vector3f b = new Vector3f(y).normalize(), a = new Vector3f(x).sub(new Vector3f(b).mul(x.dot(b)));
        if (a.lengthSquared() < 1e-5f) {
            a.set(b.y, -b.x, 0.01f);
        }
        a.normalize();
        out.setFromNormalized(new Matrix3f(a, b, new Vector3f(a).cross(b)));
    }

    private static Vector3f joint(Vector3f from, Vector3f to, Vector3f pole, float a, float b) {
        Vector3f d = new Vector3f(to).sub(from);
        float len = d.length(), most = (a + b) * 0.998f;
        if (len > most) {
            to.set(d).mul(most / len).add(from);
            len = most;
        }
        d.normalize();
        float along = (a * a - b * b + len * len) / (2 * len), high = Mth.sqrt(Math.max(0, a * a - along * along));
        Vector3f side = new Vector3f(pole).sub(new Vector3f(d).mul(pole.dot(d)));
        if (side.lengthSquared() < 1e-6f) {
            side.set(0, 0, 1);
        }
        return side.normalize().mul(high).add(new Vector3f(d).mul(along)).add(from);
    }

    private static void arm(GodRig rig, float[] v, int s, int hand, int pole, int staff, String upper, String fore, String held) {
        Vector3f shoulder = new Vector3f(50 * s, 226, 0), to = new Vector3f(v[hand], v[hand + 1], v[hand + 2]), elbow = joint(shoulder, to, new Vector3f(v[pole], v[pole + 1], v[pole + 2]), UPPER, FORE);
        Vector3f u = new Vector3f(shoulder).sub(elbow).normalize(), f = new Vector3f(elbow).sub(to).normalize();
        Vector3f hinge = new Vector3f(f).cross(u);
        if (hinge.lengthSquared() < 1e-4f) {
            hinge.set(v[pole], v[pole + 1], v[pole + 2]).cross(new Vector3f(u).negate());
        }
        Vector3f way = new Vector3f(v[staff], v[staff + 1], v[staff + 2]).normalize();
        Quaternionf a = rig.bone(upper).turn, b = new Quaternionf(), c = new Quaternionf();
        frame(a, hinge, u);
        Vector3f x = new Vector3f(way).cross(f);
        if (x.lengthSquared() < 0.02f) {
            x.set(hinge);
        }
        frame(b, x, f);
        x.set(1, 0, 0).rotate(b);
        frame(c, x, new Vector3f(x).cross(way));
        rig.bone(fore).turn.set(a).conjugate().mul(b);
        rig.bone(held).turn.set(b).conjugate().mul(c);
    }

    private static float leg(GodRig rig, Matrix4f back, Quaternionf pelvis, int s, float x, float y, float z, float pitch, float out, String thigh, String shin, String foot) {
        Vector3f hip = new Vector3f(18 * s, 148, 0), to = back.transformPosition(new Vector3f(18 * s + x, 12 + y, z));
        Vector3f knee = joint(hip, to, new Vector3f(0.12f * s, 0, -1), THIGH, SHIN);
        Vector3f u = new Vector3f(hip).sub(knee).normalize(), f = new Vector3f(knee).sub(to).normalize();
        Vector3f hinge = new Vector3f(u).cross(f);
        if (hinge.lengthSquared() < 1e-4f || hinge.x < 0) {
            hinge.set(1, 0, 0);
        }
        Quaternionf a = rig.bone(thigh).turn, b = new Quaternionf();
        frame(a, hinge, u);
        frame(b, hinge, f);
        rig.bone(shin).turn.set(a).conjugate().mul(b);
        rig.bone(foot).turn.set(pelvis).mul(b).conjugate().mul(new Quaternionf().rotationYXZ(-out * s * Mth.DEG_TO_RAD, pitch * Mth.DEG_TO_RAD, 0));
        return (float) Math.toDegrees(Mth.atan2(u.z, u.y));
    }

    static void pose(GodRig rig, Mind m, Input in) {
        boolean fresh = m.clock < 0 || in.time - m.clock > 40 || in.time < m.clock - 1;
        float dt = fresh ? 0 : Mth.clamp(in.time - m.clock, 0, 4);
        m.clock = in.time;
        if (fresh) {
            m.yaw = in.yaw;
            m.last = in.yaw;
            m.mark = in.mark;
            m.hung = false;
            m.heat = in.phase - 1;
            m.step = 1;
            m.way = in.course;
        }
        if (m.mark != in.mark) {
            m.mark = in.mark;
            m.step = 0;
            System.arraycopy(m.shown, 0, m.from, 0, SIZE);
        }
        float[] v = m.want;
        System.arraycopy(BASE, 0, v, 0, SIZE);
        float[][][] clip = CLIPS.get(in.pose);
        if (clip != null) {
            for (float[][] track : clip) {
                sample(track, in.age, v);
            }
        }
        float length = in.pose == Pose.RISE ? 0.01f : in.pose == Pose.IDLE || in.pose == Pose.WALK ? 16 : 7;
        m.step = Math.min(1, m.step + dt / length);
        float mix = soft(m.step);
        for (int i = 0; i < SIZE; i++) {
            v[i] = Mth.lerp(mix, m.from[i], v[i]);
        }
        System.arraycopy(v, 0, m.shown, 0, SIZE);

        float time = in.time;
        m.yaw += Mth.wrapDegrees(in.yaw - m.yaw) * ease(in.pose == Pose.BEAM && in.age > 18 ? 0.7f : 0.28f, dt);
        float turned = Mth.wrapDegrees(m.yaw - m.last);
        m.last = m.yaw;
        float rate = dt > 0 ? turned / dt : 0;
        m.twist += (Mth.clamp(rate, -9, 9) - m.twist) * ease(0.3f, dt);
        m.walk += ((in.speed > 0.02f ? 1 : 0) - m.walk) * ease(in.speed > 0.02f ? 0.24f : 0.2f, dt);
        if (in.speed > 0.02f) {
            m.way += Mth.wrapDegrees(in.course - m.way) * ease(0.3f, dt);
        }
        m.shuffle += Math.abs(turned) / 52 * (1 - m.walk);
        float idle = Mth.clamp(Math.abs(m.twist) / 1.6f, 0, 1) * (1 - m.walk) * v[A];
        m.heat += (in.phase - 1 - m.heat) * ease(0.05f, dt);
        m.guard += ((in.shield ? 1 : 0) - m.guard) * ease(0.12f, dt);
        m.lookX += (in.seeX - m.lookX) * ease(0.1f, dt);
        m.lookY += (in.seeY - m.lookY) * ease(0.13f, dt);

        float walk = m.walk, ph = in.walk * 16 / CYCLE, turn = ph * Mth.TWO_PI, breath = Mth.sin(time * 0.065f), quake = v[Q];
        float[][] feet = new float[2][];
        for (int i = 0; i < 2; i++) {
            float u = Mth.frac(ph + i * 0.5f), go, lift = 0, pitch = 0;
            if (u < STANCE) {
                go = Mth.lerp(u / STANCE, REACH, -REACH);
                float k = u / STANCE;
                pitch = 11 * (1 - soft(k / 0.16f)) - 17 * soft((k - 0.78f) / 0.22f);
                lift = 6 * soft((k - 0.78f) / 0.22f);
            } else {
                float k = (u - STANCE) / (1 - STANCE), g = soft(k);
                go = Mth.lerp(g * 0.75f + k * 0.25f, -REACH, REACH);
                lift = 20 * Mth.sin(Mth.PI * Mth.sqrt(k)) + 6 * (1 - soft(k * 2));
                pitch = Mth.lerp(soft(k * 1.3f), -17, 11) - 16 * Mth.sin(Mth.PI * k) * (1 - k);
            }
            float shuffle = Mth.sin((m.shuffle + i * 0.5f) * Mth.TWO_PI);
            feet[i] = new float[]{go * walk, lift * walk + Math.max(0, shuffle) * 9 * idle, pitch * walk};
        }
        float course = m.way * Mth.DEG_TO_RAD, cx = Mth.sin(course), cz = -Mth.cos(course);
        float bob = (Mth.cos(turn * 2 - 0.55f) * -2.6f - 7.5f) * walk, sway = Mth.sin(turn + 0.5f) * 5.5f * walk;

        rig.rest();
        rig.bone("root").shift.set(wave(time * 3.1f, 0) * quake * 0.7f, v[S], wave(time * 2.7f, 4) * quake * 0.7f);
        float leanZ = Mth.clamp(m.twist * 0.9f, -7, 7);
        rig.bone("pelvis").shift.set(v[B] + sway + Mth.sin(time * 0.021f) * 1.6f * (1 - walk), v[B + 1] + bob + breath * 0.5f - idle * 3, v[B + 2]);
        rig.turn("pelvis", v[P] - 2.5f * walk, v[P + 1] + Mth.sin(turn) * 7 * walk, v[P + 2] + Mth.sin(turn + 0.5f) * 2.2f * walk);
        rig.turn("torso", v[T] + breath * 1.3f - 3 * walk + Mth.cos(turn * 2 - 1.1f) * 1.2f * walk + wave(time * 2.2f, 2) * quake * 0.5f, v[T + 1] - Mth.sin(turn - 0.3f) * 12 * walk, v[T + 2] - Mth.sin(turn + 0.5f) * 3 * walk + leanZ);
        float k = v[K], roll = wave(time * 2.9f, 5) * quake * 0.7f;
        rig.turn("head", v[H] + k * m.lookX - breath * 0.8f + 1.5f * walk + roll, v[H + 1] + k * m.lookY + Mth.sin(turn - 0.3f) * 5 * walk * k, v[H + 2] - leanZ * 0.6f + Mth.sin(turn + 0.5f) * walk);
        float talk = in.speaking ? 8 + 7 * Mth.sin(time * 1.15f) * Mth.sin(time * 0.43f + 1) + 3 * Mth.sin(time * 2.1f) : 0;
        if (!in.speaking && in.pose == Pose.TAUNT && in.age > 16 && in.age < 52) {
            talk = 9 + 7 * Mth.sin(in.age * Mth.TWO_PI / 5 - 1.2f);
        }
        rig.turn("jaw", Math.max(v[J], spring(m, 0, Math.max(0, talk), 0.9f, 1.5f, dt)), 0, 0);

        float hang = walk * Mth.sin(turn - 0.9f);
        float[] w = v.clone();
        w[RH] += hang * 2.5f;
        w[RH + 1] += breath * 1.1f + quake * wave(time * 3.3f, 1) * 0.8f;
        w[LH + 1] += breath * 1.2f + quake * wave(time * 3.5f, 3) * 0.8f;
        w[LH] += hang * 2.5f;
        w[RS + 2] += Mth.cos(turn * 2) * 0.03f * walk;
        arm(rig, w, 1, RH, RE, RS, "arm_r", "fore_r", "crook");
        arm(rig, w, -1, LH, LE, LS, "arm_l", "fore_l", "flail");

        GodRig.Bone pelvis = rig.bone("pelvis");
        rig.solve(rig.bone("root"));
        rig.solve(pelvis);
        Matrix4f back = new Matrix4f(rig.bone("root").at).invert().mul(pelvis.at).invert();
        float[] r = feet[0], l = feet[1];
        float calm = 1 - walk;
        float kneelR = soft((v[RF + 1] - 44) / 16), kneelL = soft((v[LF + 1] - 44) / 16);
        float a = leg(rig, back, pelvis.turn, 1, cx * r[0] + 2 * calm, r[1] + v[RF], cz * r[0] + v[RF + 1] * calm + 3, r[2] - kneelR * 62 - v[RF] * 0.9f, 7, "leg_r", "shin_r", "foot_r");
        float b = leg(rig, back, pelvis.turn, -1, cx * l[0] - 2 * calm, l[1] + v[LF], cz * l[0] + v[LF + 1] * calm - 3, l[2] - kneelL * 62 - v[LF] * 0.9f, 7, "leg_l", "shin_l", "foot_l");

        float lean = v[P] - 2.5f * walk, low = Math.max(0, -v[B + 1] - 6), wind = wave(time * 0.11f, 0), drift = in.speed * 60 * walk;
        float front = Math.max(Math.max(a, b) * 0.96f + 2, -lean + 1);
        float f1 = spring(m, 1, front, 0.5f, 0.9f, dt);
        f1 = Math.max(f1, Math.max(a, b) * 0.9f);
        float f2 = spring(m, 2, -f1 * 0.72f - lean * 0.3f + wind * 2 - drift * 0.3f, 0.16f, 0.42f, dt), f3 = spring(m, 3, -f1 * 0.2f + wind * 3 - m.pace[1] * 2.2f, 0.11f, 0.3f, dt);
        rig.turn("cloth_a", f1, 0, m.twist * 0.7f);
        rig.turn("cloth_a2", Math.max(f2, -f1 - 8), 0, m.twist * 0.9f);
        rig.turn("cloth_a3", f3, 0, m.twist * 1.1f + wind * 1.5f);
        float rear = Math.min(Math.min(a, b) * 0.9f - 2, -lean - 2) - drift - low * 0.28f;
        float b1 = Math.min(spring(m, 4, rear, 0.3f, 0.7f, dt), Math.min(a, b) * 0.85f), b2 = spring(m, 5, -rear * 0.35f - drift * 0.8f - low * 0.5f + wind * 2.4f, 0.13f, 0.34f, dt), b3 = spring(m, 6, -rear * 0.2f - drift - low * 0.5f + wind * 4 + m.pace[4] * 2, 0.09f, 0.26f, dt);
        rig.turn("cloth_b", b1, 0, m.twist * 0.8f);
        rig.turn("cloth_b2", b2, 0, m.twist * 1.1f);
        rig.turn("cloth_b3", b3, 0, m.twist * 1.4f - wind * 2);

        GodRig.Bone disc = rig.bone("disc"), ring = rig.bone("disc_ring");
        float up = spring(m, 7, v[D] + Mth.sin(time * 0.05f) * 2.6f - bob * 0.5f, 0.12f, 0.45f, dt), size = spring(m, 8, v[D + 1] - 1, 0.35f, 0.75f, dt) + 1;
        disc.shift.set(-sway * 0.4f, up, 3 + Math.max(0, size - 1) * 10);
        disc.grow = Math.max(0.05f, size);
        rig.turn("disc", -(v[T] + v[P]) * 0.45f, -v[T + 1] * 0.3f, 0);
        m.spin += v[D + 2] * 1.1f * dt;
        ring.turn.rotationZ(m.spin * Mth.DEG_TO_RAD);
        ring.grow = 1 + Mth.sin(time * 0.09f) * 0.02f;
        float plume = spring(m, 9, -rate * 0.5f, 0.25f, 0.35f, dt);
        rig.turn("crown_r", 0, 0, plume + Mth.sin(time * 0.08f) * 0.9f);
        rig.turn("crown_l", 0, 0, plume - Mth.sin(time * 0.08f) * 0.9f);
        rig.solve();
        chain(rig, m, in, dt);
        float burn = Mth.clamp(m.heat - 1, 0, 1), worn = Mth.clamp(m.heat, 0, 1);
        rig.red = 1 - worn * 0.04f * (1 - burn);
        rig.green = 1 - worn * 0.07f - burn * 0.06f;
        rig.blue = 1 - worn * 0.1f - burn * 0.3f;
    }

    private static Vector3d world(Vector3f p, Input in, Mind m) {
        float a = (180 - m.yaw) * Mth.DEG_TO_RAD, s = Mth.sin(a), c = Mth.cos(a);
        return new Vector3d(in.x + (p.x * c + p.z * s) / 16, in.y + p.y / 16, in.z + (-p.x * s + p.z * c) / 16);
    }

    private static Vector3f local(Vector3d p, Input in, Mind m) {
        float a = (180 - m.yaw) * Mth.DEG_TO_RAD, s = Mth.sin(a), c = Mth.cos(a);
        double x = (p.x - in.x) * 16, y = (p.y - in.y) * 16, z = (p.z - in.z) * 16;
        return new Vector3f((float) (x * c - z * s), (float) y, (float) (x * s + z * c));
    }

    private static void pull(Vector3d p, Vector3d from, double length) {
        Vector3d d = new Vector3d(p).sub(from);
        double n = d.length();
        if (n < 1e-6) {
            p.set(from).sub(0, length, 0);
        } else {
            p.set(d).mul(length / n).add(from);
        }
    }

    private static void fall(Vector3d p, Vector3d old, Vector3d air, double h, double keep) {
        double x = p.x + (p.x - old.x - air.x * h) * keep + air.x * h, y = p.y + (p.y - old.y - air.y * h) * keep + air.y * h - 0.11 * h * h, z = p.z + (p.z - old.z - air.z * h) * keep + air.z * h;
        old.set(p);
        p.set(x, y, z);
    }

    private static void clear(Vector3d p, Vector3d old, GodRig rig, Input in, Mind m) {
        Vector3f q = local(p, in, m), t = new Matrix4f(rig.bone("torso").at).invert().transformPosition(new Vector3f(q));
        float wide = t.y > 150 ? 48 : 36;
        if (t.y > 20 && t.y < 244 && Math.abs(t.x) < wide && t.z > -36 && t.z < 10) {
            t.z = -36;
            Vector3d to = world(rig.bone("torso").at.transformPosition(t), in, m);
            old.add(new Vector3d(to).sub(p));
            p.set(to);
        }
    }

    private static void chain(GodRig rig, Mind m, Input in, float dt) {
        GodRig.Bone grip = rig.bone("flail"), one = rig.bone("flail_a"), two = rig.bone("flail_b");
        Vector3d tip = world(grip.at.transformPosition(new Vector3f(one.pivot)), in, m);
        Vector3d was = new Vector3d(m.tip);
        double la = 36 / 16d, lb = 40 / 16d;
        if (!m.hung || m.one.distance(tip) > 9) {
            m.one.set(tip).sub(0, la, 0);
            m.two.set(m.one).sub(0, lb, 0);
            m.oneOld.set(m.one);
            m.twoOld.set(m.two);
            m.tip.set(tip);
            m.air.zero();
            was.set(tip);
            m.hung = true;
        }
        if (dt > 0) {
            m.air.lerp(new Vector3d(tip).sub(m.tip).div(dt), ease(0.22f, dt));
            m.tip.set(tip);
        }
        int n = dt <= 0 ? 0 : Math.max(1, Mth.ceil(dt / 0.25f));
        float h = n == 0 ? 0 : dt / n;
        for (int i = 0; i < n; i++) {
            double keep = Math.pow(0.84, h) * (m.beat > 0 ? Mth.clamp(h / m.beat, 0.25f, 4) : 1);
            fall(m.one, m.oneOld, m.air, h, keep);
            fall(m.two, m.twoOld, m.air, h, keep);
            m.beat = h;
            Vector3d now = was.lerp(tip, (i + 1.0) / n, new Vector3d());
            for (int s = 0; s < 3; s++) {
                clear(m.one, m.oneOld, rig, in, m);
                clear(m.two, m.twoOld, rig, in, m);
                pull(m.one, now, la);
                pull(m.two, m.one, lb);
            }
        }
        Vector3f a = local(m.one, in, m), b = local(m.two, in, m), t = local(tip, in, m);
        Quaternionf held = grip.at.getNormalizedRotation(new Quaternionf()), qa = new Quaternionf(), qb = new Quaternionf();
        Vector3f x = new Vector3f(1, 0, 0).rotate(held);
        frame(qa, x, new Vector3f(t).sub(a));
        frame(qb, new Vector3f(1, 0, 0).rotate(qa), new Vector3f(a).sub(b));
        one.turn.set(held).conjugate().mul(qa);
        two.turn.set(qa).conjugate().mul(qb);
        rig.solve();
    }

    static void pillar(GodRig rig, float time, float life, float knock, int seed) {
        float t = Mth.clamp(time / LIFT, 0, 1), up = 1 - (1 - t) * (1 - t) * (1 - t), over = t < 1 ? 0 : Mth.sin((time - LIFT) * 0.7f) * (float) Math.exp(-(time - LIFT) * 0.22f);
        float shake = (1 - t) * 1.3f + knock * 1.5f, worn = 1 - life;
        rig.rest();
        rig.bone("root").shift.set(Mth.sin(time * 2.9f) * shake, (up - 1) * 150 + over * 2.4f, Mth.sin(time * 3.7f + 1) * shake);
        float side = (seed & 1) == 0 ? 1 : -1, lean = worn > 0.5f ? (worn - 0.5f) * 9 : 0;
        rig.turn("shaft", Mth.sin(time * 2.3f) * knock * 1.1f + lean * 0.6f, 0, Mth.sin(time * 2.7f) * knock * 1.1f + lean * side);
        rig.turn("cap", 0, worn * 14 * side, worn * 4);
        GodRig.Bone ring = rig.bone("ring");
        ring.shift.set(0, Mth.sin(time * 0.07f) * 5 - worn * 6, 0);
        rig.turn("ring", worn * 16 * Mth.sin(time * 0.09f), time * 2.4f, worn * 16 * Mth.cos(time * 0.09f));
        ring.grow = Math.max(0.02f, Mth.clamp((time - LIFT * 0.6f) / 14, 0, 1));
        for (int i = 0; i < 6; i++) {
            GodRig.Bone chunk = rig.bone("chunk" + i);
            float out = 1 + worn * 0.34f, lift = Math.max(0, worn - i * 0.12f) * 9;
            chunk.shift.set(chunk.pivot.x * (out - 1), lift + (lift > 0 ? Mth.sin(time * 0.06f + i * 2) * 1.4f : 0), chunk.pivot.z * (out - 1));
            chunk.turn.rotationYXZ(lift * 0.06f * i, lift * 0.05f, 0);
        }
        rig.solve();
    }

    static void guard(GodRig rig, float time, float turn, float pace, float ready, float cut, float lookX, float lookY, float rise) {
        float s = Mth.sin(turn), c = Mth.cos(turn), calm = 1 - pace, breath = Mth.sin(time * 0.11f);
        float hit = 0, back = 0;
        if (cut >= 0 && cut < SLASH) {
            hit = cut < 2.4f ? soft(cut / 2.4f) : 1 - soft((cut - 4) / (SLASH - 4));
            back = cut < 2.4f ? 0 : soft((cut - 2.4f) / 2) * (1 - soft((cut - 5) / 6));
        }
        float raise = Math.max(0, ready * (1 - hit));
        rig.rest();
        rig.bone("root").shift.set(0, (rise - 1) * 37, 0);
        rig.bone("pelvis").shift.set(0, -0.35f - Math.abs(s) * 0.85f * pace - ready * 0.4f * calm - hit * 0.9f, -hit * 1.6f);
        rig.turn("pelvis", 0, s * 7 * pace, c * 2.5f * pace);
        rig.turn("torso", -6 * pace - 4 * ready + breath * 1.2f - hit * 16 + raise * 3, -s * 11 * pace - raise * 16 + hit * 30 - back * 6, -c * 2 * pace);
        rig.turn("head", lookX * 0.9f + 3 * pace + hit * 9, lookY * 0.9f + raise * 14 - hit * 24, Mth.sin(time * 0.05f) * 3 * calm);
        rig.turn("leg_r", s * 28 * pace + 3 * calm + ready * 6 * calm, -5 * calm, 3 * calm);
        rig.turn("leg_l", -s * 28 * pace - 2 * calm - ready * 9 * calm - hit * 12, 7 * calm, -3 * calm);
        rig.turn("shin_r", -4 - Math.max(0, c) * 46 * pace - ready * 8 * calm, 0, 0);
        rig.turn("shin_l", -4 - Math.max(0, -c) * 46 * pace - ready * 5 * calm - hit * 8, 0, 0);
        float swing = -s * 24 * pace * (1 - ready * 0.8f);
        rig.turn("arm_r", Mth.lerp(hit, 12 + swing + raise * 118 + breath, 52), Mth.lerp(hit, raise * -12, 34), Mth.lerp(hit, 9 + raise * 16, 4));
        rig.turn("fore_r", Mth.lerp(hit, 24 + raise * 46 - Math.min(0, swing) * 0.5f, 8), 0, 0);
        rig.turn("khopesh", Mth.lerp(hit, -14 - raise * 52, -46), 0, hit * -18);
        rig.turn("arm_l", 20 - swing * 0.5f + ready * 34 + breath, 18 + ready * 22 - hit * 24, -9);
        rig.turn("fore_l", 42 + ready * 24, ready * 10, 0);
        rig.turn("cloth", Math.max(Math.abs(s) * 24 * pace, 2 + breath) + hit * 14, 0, 0);
        rig.solve();
    }
}
