package com.tutorat.models;

import java.time.LocalDateTime;

public class EmploiTemps {
    private int id;
    private int etudiantId;
    private String jourSemaine; // "LUNDI", "MARDI", etc.
    private LocalDateTime heureDebut;
    private LocalDateTime heureFin;
    private String typeActivite; // "COURS", "TD", "TP", "TUTORAT"
    private String matiereNom;
    private String salle;
    private String description;

    // Getters and setters for all fields
    // Constructor(s)
}