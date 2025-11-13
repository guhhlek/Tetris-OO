package com.tetris.domain.model;

import java.util.ArrayList;
import java.util.List;

public class Board {
    public static final int WIDTH = 10;
    public static final int HEIGHT = 20;

    private final boolean[][] grid; // grid[y][x] (y 0 = topo)

    public Board() {
        this.grid = new boolean[HEIGHT][WIDTH];
    }

    // Immerse a tetromino at given top-left position (that aligns the 4x4 box),
    // rotation: 0..3
    public boolean canPlace(Tetromino tetromino, Position topLeft, int rotation) {
        int[][] shape = tetromino.getShape(rotation);
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (shape[r][c] == 1) {
                    int x = topLeft.x() + c;
                    int y = topLeft.y() + r;
                    if (!isInside(x, y) || grid[y][x])
                        return false;
                }
            }
        }
        return true;
    }

    // Lock piece into the grid (assumes canPlace returned true)
    public void place(Tetromino tetromino, Position topLeft, int rotation) {
        int[][] shape = tetromino.getShape(rotation);
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (shape[r][c] == 1) {
                    int x = topLeft.x() + c;
                    int y = topLeft.y() + r;
                    if (isInside(x, y))
                        grid[y][x] = true;
                }
            }
        }
    }

    // After placing a piece, call to clear lines and return how many cleared
    public int clearFullLines() {
        List<Integer> fullRows = new ArrayList<>();
        for (int y = 0; y < HEIGHT; y++) {
            boolean full = true;
            for (int x = 0; x < WIDTH; x++) {
                if (!grid[y][x]) {
                    full = false;
                    break;
                }
            }
            if (full)
                fullRows.add(y);
        }
        if (fullRows.isEmpty())
            return 0;

        for (int row : fullRows) {
            // move everything above down by 1 from row-1 -> 0
            for (int y = row; y > 0; y--) {
                System.arraycopy(grid[y - 1], 0, grid[y], 0, WIDTH);
            }
            // clear top row
            for (int x = 0; x < WIDTH; x++)
                grid[0][x] = false;
        }
        return fullRows.size();
    }

    public boolean isInside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    public boolean[][] getGridCopy() {
        boolean[][] copy = new boolean[HEIGHT][WIDTH];
        for (int y = 0; y < HEIGHT; y++)
            System.arraycopy(grid[y], 0, copy[y], 0, WIDTH);
        return copy;
    }

    // convenience: check if any block in top rows -> game over detection
    public boolean isGameOver() {
        for (int x = 0; x < WIDTH; x++)
            if (grid[0][x])
                return true;
        return false;
    }

    // Clear entire board (used on restart)
    public void clearAll() {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                grid[y][x] = false;
            }
        }
    }

    public boolean getCell(int x, int y) {
        return grid[y][x]; // retorna true se ocupado
    }

}
