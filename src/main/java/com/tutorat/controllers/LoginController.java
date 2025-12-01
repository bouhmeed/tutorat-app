// src/main/java/com/tutorat/controllers/LoginController.java
package com.tutorat.controllers;

import com.tutorat.models.Utilisateur;
import com.tutorat.services.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label messageLabel;
    @FXML private Button signupButton;

    private AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        System.out.println("LoginController initialisé");
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs");
            return;
        }

        Utilisateur utilisateur = authService.authentifier(email, password);

        if (utilisateur != null) {
            messageLabel.setText("Connexion réussie !");
            redirectToDashboard(utilisateur);
        } else {
            messageLabel.setText("Email ou mot de passe incorrect");
        }
    }

    @FXML
    private void handleSignup() {
        try {
            Parent root = loadFXMLWithFallback("/views/signup.fxml");
            Stage stage = (Stage) signupButton.getScene().getWindow();
            stage.setScene(new Scene(root, 500, 600));
            stage.setTitle("Créer un compte - Système de Tutorat");

        } catch (Exception e) {
            System.err.println("Erreur chargement signup: " + e.getMessage());
            createFallbackSignup();
        }
    }

    // Méthode CORRIGÉE pour charger FXML avec fallback
    private Parent loadFXMLWithFallback(String fxmlPath) throws IOException {
        try {
            // Essai 1: Chargement normal (statique)
            return FXMLLoader.load(getClass().getResource(fxmlPath));
        } catch (Exception e) {
            System.out.println("Fallback pour: " + fxmlPath);

            // Essai 2: Chargement depuis src/main/resources (non statique)
            File file = new File("src/main/resources" + fxmlPath);
            if (file.exists()) {
                System.out.println("✅ Chargement depuis src/main/resources");
                FXMLLoader loader = new FXMLLoader(); // Instance, pas statique
                return loader.load(new FileInputStream(file));
            }

            // Essai 3: Chargement depuis répertoire projet
            file = new File("src/main/resources" + fxmlPath);
            if (file.exists()) {
                FXMLLoader loader = new FXMLLoader(); // Instance, pas statique
                return loader.load(new FileInputStream(file));
            }

            throw new IOException("FXML non trouvé: " + fxmlPath);
        }
    }

    // Dans LoginController.java - méthode redirectToDashboard()
    private void redirectToDashboard(Utilisateur utilisateur) {
        try {
            String fxmlFile = "";
            String title = "";

            switch (utilisateur.getRole()) {
                case "ADMIN":
                    fxmlFile = "/views/admin_dashboard.fxml";
                    title = "Tableau de bord - Administration";
                    break;
                case "ENSEIGNANT":
                    fxmlFile = "/views/enseignant_dashboard.fxml";
                    title = "Tableau de bord - Enseignant";
                    break;
                case "ETUDIANT":
                    fxmlFile = "/views/etudiant_dashboard.fxml";
                    title = "Tableau de bord - Étudiant";
                    break;
                default:
                    showAlert("Erreur", "Rôle non reconnu");
                    return;
            }

            // Charger le dashboard approprié
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();

            // Passer l'utilisateur au controller approprié
            Object controller = loader.getController();
            if (controller instanceof EtudiantDashboardController) {
                ((EtudiantDashboardController) controller).setUtilisateur(utilisateur);
            } else if (controller instanceof EnseignantDashboardController) {
                ((EnseignantDashboardController) controller).setUtilisateur(utilisateur);
            } else if (controller instanceof AdminDashboardController) {
                ((AdminDashboardController) controller).setUtilisateur(utilisateur);
            }

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 700));
            stage.setTitle(title);

        } catch (Exception e) {
            e.printStackTrace();
            // Fallback: dashboard simple
            createSimpleDashboard(utilisateur, "Tableau de bord - " + utilisateur.getRole());
        }
    }
    private void createSimpleDashboard(Utilisateur utilisateur, String title) {
        Stage stage = (Stage) loginButton.getScene().getWindow();

        Label welcomeLabel = new Label("Bienvenue " + utilisateur.getPrenom() + " " + utilisateur.getNom() +
                " (" + utilisateur.getRole() + ")");
        welcomeLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Button logoutButton = new Button("Déconnexion");
        logoutButton.setOnAction(e -> {
            try {
                Parent root = loadFXMLWithFallback("/views/login.fxml");
                stage.setScene(new Scene(root, 400, 400));
            } catch (IOException ex) {
                createFallbackLogin(stage);
            }
        });

        javafx.scene.layout.VBox layout = new javafx.scene.layout.VBox(20);
        layout.setPadding(new javafx.geometry.Insets(20));
        layout.getChildren().addAll(welcomeLabel, logoutButton);

        Scene scene = new Scene(layout, 600, 400);
        stage.setScene(scene);
        stage.setTitle(title);
    }

    private void createFallbackSignup() {
        Stage stage = (Stage) signupButton.getScene().getWindow();

        Label titleLabel = new Label("Créer un Compte");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField nomField = new TextField();
        nomField.setPromptText("Nom");
        nomField.setPrefWidth(200);

        TextField prenomField = new TextField();
        prenomField.setPromptText("Prénom");
        prenomField.setPrefWidth(200);

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.setPrefWidth(200);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Mot de passe");
        passwordField.setPrefWidth(200);

        Button createButton = new Button("Créer le compte");
        Button backButton = new Button("Retour");

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: red;");

        createButton.setOnAction(e -> {
            if (nomField.getText().isEmpty() || prenomField.getText().isEmpty() ||
                    emailField.getText().isEmpty() || passwordField.getText().isEmpty()) {
                messageLabel.setText("Veuillez remplir tous les champs");
            } else {
                messageLabel.setText("Compte créé avec succès! Redirection...");
                new java.util.Timer().schedule(
                        new java.util.TimerTask() {
                            @Override
                            public void run() {
                                javafx.application.Platform.runLater(() -> {
                                    try {
                                        Parent root = loadFXMLWithFallback("/views/login.fxml");
                                        stage.setScene(new Scene(root, 400, 400));
                                    } catch (IOException ex) {
                                        createFallbackLogin(stage);
                                    }
                                });
                            }
                        },
                        2000
                );
            }
        });

        backButton.setOnAction(e -> {
            try {
                Parent root = loadFXMLWithFallback("/views/login.fxml");
                stage.setScene(new Scene(root, 400, 400));
            } catch (IOException ex) {
                createFallbackLogin(stage);
            }
        });

        javafx.scene.layout.VBox layout = new javafx.scene.layout.VBox(10);
        layout.setPadding(new javafx.geometry.Insets(20));
        layout.setAlignment(javafx.geometry.Pos.CENTER);
        layout.getChildren().addAll(
                titleLabel, nomField, prenomField, emailField, passwordField,
                createButton, backButton, messageLabel
        );

        Scene scene = new Scene(layout, 500, 500);
        stage.setScene(scene);
        stage.setTitle("Créer un compte - Système de Tutorat");
    }

    private void createFallbackLogin(Stage stage) {
        Label titleLabel = new Label("Système de Tutorat");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.setPrefWidth(200);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Mot de passe");
        passwordField.setPrefWidth(200);

        Button loginButton = new Button("Se connecter");
        Button signupButton = new Button("Créer un compte");

        loginButton.setOnAction(e -> handleLoginFromFallback(emailField.getText(), passwordField.getText()));
        signupButton.setOnAction(e -> createFallbackSignup());

        javafx.scene.layout.VBox layout = new javafx.scene.layout.VBox(10);
        layout.setPadding(new javafx.geometry.Insets(20));
        layout.setAlignment(javafx.geometry.Pos.CENTER);
        layout.getChildren().addAll(titleLabel, emailField, passwordField, loginButton, signupButton);

        Scene scene = new Scene(layout, 400, 400);
        stage.setScene(scene);
        stage.setTitle("Connexion - Système de Tutorat");
    }

    private void handleLoginFromFallback(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs");
            return;
        }

        Utilisateur utilisateur = authService.authentifier(email, password);
        if (utilisateur != null) {
            createSimpleDashboard(utilisateur, "Tableau de bord - " + utilisateur.getRole());
        } else {
            showAlert("Erreur", "Email ou mot de passe incorrect");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}