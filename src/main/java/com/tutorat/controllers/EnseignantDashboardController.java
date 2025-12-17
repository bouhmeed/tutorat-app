package com.tutorat.controllers;

import com.tutorat.models.DemandeTutorat;
import com.tutorat.models.SeanceTutorat;
import com.tutorat.models.Utilisateur;
import com.tutorat.services.EnseignantService;
import com.tutorat.services.SeanceService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.geometry.Insets;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.util.stream.Collectors;

public class EnseignantDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private ScrollPane demandesScrollPane;
    @FXML private VBox demandesContainer;
    @FXML private Label statsLabel;
    @FXML private TabPane demandesTabPane;
    @FXML private VBox demandesEnAttenteContainer;
    @FXML private VBox demandesTraiteesContainer;
    @FXML private VBox toutesDemandesContainer; // Optionnel
    // Ajoute ces déclarations:
    @FXML private GridPane calendrierGrid;
    @FXML private Label moisLabel;

    // Variables pour gérer le calendrier
    private LocalDate dateCourante;
    private List<SeanceTutorat> seancesDuMois;
    private Utilisateur utilisateur;
    private EnseignantService enseignantService = new EnseignantService();
    private SeanceService seanceService = new SeanceService();

    // ... reste du code ...
    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        updateInterface();
        chargerDemandes();
        initialiserCalendrier(); // AJOUTE CETTE LIGNE

    }
    private void genererGrilleCalendrier() {
        calendrierGrid.getChildren().clear();

        // En-têtes des jours
        String[] joursSemaine = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};
        for (int i = 0; i < 7; i++) {
            Label header = new Label(joursSemaine[i]);
            header.setStyle("-fx-font-weight: bold; -fx-padding: 5; -fx-alignment: center;");
            header.setMaxWidth(Double.MAX_VALUE);
            calendrierGrid.add(header, i, 0);
        }

        // Premier jour du mois
        LocalDate premierJour = dateCourante.withDayOfMonth(1);
        int decalage = premierJour.getDayOfWeek().getValue() - 1; // Lundi = 1

        // Nombre de jours dans le mois
        int joursDansMois = dateCourante.lengthOfMonth();

        // Remplir la grille
        int ligne = 1;
        int colonne = decalage;

        for (int jour = 1; jour <= joursDansMois; jour++) {
            VBox caseJour = creerCaseJour(jour);
            calendrierGrid.add(caseJour, colonne, ligne);

            colonne++;
            if (colonne > 6) {
                colonne = 0;
                ligne++;
            }
        }
    }

    private VBox creerCaseJour(int jourDuMois) {
        VBox caseJour = new VBox(2);
        caseJour.setStyle("-fx-background-color: white; -fx-padding: 5; -fx-min-height: 80;");

        // Numéro du jour
        Label numeroJour = new Label(String.valueOf(jourDuMois));
        numeroJour.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");

        // Séances de ce jour
        LocalDate dateJour = dateCourante.withDayOfMonth(jourDuMois);
        List<SeanceTutorat> seancesDuJour = getSeancesPourDate(dateJour);

        VBox seancesBox = new VBox(2);
        for (SeanceTutorat seance : seancesDuJour) {
            Label seanceLabel = creerLabelSeance(seance);
            seancesBox.getChildren().add(seanceLabel);
        }

        caseJour.getChildren().addAll(numeroJour, seancesBox);

        // Style spécial pour aujourd'hui
        if (dateJour.equals(LocalDate.now())) {
            caseJour.setStyle("-fx-background-color: #e3f2fd; -fx-border-color: #2196F3; -fx-border-width: 2;");
        }

        // Click handler
        caseJour.setOnMouseClicked(e -> ouvrirDetailsJour(dateJour));

        return caseJour;
    }

    private List<SeanceTutorat> getSeancesPourDate(LocalDate date) {
        return seancesDuMois.stream()
                .filter(s -> s.getDateHeureDebut().toLocalDate().equals(date))
                .collect(Collectors.toList());
    }

    private Label creerLabelSeance(SeanceTutorat seance) {
        Label label = new Label();

        // Format: "14h - Étudiant"
        String heure = seance.getDateHeureDebut().format(DateTimeFormatter.ofPattern("HH:mm"));
        String texte = heure + " - " + seance.getEtudiantNom().split(" ")[0]; // Juste le prénom

        label.setText(texte);
        label.setWrapText(true);
        label.setMaxWidth(70);

        // Couleur selon statut
        switch (seance.getStatut()) {
            case "PLANIFIEE":
                label.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; " +
                        "-fx-padding: 2 4; -fx-font-size: 9px; -fx-border-radius: 3;");
                break;
            case "EN_COURS":
                label.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; " +
                        "-fx-padding: 2 4; -fx-font-size: 9px; -fx-border-radius: 3;");
                break;
            case "TERMINEE":
                label.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; " +
                        "-fx-padding: 2 4; -fx-font-size: 9px; -fx-border-radius: 3;");
                break;
            default:
                label.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white; " +
                        "-fx-padding: 2 4; -fx-font-size: 9px; -fx-border-radius: 3;");
        }

        // Tooltip avec plus d'infos
        Tooltip tooltip = new Tooltip(
                "Séance #" + seance.getId() + "\n" +
                        "Étudiant: " + seance.getEtudiantNom() + "\n" +
                        "Matière: " + seance.getMatiereNom() + "\n" +
                        "Statut: " + seance.getStatut()
        );
        label.setTooltip(tooltip);

        // Click handler
        label.setOnMouseClicked(e -> {
            e.consume(); // Empêcher la propagation
            afficherDetailsSeance(seance);
        });

        return label;
    }
    @FXML
    private void handleMoisPrecedent() {
        dateCourante = dateCourante.minusMonths(1);
        actualiserCalendrier();
    }

    @FXML
    private void handleMoisSuivant() {
        dateCourante = dateCourante.plusMonths(1);
        actualiserCalendrier();
    }

    @FXML
    private void handleAujourdhui() {
        dateCourante = LocalDate.now();
        actualiserCalendrier();
    }

    @FXML
    private void handleActualiserCalendrier() {
        actualiserCalendrier();
        showAlert(Alert.AlertType.INFORMATION, "Calendrier", "Calendrier actualisé");
    }
    private void ouvrirDetailsJour(LocalDate date) {
        Stage detailsStage = new Stage();
        detailsStage.setTitle("Séances du " + date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));

        Label titre = new Label("📅 Séances du " + date.format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.FRENCH)));
        titre.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        List<SeanceTutorat> seancesDuJour = getSeancesPourDate(date);

        if (seancesDuJour.isEmpty()) {
            Label vide = new Label("Aucune séance prévue ce jour.");
            vide.setStyle("-fx-font-style: italic; -fx-text-fill: #666; -fx-padding: 20;");
            layout.getChildren().addAll(titre, vide);
        } else {
            // Trier par heure
            seancesDuJour.sort(Comparator.comparing(SeanceTutorat::getDateHeureDebut));

            VBox seancesList = new VBox(10);
            for (SeanceTutorat seance : seancesDuJour) {
                seancesList.getChildren().add(creerCarteSeanceJour(seance));
            }

            ScrollPane scrollPane = new ScrollPane(seancesList);
            scrollPane.setFitToWidth(true);
            scrollPane.setPrefHeight(400);

            layout.getChildren().addAll(titre, scrollPane);
        }

        Button fermer = new Button("Fermer");
        fermer.setOnAction(e -> detailsStage.close());

        layout.getChildren().add(fermer);

        Scene scene = new Scene(layout, 500, 500);
        detailsStage.setScene(scene);
        detailsStage.show();
    }

    private VBox creerCarteSeanceJour(SeanceTutorat seance) {
        VBox carte = new VBox(8);
        carte.setStyle("-fx-padding: 15; -fx-background-color: #f8f9fa; " +
                "-fx-border-color: #ddd; -fx-border-radius: 5;");

        HBox header = new HBox(10);
        Label heure = new Label("🕐 " + seance.getDateHeureDebut().format(DateTimeFormatter.ofPattern("HH:mm")) +
                " - " + seance.getDateHeureFin().format(DateTimeFormatter.ofPattern("HH:mm")));
        heure.setStyle("-fx-font-weight: bold;");

        Label statut = new Label();
        switch (seance.getStatut()) {
            case "PLANIFIEE": statut.setText("⏳ Planifiée"); break;
            case "EN_COURS": statut.setText("▶ En cours"); break;
            case "TERMINEE": statut.setText("✅ Terminée"); break;
            default: statut.setText("❓ " + seance.getStatut());
        }
        statut.setStyle("-fx-text-fill: #666;");

        header.getChildren().addAll(heure, statut);

        Label etudiant = new Label("👨‍🎓 " + seance.getEtudiantNom());
        Label matiere = new Label("📚 " + seance.getMatiereNom());

        HBox actions = new HBox(10);
        Button details = new Button("Détails");
        Button demarrer = new Button("Démarrer");
        Button annuler = new Button("Annuler");

        // Afficher seulement les boutons pertinents
        if ("PLANIFIEE".equals(seance.getStatut())) {
            demarrer.setOnAction(e -> {
                seanceService.modifierStatutSeance(seance.getId(), "EN_COURS");
                actualiserCalendrier();
                showAlert(Alert.AlertType.INFORMATION, "Séance démarrée",
                        "La séance a été marquée comme en cours");
            });
        } else {
            demarrer.setDisable(true);
        }

        details.setOnAction(e -> afficherDetailsSeance(seance));

        actions.getChildren().addAll(details, demarrer, annuler);

        carte.getChildren().addAll(header, etudiant, matiere, actions);

        return carte;
    }

    private void afficherDetailsSeance(SeanceTutorat seance) {
        // Utilise ta méthode existante ou crée-en une
        Stage stage = new Stage();
        stage.setTitle("Détails Séance #" + seance.getId());

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("ID:"), 0, 0);
        grid.add(new Label(String.valueOf(seance.getId())), 1, 0);

        grid.add(new Label("Étudiant:"), 0, 1);
        grid.add(new Label(seance.getEtudiantNom()), 1, 1);

        grid.add(new Label("Matière:"), 0, 2);
        grid.add(new Label(seance.getMatiereNom()), 1, 2);

        grid.add(new Label("Date:"), 0, 3);
        grid.add(new Label(seance.getDateHeureDebut().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))), 1, 3);

        grid.add(new Label("Statut:"), 0, 4);
        grid.add(new Label(seance.getStatut()), 1, 4);

        if (seance.getSalleNom() != null) {
            grid.add(new Label("Salle:"), 0, 5);
            grid.add(new Label(seance.getSalleNom()), 1, 5);
        }

        layout.getChildren().addAll(
                new Label("Détails de la Séance"),
                grid,
                new Button("Fermer")
        );

        Button fermer = (Button) layout.getChildren().get(layout.getChildren().size() - 1);
        fermer.setOnAction(e -> stage.close());

        Scene scene = new Scene(layout, 400, 300);
        stage.setScene(scene);
        stage.show();
    }

    private void updateInterface() {
        if (utilisateur != null) {
            welcomeLabel.setText("Bienvenue " + utilisateur.getPrenom() + " " + utilisateur.getNom());
        }
    }
    private void initialiserCalendrier() {
        dateCourante = LocalDate.now();
        seancesDuMois = new ArrayList<>();
        actualiserCalendrier();
    }

    private void actualiserCalendrier() {
        // 1. Récupérer les séances du mois
        seancesDuMois = seanceService.getSeancesParEnseignant(utilisateur.getId())
                .stream()
                .filter(s -> estDansMoisCourant(s.getDateHeureDebut()))
                .collect(Collectors.toList());

        // 2. Mettre à jour le label du mois
        moisLabel.setText(dateCourante.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRENCH)));

        // 3. Générer la grille du calendrier
        genererGrilleCalendrier();
    }

    private boolean estDansMoisCourant(LocalDateTime date) {
        return date.getMonth() == dateCourante.getMonth() &&
                date.getYear() == dateCourante.getYear();
    }

    private void chargerDemandes() {
        chargerDemandesEnAttente();
        chargerDemandesTraitees();
        // chargerToutesDemandes(); // Optionnel
    }

    private void chargerDemandesEnAttente() {
        demandesEnAttenteContainer.getChildren().clear();

        List<DemandeTutorat> demandes = enseignantService.getDemandesPourEnseignant(utilisateur.getId());

        if (demandes.isEmpty()) {
            Label emptyLabel = new Label("Aucune demande en attente de validation.");
            emptyLabel.setStyle("-fx-font-style: italic; -fx-text-fill: #666; -fx-padding: 20;");
            emptyLabel.setAlignment(javafx.geometry.Pos.CENTER);
            demandesEnAttenteContainer.getChildren().add(emptyLabel);
        } else {
            for (DemandeTutorat demande : demandes) {
                VBox demandeCard = creerCarteDemandeEnAttente(demande);
                demandesEnAttenteContainer.getChildren().add(demandeCard);
            }
        }
    }

    private void chargerDemandesTraitees() {
        demandesTraiteesContainer.getChildren().clear();

        // Récupérer les demandes traitées par cet enseignant
        List<DemandeTutorat> demandesTraitees = enseignantService.getDemandesTraiteesParEnseignant(utilisateur.getId());

        if (demandesTraitees.isEmpty()) {
            Label emptyLabel = new Label("Vous n'avez traité aucune demande pour le moment.");
            emptyLabel.setStyle("-fx-font-style: italic; -fx-text-fill: #666; -fx-padding: 20;");
            emptyLabel.setAlignment(javafx.geometry.Pos.CENTER);
            demandesTraiteesContainer.getChildren().add(emptyLabel);
        } else {
            // Trier par date (plus récent d'abord)
            demandesTraitees.sort((d1, d2) -> d2.getDateDemande().compareTo(d1.getDateDemande()));

            for (DemandeTutorat demande : demandesTraitees) {
                VBox demandeCard = creerCarteDemandeTraitee(demande);
                demandesTraiteesContainer.getChildren().add(demandeCard);
            }
        }
    }

    private VBox creerCarteDemandeEnAttente(DemandeTutorat demande) {
        // C'est ta méthode existante creerCarteDemande() - renomme-la
        return creerCarteDemande(demande); // Appelle ta méthode existante
    }

    private VBox creerCarteDemandeTraitee(DemandeTutorat demande) {
        VBox card = new VBox(10);

        // Couleur selon le statut
        String backgroundColor = "#ffffff";
        String borderColor = "#e0e0e0";

        if ("VALIDEE".equals(demande.getStatut())) {
            backgroundColor = "#e8f5e8"; // Vert clair
            borderColor = "#4CAF50";     // Vert
        } else if ("REJETEE".equals(demande.getStatut())) {
            backgroundColor = "#fde8e8"; // Rouge clair
            borderColor = "#f44336";     // Rouge
        }

        card.setStyle("-fx-padding: 15; -fx-background-color: " + backgroundColor + "; " +
                "-fx-border-color: " + borderColor + "; -fx-border-radius: 8; -fx-border-width: 1; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);");

        // En-tête avec ID et statut
        HBox headerBox = new HBox();
        headerBox.setSpacing(10);
        headerBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label idLabel = new Label("Demande #" + demande.getId());
        idLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Label statutLabel = new Label();
        if ("VALIDEE".equals(demande.getStatut())) {
            statutLabel.setText("✅ VALIDÉE");
            statutLabel.setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold; -fx-font-size: 12px;");
        } else {
            statutLabel.setText("❌ REJETÉE");
            statutLabel.setStyle("-fx-text-fill: #f44336; -fx-font-weight: bold; -fx-font-size: 12px;");
        }

        // Badge avec date de traitement
        Label dateBadge = new Label("📅 Traitée le: " + demande.getDateDemande());
        dateBadge.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: #666; " +
                "-fx-padding: 3 8; -fx-border-radius: 10; -fx-font-size: 10px;");

        HBox.setHgrow(headerBox, javafx.scene.layout.Priority.ALWAYS);
        headerBox.getChildren().addAll(idLabel, statutLabel, dateBadge);

        // Informations de la demande
        VBox infoBox = new VBox(8);

        // Matière et étudiant
        HBox matiereBox = new HBox(5);
        Label matiereIcon = new Label("📚");
        Label matiereLabel = new Label(demande.getMatiereNom());
        matiereLabel.setStyle("-fx-font-weight: bold;");
        matiereBox.getChildren().addAll(matiereIcon, matiereLabel);

        // Sujet
        HBox sujetBox = new HBox(5);
        Label sujetIcon = new Label("📝");
        Label sujetLabel = new Label(demande.getSujet());
        sujetLabel.setWrapText(true);
        sujetBox.getChildren().addAll(sujetIcon, sujetLabel);

        infoBox.getChildren().addAll(matiereBox, sujetBox);

        // Information sur qui a traité
        if (demande.getEnseignantValidateurNom() != null) {
            Label traiteParLabel = new Label("👨‍🏫 Traitée par: " + demande.getEnseignantValidateurNom());
            traiteParLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #666;");
            infoBox.getChildren().add(traiteParLabel);
        }

        // Boutons (seulement détails pour l'historique)
        HBox actionsBox = new HBox(10);
        actionsBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

        Button detailsBtn = new Button("👁️ Détails");
        detailsBtn.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; " +
                "-fx-padding: 5 15;");
        detailsBtn.setOnAction(e -> afficherDetailsDemande(demande));

        // Bouton pour voir la séance (si validée et séance existante)
        if ("VALIDEE".equals(demande.getStatut())) {
            Button voirSeanceBtn = new Button("📅 Voir séance");
            voirSeanceBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; " +
                    "-fx-padding: 5 15;");
            voirSeanceBtn.setOnAction(e -> {
                // Méthode pour ouvrir les détails de la séance
                showAlert(Alert.AlertType.INFORMATION, "Séance",
                        "Voir la séance pour la demande #" + demande.getId());
                // Tu peux ajouter une logique pour ouvrir les détails de la séance
            });
            actionsBox.getChildren().add(voirSeanceBtn);
        }

        actionsBox.getChildren().add(detailsBtn);

        // Assembler la carte
        card.getChildren().addAll(headerBox, infoBox, actionsBox);

        return card;
    }
    // === MÉTHODES POUR LES CARTES DE DEMANDE ===

    private VBox creerCarteDemande(DemandeTutorat demande) {
        VBox card = new VBox(10);
        card.setStyle("-fx-padding: 15; -fx-background-color: white; " +
                "-fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-border-width: 1; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);");

        // En-tête avec ID et statut
        HBox headerBox = new HBox();
        headerBox.setSpacing(10);
        headerBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label idLabel = new Label("Demande #" + demande.getId());
        idLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Label statutLabel = new Label("⏳ EN ATTENTE");
        statutLabel.setStyle("-fx-text-fill: #FF9800; -fx-font-weight: bold; -fx-font-size: 12px;");

        // Badge pour le type de demande
        Label typeBadge = new Label();
        if (demande.getEnseignantPrefereId() != null &&
                demande.getEnseignantPrefereId() == utilisateur.getId()) {
            typeBadge.setText("⭐ VOUS PRÉFÉRÉ");
            typeBadge.setStyle("-fx-background-color: #FFF3CD; -fx-text-fill: #856404; " +
                    "-fx-padding: 3 8; -fx-border-radius: 10; -fx-font-size: 10px;");
        } else if (demande.getEnseignantPrefereId() == null) {
            typeBadge.setText("📢 OUVERTE À TOUS");
            typeBadge.setStyle("-fx-background-color: #D1ECF1; -fx-text-fill: #0C5460; " +
                    "-fx-padding: 3 8; -fx-border-radius: 10; -fx-font-size: 10px;");
        } else {
            typeBadge.setText("⚠️ PRÉFÉRENCE AUTRE");
            typeBadge.setStyle("-fx-background-color: #F8D7DA; -fx-text-fill: #721C24; " +
                    "-fx-padding: 3 8; -fx-border-radius: 10; -fx-font-size: 10px;");
        }

        HBox.setHgrow(headerBox, javafx.scene.layout.Priority.ALWAYS);
        headerBox.getChildren().addAll(idLabel, statutLabel, typeBadge);

        // Informations de la demande
        VBox infoBox = new VBox(8);

        // Matière et étudiant
        HBox matiereBox = new HBox(5);
        Label matiereIcon = new Label("📚");
        Label matiereLabel = new Label(demande.getMatiereNom());
        matiereLabel.setStyle("-fx-font-weight: bold;");
        matiereBox.getChildren().addAll(matiereIcon, matiereLabel);

        // Sujet
        HBox sujetBox = new HBox(5);
        Label sujetIcon = new Label("📝");
        Label sujetLabel = new Label(demande.getSujet());
        sujetLabel.setWrapText(true);
        sujetBox.getChildren().addAll(sujetIcon, sujetLabel);

        // Date
        HBox dateBox = new HBox(5);
        Label dateIcon = new Label("📅");
        Label dateLabel = new Label("Demandé le: " + demande.getDateDemande());
        dateLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 11px;");
        dateBox.getChildren().addAll(dateIcon, dateLabel);

        // Description (si disponible)
        if (demande.getDescription() != null && !demande.getDescription().isEmpty()) {
            HBox descBox = new HBox(5);
            Label descIcon = new Label("📄");
            TextArea descArea = new TextArea(demande.getDescription());
            descArea.setEditable(false);
            descArea.setWrapText(true);
            descArea.setPrefRowCount(3);
            descArea.setMaxHeight(80);
            descArea.setStyle("-fx-control-inner-background: #f8f9fa; " +
                    "-fx-border-color: #e9ecef; -fx-font-size: 11px;");
            descBox.getChildren().addAll(descIcon, descArea);
            infoBox.getChildren().add(descBox);
        }

        infoBox.getChildren().addAll(matiereBox, sujetBox, dateBox);

        // Boutons d'action
        HBox actionsBox = new HBox(10);
        actionsBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

        Button validerBtn = new Button("✅ Valider");
        validerBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 5 15;");
        validerBtn.setOnAction(e -> validerDemandeDirect(demande.getId()));

        Button rejeterBtn = new Button("❌ Rejeter");
        rejeterBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 5 15;");
        rejeterBtn.setOnAction(e -> rejeterDemandeDirect(demande.getId()));

        Button detailsBtn = new Button("👁️ Détails");
        detailsBtn.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; " +
                "-fx-padding: 5 15;");
        detailsBtn.setOnAction(e -> afficherDetailsDemande(demande));

        actionsBox.getChildren().addAll(detailsBtn, rejeterBtn, validerBtn);

        // Assembler la carte
        card.getChildren().addAll(headerBox, infoBox, actionsBox);

        return card;
    }

    private void validerDemandeDirect(int demandeId) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation de validation");
        confirmation.setHeaderText("Valider la demande #" + demandeId);
        confirmation.setContentText("Êtes-vous sûr de vouloir valider cette demande ?");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean success = enseignantService.validerDemande(demandeId, utilisateur.getId());
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Succès",
                            "Demande #" + demandeId + " validée avec succès !");
                    // Recharger les DEUX onglets
                    chargerDemandesEnAttente();
                    chargerDemandesTraitees();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Erreur",
                            "Erreur lors de la validation de la demande #" + demandeId);
                }
            }
        });
    }

    private void rejeterDemandeDirect(int demandeId) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Rejet de demande");
        dialog.setHeaderText("Rejeter la demande #" + demandeId);
        dialog.setContentText("Raison du rejet (optionnel):");

        dialog.showAndWait().ifPresent(raison -> {
            boolean success = enseignantService.rejeterDemande(demandeId);
            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Succès",
                        "Demande #" + demandeId + " rejetée avec succès !");
                // Recharger les DEUX onglets
                chargerDemandesEnAttente();
                chargerDemandesTraitees();
            } else {
                showAlert(Alert.AlertType.ERROR, "Erreur",
                        "Erreur lors du rejet de la demande #" + demandeId);
            }
        });
    }

    private void afficherDetailsDemande(DemandeTutorat demande) {
        Stage detailsStage = new Stage();
        detailsStage.setTitle("Détails de la demande #" + demande.getId());

        VBox layout = new VBox(15);
        layout.setPadding(new javafx.geometry.Insets(20));

        Label titleLabel = new Label("Détails complets de la demande");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Tableau des informations
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(10));

        // Ajouter les informations
        addGridRow(grid, 0, "ID:", String.valueOf(demande.getId()));
        addGridRow(grid, 1, "Matière:", demande.getMatiereNom());
        addGridRow(grid, 2, "Sujet:", demande.getSujet());
        addGridRow(grid, 3, "Date demande:", String.valueOf(demande.getDateDemande()));
        addGridRow(grid, 4, "Statut:", demande.getStatut());

        if (demande.getEnseignantPrefereId() != null) {
            addGridRow(grid, 5, "Enseignant préféré:", demande.getEnseignantPrefereNom());
        }

        // Description
        VBox descBox = new VBox(5);
        Label descLabel = new Label("Description:");
        descLabel.setStyle("-fx-font-weight: bold;");
        TextArea descArea = new TextArea(demande.getDescription());
        descArea.setEditable(false);
        descArea.setWrapText(true);
        descArea.setPrefRowCount(5);
        descArea.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");
        descBox.getChildren().addAll(descLabel, descArea);

        // Boutons
        HBox buttonsBox = new HBox(10);
        Button fermerBtn = new Button("Fermer");
        fermerBtn.setOnAction(e -> detailsStage.close());

        buttonsBox.getChildren().add(fermerBtn);

        layout.getChildren().addAll(titleLabel, grid, descBox, buttonsBox);

        Scene scene = new Scene(layout, 500, 400);
        detailsStage.setScene(scene);
        detailsStage.show();
    }

    private void addGridRow(GridPane grid, int row, String label, String value) {
        Label keyLabel = new Label(label);
        keyLabel.setStyle("-fx-font-weight: bold;");
        grid.add(keyLabel, 0, row);

        Label valueLabel = new Label(value);
        grid.add(valueLabel, 1, row);
    }

    // === MÉTHODES EXISTANTES (gardées pour compatibilité) ===
    @FXML
    private void handleMesDemandesValidees() {
        Stage demandesValideesStage = new Stage();
        demandesValideesStage.setTitle("Mes demandes validées");

        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new javafx.geometry.Insets(20));

        Label titleLabel = new Label("Mes demandes validées (en attente de planification)");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Récupérer les demandes validées par cet enseignant
        List<Object[]> demandesValidees = enseignantService.getDemandesValideesParEnseignant(utilisateur.getId());

        VBox demandesContainer = new VBox(10);

        if (demandesValidees.isEmpty()) {
            Label emptyLabel = new Label("Aucune demande validée en attente de planification.");
            emptyLabel.setStyle("-fx-font-style: italic; -fx-text-fill: #666; -fx-padding: 20;");
            emptyLabel.setAlignment(javafx.geometry.Pos.CENTER);
            demandesContainer.getChildren().add(emptyLabel);
        } else {
            for (Object[] demande : demandesValidees) {
                VBox demandeCard = creerCarteDemandeValidee(demande);
                demandesContainer.getChildren().add(demandeCard);
            }
        }

        ScrollPane scrollPane = new ScrollPane(demandesContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);

        // Bouton pour planifier directement
        HBox buttonsBox = new HBox(10);
        Button planifierBtn = new Button("📅 Planifier une séance");
        Button fermerBtn = new Button("Fermer");

        planifierBtn.setOnAction(e -> {
            demandesValideesStage.close();
            ouvrirPlanificationSeance(); // Ouvrir la fenêtre de planification
        });

        fermerBtn.setOnAction(e -> demandesValideesStage.close());

        buttonsBox.getChildren().addAll(planifierBtn, fermerBtn);

        mainLayout.getChildren().addAll(titleLabel, scrollPane, buttonsBox);

        Scene scene = new Scene(mainLayout, 600, 500);
        demandesValideesStage.setScene(scene);
        demandesValideesStage.show();
    }

    private VBox creerCarteDemandeValidee(Object[] demande) {
        VBox card = new VBox(10);
        card.setStyle("-fx-padding: 15; -fx-background-color: #e8f5e8; " +
                "-fx-border-color: #4CAF50; -fx-border-radius: 8; -fx-border-width: 1;");

        Label idLabel = new Label("✅ Demande #" + demande[0] + " - Validée par vous");
        idLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Label etudiantLabel = new Label("👨‍🎓 Étudiant: " + demande[4] + " " + demande[3]);
        Label matiereLabel = new Label("📚 Matière: " + demande[5]);

        TextArea sujetArea = new TextArea((String) demande[1]);
        sujetArea.setEditable(false);
        sujetArea.setWrapText(true);
        sujetArea.setPrefRowCount(2);
        sujetArea.setStyle("-fx-control-inner-background: #f1f8f1;");

        // Bouton pour planifier cette demande spécifique
        Button planifierCetteDemandeBtn = new Button("Planifier séance pour cette demande");
        planifierCetteDemandeBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        planifierCetteDemandeBtn.setOnAction(e -> {
            // Ouvrir la planification avec cette demande présélectionnée
            ouvrirPlanificationAvecDemande(demande[0]);
        });

        card.getChildren().addAll(idLabel, etudiantLabel, matiereLabel, sujetArea, planifierCetteDemandeBtn);
        return card;
    }

    private void ouvrirPlanificationAvecDemande(Object demandeId) {
        // Méthode pour ouvrir directement la planification avec une demande spécifique
        // Tu peux adapter ouvrirPlanificationSeance() pour accepter un paramètre demandeId
        showAlert(Alert.AlertType.INFORMATION, "Planification",
                "Ouvrir planification pour demande #" + demandeId);
        // Ici tu appellerais une version modifiée de ouvrirPlanificationSeance()
    }
    @FXML
    private void handleValiderDemande() {
        // Méthode alternative pour valider en entrant l'ID manuellement
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Valider une demande");
        dialog.setHeaderText("Valider une demande de tutorat");
        dialog.setContentText("Entrez l'ID de la demande à valider:");

        dialog.showAndWait().ifPresent(demandeId -> {
            try {
                int id = Integer.parseInt(demandeId);
                boolean success = enseignantService.validerDemande(id, utilisateur.getId());
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Succès", "Demande validée avec succès !");
                    chargerDemandes();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la validation");
                }
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Erreur", "ID invalide");
            }
        });
    }

    @FXML
    private void handleRejeterDemande() {
        // Méthode alternative pour rejeter en entrant l'ID manuellement
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Rejeter une demande");
        dialog.setHeaderText("Rejeter une demande de tutorat");
        dialog.setContentText("Entrez l'ID de la demande à rejeter:");

        dialog.showAndWait().ifPresent(demandeId -> {
            try {
                int id = Integer.parseInt(demandeId);
                boolean success = enseignantService.rejeterDemande(id);
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Succès", "Demande rejetée avec succès !");
                    chargerDemandes();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du rejet");
                }
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Erreur", "ID invalide");
            }
        });
    }

    @FXML
    private void handlePlanifierSeance() {
        ouvrirPlanificationSeance();
    }

    @FXML
    private void handleMesSeances() {
        ouvrirMesSeances();
    }

    @FXML
    private void handleActualiser() {
        chargerDemandes();
        showAlert(Alert.AlertType.INFORMATION, "Actualisation", "Liste actualisée");
    }

    @FXML
    private void handleDeconnexion() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/views/login.fxml"));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 400, 400));
            stage.setTitle("Connexion - Système de Tutorat");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // === GESTION SÉANCES (méthodes existantes inchangées) ===

    @FXML
    @SuppressWarnings("unchecked")
    private void ouvrirPlanificationSeance() {
        Stage planifStage = new Stage();
        planifStage.setTitle("Planifier une Séance");

        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new javafx.geometry.Insets(20));

        Label titleLabel = new Label("Planifier une Nouvelle Séance");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Sélection de la demande validée
        VBox demandeBox = new VBox(10);
        demandeBox.setStyle("-fx-padding: 15; -fx-background-color: #f8f9fa; -fx-border-radius: 5;");

        Label demandeLabel = new Label("Sélectionner une demande validée:");
        demandeLabel.setStyle("-fx-font-weight: bold;");

        ComboBox<String> demandeCombo = new ComboBox<>();
        // Récupérer seulement les demandes que CET enseignant a validées
        List<Object[]> demandesValidees = enseignantService.getDemandesValideesParEnseignant(utilisateur.getId());

        for (Object[] demande : demandesValidees) {
            String displayText = String.format("Demande #%d - %s %s (%s)",
                    demande[0], demande[4], demande[3], demande[5]);
            demandeCombo.getItems().add(displayText);
        }

        if (!demandesValidees.isEmpty()) {
            demandeCombo.setValue(demandeCombo.getItems().get(0));
        }

        TextArea detailsArea = new TextArea();
        detailsArea.setEditable(false);
        detailsArea.setPrefRowCount(4);
        detailsArea.setPromptText("Détails de la demande apparaîtront ici...");

        demandeCombo.setOnAction(e -> {
            int selectedIndex = demandeCombo.getSelectionModel().getSelectedIndex();
            if (selectedIndex >= 0 && selectedIndex < demandesValidees.size()) {
                Object[] demande = demandesValidees.get(selectedIndex);
                detailsArea.setText(String.format(
                        "Étudiant: %s %s\nMatière: %s\nSujet: %s\n\nDescription:\n%s",
                        demande[4], demande[3], demande[5], demande[1], demande[2]
                ));
            }
        });

        if (!demandesValidees.isEmpty()) {
            demandeCombo.getSelectionModel().selectFirst();
        }

        demandeBox.getChildren().addAll(demandeLabel, demandeCombo, new Label("Détails:"), detailsArea);

        // Sélection de la date et heure
        VBox dateBox = new VBox(10);
        dateBox.setStyle("-fx-padding: 15; -fx-background-color: #e8f4fd; -fx-border-radius: 5;");

        Label dateLabel = new Label("Date et heure de la séance:");
        dateLabel.setStyle("-fx-font-weight: bold;");

        javafx.scene.control.DatePicker datePicker = new javafx.scene.control.DatePicker();
        datePicker.setValue(java.time.LocalDate.now().plusDays(1));

        HBox heureBox = new HBox(10);
        Label heureDebutLabel = new Label("Début:");
        Spinner<Integer> heureDebutSpinner = new Spinner<>(8, 20, 14);
        Spinner<Integer> minuteDebutSpinner = new Spinner<>(0, 55, 0, 5);
        Label heureFinLabel = new Label("Fin:");
        Spinner<Integer> heureFinSpinner = new Spinner<>(9, 21, 15);
        Spinner<Integer> minuteFinSpinner = new Spinner<>(0, 55, 0, 5);

        heureBox.getChildren().addAll(heureDebutLabel, heureDebutSpinner, new Label("h"), minuteDebutSpinner,
                new Label("   "), heureFinLabel, heureFinSpinner, new Label("h"), minuteFinSpinner);

        dateBox.getChildren().addAll(dateLabel, datePicker, new Label("Heure:"), heureBox);

        // Sélection de la salle
        VBox salleBox = new VBox(10);
        salleBox.setStyle("-fx-padding: 15; -fx-background-color: #f0f8ff; -fx-border-radius: 5;");

        Label salleLabel = new Label("Sélectionner une salle:");
        salleLabel.setStyle("-fx-font-weight: bold;");

        TableView<Object[]> salleTable = new TableView<>();

        TableColumn<Object[], String> nomSalleCol = new TableColumn<>("Nom");
        nomSalleCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[1]));

        TableColumn<Object[], Integer> capaciteCol = new TableColumn<>("Capacité");
        capaciteCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty((Integer) data.getValue()[2]).asObject());

        TableColumn<Object[], String> dispoCol = new TableColumn<>("Disponibilité");
        dispoCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[3]));

        salleTable.getColumns().addAll(nomSalleCol, capaciteCol, dispoCol);

        Button verifierDispoBtn = new Button("Vérifier disponibilité");
        Label dispoStatusLabel = new Label();

        verifierDispoBtn.setOnAction(e -> {
            if (datePicker.getValue() != null) {
                LocalDateTime debut = LocalDateTime.of(
                        datePicker.getValue(),
                        java.time.LocalTime.of(heureDebutSpinner.getValue(), minuteDebutSpinner.getValue())
                );
                LocalDateTime fin = LocalDateTime.of(
                        datePicker.getValue(),
                        java.time.LocalTime.of(heureFinSpinner.getValue(), minuteFinSpinner.getValue())
                );

                List<Object[]> sallesDispo = seanceService.getDisponibilitesSalles(debut, fin);
                salleTable.getItems().clear();
                salleTable.getItems().addAll(sallesDispo);

                long sallesDisponibles = sallesDispo.stream()
                        .filter(s -> s[3].equals("DISPONIBLE"))
                        .count();

                dispoStatusLabel.setText(sallesDisponibles + " salles disponibles pour ce créneau");
            }
        });

        salleBox.getChildren().addAll(salleLabel, verifierDispoBtn, salleTable, dispoStatusLabel);

        // Notes et boutons
        VBox notesBox = new VBox(10);
        Label notesLabel = new Label("Notes supplémentaires:");
        TextArea notesArea = new TextArea();
        notesArea.setPromptText("Informations complémentaires pour la séance...");
        notesArea.setPrefRowCount(3);

        notesBox.getChildren().addAll(notesLabel, notesArea);

        // Boutons d'action
        HBox buttonsBox = new HBox(15);
        Button planifierBtn = new Button("Planifier la séance");
        planifierBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        Button annulerBtn = new Button("Annuler");

        planifierBtn.setOnAction(e -> {
            if (demandeCombo.getValue() == null || datePicker.getValue() == null ||
                    salleTable.getSelectionModel().getSelectedItem() == null) {
                showAlert(Alert.AlertType.WARNING, "Champs manquants",
                        "Veuillez sélectionner une demande, une date et une salle");
                return;
            }

            int selectedIndex = demandeCombo.getSelectionModel().getSelectedIndex();
            Object[] demandeSelectionnee = demandesValidees.get(selectedIndex);
            int demandeId = (int) demandeSelectionnee[0];

            // Vérifier que l'enseignant connecté est bien le validateur de cette demande
            if (demandeSelectionnee.length > 7) {
                int validateurId = (int) demandeSelectionnee[7];
                if (validateurId != utilisateur.getId()) {
                    showAlert(Alert.AlertType.ERROR, "Permission refusée",
                            "Seul l'enseignant qui a validé cette demande peut planifier la séance");
                    return;
                }
            }

            Object[] salleSelectionnee = salleTable.getSelectionModel().getSelectedItem();
            int salleId = (int) salleSelectionnee[0];

            // Vérifier que la salle est disponible
            if (!salleSelectionnee[3].equals("DISPONIBLE")) {
                showAlert(Alert.AlertType.ERROR, "Salle indisponible",
                        "La salle sélectionnée n'est pas disponible pour ce créneau");
                return;
            }

            LocalDateTime debut = LocalDateTime.of(
                    datePicker.getValue(),
                    java.time.LocalTime.of(heureDebutSpinner.getValue(), minuteDebutSpinner.getValue())
            );
            LocalDateTime fin = LocalDateTime.of(
                    datePicker.getValue(),
                    java.time.LocalTime.of(heureFinSpinner.getValue(), minuteFinSpinner.getValue())
            );

            // Validation: fin après début
            if (!fin.isAfter(debut)) {
                showAlert(Alert.AlertType.ERROR, "Heure invalide",
                        "L'heure de fin doit être après l'heure de début");
                return;
            }

            SeanceTutorat nouvelleSeance = new SeanceTutorat();
            nouvelleSeance.setDemandeId(demandeId);
            nouvelleSeance.setEnseignantId(utilisateur.getId());
            nouvelleSeance.setSalleId(salleId);
            nouvelleSeance.setDateHeureDebut(debut);
            nouvelleSeance.setDateHeureFin(fin);
            nouvelleSeance.setNotes(notesArea.getText());

            boolean success = seanceService.creerSeance(nouvelleSeance);
            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Succès",
                        "Séance planifiée avec succès !");
                planifStage.close();
            } else {
                showAlert(Alert.AlertType.ERROR, "Erreur",
                        "Erreur lors de la planification de la séance");
            }
        });

        annulerBtn.setOnAction(e -> planifStage.close());

        buttonsBox.getChildren().addAll(planifierBtn, annulerBtn);

        mainLayout.getChildren().addAll(titleLabel, demandeBox, dateBox, salleBox, notesBox, buttonsBox);

        Scene scene = new Scene(mainLayout, 700, 800);
        planifStage.setScene(scene);
        planifStage.show();
    }
    private void ouvrirMesSeances() {
        Stage seancesStage = new Stage();
        seancesStage.setTitle("Mes Séances de Tutorat");

        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new javafx.geometry.Insets(20));

        Label titleLabel = new Label("Mes Séances Planifiées");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Onglets pour différents statuts
        TabPane tabPane = new TabPane();

        // Onglet: Séances à venir
        Tab tabProchaines = new Tab("À venir");
        VBox layoutProchaines = new VBox(10);
        layoutProchaines.setPadding(new javafx.geometry.Insets(15));

        List<SeanceTutorat> seancesProchaines = seanceService.getSeancesParEnseignant(utilisateur.getId())
                .stream()
                .filter(s -> s.getDateHeureDebut().isAfter(java.time.LocalDateTime.now()))
                .filter(s -> s.getStatut().equals("PLANIFIEE"))
                .toList();

        if (seancesProchaines.isEmpty()) {
            layoutProchaines.getChildren().add(new Label("Aucune séance à venir"));
        } else {
            for (SeanceTutorat seance : seancesProchaines) {
                VBox seanceCard = creerCarteSeance(seance, true);
                layoutProchaines.getChildren().add(seanceCard);
            }
        }

        tabProchaines.setContent(layoutProchaines);

        // Onglet: Séances passées
        Tab tabPassees = new Tab("Passées");
        VBox layoutPassees = new VBox(10);
        layoutPassees.setPadding(new javafx.geometry.Insets(15));

        List<SeanceTutorat> seancesPassees = seanceService.getSeancesParEnseignant(utilisateur.getId())
                .stream()
                .filter(s -> s.getDateHeureDebut().isBefore(java.time.LocalDateTime.now()))
                .toList();

        if (seancesPassees.isEmpty()) {
            layoutPassees.getChildren().add(new Label("Aucune séance passée"));
        } else {
            for (SeanceTutorat seance : seancesPassees) {
                VBox seanceCard = creerCarteSeance(seance, false);
                layoutPassees.getChildren().add(seanceCard);
            }
        }

        tabPassees.setContent(layoutPassees);

        tabPane.getTabs().addAll(tabProchaines, tabPassees);

        // Boutons
        HBox buttonsBox = new HBox(10);
        Button actualiserBtn = new Button("Actualiser");
        Button fermerBtn = new Button("Fermer");

        actualiserBtn.setOnAction(e -> {
            seancesStage.close();
            ouvrirMesSeances(); // Réouvrir pour actualiser
        });

        fermerBtn.setOnAction(e -> seancesStage.close());

        buttonsBox.getChildren().addAll(actualiserBtn, fermerBtn);

        mainLayout.getChildren().addAll(titleLabel, tabPane, buttonsBox);

        Scene scene = new Scene(mainLayout, 800, 600);
        seancesStage.setScene(scene);
        seancesStage.show();
    }

    private VBox creerCarteSeance(SeanceTutorat seance, boolean avecActions) {
        VBox card = new VBox(8);
        card.setStyle("-fx-padding: 15; -fx-background-color: #ffffff; " +
                "-fx-border-color: #ddd; -fx-border-radius: 5; -fx-border-width: 1;");

        Label titreLabel = new Label("Séance #" + seance.getId() + " - " + seance.getMatiereNom());
        titreLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Label etudiantLabel = new Label("👨‍🎓 Étudiant: " + seance.getEtudiantNom());
        Label dateLabel = new Label("📅 Date: " + seance.getDateHeureDebut().format(
                java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        Label dureeLabel = new Label("⏱️ Durée: " + seance.getDuree());
        Label salleLabel = new Label("🏫 Salle: " + (seance.getSalleNom() != null ? seance.getSalleNom() : "Non assignée"));
        Label statutLabel = new Label("📋 Statut: " + seance.getStatut());

        if (seance.getNotes() != null && !seance.getNotes().isEmpty()) {
            Label notesLabel = new Label("📝 Notes: " + seance.getNotes());
            notesLabel.setWrapText(true);
            card.getChildren().add(notesLabel);
        }

        card.getChildren().addAll(titreLabel, etudiantLabel, dateLabel, dureeLabel, salleLabel, statutLabel);

        if (avecActions) {
            HBox actionsBox = new HBox(10);
            Button demarrerBtn = new Button("Démarrer");
            Button annulerBtn = new Button("Annuler");
            Button reporterBtn = new Button("Reporter");

            demarrerBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
            annulerBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
            reporterBtn.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;");

            demarrerBtn.setOnAction(e -> {
                boolean success = seanceService.modifierStatutSeance(seance.getId(), "EN_COURS");
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Séance démarrée",
                            "La séance a été marquée comme en cours");
                    ouvrirMesSeances(); // Réactualiser
                }
            });

            annulerBtn.setOnAction(e -> {
                TextInputDialog dialog = new TextInputDialog();
                dialog.setTitle("Annuler la séance");
                dialog.setHeaderText("Annulation de la séance #" + seance.getId());
                dialog.setContentText("Raison de l'annulation:");

                dialog.showAndWait().ifPresent(raison -> {
                    boolean success = seanceService.annulerSeance(seance.getId(), raison);
                    if (success) {
                        showAlert(Alert.AlertType.INFORMATION, "Séance annulée",
                                "La séance a été annulée");
                        ouvrirMesSeances(); // Réactualiser
                    }
                });
            });

            reporterBtn.setOnAction(e -> {
                showAlert(Alert.AlertType.INFORMATION, "Reporter séance",
                        "Fonctionnalité en cours de développement");
            });

            actionsBox.getChildren().addAll(demarrerBtn, annulerBtn, reporterBtn);
            card.getChildren().add(actionsBox);
        }

        return card;
    }
    // ===== NOUVELLE MÉTHODE: Gérer le bouton "Emploi étudiant" =====
    @FXML
    private void handleVoirEmploiEtudiant() {
        ouvrirSelectionEtudiant();
    }
    private void ouvrirSelectionEtudiant() {
        // Récupérer les étudiants qui ont des séances avec cet enseignant
        List<Utilisateur> etudiants = enseignantService.getEtudiantsParEnseignant(utilisateur.getId());

        if (etudiants.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "Aucun étudiant",
                    "Vous n'avez pas encore de séances avec des étudiants.");
            return;
        }

        // Créer une boîte de dialogue de sélection
        Stage dialog = new Stage();
        dialog.setTitle("Sélectionner un étudiant");
        dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("Choisir un étudiant pour voir son emploi du temps:");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        // Créer une liste d'étudiants
        ListView<String> studentListView = new ListView<>();
        for (Utilisateur etudiant : etudiants) {
            studentListView.getItems().add(etudiant.getPrenom() + " " + etudiant.getNom());
        }

        HBox buttonBox = new HBox(10);
        Button selectBtn = new Button("Voir emploi");
        selectBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

        selectBtn.setOnAction(e -> {
            int selectedIndex = studentListView.getSelectionModel().getSelectedIndex();
            if (selectedIndex >= 0) {
                Utilisateur selectedEtudiant = etudiants.get(selectedIndex);
                dialog.close();
                ouvrirEmploiTempsEtudiant(selectedEtudiant);
            } else {
                showAlert(Alert.AlertType.WARNING, "Sélection requise",
                        "Veuillez sélectionner un étudiant.");
            }
        });

        Button cancelBtn = new Button("Annuler");
        cancelBtn.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(selectBtn, cancelBtn);
        layout.getChildren().addAll(title, studentListView, buttonBox);

        Scene scene = new Scene(layout, 350, 400);
        dialog.setScene(scene);
        dialog.show();
    }
    private void ouvrirEmploiTempsEtudiant(Utilisateur etudiant) {
        // Récupérer les séances de l'étudiant
        List<SeanceTutorat> seances = enseignantService.getSeancesParEtudiant(etudiant.getId());

        // Créer la fenêtre d'emploi du temps
        Stage scheduleStage = new Stage();
        scheduleStage.setTitle("Emploi du temps - " + etudiant.getPrenom() + " " + etudiant.getNom());

        if (seances.isEmpty()) {
            // Afficher un message si aucune séance
            VBox layout = new VBox(20);
            layout.setPadding(new Insets(30));
            layout.setAlignment(javafx.geometry.Pos.CENTER);

            Label message = new Label("Aucune séance de tutorat planifiée pour cet étudiant.");
            message.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");

            Button closeBtn = new Button("Fermer");
            closeBtn.setOnAction(e -> scheduleStage.close());

            layout.getChildren().addAll(message, closeBtn);
            Scene scene = new Scene(layout, 400, 200);
            scheduleStage.setScene(scene);
        } else {
            // Créer une vue liste des séances
            VBox mainLayout = creerVueListeSeances(seances, etudiant);
            Scene scene = new Scene(mainLayout, 700, 500);
            scheduleStage.setScene(scene);
        }

        scheduleStage.show();
    }
    private VBox creerVueListeSeances(List<SeanceTutorat> seances, Utilisateur etudiant) {
        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new Insets(20));

        // En-tête
        HBox header = new HBox(10);
        header.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label title = new Label("📅 Emploi du temps de " + etudiant.getPrenom() + " " + etudiant.getNom());
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label countLabel = new Label("(" + seances.size() + " séance(s) planifiée(s))");
        countLabel.setStyle("-fx-text-fill: #666;");

        header.getChildren().addAll(title, countLabel);

        // Liste des séances
        VBox sessionsList = new VBox(10);

        // Trier par date
        seances.sort(Comparator.comparing(SeanceTutorat::getDateHeureDebut));

        for (SeanceTutorat seance : seances) {
            VBox sessionCard = creerCarteSeanceEtudiant(seance);
            sessionsList.getChildren().add(sessionCard);
        }

        ScrollPane scrollPane = new ScrollPane(sessionsList);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);

        // Bouton fermer
        Button closeBtn = new Button("Fermer");
        closeBtn.setOnAction(e -> ((Stage) closeBtn.getScene().getWindow()).close());

        mainLayout.getChildren().addAll(header, scrollPane, closeBtn);
        return mainLayout;
    }
    private VBox creerCarteSeanceEtudiant(SeanceTutorat seance) {
        VBox card = new VBox(10);
        card.setStyle("-fx-padding: 15; -fx-background-color: white; " +
                "-fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-border-width: 1;");

        // Date et heure
        HBox dateBox = new HBox(10);
        Label dateIcon = new Label("📅");
        Label dateLabel = new Label(seance.getDateHeureDebut().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        dateLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Label timeLabel = new Label(seance.getDateHeureDebut().format(
                DateTimeFormatter.ofPattern("HH:mm")) + " - " +
                seance.getDateHeureFin().format(DateTimeFormatter.ofPattern("HH:mm")));

        dateBox.getChildren().addAll(dateIcon, dateLabel, timeLabel);

        // Matière
        HBox subjectBox = new HBox(5);
        Label subjectIcon = new Label("📚");
        Label subjectLabel = new Label(seance.getMatiereNom());
        subjectLabel.setStyle("-fx-font-weight: bold;");
        subjectBox.getChildren().addAll(subjectIcon, subjectLabel);

        // Enseignant
        HBox teacherBox = new HBox(5);
        Label teacherIcon = new Label("👨‍🏫");
        Label teacherLabel = new Label("Enseignant: " + seance.getEnseignantNom());
        teacherBox.getChildren().addAll(teacherIcon, teacherLabel);

        // Statut
        Label statusLabel = new Label();
        switch(seance.getStatut()) {
            case "PLANIFIEE":
                statusLabel.setText("⏳ Planifiée");
                statusLabel.setStyle("-fx-text-fill: #2196F3; -fx-font-weight: bold;");
                break;
            case "EN_COURS":
                statusLabel.setText("▶ En cours");
                statusLabel.setStyle("-fx-text-fill: #FF9800; -fx-font-weight: bold;");
                break;
            case "TERMINEE":
                statusLabel.setText("✅ Terminée");
                statusLabel.setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;");
                break;
            case "ANNULEE":
                statusLabel.setText("❌ Annulée");
                statusLabel.setStyle("-fx-text-fill: #f44336; -fx-font-weight: bold;");
                break;
        }

        card.getChildren().addAll(dateBox, subjectBox, teacherBox, statusLabel);

        // Salle (si disponible)
        if (seance.getSalleNom() != null && !seance.getSalleNom().isEmpty()) {
            HBox roomBox = new HBox(5);
            Label roomIcon = new Label("🏫");
            Label roomLabel = new Label("Salle: " + seance.getSalleNom());
            roomBox.getChildren().addAll(roomIcon, roomLabel);
            card.getChildren().add(roomBox);
        }

        // Notes (si disponibles)
        if (seance.getNotes() != null && !seance.getNotes().isEmpty()) {
            HBox notesBox = new HBox(5);
            Label notesIcon = new Label("📝");
            Label notesLabel = new Label("Notes: " + seance.getNotes());
            notesLabel.setWrapText(true);
            notesBox.getChildren().addAll(notesIcon, notesLabel);
            card.getChildren().add(notesBox);
        }

        return card;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}