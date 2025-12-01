package com.tutorat.services;

import com.tutorat.database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalleService {

    public List<Object[]> getToutesSalles() {
        List<Object[]> salles = new ArrayList<>();
        String sql = "SELECT id, nom, capacite, equipements, est_disponible FROM SYSTEM.salles ORDER BY nom";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Object[] salle = new Object[5];
                salle[0] = rs.getInt("id");
                salle[1] = rs.getString("nom");
                salle[2] = rs.getInt("capacite");
                salle[3] = rs.getString("equipements");
                salle[4] = rs.getInt("est_disponible") == 1 ? "Disponible" : "Occupée";
                salles.add(salle);
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération salles: " + e.getMessage());
            e.printStackTrace();
        }
        return salles;
    }

    public boolean ajouterSalle(String nom, int capacite, String equipements) {
        String sql = "INSERT INTO SYSTEM.salles (id, nom, capacite, equipements) " +
                "VALUES (SYSTEM.seq_salles.NEXTVAL, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nom);
            stmt.setInt(2, capacite);
            stmt.setString(3, equipements);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erreur ajout salle: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean modifierSalle(int id, String nom, int capacite, String equipements, boolean disponible) {
        String sql = "UPDATE SYSTEM.salles SET nom = ?, capacite = ?, equipements = ?, est_disponible = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nom);
            stmt.setInt(2, capacite);
            stmt.setString(3, equipements);
            stmt.setInt(4, disponible ? 1 : 0);
            stmt.setInt(5, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erreur modification salle: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean supprimerSalle(int id) {
        String sql = "DELETE FROM SYSTEM.salles WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erreur suppression salle: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}