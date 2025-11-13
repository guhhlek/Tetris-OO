package com.tetris.domain.model;

public class ScoreSystem {
    // scoring similar to classic Tetris (single, double, triple, tetris)
    public int linesClearedToScore(int lines, int level) {
        int base;
        return switch (lines) {
            case 1 -> 40 * (level + 1);
            case 2 -> 100 * (level + 1);
            case 3 -> 300 * (level + 1);
            case 4 -> 1200 * (level + 1);
            default -> 0;
        };
    }
}
