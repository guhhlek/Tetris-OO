package com.tetris.persistence.jdbc.dao;

import com.tetris.config.DatabaseConfig;
import com.tetris.domain.model.Match;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MatchDAO {

    public Match insert(Match match) throws SQLException {
        String sql = "INSERT INTO dbo.match (player_id, score, timestamp) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, match.getPlayerId());
            stmt.setInt(2, match.getScore());
            stmt.setTimestamp(3, Timestamp.valueOf(match.getTimestamp()));
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    match.setId(rs.getInt(1));
                }
            }
        }
        return match;
    }

    public List<Match> findByPlayerId(int playerId) throws SQLException {
        List<Match> matches = new ArrayList<>();
        String sql = "SELECT * FROM dbo.match WHERE player_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, playerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    matches.add(new Match(
                            rs.getInt("id"),
                            rs.getInt("player_id"),
                            rs.getInt("score"),
                            rs.getTimestamp("timestamp").toLocalDateTime()));
                }
            }
        }
        return matches;
    }
}
