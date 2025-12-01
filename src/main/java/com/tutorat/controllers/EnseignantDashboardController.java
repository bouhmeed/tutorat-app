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
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

public class EnseignantDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private TextArea demandesArea;
    @FXML private Label statsLabel;

    private Utilisateur utilisateur;
    private EnseignantService enseignantService = new EnseignantService();
    private SeanceService seanceService = new SeanceService();

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        updateInterface();
        chargerDemandes();
    }

    private void updateInterface() {
        if (utilisateur != null) {
            welcomeLabel.setText("Bienvenue " + utilisateur.getPrenom() + " " + utilisateur.getNom());
        }
    }

    private void chargerDemandes() {
        List<DemandeTutorat> demandes = enseignantService.getDemandesPourEnseignant(utilisateur.getId());
        StringBuilder sb = new StringBuilder();

        if (demandes.isEmpty()) {
            sb.append("Aucune demande en attente de validation.\n");
        } else {
            sb.append("Demandes en attente de validation :\n\n");
            for (DemandeTutorat demande : demandes) {
                sb.append("ID: ").append(demande.getId()).append("\n");
                sb.append("📚 ").append(demande.getMatiereNom()).append("\n");
                sb.append("📝 ").append(demande.getSujet()).append("\n");
                sb.append("📅 ").append(demande.getDateDemande()).append("\n");
                sb.append("--- Actions disponibles ---\n");
                sb.append("[V] Valider  [R] Rejeter\n");
                sb.append("==========================\n\n");
            }
        }

        demandesArea.setText(sb.toString());
        statsLabel.setText("Demandes en attente: " + demandes.size());
    }

    @FXML
    private void handleValiderDemande() {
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

    // === GESTION SÉANCES ===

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
        List<Object[]> demandesValidees = enseignantService.getDemandesValideesPourPlanification();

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
            Object[] demande = demandesValidees.get(selectedIndex);
            int demandeId = (int) demande[0];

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

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}