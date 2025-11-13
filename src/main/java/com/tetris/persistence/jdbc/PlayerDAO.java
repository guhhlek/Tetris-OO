package com.tetris.persistence.jdbc;

import com.tetris.domain.model.Player;

import java.sql.*;

public class PlayerDAO {
    private final DbConnection db;

    public PlayerDAO(DbConnection db) {
        this.db = db;
    }

    public Player insert(Player p) throws SQLException {
        String sql = "INSERT INTO players(name) VALUES(?)";
        try (Connection conn = db.getConnection();
                PreparedStatement st = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, p.getName());
            st.executeUpdate();
            try (ResultSet rs = st.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
            }
        }
        return p;
    }

    // findById, findAll ...
}
