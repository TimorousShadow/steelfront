package dev.timorousshadow.steelfront.god;

public enum Pose {
    RISE(120), IDLE(0), WALK(0), SLAM(44), SWEEP(40), BEAM(80), SUMMON(60), STILL(50), JUDGE(90), PILLARS(70), FURY(80), STAGGER(60), TAUNT(70), DEATH(200), VICTORY(160);

    public final int ticks;

    Pose(int ticks) {
        this.ticks = ticks;
    }
}
