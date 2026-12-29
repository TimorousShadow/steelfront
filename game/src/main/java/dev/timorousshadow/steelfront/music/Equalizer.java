package dev.timorousshadow.steelfront.music;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Collections;
import java.util.List;

public final class Equalizer {
    public static final int MOST = 500;
    public static final String[] NAMES = {"Bass", "Low mids", "Mids", "High mids", "Presence", "Treble"};
    public static final String[] TONES = {"30-120 Hz", "250 Hz", "700 Hz", "2 kHz", "5 kHz", "8 kHz"};
    public static final List<Integer> FLAT = Collections.nCopies(NAMES.length, 0);
    private static final double[] HERTZ = {110, 250, 700, 2000, 5000, 8000};
    public static final String[] STYLES = {"Flat", "Bass boost", "Deep bass", "Hip-hop", "Electronic", "Rock", "Pop", "Acoustic", "Voice", "Bright", "Night"};
    public static final List<List<Integer>> PRESETS = List.of(FLAT, List.of(200, 0, 0, 0, 0, 0), List.of(350, -20, 0, 0, 0, 20), List.of(180, 40, -20, 20, 0, 30), List.of(150, 0, -30, 0, 30, 60), List.of(80, 20, -30, 20, 50, 40), List.of(40, 0, 20, 30, 20, 30), List.of(20, 20, 10, 20, 30, 20), List.of(-100, -30, 40, 80, 50, 0), List.of(-20, -20, 0, 30, 60, 100), List.of(-150, -40, 0, 20, 0, -40));
    private static final double CEILING = 0.9, SPLIT = 120, FULL = 0.6;
    private final double[][] parts = new double[HERTZ.length][5];
    private final double[][][] past, low;
    private final double[][] deep = new double[8][];
    private final double[] force;
    private final int channels;
    private final double rate;
    private List<Integer> levels = FLAT;
    private double held = 1;

    public Equalizer(double rate, int channels) {
        this.rate = rate;
        this.channels = channels;
        past = new double[HERTZ.length][channels][2];
        low = new double[8][channels][2];
        force = new double[channels];
        double soft = Math.sqrt(0.5);
        deep[0] = pass(26, soft, true);
        deep[1] = deep[2] = pass(SPLIT, soft, false);
        deep[3] = deep[4] = pass(SPLIT, soft, true);
        deep[5] = pass(90, soft, true);
        deep[6] = pass(280, soft, false);
        tune(FLAT);
    }

    private double[] pass(double hertz, double q, boolean high) {
        double w = 2 * Math.PI * hertz / rate;
        double cos = Math.cos(w);
        double alpha = Math.sin(w) / (2 * q);
        double a0 = 1 + alpha;
        double edge = high ? (1 + cos) / 2 : (1 - cos) / 2;
        return new double[]{edge / a0, (high ? -2 : 2) * edge / a0, edge / a0, -2 * cos / a0, (1 - alpha) / a0};
    }

    private static double run(double[] p, double[] z, double v) {
        double out = p[0] * v + z[0];
        z[0] = p[1] * v - p[3] * out + z[1];
        z[1] = p[2] * v - p[4] * out;
        return out;
    }

    public static double gain(int level) {
        return level >= 0 ? 1 + level / 100.0 : 1 / (1 - level / 100.0);
    }

    private void tune(List<Integer> wanted) {
        levels = List.copyOf(wanted);
        for (int i = 1; i < HERTZ.length; i++) {
            double a = Math.sqrt(gain(levels.get(i)));
            double w = 2 * Math.PI * Math.min(HERTZ[i], rate * 0.45) / rate;
            double cos = Math.cos(w);
            double alpha = Math.sin(w) / (i == HERTZ.length - 1 ? Math.sqrt(2) : 2);
            double b0, b1, b2, a0, a1, a2;
            if (i == HERTZ.length - 1) {
                double root = 2 * Math.sqrt(a) * alpha;
                b0 = a * (a + 1 + (a - 1) * cos + root);
                b1 = -2 * a * (a - 1 + (a + 1) * cos);
                b2 = a * (a + 1 + (a - 1) * cos - root);
                a0 = a + 1 - (a - 1) * cos + root;
                a1 = 2 * (a - 1 - (a + 1) * cos);
                a2 = a + 1 - (a - 1) * cos - root;
            } else {
                b0 = 1 + alpha * a;
                b1 = -2 * cos;
                b2 = 1 - alpha * a;
                a0 = 1 + alpha / a;
                a1 = -2 * cos;
                a2 = 1 - alpha / a;
            }
            parts[i] = new double[]{b0 / a0, b1 / a0, b2 / a0, a1 / a0, a2 / a0};
        }
    }

    public void apply(ByteBuffer sound, List<Integer> wanted) {
        if (wanted.size() == HERTZ.length && !wanted.equals(levels)) {
            tune(wanted);
        }
        if (levels.equals(FLAT)) {
            held = 1;
            for (double[][][] all : new double[][][][]{past, low}) {
                for (double[][] each : all) {
                    for (double[] two : each) {
                        two[0] = two[1] = 0;
                    }
                }
            }
            java.util.Arrays.fill(force, 0);
            return;
        }
        ByteBuffer pcm = sound.duplicate().order(ByteOrder.nativeOrder());
        double back = 1 - Math.exp(-1 / (rate * 0.25));
        double[] now = new double[channels];
        double lift = gain(levels.get(0));
        double part = Math.max(0, levels.get(0)) / (double) MOST;
        double rest = 1 - 0.45 * part;
        double rise = 1 - Math.exp(-1 / (rate * 0.004)), fall = 1 - Math.exp(-1 / (rate * 0.12));
        int frame = channels * 2;
        for (int at = pcm.position(); at + frame <= pcm.limit(); at += frame) {
            double peak = 0;
            for (int c = 0; c < channels; c++) {
                double v = pcm.getShort(at + c * 2) / 32768.0;
                if (levels.get(0) != 0) {
                    v = run(deep[0], low[0][c], v);
                    double bass = run(deep[2], low[2][c], run(deep[1], low[1][c], v)) * lift;
                    double top = run(deep[4], low[4][c], run(deep[3], low[3][c], v));
                    double size = Math.abs(bass);
                    force[c] += (size - force[c]) * (size > force[c] ? rise : fall);
                    if (part > 0) {
                        bass *= Math.min(1, FULL * 0.8 / Math.max(1.0E-9, force[c]));
                        double knee = FULL * 0.7;
                        if (Math.abs(bass) > knee) {
                            bass = Math.signum(bass) * (knee + (FULL - knee) * Math.tanh((Math.abs(bass) - knee) / (FULL - knee)));
                        }
                        bass += 0.35 * part * run(deep[6], low[6][c], run(deep[5], low[5][c], Math.abs(bass)));
                    }
                    v = bass + top * rest;
                }
                for (int i = 1; i < parts.length; i++) {
                    v = run(parts[i], past[i][c], v);
                }
                now[c] = v;
                peak = Math.max(peak, Math.abs(v));
            }
            held += (1 - held) * back;
            if (peak * held > CEILING) {
                held = CEILING / peak;
            }
            for (int c = 0; c < channels; c++) {
                pcm.putShort(at + c * 2, (short) Math.round(now[c] * held * 32767));
            }
        }
    }
}
