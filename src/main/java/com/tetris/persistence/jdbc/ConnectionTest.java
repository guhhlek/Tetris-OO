package com.tetris.persistence.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;

public class ConnectionTest {
    public static void main(String[] args) {
        String url = "jdbc:sqlserver://localhost\\SQLEXPRESS;"
                + "databaseName=GameDB;"
                + "user=sa;"
                + "password=senha123;"
                + "encrypt=true;"
                + "trustServerCertificate=true;";

        try (Connection conn = DriverManager.getConnection(url)) {
            System.out.println("✅ Conexão bem-sucedida com o SQL Server!");
        } catch (Exception e) {
            System.out.println("❌ Falha na conexão:");
            e.printStackTrace();
        }
    }
}
