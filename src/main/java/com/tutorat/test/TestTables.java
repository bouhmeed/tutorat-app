// src/main/java/com/tutorat/test/TestTables.java
package com.tutorat.test;

import com.tutorat.database.DatabaseConnection;
import java.sql.*;

public class TestTables {
    public static void main(String[] args) {
        try {
            Connection conn = DatabaseConnection.getConnection();

            // Test 1: Vérifier toutes les tables
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet tables = meta.getTables(null, "TUTORAT_APP", null, new String[]{"TABLE"});

            System.out.println("Tables dans le schéma TUTORAT_APP:");
            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                System.out.println(" - " + tableName);
            }

            // Test 2: Essayer de lire depuis UTILISATEURS
            try {
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM UTILISATEURS");
                if (rs.next()) {
                    System.out.println("✅ UTILISATEURS: " + rs.getInt(1) + " enregistrements");
                }
            } catch (SQLException e) {
                System.out.println("❌ Erreur avec UTILISATEURS: " + e.getMessage());
            }

            // Test 3: Essayer avec le nom en minuscules entre guillemets
            try {
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM \"utilisateurs\"");
                if (rs.next()) {
                    System.out.println("✅ \"utilisateurs\": " + rs.getInt(1) + " enregistrements");
                }
            } catch (SQLException e) {
                System.out.println("❌ Erreur avec \"utilisateurs\": " + e.getMessage());
            }

            DatabaseConnection.closeConnection();
        } catch (Exception e) {
            System.out.println("❌ Erreur de connexion: " + e.getMessage());
        }
    }
}