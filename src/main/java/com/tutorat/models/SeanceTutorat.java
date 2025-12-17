// src/main/java/com/tutorat/models/SeanceTutorat.java
package com.tutorat.models;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;

public class SeanceTutorat {
    private int id;
    private int demandeId;
    private int enseignantId;
    private int salleId;
    private LocalDateTime dateHeureDebut;
    private LocalDateTime dateHeureFin;
    private String statut; // PLANIFIEE, EN_COURS, TERMINEE, ANNULEE
    private String notes;
    private String salleNom;
    private String enseignantNom;
    private String etudiantNom;
    private String matiereNom;

    // Constructeurs
    public SeanceTutorat() {}

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getDemandeId() { return demandeId; }
    public void setDemandeId(int demandeId) { this.demandeId = demandeId; }

    public int getEnseignantId() { return enseignantId; }
    public void setEnseignantId(int enseignantId) { this.enseignantId = enseignantId; }

    public int getSalleId() { return salleId; }
    public void setSalleId(int salleId) { this.salleId = salleId; }

    public LocalDateTime getDateHeureDebut() { return dateHeureDebut; }
    public void setDateHeureDebut(LocalDateTime dateHeureDebut) { this.dateHeureDebut = dateHeureDebut; }

    public LocalDateTime getDateHeureFin() { return dateHeureFin; }
    public void setDateHeureFin(LocalDateTime dateHeureFin) { this.dateHeureFin = dateHeureFin; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    // Getters pour affichage
    public String getSalleNom() { return salleNom; }
    public void setSalleNom(String salleNom) { this.salleNom = salleNom; }

    public String getEnseignantNom() { return enseignantNom; }
    public void setEnseignantNom(String enseignantNom) { this.enseignantNom = enseignantNom; }

    public String getEtudiantNom() { return etudiantNom; }
    public void setEtudiantNom(String etudiantNom) { this.etudiantNom = etudiantNom; }

    public String getMatiereNom() { return matiereNom; }
    public void setMatiereNom(String matiereNom) { this.matiereNom = matiereNom; }

    // Méthodes utilitaires
    public LocalDate getDate() {
        return dateHeureDebut != null ? dateHeureDebut.toLocalDate() : null;
    }

    public LocalTime getHeureDebut() {
        return dateHeureDebut != null ? dateHeureDebut.toLocalTime() : null;
    }

    public LocalTime getHeureFin() {
        return dateHeureFin != null ? dateHeureFin.toLocalTime() : null;
    }

    public String getDuree() {
        if (dateHeureDebut != null && dateHeureFin != null) {
            long minutes = java.time.Duration.between(dateHeureDebut, dateHeureFin).toMinutes();
            return minutes + " minutes";
        }
        return "Non définie";
    }

}