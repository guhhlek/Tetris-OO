package com.tetris.domain.model;

public enum Rotation {
    R0(0), R90(1), R180(2), R270(3);

    private final int value;
    Rotation(int v) { this.value = v; }

    public int value() { return value; }

    public static Rotation of(int v) {
        int mod = Math.floorMod(v, 4);
        return switch (mod) {
            case 0 -> R0;
            case 1 -> R90;
            case 2 -> R180;
            default -> R270;
        };
    }

    public Rotation rotateCW() { return of(value + 1); }
    public Rotation rotateCCW() { return of(value - 1); }
}
