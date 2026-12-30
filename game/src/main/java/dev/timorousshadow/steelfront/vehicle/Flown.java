package dev.timorousshadow.steelfront.vehicle;

import java.util.ArrayDeque;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class Flown {
    public record State(Vec3 at, float yaw, float pitch, float roll, Vec3 air, float turn, float throttle, int winch) {
        State off(State from) {
            return new State(at.subtract(from.at), Mth.wrapDegrees(yaw - from.yaw), pitch - from.pitch, Mth.wrapDegrees(roll - from.roll), air.subtract(from.air), turn - from.turn, throttle - from.throttle, winch - from.winch);
        }

        State plus(State step) {
            return new State(at.add(step.at), yaw + step.yaw, pitch + step.pitch, roll + step.roll, air.add(step.air), turn + step.turn, throttle + step.throttle, Math.max(0, winch + step.winch));
        }

        State part() {
            return new State(at.scale(at.lengthSqr() < 16 ? 0.05 : 0.16), yaw * 0.22f, pitch * 0.22f, roll * 0.22f, air.scale(0.28), turn * 0.28f, throttle * 0.4f, winch);
        }

        State moved(Vec3 step) {
            return new State(step, yaw, pitch, roll, air, turn, throttle, winch);
        }
    }

    private record Step(int seq, State state) {
    }

    private final ArrayDeque<Step> past = new ArrayDeque<>();
    float pitch, roll, throttle, speed;
    VehicleInput input = VehicleInput.NONE;
    int seq, done;
    State server;
    private State news;
    private int ack, far;
    public double off;

    Flown(State start) {
        server = start;
        pitch = start.pitch;
        roll = start.roll;
        throttle = start.throttle;
    }

    void heard(int seq, State state) {
        ack = seq;
        news = state;
        server = state;
    }

    void keep(State state) {
        past.addLast(new Step(done, state));
        if (past.size() > 120) {
            past.removeFirst();
        }
    }

    State wrong() {
        State truth = news;
        news = null;
        if (truth == null) {
            return null;
        }
        while (!past.isEmpty() && past.peekFirst().seq < ack) {
            past.removeFirst();
        }
        if (past.isEmpty() || past.peekFirst().seq != ack) {
            return null;
        }
        State wrong = truth.off(past.peekFirst().state);
        off = wrong.at.length();
        far = off > 5 ? far + 1 : 0;
        return wrong;
    }

    boolean lost() {
        return off > 24 || far > 30;
    }

    void shift(State step) {
        for (int i = past.size(); i > 0; i--) {
            Step old = past.removeFirst();
            past.addLast(new Step(old.seq, old.state.plus(step)));
        }
    }

    void forget() {
        past.clear();
        far = 0;
        off = 0;
    }
}
