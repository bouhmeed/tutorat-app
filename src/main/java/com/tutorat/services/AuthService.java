// src/main/java/com/tutorat/services/AuthService.java
package com.tutorat.services;

import com.tutorat.database.DatabaseConnection;
import com.tutorat.models.Utilisateur;
import java.sql.*;

public class AuthService {

    public Utilisateur authentifier(String email, String motDePasse) {
        // AJOUTEZ "SYSTEM." devant UTILISATEURS
        String sql = "SELECT * FROM SYSTEM.UTILISATEURS WHERE email = ? AND mot_de_passe = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, motDePasse);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Utilisateur(
                        rs.getInt("id"),
                        rs.getString("email"),
                        rs.getString("mot_de_passe"),
                        rs.getString("role"),
                        rs.getString("nom"),
                        rs.getString("prenom")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    // Dans AuthService.java - Ajoutez cette méthode
    // Dans src/main/java/com/tutorat/services/AuthService.java
    public boolean inscrireUtilisateur(Utilisateur utilisateur) {
        String sql = "INSERT INTO SYSTEM.UTILISATEURS (id, email, mot_de_passe, role, nom, prenom, telephone) " +
                "VALUES (SYSTEM.seq_utilisateurs.NEXTVAL, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, utilisateur.getEmail());
            stmt.setString(2, utilisateur.getMotDePasse());
            stmt.setString(3, utilisateur.getRole());
            stmt.setString(4, utilisateur.getNom());
            stmt.setString(5, utilisateur.getPrenom());
            stmt.setString(6, utilisateur.getTelephone());

            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("Erreur lors de l'inscription: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

}