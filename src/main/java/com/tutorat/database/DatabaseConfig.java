// src/main/java/com/tutorat/database/DatabaseConfig.java
package com.tutorat.database;

public class DatabaseConfig {
    public static final String URL = "jdbc:oracle:thin:@localhost:1521:XE";
    public static final String USERNAME = "system";
    public static final String PASSWORD = "ahmed"; // ← le mot de passe que vous avez utilisé lors de l'installation

    static {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}