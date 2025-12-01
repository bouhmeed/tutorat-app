// src/main/java/com/tutorat/services/EnseignantService.java
package com.tutorat.services;

import com.tutorat.database.DatabaseConnection;
import com.tutorat.models.DemandeTutorat;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnseignantService {

    public List<DemandeTutorat> getDemandesPourEnseignant(int enseignantId) {
        List<DemandeTutorat> demandes = new ArrayList<>();
        String sql = "SELECT d.*, m.nom as matiere_nom, u.nom as etudiant_nom, u.prenom as etudiant_prenom " +
                "FROM SYSTEM.demandes_tutorat d " +
                "JOIN SYSTEM.matieres m ON d.matiere_id = m.id " +
                "JOIN SYSTEM.utilisateurs u ON d.etudiant_id = u.id " +
                "WHERE d.statut = 'EN_ATTENTE' " +
                "ORDER BY d.date_demande DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                DemandeTutorat demande = new DemandeTutorat();
                demande.setId(rs.getInt("id"));
                demande.setEtudiantId(rs.getInt("etudiant_id"));
                demande.setMatiereId(rs.getInt("matiere_id"));
                demande.setSujet(rs.getString("sujet"));
                demande.setDescription(rs.getString("description"));
                demande.setStatut(rs.getString("statut"));
                demande.setDateDemande(rs.getDate("date_demande"));
                demande.setMatiereNom(rs.getString("matiere_nom") + " - " +
                        rs.getString("etudiant_prenom") + " " + rs.getString("etudiant_nom"));
                demandes.add(demande);
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération demandes enseignant: " + e.getMessage());
            e.printStackTrace();
        }
        return demandes;
    }

    public boolean validerDemande(int demandeId, int enseignantId) {
        String sql = "UPDATE SYSTEM.demandes_tutorat SET statut = 'VALIDEE' WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, demandeId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erreur validation demande: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean rejeterDemande(int demandeId) {
        String sql = "UPDATE SYSTEM.demandes_tutorat SET statut = 'REJETEE' WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, demandeId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erreur rejet demande: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    // Dans EnseignantService.java - Ajoutez cette méthode
    public List<Object[]> getDemandesValideesPourPlanification() {
        List<Object[]> demandes = new ArrayList<>();
        String sql = "SELECT d.id, d.sujet, d.description, u.nom as etudiant_nom, u.prenom as etudiant_prenom, " +
                "m.nom as matiere_nom, u.id as etudiant_id " +
                "FROM SYSTEM.demandes_tutorat d " +
                "JOIN SYSTEM.utilisateurs u ON d.etudiant_id = u.id " +
                "JOIN SYSTEM.matieres m ON d.matiere_id = m.id " +
                "WHERE d.statut = 'VALIDEE' " +
                "AND NOT EXISTS (SELECT 1 FROM SYSTEM.seances_tutorat s WHERE s.demande_id = d.id) " +
                "ORDER BY d.date_demande DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Object[] demande = new Object[7];
                demande[0] = rs.getInt("id");
                demande[1] = rs.getString("sujet");
                demande[2] = rs.getString("description");
                demande[3] = rs.getString("etudiant_nom");
                demande[4] = rs.getString("etudiant_prenom");
                demande[5] = rs.getString("matiere_nom");
                demande[6] = rs.getInt("etudiant_id");
                demandes.add(demande);
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération demandes validées: " + e.getMessage());
            e.printStackTrace();
        }
        return demandes;
    }
}