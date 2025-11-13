package com.tetris.domain.model;

import java.time.LocalDateTime;

public class Match {
    private int id;
    private int playerId;
    private int score;
    private LocalDateTime timestamp;

    public Match() {
    }

    public Match(int id, int playerId, int score, LocalDateTime timestamp) {
        this.id = id;
        this.playerId = playerId;
        this.score = score;
        this.timestamp = timestamp;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int playerId) {
        this.playerId = playerId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
