package com.tetris.persistence.jdbc.dao;

import com.tetris.domain.model.Settings;
import com.tetris.persistence.jdbc.ConnectionFactory;

import java.sql.*;

public class SettingsDAO {

    public Settings getSettings() {
        String sql = "SELECT TOP 1 * FROM settings";

        try (Connection conn = ConnectionFactory.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                Settings s = new Settings();
                s.setId(rs.getInt("id"));
                s.setMusicVolume(rs.getDouble("music_volume"));
                s.setSfxVolume(rs.getDouble("sfx_volume"));
                s.setDarkMode(rs.getBoolean("dark_mode"));
                return s;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public void saveOrUpdate(Settings s) {
        String sqlCheck = "SELECT COUNT(*) FROM settings";
        String sqlInsert = "INSERT INTO settings (music_volume, sfx_volume, dark_mode) VALUES (?, ?, ?)";
        String sqlUpdate = "UPDATE settings SET music_volume = ?, sfx_volume = ?, dark_mode = ? WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection()) {

            Statement checkStmt = conn.createStatement();
            ResultSet rs = checkStmt.executeQuery(sqlCheck);
            rs.next();
            int count = rs.getInt(1);

            if (count == 0) {
                try (PreparedStatement stmt = conn.prepareStatement(sqlInsert)) {
                    stmt.setDouble(1, s.getMusicVolume());
                    stmt.setDouble(2, s.getSfxVolume());
                    stmt.setBoolean(3, s.isDarkMode());
                    stmt.executeUpdate();
                }
            } else {
                try (PreparedStatement stmt = conn.prepareStatement(sqlUpdate)) {
                    stmt.setDouble(1, s.getMusicVolume());
                    stmt.setDouble(2, s.getSfxVolume());
                    stmt.setBoolean(3, s.isDarkMode());
                    stmt.setInt(4, s.getId());
                    stmt.executeUpdate();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
