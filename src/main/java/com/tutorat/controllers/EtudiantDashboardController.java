package com.tutorat.controllers;

import com.tutorat.models.DemandeTutorat;
import com.tutorat.models.Utilisateur;
import com.tutorat.services.DemandeService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class EtudiantDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label statsLabel;
    @FXML private TextArea demandesArea;

    private Utilisateur utilisateur;
    private DemandeService demandeService = new DemandeService();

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

        TextField sujetField = new TextField();
        sujetField.setPromptText("Sujet de la demande");

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Description détaillée");
        descriptionArea.setPrefRowCount(5);

        ComboBox<String> matiereCombo = new ComboBox<>();
        matiereCombo.getItems().addAll("Mathématiques", "Physique", "Informatique");
        matiereCombo.setValue("Mathématiques");

        Button creerButton = new Button("Créer la demande");
        Button annulerButton = new Button("Annuler");

        creerButton.setOnAction(e -> {
            if (!sujetField.getText().isEmpty() && !descriptionArea.getText().isEmpty()) {
                DemandeTutorat nouvelleDemande = new DemandeTutorat();
                nouvelleDemande.setEtudiantId(utilisateur.getId());
                nouvelleDemande.setSujet(sujetField.getText());
                nouvelleDemande.setDescription(descriptionArea.getText());
                nouvelleDemande.setMatiereId(matiereCombo.getSelectionModel().getSelectedIndex() + 1);

                boolean success = demandeService.creerDemande(nouvelleDemande);
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Succès", "Demande créée avec succès !");
                    chargerDemandes(); // Recharger la liste
                    popupStage.close();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la création de la demande");
                }
            } else {
                showAlert(Alert.AlertType.WARNING, "Champs manquants", "Veuillez remplir tous les champs");
            }
        });

        annulerButton.setOnAction(e -> popupStage.close());

        HBox buttonsBox = new HBox(10, creerButton, annulerButton);

        layout.getChildren().addAll(titleLabel, new Label("Matière:"), matiereCombo,
                new Label("Sujet:"), sujetField,
                new Label("Description:"), descriptionArea, buttonsBox);

        Scene scene = new Scene(layout, 400, 400);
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

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}