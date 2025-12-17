package com.tutorat.controllers;

import com.tutorat.models.DemandeTutorat;
import com.tutorat.models.SeanceTutorat;
import com.tutorat.models.Utilisateur;
import com.tutorat.services.DemandeService;
import com.tutorat.services.SeanceService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import com.tutorat.services.EnseignantService;

import java.io.IOException;
import java.util.List;

public class EtudiantDashboardController {
    private EnseignantService enseignantService = new EnseignantService();

    @FXML private Label welcomeLabel;
    @FXML private Label statsLabel;
    @FXML private TextArea demandesArea;

    private Utilisateur utilisateur;
    private DemandeService demandeService = new DemandeService();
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
        if (utilisateur != null) {
            List<DemandeTutorat> demandes = demandeService.getDemandesParEtudiant(utilisateur.getId());
            StringBuilder sb = new StringBuilder();

            if (demandes.isEmpty()) {
                sb.append("Aucune demande de tutorat pour le moment.\n");
            } else {
                sb.append("Vos demandes de tutorat :\n\n");
                for (DemandeTutorat demande : demandes) {
                    sb.append("📚 ").append(demande.getMatiereNom()).append("\n");
                    sb.append("📝 ").append(demande.getSujet()).append("\n");

                    // Afficher l'enseignant préféré s'il existe
                    if (demande.getEnseignantPrefereNom() != null && !demande.getEnseignantPrefereNom().isEmpty()) {
                        sb.append("👨‍🏫 Enseignant préféré: ").append(demande.getEnseignantPrefereNom()).append("\n");
                    }

                    sb.append("📅 ").append(demande.getDateDemande()).append(" - ");
                    sb.append("Statut: ").append(demande.getStatut()).append("\n");
                    sb.append("---\n");
                }
            }

            demandesArea.setText(sb.toString());
            statsLabel.setText("Nombre de demandes: " + demandes.size());
        }
    }
    @FXML
    private void handleNouvelleDemande() {
        // Créer une fenêtre popup pour nouvelle demande
        Stage popupStage = new Stage();
        popupStage.setTitle("Nouvelle Demande de Tutorat");

        VBox layout = new VBox(10);
        layout.setPadding(new javafx.geometry.Insets(20));

        Label titleLabel = new Label("Nouvelle Demande");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Combo pour la matière
        ComboBox<String> matiereCombo = new ComboBox<>();
        matiereCombo.getItems().addAll("Mathématiques", "Physique", "Informatique");
        matiereCombo.setValue("Mathématiques");

        // Combo pour l'enseignant
        ComboBox<Utilisateur> enseignantCombo = new ComboBox<>();
        enseignantCombo.setPromptText("Choisir un enseignant (optionnel)");

        // Configurer l'affichage des enseignants dans le ComboBox
        enseignantCombo.setCellFactory(param -> new ListCell<Utilisateur>() {
            @Override
            protected void updateItem(Utilisateur enseignant, boolean empty) {
                super.updateItem(enseignant, empty);
                if (empty || enseignant == null) {
                    setText("Aucun enseignant préféré");
                } else {
                    setText(enseignant.getPrenom() + " " + enseignant.getNom() +
                            " (" + enseignant.getEmail() + ")");
                }
            }
        });

        enseignantCombo.setButtonCell(new ListCell<Utilisateur>() {
            @Override
            protected void updateItem(Utilisateur enseignant, boolean empty) {
                super.updateItem(enseignant, empty);
                if (empty || enseignant == null) {
                    setText("Aucun enseignant préféré");
                } else {
                    setText(enseignant.getPrenom() + " " + enseignant.getNom());
                }
            }
        });

        // Charger tous les enseignants
        List<Utilisateur> enseignants = enseignantService.getAllEnseignants();
        enseignantCombo.getItems().add(null); // Option "Aucun"
        enseignantCombo.getItems().addAll(enseignants);

        // Champs pour sujet et description
        TextField sujetField = new TextField();
        sujetField.setPromptText("Sujet de la demande");

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Description détaillée");
        descriptionArea.setPrefRowCount(5);

        // Boutons
        Button creerButton = new Button("Créer la demande");
        Button annulerButton = new Button("Annuler");

        creerButton.setOnAction(e -> {
            if (!sujetField.getText().isEmpty() && !descriptionArea.getText().isEmpty()) {
                DemandeTutorat nouvelleDemande = new DemandeTutorat();
                nouvelleDemande.setEtudiantId(utilisateur.getId());
                nouvelleDemande.setSujet(sujetField.getText());
                nouvelleDemande.setDescription(descriptionArea.getText());
                nouvelleDemande.setMatiereId(matiereCombo.getSelectionModel().getSelectedIndex() + 1);

                // Ajouter l'enseignant préféré s'il est sélectionné
                Utilisateur enseignantSelectionne = enseignantCombo.getValue();
                if (enseignantSelectionne != null) {
                    nouvelleDemande.setEnseignantPrefereId(enseignantSelectionne.getId());
                    nouvelleDemande.setEnseignantPrefereNom(
                            enseignantSelectionne.getPrenom() + " " + enseignantSelectionne.getNom()
                    );
                }

                boolean success = demandeService.creerDemande(nouvelleDemande);
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Succès", "Demande créée avec succès !");
                    chargerDemandes(); // Recharger la liste
                    popupStage.close();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la création de la demande");
                }
            } else {
                showAlert(Alert.AlertType.WARNING, "Champs manquants", "Veuillez remplir tous les champs obligatoires");
            }
        });

        annulerButton.setOnAction(e -> popupStage.close());

        HBox buttonsBox = new HBox(10, creerButton, annulerButton);

        // Ajouter tous les éléments au layout
        layout.getChildren().addAll(
                titleLabel,
                new Label("Matière:"), matiereCombo,
                new Label("Enseignant préféré (optionnel):"), enseignantCombo,
                new Label("Sujet:"), sujetField,
                new Label("Description:"), descriptionArea,
                buttonsBox
        );

        Scene scene = new Scene(layout, 500, 450);
        popupStage.setScene(scene);
        popupStage.show();
    }

    @FXML
    private void handleMesDemandes() {
        // Recharger les demandes
        chargerDemandes();
        showAlert(Alert.AlertType.INFORMATION, "Actualisation", "Liste des demandes actualisée");
    }

    @FXML
    private void handleMesSeances() {
        ouvrirMesSeancesEtudiant();
    }

    @FXML
    private void handleProfil() {
        showAlert(Alert.AlertType.INFORMATION, "Profil", "Fonctionnalité en cours de développement");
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

    // === GESTION SÉANCES ÉTUDIANT ===

    private void ouvrirMesSeancesEtudiant() {
        Stage seancesStage = new Stage();
        seancesStage.setTitle("Mes Séances de Tutorat");

        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new javafx.geometry.Insets(20));

        Label titleLabel = new Label("Mes Séances de Tutorat");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Onglets
        TabPane tabPane = new TabPane();

        // Onglet: Séances à venir
        Tab tabProchaines = new Tab("À venir");
        VBox layoutProchaines = new VBox(10);
        layoutProchaines.setPadding(new javafx.geometry.Insets(15));

        List<SeanceTutorat> seancesProchaines = seanceService.getSeancesParEtudiant(utilisateur.getId())
                .stream()
                .filter(s -> s.getDateHeureDebut().isAfter(java.time.LocalDateTime.now()))
                .filter(s -> s.getStatut().equals("PLANIFIEE"))
                .toList();

        if (seancesProchaines.isEmpty()) {
            layoutProchaines.getChildren().add(new Label("Aucune séance programmée"));
        } else {
            for (SeanceTutorat seance : seancesProchaines) {
                VBox seanceCard = creerCarteSeanceEtudiant(seance);
                layoutProchaines.getChildren().add(seanceCard);
            }
        }

        tabProchaines.setContent(layoutProchaines);

        // Onglet: Séances passées
        Tab tabPassees = new Tab("Passées");
        VBox layoutPassees = new VBox(10);
        layoutPassees.setPadding(new javafx.geometry.Insets(15));

        List<SeanceTutorat> seancesPassees = seanceService.getSeancesParEtudiant(utilisateur.getId())
                .stream()
                .filter(s -> s.getDateHeureDebut().isBefore(java.time.LocalDateTime.now()))
                .toList();

        if (seancesPassees.isEmpty()) {
            layoutPassees.getChildren().add(new Label("Aucune séance terminée"));
        } else {
            for (SeanceTutorat seance : seancesPassees) {
                VBox seanceCard = creerCarteSeanceEtudiant(seance);
                layoutPassees.getChildren().add(seanceCard);
            }
        }

        tabPassees.setContent(layoutPassees);

        tabPane.getTabs().addAll(tabProchaines, tabPassees);

        // Statistiques
        Label statsLabel = new Label();
        long totalSeances = seanceService.getSeancesParEtudiant(utilisateur.getId()).size();
        long seancesPlanifiees = seancesProchaines.size();
        long seancesTerminees = seancesPassees.size();

        statsLabel.setText(String.format(
                "📊 Statistiques: %d séances total | %d à venir | %d terminées",
                totalSeances, seancesPlanifiees, seancesTerminees
        ));

        // Boutons
        HBox buttonsBox = new HBox(10);
        Button actualiserBtn = new Button("Actualiser");
        Button fermerBtn = new Button("Fermer");

        actualiserBtn.setOnAction(e -> {
            seancesStage.close();
            ouvrirMesSeancesEtudiant(); // Réactualiser
        });

        fermerBtn.setOnAction(e -> seancesStage.close());

        buttonsBox.getChildren().addAll(actualiserBtn, fermerBtn);

        mainLayout.getChildren().addAll(titleLabel, statsLabel, tabPane, buttonsBox);

        Scene scene = new Scene(mainLayout, 700, 600);
        seancesStage.setScene(scene);
        seancesStage.show();
    }

    private VBox creerCarteSeanceEtudiant(SeanceTutorat seance) {
        VBox card = new VBox(8);
        card.setStyle("-fx-padding: 15; -fx-background-color: #ffffff; " +
                "-fx-border-color: #ddd; -fx-border-radius: 5; -fx-border-width: 1;");

        Label titreLabel = new Label("Séance #" + seance.getId() + " - " + seance.getMatiereNom());
        titreLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Label enseignantLabel = new Label("👨‍🏫 Enseignant: " + seance.getEnseignantNom());
        Label dateLabel = new Label("📅 Date: " + seance.getDateHeureDebut().format(
                java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        Label dureeLabel = new Label("⏱️ Durée: " + seance.getDuree());
        Label salleLabel = new Label("🏫 Salle: " + (seance.getSalleNom() != null ? seance.getSalleNom() : "Non assignée"));
        Label statutLabel = new Label("📋 Statut: " + seance.getStatut());

        // Style selon statut
        switch (seance.getStatut()) {
            case "PLANIFIEE":
                statutLabel.setStyle("-fx-text-fill: #2196F3; -fx-font-weight: bold;");
                break;
            case "EN_COURS":
                statutLabel.setStyle("-fx-text-fill: #FF9800; -fx-font-weight: bold;");
                break;
            case "TERMINEE":
                statutLabel.setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;");
                break;
            case "ANNULEE":
                statutLabel.setStyle("-fx-text-fill: #f44336; -fx-font-weight: bold;");
                break;
        }

        card.getChildren().addAll(titreLabel, enseignantLabel, dateLabel, dureeLabel, salleLabel, statutLabel);

        // Bouton d'évaluation pour séances terminées
        if (seance.getStatut().equals("TERMINEE") && seance.getDateHeureFin().isBefore(java.time.LocalDateTime.now())) {
            Button evaluerBtn = new Button("Évaluer la séance");
            evaluerBtn.setStyle("-fx-background-color: #9C27B0; -fx-text-fill: white;");
            evaluerBtn.setOnAction(e -> {
                showAlert(Alert.AlertType.INFORMATION, "Évaluation",
                        "Fonctionnalité d'évaluation en cours de développement");
            });
            card.getChildren().add(evaluerBtn);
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