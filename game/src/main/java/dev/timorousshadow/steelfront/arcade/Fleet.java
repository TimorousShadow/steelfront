package dev.timorousshadow.steelfront.arcade;

import java.util.Random;

public final class Fleet {
    public static final int SIDE = 9;
    public static final int[] SHIPS = {4, 3, 3, 2, 2};
    public final byte[] ship = new byte[SIDE * SIDE];
    public final boolean[] shot = new boolean[SIDE * SIDE];
    public final byte[] echo = new byte[SIDE * SIDE];
    public int sweeps = 3;

    public Fleet(Random random) {
        java.util.Arrays.fill(echo, (byte) -1);
        for (int s = 0; s < SHIPS.length; s++) {
            while (!place(s, random.nextInt(ship.length), random.nextBoolean())) {
                Thread.onSpinWait();
            }
        }
    }

    private boolean place(int s, int at, boolean down) {
        int c = at % SIDE, r = at / SIDE;
        if ((down ? r : c) + SHIPS[s] > SIDE) {
            return false;
        }
        for (int i = 0; i < SHIPS[s]; i++) {
            if (ship[at + i * (down ? SIDE : 1)] != 0) {
                return false;
            }
        }
        for (int i = 0; i < SHIPS[s]; i++) {
            ship[at + i * (down ? SIDE : 1)] = (byte) (s + 1);
        }
        return true;
    }

    public boolean fire(int at) {
        shot[at] = true;
        return ship[at] != 0;
    }

    public void sweep(int at) {
        int n = 0;
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int c = at % SIDE + dc, r = at / SIDE + dr;
                n += c >= 0 && r >= 0 && c < SIDE && r < SIDE && ship[r * SIDE + c] != 0 && !shot[r * SIDE + c] ? 1 : 0;
            }
        }
        echo[at] = (byte) n;
        sweeps--;
    }

    public boolean sunk(int which) {
        for (int i = 0; i < ship.length; i++) {
            if (ship[i] == which && !shot[i]) {
                return false;
            }
        }
        return true;
    }

    public boolean lost() {
        for (int s = 1; s <= SHIPS.length; s++) {
            if (!sunk(s)) {
                return false;
            }
        }
        return true;
    }

    public byte[] seen(boolean owner) {
        byte[] out = new byte[ship.length];
        for (int i = 0; i < out.length; i++) {
            boolean here = ship[i] != 0;
            out[i] = (byte) (shot[i] ? here ? sunk(ship[i]) ? 4 : 3 : 2 : here && owner ? 1 : 0);
        }
        return out;
    }
}
