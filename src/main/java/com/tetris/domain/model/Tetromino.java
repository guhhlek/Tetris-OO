package com.tetris.domain.model;

import java.awt.*;
import java.util.Random;

/**
 * Tetromino shapes 4x4 and a color for rendering.
 * Shapes use 1 for cell present, 0 for empty.
 */
public enum Tetromino {
    I(new int[][] {
            { 0, 0, 0, 0 },
            { 1, 1, 1, 1 },
            { 0, 0, 0, 0 },
            { 0, 0, 0, 0 }
    }, new Color(0x00F0F0)),
    O(new int[][] {
            { 0, 1, 1, 0 },
            { 0, 1, 1, 0 },
            { 0, 0, 0, 0 },
            { 0, 0, 0, 0 }
    }, new Color(0xF0F000)),
    T(new int[][] {
            { 0, 1, 0, 0 },
            { 1, 1, 1, 0 },
            { 0, 0, 0, 0 },
            { 0, 0, 0, 0 }
    }, new Color(0xA000F0)),
    L(new int[][] {
            { 0, 0, 1, 0 },
            { 1, 1, 1, 0 },
            { 0, 0, 0, 0 },
            { 0, 0, 0, 0 }
    }, new Color(0xFF8800)),
    J(new int[][] {
            { 1, 0, 0, 0 },
            { 1, 1, 1, 0 },
            { 0, 0, 0, 0 },
            { 0, 0, 0, 0 }
    }, new Color(0x0033FF)),
    S(new int[][] {
            { 0, 1, 1, 0 },
            { 1, 1, 0, 0 },
            { 0, 0, 0, 0 },
            { 0, 0, 0, 0 }
    }, new Color(0x00C800)),
    Z(new int[][] {
            { 1, 1, 0, 0 },
            { 0, 1, 1, 0 },
            { 0, 0, 0, 0 },
            { 0, 0, 0, 0 }
    }, new Color(0xFF0044));

    private final int[][] base;
    private final Color baseColor;

    Tetromino(int[][] base, Color color) {
        this.base = base;
        this.baseColor = color;
    }

    public int[][] getShape(int rotation) {
        int[][] s = clone4(base);
        int r = ((rotation % 4) + 4) % 4;
        for (int i = 0; i < r; i++)
            s = rotate90(s);
        return s;
    }

    public Color getBaseColor() {
        return baseColor;
    }

    public static Tetromino random() {
        Tetromino[] vals = values();
        return vals[new Random().nextInt(vals.length)];
    }

    private static int[][] clone4(int[][] src) {
        int[][] dst = new int[4][4];
        for (int i = 0; i < 4; i++)
            System.arraycopy(src[i], 0, dst[i], 0, 4);
        return dst;
    }

    private static int[][] rotate90(int[][] m) {
        int[][] r = new int[4][4];
        for (int y = 0; y < 4; y++)
            for (int x = 0; x < 4; x++)
                r[x][3 - y] = m[y][x];
        return r;
    }
}
