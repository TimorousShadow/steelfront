package dev.timorousshadow.steelfront.music;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Collections;
import java.util.List;

public final class Equalizer {
    public static final int MOST = 500;
    public static final String[] NAMES = {"Bass", "Low mids", "Mids", "High mids", "Presence", "Treble"};
    public static final String[] TONES = {"110 Hz", "250 Hz", "700 Hz", "2 kHz", "5 kHz", "8 kHz"};
    public static final List<Integer> FLAT = Collections.nCopies(NAMES.length, 0);
    private static final double[] HERTZ = {110, 250, 700, 2000, 5000, 8000};
    private static final double CEILING = 0.7;
    private final double[][] parts = new double[HERTZ.length][5];
    private final double[][][] past;
    private final int channels;
    private final double rate;
    private List<Integer> levels = FLAT;
    private double held = 1;

    public Equalizer(double rate, int channels) {
        this.rate = rate;
        this.channels = channels;
        past = new double[HERTZ.length][channels][2];
        tune(FLAT);
    }

    public static double gain(int level) {
        return level >= 0 ? 1 + level / 100.0 : 1 / (1 - level / 100.0);
    }

    private void tune(List<Integer> wanted) {
        levels = List.copyOf(wanted);
        for (int i = 0; i < HERTZ.length; i++) {
            double a = Math.sqrt(gain(levels.get(i)));
            double w = 2 * Math.PI * Math.min(HERTZ[i], rate * 0.45) / rate;
            double cos = Math.cos(w);
            double alpha = Math.sin(w) / (i == 0 || i == HERTZ.length - 1 ? Math.sqrt(2) : 2);
            double b0, b1, b2, a0, a1, a2;
            if (i == 0 || i == HERTZ.length - 1) {
                double s = i == 0 ? 1 : -1;
                double root = 2 * Math.sqrt(a) * alpha;
                b0 = a * (a + 1 - s * (a - 1) * cos + root);
                b1 = s * 2 * a * (a - 1 - s * (a + 1) * cos);
                b2 = a * (a + 1 - s * (a - 1) * cos - root);
                a0 = a + 1 + s * (a - 1) * cos + root;
                a1 = -s * 2 * (a - 1 + s * (a + 1) * cos);
                a2 = a + 1 + s * (a - 1) * cos - root;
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
            for (double[][] each : past) {
                for (double[] two : each) {
                    two[0] = two[1] = 0;
                }
            }
            return;
        }
        ByteBuffer pcm = sound.duplicate().order(ByteOrder.nativeOrder());
        double back = 1 - Math.exp(-1 / (rate * 0.25));
        double[] now = new double[channels];
        int frame = channels * 2;
        for (int at = pcm.position(); at + frame <= pcm.limit(); at += frame) {
            double peak = 0;
            for (int c = 0; c < channels; c++) {
                double v = pcm.getShort(at + c * 2) / 32768.0;
                for (int i = 0; i < parts.length; i++) {
                    double[] p = parts[i];
                    double[] z = past[i][c];
                    double out = p[0] * v + z[0];
                    z[0] = p[1] * v - p[3] * out + z[1];
                    z[1] = p[2] * v - p[4] * out;
                    v = out;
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
