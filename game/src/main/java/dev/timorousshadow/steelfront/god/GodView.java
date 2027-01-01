package dev.timorousshadow.steelfront.god;

public record GodView(Stage stage, double x, double y, double z, float radius, int left, int total, float health, float most, int phase, float taken, int pillars, int quiet, int near) {
    public static final GodView NONE = new GodView(Stage.NONE, 0, 0, 0, 0, 0, 1, 0, 1, 0, 0, 0, 0, 0);
    public static volatile GodView now = NONE;
    public static volatile long at, turned;

    public boolean inside(double px, double pz) {
        return stage != Stage.NONE && (px - x) * (px - x) + (pz - z) * (pz - z) < radius * radius;
    }
}
