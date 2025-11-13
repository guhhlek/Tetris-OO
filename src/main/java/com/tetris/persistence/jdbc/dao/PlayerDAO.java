package com.tetris.persistence.jdbc.dao;

import com.tetris.config.DatabaseConfig;
import com.tetris.domain.model.Player;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlayerDAO {

    public Player insert(Player player) throws SQLException {
        String sql = "INSERT INTO dbo.player (name, best_score) VALUES (?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, player.getName());
            stmt.setInt(2, player.getBest_score());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    player.setId(rs.getInt(1));
                }
            }
        }
        return player;
    }

    public Player findById(int id) throws SQLException {
        String sql = "SELECT * FROM dbo.player WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Player(rs.getInt("id"), rs.getString("name"), rs.getInt("best_score"));
                }
            }
        }
        return null;
    }

    public Player findByName(String name) throws SQLException {
        String sql = "SELECT * FROM dbo.player WHERE name = ?";
        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Player(rs.getInt("id"), rs.getString("name"), rs.getInt("best_score"));
                }
            }
        }
        return null;
    }

    public List<Player> findAll() throws SQLException {
        List<Player> players = new ArrayList<>();
        String sql = "SELECT * FROM dbo.player";
        try (Connection conn = DatabaseConfig.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                players.add(new Player(rs.getInt("id"), rs.getString("name"), rs.getInt("best_score")));
            }
        }
        return players;
    }

    public void updateBestScore(int playerId, int newScore) throws SQLException {
        String sql = "UPDATE dbo.player SET best_score = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, newScore);
            stmt.setInt(2, playerId);
            stmt.executeUpdate();
        }
    }
}
