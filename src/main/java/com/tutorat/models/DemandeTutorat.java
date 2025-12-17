// src/main/java/com/tutorat/models/DemandeTutorat.java
package com.tutorat.models;

import java.util.Date;

public class DemandeTutorat {
    private int id;
    private int etudiantId;
    private int matiereId;
    private String sujet;
    private String description;
    private String statut;
    private Date dateDemande;
    private String matiereNom;
    private Integer enseignantPrefereId;
    private String enseignantPrefereNom;

    // Dans la classe DemandeTutorat, ajoute:
    private Integer enseignantValidateurId;
    private String enseignantValidateurNom;

    // Constructeurs
    public DemandeTutorat() {}

    // Getters et Setters
    public Integer getEnseignantPrefereId() { return enseignantPrefereId; }
    public void setEnseignantPrefereId(Integer enseignantPrefereId) {
        this.enseignantPrefereId = enseignantPrefereId;
    }

    public String getEnseignantPrefereNom() { return enseignantPrefereNom; }
    public void setEnseignantPrefereNom(String enseignantPrefereNom) {
        this.enseignantPrefereNom = enseignantPrefereNom;
    }



    // Ajoute les getters et setters:
    public Integer getEnseignantValidateurId() {
        return enseignantValidateurId;
    }

    public void setEnseignantValidateurId(Integer enseignantValidateurId) {
        this.enseignantValidateurId = enseignantValidateurId;
    }

    public String getEnseignantValidateurNom() {
        return enseignantValidateurNom;
    }

    public void setEnseignantValidateurNom(String enseignantValidateurNom) {
        this.enseignantValidateurNom = enseignantValidateurNom;
    }


    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEtudiantId() { return etudiantId; }
    public void setEtudiantId(int etudiantId) { this.etudiantId = etudiantId; }

    public int getMatiereId() { return matiereId; }
    public void setMatiereId(int matiereId) { this.matiereId = matiereId; }

    public String getSujet() { return sujet; }
    public void setSujet(String sujet) { this.sujet = sujet; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public Date getDateDemande() { return dateDemande; }
    public void setDateDemande(Date dateDemande) { this.dateDemande = dateDemande; }

    public String getMatiereNom() { return matiereNom; }
    public void setMatiereNom(String matiereNom) { this.matiereNom = matiereNom; }
}