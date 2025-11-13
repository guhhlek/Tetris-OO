package com.tetris.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Match {
    private Integer id;
    private Player player;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private long score;
    private int level;
    private int linesCleared;
    private List<MatchMove> moves = new ArrayList<>();

    public Match() {
        this.startedAt = LocalDateTime.now();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getEndedAt() { return endedAt; }
    public void setEndedAt(LocalDateTime endedAt) { this.endedAt = endedAt; }

    public long getScore() { return score; }
    public void setScore(long score) { this.score = score; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    public int getLinesCleared() { return linesCleared; }
    public void setLinesCleared(int linesCleared) { this.linesCleared = linesCleared; }

    public List<MatchMove> getMoves() { return moves; }
    public void addMove(MatchMove m) { moves.add(m); }

    // Inner class for simplicity; you can move to its own file
    public static class MatchMove {
        private int index;
        private long timeMs;
        private String action;
        private String payload; // JSON or plain text

        public MatchMove() {}
        public MatchMove(int index, long timeMs, String action, String payload) {
            this.index = index; this.timeMs = timeMs; this.action = action; this.payload = payload;
        }

        public int getIndex() { return index; }
        public void setIndex(int index) { this.index = index; }

        public long getTimeMs() { return timeMs; }
        public void setTimeMs(long timeMs) { this.timeMs = timeMs; }

        public String getAction() { return action; }
        public void setAction(String action) { this.action = action; }

        public String getPayload() { return payload; }
        public void setPayload(String payload) { this.payload = payload; }
    }
}
