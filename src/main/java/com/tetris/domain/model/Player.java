package com.tetris.domain.model;

import java.time.LocalDateTime;

public class Player {
    private Integer id;
    private String name;
    private LocalDateTime createdAt;

    public Player() { this.createdAt = LocalDateTime.now(); }

    public Player(String name) {
        this.name = name;
        this.createdAt = LocalDateTime.now();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Player{" + "id=" + id + ", name='" + name + '\'' + ", createdAt=" + createdAt + '}';
    }
}
