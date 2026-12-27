package dev.timorousshadow.steelfront.nuclear;

public class Core {
    public static final double BETA = 0.0065, LAMBDA = 0.08, MELT = 1200;
    public int fuel;
    public double boost = 1, beta = BETA;
    public double rods = 1, precursors, power, heat = 20, decay, iodine, xenon;

    public double reactivity() {
        double excess = fuel >= 4 ? 0.045 * boost : fuel == 3 ? 0.022 * boost : -0.06;
        return excess - rods * 0.075 - 2.2e-5 * (heat - 20) - 0.008 * xenon;
    }

    public void step(double dt, double cooling) {
    }
}
