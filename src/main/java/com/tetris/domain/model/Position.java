package com.tetris.domain.model;

/**
 * Posicao simples imutavel com metodos utilitarios.
 */
public record Position(int x, int y) {

    public Position translate(int dx, int dy) {
        return new Position(x + dx, y + dy);
    }

    public Position down() {
        return translate(0, 1);
    }

    public Position left() {
        return translate(-1, 0);
    }

    public Position right() {
        return translate(1, 0);
    }
}
