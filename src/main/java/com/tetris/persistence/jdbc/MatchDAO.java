package com.tetris.persistence.jdbc;

import com.tetris.domain.model.Match;
import com.tetris.domain.model.Player;

import java.sql.*;

public class MatchDAO {
    private final DbConnection db;

    public MatchDAO(DbConnection db) {
        this.db = db;
    }

    public Match insertMatch(Match match) throws SQLException {
        String sql = "INSERT INTO matches(player_id, started_at, ended_at, score, level, lines_cleared) VALUES(?,?,?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement st = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            Integer playerId = match.getPlayer() != null ? match.getPlayer().getId() : null;
            if (playerId == null) throw new SQLException("Match must have a persisted player (player.id)");

            st.setInt(1, playerId);
            st.setTimestamp(2, Timestamp.valueOf(match.getStartedAt()));
            st.setTimestamp(3, match.getEndedAt() != null ? Timestamp.valueOf(match.getEndedAt()) : null);
            st.setLong(4, match.getScore());
            st.setInt(5, match.getLevel());
            st.setInt(6, match.getLinesCleared());
            st.executeUpdate();
            try (ResultSet rs = st.getGeneratedKeys()) {
                if (rs.next()) {
                    match.setId(rs.getInt(1));
                }
            }
        }
        // Insert moves if any
        if (!match.getMoves().isEmpty()) {
            insertMoves(match);
        }
        return match;
    }

    private void insertMoves(Match match) throws SQLException {
        String sql = "INSERT INTO match_moves(match_id, move_index, action_time_ms, action_type, payload) VALUES(?,?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement st = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            int idx = 0;
            for (Match.MatchMove m : match.getMoves()) {
                st.setInt(1, match.getId());
                st.setInt(2, m.getIndex());
                st.setLong(3, m.getTimeMs());
                st.setString(4, m.getAction());
                st.setString(5, m.getPayload());
                st.addBatch();
                if (++idx % 1000 == 0) st.executeBatch();
            }
            st.executeBatch();
            conn.commit();
        }
    }
}
