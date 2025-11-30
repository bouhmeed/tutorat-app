package com.tutorat.controllers;

import com.tutorat.models.Utilisateur;
import com.tutorat.services.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class SignupController {

    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private TextField telephoneField;  // ← ASSUREZ-VOUS QUE CE CHAMP EXISTE
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Button signupButton;
    @FXML private Button backButton;
    @FXML private Label messageLabel;

    private AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        roleComboBox.getItems().addAll("ETUDIANT", "ENSEIGNANT");
        roleComboBox.setValue("ETUDIANT");
    }

    @FXML
    private void handleSignup() {
        if (!validateFields()) {
            return;
        }

        // Créer l'utilisateur
        Utilisateur nouvelUtilisateur = new Utilisateur();
        nouvelUtilisateur.setNom(nomField.getText());
        nouvelUtilisateur.setPrenom(prenomField.getText());
        nouvelUtilisateur.setEmail(emailField.getText());
        nouvelUtilisateur.setTelephone(telephoneField.getText());
        nouvelUtilisateur.setMotDePasse(passwordField.getText());
        nouvelUtilisateur.setRole(roleComboBox.getValue());

        // Inscription réelle dans la base
        boolean success = authService.inscrireUtilisateur(nouvelUtilisateur);

        if (success) {
            messageLabel.setText("Inscription réussie ! Redirection...");
            // Redirection après 2 secondes
            new java.util.Timer().schedule(
                    new java.util.TimerTask() {
                        @Override
                        public void run() {
                            javafx.application.Platform.runLater(() -> handleBack());
                        }
                    },
                    2000
            );
        } else {
            messageLabel.setText("Erreur : Email peut-être déjà utilisé");
        }
    }
    @FXML
    private void handleBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/views/login.fxml"));
            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root, 400, 400));
            stage.setTitle("Connexion - Système de Tutorat");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean validateFields() {
        if (nomField.getText().isEmpty() || prenomField.getText().isEmpty() ||
                emailField.getText().isEmpty() || passwordField.getText().isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs obligatoires");
            return false;
        }

        if (!passwordField.getText().equals(confirmPasswordField.getText())) {
            showAlert("Erreur", "Les mots de passe ne correspondent pas");
            return false;
        }

        if (passwordField.getText().length() < 6) {
            showAlert("Erreur", "Le mot de passe doit contenir au moins 6 caractères");
            return false;
        }

        return true;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}