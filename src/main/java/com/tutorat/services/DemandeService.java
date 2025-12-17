// src/main/java/com/tutorat/services/DemandeService.java
package com.tutorat.services;

import com.tutorat.database.DatabaseConnection;
import com.tutorat.models.DemandeTutorat;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DemandeService {

    // Modifier la méthode creerDemande pour inclure l'enseignant préféré
    public boolean creerDemande(DemandeTutorat demande) {
        String sql = "INSERT INTO SYSTEM.demandes_tutorat " +
                "(id, etudiant_id, matiere_id, sujet, description, statut, enseignant_prefere_id) " +
                "VALUES (SYSTEM.seq_demandes.NEXTVAL, ?, ?, ?, ?, 'EN_ATTENTE', ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, demande.getEtudiantId());
            stmt.setInt(2, demande.getMatiereId());
            stmt.setString(3, demande.getSujet());
            stmt.setString(4, demande.getDescription());

            // Gérer l'enseignant préféré (peut être null)
            if (demande.getEnseignantPrefereId() != null && demande.getEnseignantPrefereId() > 0) {
                stmt.setInt(5, demande.getEnseignantPrefereId());
            } else {
                stmt.setNull(5, Types.INTEGER);
            }

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erreur création demande: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public List<DemandeTutorat> getDemandesParEtudiant(int etudiantId) {
        List<DemandeTutorat> demandes = new ArrayList<>();
        String sql = "SELECT d.*, m.nom as matiere_nom FROM SYSTEM.demandes_tutorat d " +
                "JOIN SYSTEM.matieres m ON d.matiere_id = m.id " +
                "WHERE d.etudiant_id = ? ORDER BY d.date_demande DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, etudiantId);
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
                demande.setMatiereNom(rs.getString("matiere_nom"));
                demandes.add(demande);
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération demandes: " + e.getMessage());
            e.printStackTrace();
        }
        return demandes;
    }
}