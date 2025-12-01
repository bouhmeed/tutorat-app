package com.tutorat.services;

import com.tutorat.database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminService {

    public List<Object[]> getStatistiques() {
        List<Object[]> stats = new ArrayList<>();
        String sql = "SELECT " +
                "(SELECT COUNT(*) FROM SYSTEM.utilisateurs WHERE role = 'ETUDIANT') as nb_etudiants, " +
                "(SELECT COUNT(*) FROM SYSTEM.utilisateurs WHERE role = 'ENSEIGNANT') as nb_enseignants, " +
                "(SELECT COUNT(*) FROM SYSTEM.demandes_tutorat WHERE statut = 'EN_ATTENTE') as demandes_attente, " +
                "(SELECT COUNT(*) FROM SYSTEM.demandes_tutorat WHERE statut = 'VALIDEE') as demandes_validees, " +
                "(SELECT COUNT(*) FROM SYSTEM.demandes_tutorat) as total_demandes " +
                "FROM DUAL";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                stats.add(new Object[]{"Étudiants", rs.getInt("nb_etudiants")});
                stats.add(new Object[]{"Enseignants", rs.getInt("nb_enseignants")});
                stats.add(new Object[]{"Demandes en attente", rs.getInt("demandes_attente")});
                stats.add(new Object[]{"Demandes validées", rs.getInt("demandes_validees")});
                stats.add(new Object[]{"Total demandes", rs.getInt("total_demandes")});
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération statistiques: " + e.getMessage());
            e.printStackTrace();
        }
        return stats;
    }

    public List<Object[]> getTousUtilisateurs() {
        List<Object[]> utilisateurs = new ArrayList<>();
        String sql = "SELECT id, email, role, nom, prenom, telephone, date_creation " +
                "FROM SYSTEM.utilisateurs ORDER BY role, nom";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Object[] user = new Object[7];
                user[0] = rs.getInt("id");
                user[1] = rs.getString("email");
                user[2] = rs.getString("role");
                user[3] = rs.getString("nom");
                user[4] = rs.getString("prenom");
                user[5] = rs.getString("telephone");
                user[6] = rs.getDate("date_creation");
                utilisateurs.add(user);
            }

        } catch (SQLException e) {
            System.err.println("Erreur récupération utilisateurs: " + e.getMessage());
            e.printStackTrace();
        }
        return utilisateurs;
    }

    public boolean modifierUtilisateur(int id, String email, String role, String nom, String prenom, String telephone) {
        String sql = "UPDATE SYSTEM.utilisateurs SET email = ?, role = ?, nom = ?, prenom = ?, telephone = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, role);
            stmt.setString(3, nom);
            stmt.setString(4, prenom);
            stmt.setString(5, telephone);
            stmt.setInt(6, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erreur modification utilisateur: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean supprimerUtilisateur(int id) {
        String sql = "DELETE FROM SYSTEM.utilisateurs WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erreur suppression utilisateur: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public int getNombreUtilisateursParRole(String role) {
        String sql = "SELECT COUNT(*) FROM SYSTEM.utilisateurs WHERE role = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, role);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("Erreur comptage utilisateurs: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    public List<Object[]> getStatistiquesAvancees() {
        List<Object[]> stats = new ArrayList<>();
        String sql = "SELECT " +
                "TO_CHAR(date_demande, 'YYYY-MM') as mois, " +
                "COUNT(*) as nb_demandes, " +
                "SUM(CASE WHEN statut = 'VALIDEE' THEN 1 ELSE 0 END) as validees, " +
                "SUM(CASE WHEN statut = 'REJETEE' THEN 1 ELSE 0 END) as rejetees " +
                "FROM SYSTEM.demandes_tutorat " +
                "GROUP BY TO_CHAR(date_demande, 'YYYY-MM') " +
                "ORDER BY mois DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Object[] stat = new Object[4];
                stat[0] = rs.getString("mois");
                stat[1] = rs.getInt("nb_demandes");
                stat[2] = rs.getInt("validees");
                stat[3] = rs.getInt("rejetees");
                stats.add(stat);
            }

        } catch (SQLException e) {
            System.err.println("Erreur statistiques avancées: " + e.getMessage());
            e.printStackTrace();
        }
        return stats;
    }

    public void exporterRapportPDF(String cheminFichier) {
        System.out.println("Export PDF vers: " + cheminFichier);
    }

    public void exporterRapportExcel(String cheminFichier) {
        System.out.println("Export Excel vers: " + cheminFichier);
    }
}