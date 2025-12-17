// src/main/java/com/tutorat/services/EnseignantService.java
package com.tutorat.services;

import com.tutorat.database.DatabaseConnection;
import com.tutorat.models.DemandeTutorat;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.tutorat.models.Utilisateur;
// Add this import line after the others
import com.tutorat.models.SeanceTutorat;
public class EnseignantService {


    public List<Utilisateur> getAllEnseignants() {
        List<Utilisateur> enseignants = new ArrayList<>();
        String sql = "SELECT id, email, nom, prenom, telephone FROM SYSTEM.utilisateurs " +
                "WHERE role = 'ENSEIGNANT' ORDER BY nom, prenom";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Utilisateur enseignant = new Utilisateur();
                enseignant.setId(rs.getInt("id"));
                enseignant.setNom(rs.getString("nom"));
                enseignant.setPrenom(rs.getString("prenom"));
                enseignant.setEmail(rs.getString("email"));
                enseignant.setTelephone(rs.getString("telephone"));
                enseignants.add(enseignant);
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération enseignants: " + e.getMessage());
            e.printStackTrace();
        }
        return enseignants;
    }

    public List<Utilisateur> getEnseignantsParMatiere(int matiereId) {
        List<Utilisateur> enseignants = new ArrayList<>();
        String sql = "SELECT u.id, u.nom, u.prenom, u.email " +
                "FROM SYSTEM.utilisateurs u " +
                "JOIN SYSTEM.enseignant_matiere em ON u.id = em.enseignant_id " +
                "WHERE u.role = 'ENSEIGNANT' AND em.matiere_id = ? " +
                "ORDER BY u.nom, u.prenom";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, matiereId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Utilisateur enseignant = new Utilisateur();
                enseignant.setId(rs.getInt("id"));
                enseignant.setNom(rs.getString("nom"));
                enseignant.setPrenom(rs.getString("prenom"));
                enseignant.setEmail(rs.getString("email"));
                enseignants.add(enseignant);
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération enseignants par matière: " + e.getMessage());
            e.printStackTrace();
        }
        return enseignants;
    }


    public List<DemandeTutorat> getDemandesPourEnseignant(int enseignantId) {
        List<DemandeTutorat> demandes = new ArrayList<>();
        String sql = "SELECT d.*, m.nom as matiere_nom, " +
                "u_etudiant.nom as etudiant_nom, u_etudiant.prenom as etudiant_prenom, " +
                "u_enseignant.prenom as enseignant_pref_prenom, u_enseignant.nom as enseignant_pref_nom, " +
                "u_validateur.prenom as validateur_prenom, u_validateur.nom as validateur_nom " +
                "FROM SYSTEM.demandes_tutorat d " +
                "JOIN SYSTEM.matieres m ON d.matiere_id = m.id " +
                "JOIN SYSTEM.utilisateurs u_etudiant ON d.etudiant_id = u_etudiant.id " +
                "LEFT JOIN SYSTEM.utilisateurs u_enseignant ON d.enseignant_prefere_id = u_enseignant.id " +
                "LEFT JOIN SYSTEM.utilisateurs u_validateur ON d.enseignant_validateur_id = u_validateur.id " +
                "WHERE d.statut = 'EN_ATTENTE' " +
                "AND (d.enseignant_prefere_id = ? OR d.enseignant_prefere_id IS NULL) " +
                "ORDER BY d.date_demande DESC, d.enseignant_prefere_id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, enseignantId);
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


                String validateurPrenom = rs.getString("validateur_prenom");
                String validateurNom = rs.getString("validateur_nom");
                if (validateurPrenom != null && validateurNom != null) {
                    demande.setEnseignantValidateurNom(validateurPrenom + " " + validateurNom);
                    demande.setEnseignantValidateurId(rs.getInt("enseignant_validateur_id"));
                }

                // Récupérer les noms
                String etudiantNom = rs.getString("etudiant_prenom") + " " + rs.getString("etudiant_nom");
                String matiereNom = rs.getString("matiere_nom");

                // Récupérer l'enseignant préféré s'il existe
                String enseignantPrefNom = rs.getString("enseignant_pref_nom");
                String enseignantPrefPrenom = rs.getString("enseignant_pref_prenom");

                // Formater l'affichage
                StringBuilder displayText = new StringBuilder();
                displayText.append(matiereNom).append(" - ").append(etudiantNom);

                if (enseignantPrefNom != null && enseignantPrefPrenom != null) {
                    displayText.append(" (Préfère: ").append(enseignantPrefPrenom).append(" ").append(enseignantPrefNom).append(")");
                    // Stocker l'ID de l'enseignant préféré
                    demande.setEnseignantPrefereId(enseignantId);
                    demande.setEnseignantPrefereNom(enseignantPrefPrenom + " " + enseignantPrefNom);
                } else {
                    displayText.append(" (Pas de préférence)");
                }

                demande.setMatiereNom(displayText.toString());
                demandes.add(demande);
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération demandes enseignant: " + e.getMessage());
            e.printStackTrace();
        }

        return demandes;
    }


    public List<DemandeTutorat> getDemandesTraiteesParEnseignant(int enseignantId) {
        List<DemandeTutorat> demandes = new ArrayList<>();
        String sql = "SELECT d.*, m.nom as matiere_nom, " +
                "u_etudiant.nom as etudiant_nom, u_etudiant.prenom as etudiant_prenom, " +
                "u_enseignant.prenom as enseignant_pref_prenom, u_enseignant.nom as enseignant_pref_nom, " +
                "u_validateur.prenom as validateur_prenom, u_validateur.nom as validateur_nom " +
                "FROM SYSTEM.demandes_tutorat d " +
                "JOIN SYSTEM.matieres m ON d.matiere_id = m.id " +
                "JOIN SYSTEM.utilisateurs u_etudiant ON d.etudiant_id = u_etudiant.id " +
                "LEFT JOIN SYSTEM.utilisateurs u_enseignant ON d.enseignant_prefere_id = u_enseignant.id " +
                "LEFT JOIN SYSTEM.utilisateurs u_validateur ON d.enseignant_validateur_id = u_validateur.id " +
                "WHERE d.enseignant_validateur_id = ? " + // Seulement celles traitées par cet enseignant
                "AND d.statut IN ('VALIDEE', 'REJETEE') " + // Statuts terminés
                "ORDER BY d.date_demande DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, enseignantId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                DemandeTutorat demande = mapResultSetToDemande(rs);
                demandes.add(demande);
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération demandes traitées: " + e.getMessage());
            e.printStackTrace();
        }
        return demandes;
    }

    // Méthode helper pour mapper ResultSet à DemandeTutorat
    private DemandeTutorat mapResultSetToDemande(ResultSet rs) throws SQLException {
        DemandeTutorat demande = new DemandeTutorat();
        demande.setId(rs.getInt("id"));
        demande.setEtudiantId(rs.getInt("etudiant_id"));
        demande.setMatiereId(rs.getInt("matiere_id"));
        demande.setSujet(rs.getString("sujet"));
        demande.setDescription(rs.getString("description"));
        demande.setStatut(rs.getString("statut"));
        demande.setDateDemande(rs.getDate("date_demande"));

        // Informations d'affichage
        String etudiantNom = rs.getString("etudiant_prenom") + " " + rs.getString("etudiant_nom");
        String matiereNom = rs.getString("matiere_nom");

        // Enseignant préféré
        String enseignantPrefNom = rs.getString("enseignant_pref_nom");
        String enseignantPrefPrenom = rs.getString("enseignant_pref_prenom");

        // Enseignant validateur
        String validateurNom = rs.getString("validateur_nom");
        String validateurPrenom = rs.getString("validateur_prenom");

        StringBuilder displayText = new StringBuilder();
        displayText.append(matiereNom).append(" - ").append(etudiantNom);

        if (enseignantPrefNom != null && enseignantPrefPrenom != null) {
            displayText.append(" (Préfère: ").append(enseignantPrefPrenom).append(" ").append(enseignantPrefNom).append(")");
            demande.setEnseignantPrefereNom(enseignantPrefPrenom + " " + enseignantPrefNom);
            demande.setEnseignantPrefereId(rs.getInt("enseignant_prefere_id"));
        }

        if (validateurNom != null && validateurPrenom != null) {
            demande.setEnseignantValidateurNom(validateurPrenom + " " + validateurNom);
            demande.setEnseignantValidateurId(rs.getInt("enseignant_validateur_id"));
        }

        demande.setMatiereNom(displayText.toString());
        return demande;
    }
    // ===== NOUVELLE MÉTHODE: Récupérer les séances d'un étudiant =====
    public List<SeanceTutorat> getSeancesParEtudiant(int etudiantId) {
        List<SeanceTutorat> seances = new ArrayList<>();
        String sql = "SELECT s.*, m.nom as matiere_nom, " +
                "u_enseignant.prenom as enseignant_prenom, u_enseignant.nom as enseignant_nom, " +
                "u_etudiant.prenom as etudiant_prenom, u_etudiant.nom as etudiant_nom, " +
                "sa.nom as salle_nom " +
                "FROM SYSTEM.seances_tutorat s " +
                "JOIN SYSTEM.matieres m ON s.matiere_id = m.id " +
                "JOIN SYSTEM.utilisateurs u_enseignant ON s.enseignant_id = u_enseignant.id " +
                "JOIN SYSTEM.utilisateurs u_etudiant ON s.etudiant_id = u_etudiant.id " +
                "LEFT JOIN SYSTEM.salles sa ON s.salle_id = sa.id " +
                "WHERE s.etudiant_id = ? " +
                "AND s.date_heure_debut >= SYSDATE " +  // Seulement les séances futures
                "ORDER BY s.date_heure_debut";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, etudiantId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                SeanceTutorat seance = mapResultSetToSeance(rs);
                seances.add(seance);
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération séances étudiant: " + e.getMessage());
            e.printStackTrace();
        }
        return seances;
    }
    // ===== MÉTHODE HELPER: Mapper ResultSet à SeanceTutorat =====
    private SeanceTutorat mapResultSetToSeance(ResultSet rs) throws SQLException {
        SeanceTutorat seance = new SeanceTutorat();
        seance.setId(rs.getInt("id"));
        seance.setDemandeId(rs.getInt("demande_id"));
        seance.setEnseignantId(rs.getInt("enseignant_id"));
        seance.setSalleId(rs.getInt("salle_id"));

        // Convertir Timestamp en LocalDateTime
        java.sql.Timestamp debut = rs.getTimestamp("date_heure_debut");
        java.sql.Timestamp fin = rs.getTimestamp("date_heure_fin");
        if (debut != null) seance.setDateHeureDebut(debut.toLocalDateTime());
        if (fin != null) seance.setDateHeureFin(fin.toLocalDateTime());

        seance.setStatut(rs.getString("statut"));
        seance.setNotes(rs.getString("notes"));

        // Définir les noms d'affichage
        seance.setMatiereNom(rs.getString("matiere_nom"));
        seance.setEnseignantNom(rs.getString("enseignant_prenom") + " " + rs.getString("enseignant_nom"));
        seance.setEtudiantNom(rs.getString("etudiant_prenom") + " " + rs.getString("etudiant_nom"));

        String salleNom = rs.getString("salle_nom");
        if (salleNom != null) seance.setSalleNom(salleNom);

        return seance;
    }
    // ===== NOUVELLE MÉTHODE: Récupérer les étudiants d'un enseignant =====
    public List<Utilisateur> getEtudiantsParEnseignant(int enseignantId) {
        List<Utilisateur> etudiants = new ArrayList<>();
        String sql = "SELECT DISTINCT u.* FROM SYSTEM.utilisateurs u " +
                "JOIN SYSTEM.seances_tutorat s ON u.id = s.etudiant_id " +
                "WHERE s.enseignant_id = ? AND u.role = 'ETUDIANT' " +
                "ORDER BY u.nom, u.prenom";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, enseignantId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Utilisateur etudiant = new Utilisateur();
                etudiant.setId(rs.getInt("id"));
                etudiant.setNom(rs.getString("nom"));
                etudiant.setPrenom(rs.getString("prenom"));
                etudiant.setEmail(rs.getString("email"));
                etudiants.add(etudiant);
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération étudiants par enseignant: " + e.getMessage());
            e.printStackTrace();
        }
        return etudiants;
    }


    public List<DemandeTutorat> getToutesDemandesEnAttente() {
        List<DemandeTutorat> demandes = new ArrayList<>();
        String sql = "SELECT d.*, m.nom as matiere_nom, " +
                "u_etudiant.nom as etudiant_nom, u_etudiant.prenom as etudiant_prenom, " +
                "u_enseignant.prenom as enseignant_pref_prenom, u_enseignant.nom as enseignant_pref_nom " +
                "FROM SYSTEM.demandes_tutorat d " +
                "JOIN SYSTEM.matieres m ON d.matiere_id = m.id " +
                "JOIN SYSTEM.utilisateurs u_etudiant ON d.etudiant_id = u_etudiant.id " +
                "LEFT JOIN SYSTEM.utilisateurs u_enseignant ON d.enseignant_prefere_id = u_enseignant.id " +
                "WHERE d.statut = 'EN_ATTENTE' " +
                "ORDER BY " +
                "  CASE WHEN d.enseignant_prefere_id IS NOT NULL THEN 0 ELSE 1 END, " +
                "  d.date_demande DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                DemandeTutorat demande = new DemandeTutorat();
                demande.setId(rs.getInt("id"));
                demande.setEtudiantId(rs.getInt("etudiant_id"));
                demande.setMatiereId(rs.getInt("matiere_id"));
                demande.setSujet(rs.getString("sujet"));
                demande.setDescription(rs.getString("description"));
                demande.setStatut(rs.getString("statut"));
                demande.setDateDemande(rs.getDate("date_demande"));

                // Récupérer les noms
                String etudiantNom = rs.getString("etudiant_prenom") + " " + rs.getString("etudiant_nom");
                String matiereNom = rs.getString("matiere_nom");

                // Récupérer l'enseignant préféré
                String enseignantPrefNom = rs.getString("enseignant_pref_nom");
                String enseignantPrefPrenom = rs.getString("enseignant_pref_prenom");

                StringBuilder displayText = new StringBuilder();
                displayText.append(matiereNom).append(" - ").append(etudiantNom);

                if (enseignantPrefNom != null && enseignantPrefPrenom != null) {
                    displayText.append(" (Préfère: ").append(enseignantPrefPrenom).append(" ").append(enseignantPrefNom).append(")");
                    demande.setEnseignantPrefereNom(enseignantPrefPrenom + " " + enseignantPrefNom);
                    demande.setEnseignantPrefereId(rs.getInt("enseignant_prefere_id"));
                }

                demande.setMatiereNom(displayText.toString());
                demandes.add(demande);
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération toutes demandes: " + e.getMessage());
            e.printStackTrace();
        }
        return demandes;
    }

    public boolean validerDemande(int demandeId, int enseignantId) {
        String sql = "UPDATE SYSTEM.demandes_tutorat SET statut = 'VALIDEE', " +
                "enseignant_validateur_id = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, enseignantId); // Enregistrer qui a validé
            stmt.setInt(2, demandeId);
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
        String sql = "SELECT d.id, d.sujet, d.description, u.nom as etudiant_nom, " +
                "u.prenom as etudiant_prenom, m.nom as matiere_nom, " +
                "u.id as etudiant_id, d.enseignant_validateur_id " +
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
                Object[] demande = new Object[8]; // Augmenté à 8
                demande[0] = rs.getInt("id");
                demande[1] = rs.getString("sujet");
                demande[2] = rs.getString("description");
                demande[3] = rs.getString("etudiant_nom");
                demande[4] = rs.getString("etudiant_prenom");
                demande[5] = rs.getString("matiere_nom");
                demande[6] = rs.getInt("etudiant_id");
                demande[7] = rs.getInt("enseignant_validateur_id"); // Nouveau
                demandes.add(demande);
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération demandes validées: " + e.getMessage());
            e.printStackTrace();
        }
        return demandes;
    }
    public List<Object[]> getDemandesValideesParEnseignant(int enseignantId) {
        List<Object[]> demandes = new ArrayList<>();
        String sql = "SELECT d.id, d.sujet, d.description, u.nom as etudiant_nom, " +
                "u.prenom as etudiant_prenom, m.nom as matiere_nom, " +
                "u.id as etudiant_id, d.enseignant_validateur_id " +
                "FROM SYSTEM.demandes_tutorat d " +
                "JOIN SYSTEM.utilisateurs u ON d.etudiant_id = u.id " +
                "JOIN SYSTEM.matieres m ON d.matiere_id = m.id " +
                "WHERE d.statut = 'VALIDEE' " +
                "AND d.enseignant_validateur_id = ? " + // Filtrer par validateur
                "AND NOT EXISTS (SELECT 1 FROM SYSTEM.seances_tutorat s WHERE s.demande_id = d.id) " +
                "ORDER BY d.date_demande DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, enseignantId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Object[] demande = new Object[8];
                demande[0] = rs.getInt("id");
                demande[1] = rs.getString("sujet");
                demande[2] = rs.getString("description");
                demande[3] = rs.getString("etudiant_nom");
                demande[4] = rs.getString("etudiant_prenom");
                demande[5] = rs.getString("matiere_nom");
                demande[6] = rs.getInt("etudiant_id");
                demande[7] = rs.getInt("enseignant_validateur_id");
                demandes.add(demande);
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération demandes validées par enseignant: " + e.getMessage());
            e.printStackTrace();
        }
        return demandes;
    }

}