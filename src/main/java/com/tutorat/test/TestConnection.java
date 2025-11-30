// src/main/java/com/tutorat/test/TestConnection.java
package com.tutorat.test;

import com.tutorat.database.DatabaseConnection;
import java.sql.Connection;

public class TestConnection {
    public static void main(String[] args) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            System.out.println("✅ Connexion à Oracle réussie!");
            DatabaseConnection.closeConnection();
        } catch (Exception e) {
            System.out.println("❌ Erreur: " + e.getMessage());
        }
    }
}