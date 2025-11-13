package com.tetris.domain.model;

/**
 * Eventos simples usados em replays/historico.
 */
public enum GameEvent {
    SPAWN,
    MOVE_LEFT,
    MOVE_RIGHT,
    ROTATE,
    SOFT_DROP,
    HARD_DROP,
    LINE_CLEAR,
    GAME_OVER,
    PAUSE,
    RESUME,
    RESTART
}
