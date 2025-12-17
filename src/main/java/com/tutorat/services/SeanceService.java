// src/main/java/com/tutorat/services/SeanceService.java
package com.tutorat.services;

import com.tutorat.database.DatabaseConnection;
import com.tutorat.models.SeanceTutorat;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SeanceService {

    public boolean creerSeance(SeanceTutorat seance) {
        String sql = "INSERT INTO SYSTEM.seances_tutorat (id, demande_id, enseignant_id, salle_id, " +
                "date_heure_debut, date_heure_fin, statut, notes) " +
                "VALUES (SYSTEM.seq_seances_tutorat.NEXTVAL, ?, ?, ?, ?, ?, 'PLANIFIEE', ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, seance.getDemandeId());
            stmt.setInt(2, seance.getEnseignantId());
            if (seance.getSalleId() > 0) {
                stmt.setInt(3, seance.getSalleId());
            } else {
                stmt.setNull(3, Types.INTEGER);
            }

            // Conversion LocalDateTime en Timestamp
            stmt.setTimestamp(4, Timestamp.valueOf(seance.getDateHeureDebut()));
            stmt.setTimestamp(5, Timestamp.valueOf(seance.getDateHeureFin()));
            stmt.setString(6, seance.getNotes() != null ? seance.getNotes() : "");

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erreur création séance: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Dans SeanceService.java, ajoute cette méthode:
    public List<SeanceTutorat> getSeancesParEnseignant(int enseignantId) {
        List<SeanceTutorat> seances = new ArrayList<>();
        String sql = "SELECT * FROM SYSTEM.vue_seances_completes " +
                "WHERE enseignant_id = ? " +
                "ORDER BY date_heure_debut DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, enseignantId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                seances.add(mapResultSetToSeance(rs));
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération séances enseignant: " + e.getMessage());
            e.printStackTrace();
        }
        return seances;
    }
    public boolean modifierDateSeance(int seanceId, LocalDateTime nouvelleDateHeureDebut,
                                      LocalDateTime nouvelleDateHeureFin) {
        String sql = "UPDATE SYSTEM.seances_tutorat " +
                "SET date_heure_debut = ?, date_heure_fin = ? " +
                "WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(nouvelleDateHeureDebut));
            stmt.setTimestamp(2, Timestamp.valueOf(nouvelleDateHeureFin));
            stmt.setInt(3, seanceId);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erreur modification date séance: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    public List<SeanceTutorat> getToutesSeances() {
        List<SeanceTutorat> seances = new ArrayList<>();

        String sql = "SELECT id, demande_id, enseignant_id, salle_id, " +
                "date_heure_debut, date_heure_fin, statut, notes " +
                "FROM SYSTEM.seances_tutorat " +
                "ORDER BY date_heure_debut DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                SeanceTutorat seance = new SeanceTutorat();

                // Champs de base
                seance.setId(rs.getInt("id"));
                seance.setDemandeId(rs.getInt("demande_id"));
                seance.setEnseignantId(rs.getInt("enseignant_id"));
                seance.setSalleId(rs.getInt("salle_id"));

                // Dates
                Timestamp tsDebut = rs.getTimestamp("date_heure_debut");
                Timestamp tsFin = rs.getTimestamp("date_heure_fin");

                if (tsDebut != null) {
                    seance.setDateHeureDebut(tsDebut.toLocalDateTime());
                }

                if (tsFin != null) {
                    seance.setDateHeureFin(tsFin.toLocalDateTime());
                }

                seance.setStatut(rs.getString("statut"));
                seance.setNotes(rs.getString("notes"));

                // IMPORTANT: Définir les champs d'affichage même avec des valeurs par défaut
                seance.setEtudiantNom("Étudiant (demande #" + seance.getDemandeId() + ")");
                seance.setEnseignantNom("Enseignant #" + seance.getEnseignantId());
                seance.setMatiereNom("Matière");
                seance.setSalleNom("Salle #" + seance.getSalleId());

                seances.add(seance);
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération séances: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("getToutesSeances() a retourné " + seances.size() + " séances");
        return seances;
    }
    public List<SeanceTutorat> getSeancesParEtudiant(int etudiantId) {
        List<SeanceTutorat> seances = new ArrayList<>();
        String sql = "SELECT * FROM SYSTEM.vue_seances_completes " +
                "WHERE etudiant_id = ? " +
                "ORDER BY date_heure_debut DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, etudiantId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                seances.add(mapResultSetToSeance(rs));
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération séances étudiant: " + e.getMessage());
            e.printStackTrace();
        }
        return seances;
    }

    public List<SeanceTutorat> getSeancesProchaines() {
        List<SeanceTutorat> seances = new ArrayList<>();
        String sql = "SELECT * FROM SYSTEM.vue_seances_completes " +
                "WHERE date_heure_debut > SYSTIMESTAMP " +
                "AND statut = 'PLANIFIEE' " +
                "ORDER BY date_heure_debut ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                seances.add(mapResultSetToSeance(rs));
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération séances prochaines: " + e.getMessage());
            e.printStackTrace();
        }
        return seances;
    }

    public boolean modifierStatutSeance(int seanceId, String nouveauStatut) {
        String sql = "UPDATE SYSTEM.seances_tutorat SET statut = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nouveauStatut);
            stmt.setInt(2, seanceId);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erreur modification statut séance: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean annulerSeance(int seanceId, String raison) {
        String sql = "UPDATE SYSTEM.seances_tutorat SET statut = 'ANNULEE', notes = CONCAT(COALESCE(notes, ''), ?) WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String noteAnnulation = "\n\n--- ANNULATION ---\nRaison: " + raison +
                    "\nDate: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            stmt.setString(1, noteAnnulation);
            stmt.setInt(2, seanceId);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erreur annulation séance: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public List<Object[]> getDisponibilitesSalles(LocalDateTime debut, LocalDateTime fin) {
        List<Object[]> disponibilites = new ArrayList<>();
        String sql = "SELECT s.id, s.nom, s.capacite, " +
                "CASE WHEN EXISTS (SELECT 1 FROM SYSTEM.seances_tutorat st " +
                "WHERE st.salle_id = s.id " +
                "AND st.statut NOT IN ('ANNULEE') " +
                "AND NOT (st.date_heure_fin <= ? OR st.date_heure_debut >= ?)) " +
                "THEN 'OCCUPEE' ELSE 'DISPONIBLE' END as disponibilite " +
                "FROM SYSTEM.salles s " +
                "WHERE s.est_disponible = 1 " +
                "ORDER BY s.nom";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(debut));
            stmt.setTimestamp(2, Timestamp.valueOf(fin));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Object[] salle = new Object[4];
                salle[0] = rs.getInt("id");
                salle[1] = rs.getString("nom");
                salle[2] = rs.getInt("capacite");
                salle[3] = rs.getString("disponibilite");
                disponibilites.add(salle);
            }

        } catch (SQLException e) {
            System.err.println("Erreur vérification disponibilité salles: " + e.getMessage());
            e.printStackTrace();
        }
        return disponibilites;
    }

    private SeanceTutorat mapResultSetToSeance(ResultSet rs) throws SQLException {
        SeanceTutorat seance = new SeanceTutorat();
        seance.setId(rs.getInt("id"));
        seance.setDemandeId(rs.getInt("demande_id"));
        seance.setEnseignantId(rs.getInt("enseignant_id"));
        seance.setSalleId(rs.getInt("salle_id"));

        // Conversion Timestamp en LocalDateTime
        Timestamp tsDebut = rs.getTimestamp("date_heure_debut");
        Timestamp tsFin = rs.getTimestamp("date_heure_fin");
        if (tsDebut != null) seance.setDateHeureDebut(tsDebut.toLocalDateTime());
        if (tsFin != null) seance.setDateHeureFin(tsFin.toLocalDateTime());

        seance.setStatut(rs.getString("statut"));
        seance.setNotes(rs.getString("notes"));

        // Informations pour affichage
        String enseignantPrenom = rs.getString("enseignant_prenom");
        String enseignantNom = rs.getString("enseignant_nom");
        if (enseignantPrenom != null && enseignantNom != null) {
            seance.setEnseignantNom(enseignantPrenom + " " + enseignantNom);
        }

        String etudiantPrenom = rs.getString("etudiant_prenom");
        String etudiantNom = rs.getString("etudiant_nom");
        if (etudiantPrenom != null && etudiantNom != null) {
            seance.setEtudiantNom(etudiantPrenom + " " + etudiantNom);
        }

        seance.setMatiereNom(rs.getString("matiere_nom"));
        seance.setSalleNom(rs.getString("salle_nom"));

        return seance;
    }
}