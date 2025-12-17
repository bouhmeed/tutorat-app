package com.tutorat.controllers;

import com.tutorat.models.Utilisateur;
import com.tutorat.models.SeanceTutorat;  // <-- AJOUT
import com.tutorat.services.AdminService;
import com.tutorat.services.SalleService;
import com.tutorat.services.SeanceService;  // <-- AJOUT
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;      // <-- AJOUT
import java.time.LocalTime;      // <-- AJOUT
import java.time.LocalDateTime;  // <-- AJOUT
import java.util.List;
public class AdminDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private TextArea statsArea;
    @FXML
    private void handleGestionSeances() {
        ouvrirGestionSeances();
    }
    private Utilisateur utilisateur;
    private AdminService adminService = new AdminService();

    private void ouvrirGestionSeances() {
        Stage seancesStage = new Stage();
        seancesStage.setTitle("Gestion des Séances de Tutorat");

        VBox mainLayout = new VBox(10);
        mainLayout.setPadding(new javafx.geometry.Insets(20));

        Label titleLabel = new Label("Gestion des Séances de Tutorat");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Tableau des séances
        TableView<SeanceTutorat> table = new TableView<>();

        System.out.println("=== CRÉATION DU TABLEVIEW ===");

        // Colonne ID
        TableColumn<SeanceTutorat, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cellData -> {
            Integer id = cellData.getValue().getId();
            System.out.println("ID value: " + id);
            return new javafx.beans.property.SimpleIntegerProperty(id).asObject();
        });
        idCol.setPrefWidth(50);

        // Colonne Étudiant
        TableColumn<SeanceTutorat, String> etudiantCol = new TableColumn<>("Étudiant");
        etudiantCol.setCellValueFactory(cellData -> {
            String nom = cellData.getValue().getEtudiantNom();
            System.out.println("Étudiant nom: " + nom);
            return new javafx.beans.property.SimpleStringProperty(nom != null ? nom : "N/A");
        });
        etudiantCol.setPrefWidth(150);

        // Colonne Enseignant
        TableColumn<SeanceTutorat, String> enseignantCol = new TableColumn<>("Enseignant");
        enseignantCol.setCellValueFactory(cellData -> {
            String nom = cellData.getValue().getEnseignantNom();
            return new javafx.beans.property.SimpleStringProperty(nom != null ? nom : "N/A");
        });
        enseignantCol.setPrefWidth(150);

        // Colonne Date
        TableColumn<SeanceTutorat, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cellData -> {
            LocalDate date = cellData.getValue().getDate();
            return new javafx.beans.property.SimpleStringProperty(
                    date != null ? date.toString() : "N/A"
            );
        });
        dateCol.setPrefWidth(100);

        // Colonne Heure début
        TableColumn<SeanceTutorat, String> heureDebutCol = new TableColumn<>("Heure début");
        heureDebutCol.setCellValueFactory(cellData -> {
            LocalTime heure = cellData.getValue().getHeureDebut();
            return new javafx.beans.property.SimpleStringProperty(
                    heure != null ? heure.toString() : "N/A"
            );
        });
        heureDebutCol.setPrefWidth(100);

        // Colonne Heure fin
        TableColumn<SeanceTutorat, String> heureFinCol = new TableColumn<>("Heure fin");
        heureFinCol.setCellValueFactory(cellData -> {
            LocalTime heure = cellData.getValue().getHeureFin();
            return new javafx.beans.property.SimpleStringProperty(
                    heure != null ? heure.toString() : "N/A"
            );
        });
        heureFinCol.setPrefWidth(100);

        // Colonne Statut
        TableColumn<SeanceTutorat, String> statutCol = new TableColumn<>("Statut");
        statutCol.setCellValueFactory(cellData -> {
            String statut = cellData.getValue().getStatut();
            return new javafx.beans.property.SimpleStringProperty(statut != null ? statut : "N/A");
        });
        statutCol.setPrefWidth(100);

        // Ajouter les colonnes au tableau
        table.getColumns().addAll(idCol, etudiantCol, enseignantCol, dateCol,
                heureDebutCol, heureFinCol, statutCol);

        // Charger les données via SeanceService
        SeanceService seanceService = new SeanceService();
        System.out.println("=== CHARGEMENT DES DONNÉES ===");

        List<SeanceTutorat> seances = seanceService.getToutesSeances();
        System.out.println("Nombre de séances récupérées: " + seances.size());

        // Afficher chaque séance pour debug
        for (SeanceTutorat s : seances) {
            System.out.println("Séance: ID=" + s.getId() +
                    ", Étudiant=" + s.getEtudiantNom() +
                    ", Enseignant=" + s.getEnseignantNom() +
                    ", Date=" + s.getDate() +
                    ", Statut=" + s.getStatut());
        }

        // Ajouter les données au TableView
        table.getItems().addAll(seances);

        // Vérifier le nombre d'items dans le TableView
        System.out.println("Nombre d'items dans TableView: " + table.getItems().size());

        // Boutons d'action
        HBox buttonsBox = new HBox(10);
        Button modifierBtn = new Button("Modifier date/heure");
        Button actualiserBtn = new Button("Actualiser");
        Button fermerBtn = new Button("Fermer");

        modifierBtn.setOnAction(e -> {
            SeanceTutorat selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                System.out.println("Séance sélectionnée pour modification: " + selected.getId());
                ouvrirModificationSeance(selected, seanceService, table);
            } else {
                showAlert(Alert.AlertType.WARNING, "Aucune sélection",
                        "Veuillez sélectionner une séance");
            }
        });

        actualiserBtn.setOnAction(e -> {
            System.out.println("Actualisation de la liste...");
            table.getItems().clear();
            List<SeanceTutorat> nouvellesSeances = seanceService.getToutesSeances();
            System.out.println("Nouvelles séances récupérées: " + nouvellesSeances.size());
            table.getItems().addAll(nouvellesSeances);
            showAlert(Alert.AlertType.INFORMATION, "Actualisation", "Liste actualisée");

            // Debug: vérifier l'affichage
            System.out.println("Items après actualisation: " + table.getItems().size());
            if (!table.getItems().isEmpty()) {
                System.out.println("Première séance: " + table.getItems().get(0).getId());
            }
        });

        fermerBtn.setOnAction(e -> {
            System.out.println("Fermeture fenêtre séances");
            seancesStage.close();
        });

        buttonsBox.getChildren().addAll(modifierBtn, actualiserBtn, fermerBtn);
        mainLayout.getChildren().addAll(titleLabel, table, buttonsBox);

        Scene scene = new Scene(mainLayout, 1000, 600);
        seancesStage.setScene(scene);

        // Événement pour debug quand la fenêtre s'ouvre
        seancesStage.setOnShown(event -> {
            System.out.println("=== FENÊTRE AFFICHÉE ===");
            System.out.println("TableView visible: " + table.isVisible());
            System.out.println("TableView items: " + table.getItems().size());
            System.out.println("TableView columns: " + table.getColumns().size());
        });

        seancesStage.show();

        System.out.println("=== FENÊTRE OUVERTE ===");
    }

    private void ouvrirModificationSeance(SeanceTutorat seance,
                                          SeanceService seanceService,
                                          TableView<SeanceTutorat> table) {
        Stage modifStage = new Stage();
        modifStage.setTitle("Modifier la Séance");

        VBox layout = new VBox(10);
        layout.setPadding(new javafx.geometry.Insets(20));

        Label titleLabel = new Label("Modification de la Séance #" + seance.getId());
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Afficher les informations actuelles
        Label infoLabel = new Label(String.format(
                "Étudiant: %s | Enseignant: %s | Matière: %s",
                seance.getEtudiantNom(), seance.getEnseignantNom(), seance.getMatiereNom()
        ));

        // Champs pour modifier date/heure
        DatePicker datePicker = new DatePicker(seance.getDate());

        Spinner<Integer> heureDebutSpinner = new Spinner<>(0, 23,
                seance.getHeureDebut() != null ? seance.getHeureDebut().getHour() : 14);
        Spinner<Integer> minuteDebutSpinner = new Spinner<>(0, 59,
                seance.getHeureDebut() != null ? seance.getHeureDebut().getMinute() : 30);

        Spinner<Integer> heureFinSpinner = new Spinner<>(0, 23,
                seance.getHeureFin() != null ? seance.getHeureFin().getHour() : 16);
        Spinner<Integer> minuteFinSpinner = new Spinner<>(0, 59,
                seance.getHeureFin() != null ? seance.getHeureFin().getMinute() : 0);

        HBox debutBox = new HBox(5,
                new Label("Heure début:"), heureDebutSpinner, new Label("h"), minuteDebutSpinner);

        HBox finBox = new HBox(5,
                new Label("Heure fin:"), heureFinSpinner, new Label("h"), minuteFinSpinner);

        // Boutons
        Button sauvegarderBtn = new Button("Sauvegarder");
        Button annulerBtn = new Button("Annuler");

        sauvegarderBtn.setOnAction(e -> {
            try {
                // Créer les nouvelles LocalDateTime
                LocalDate newDate = datePicker.getValue();
                LocalTime newHeureDebut = LocalTime.of(
                        heureDebutSpinner.getValue(),
                        minuteDebutSpinner.getValue()
                );
                LocalTime newHeureFin = LocalTime.of(
                        heureFinSpinner.getValue(),
                        minuteFinSpinner.getValue()
                );

                LocalDateTime newDateHeureDebut = LocalDateTime.of(newDate, newHeureDebut);
                LocalDateTime newDateHeureFin = LocalDateTime.of(newDate, newHeureFin);

                // Appeler le service pour mettre à jour
                boolean success = seanceService.modifierDateSeance(
                        seance.getId(),
                        newDateHeureDebut,
                        newDateHeureFin
                );

                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Succès",
                            "Séance modifiée avec succès");

                    // Mettre à jour l'objet localement
                    seance.setDateHeureDebut(newDateHeureDebut);
                    seance.setDateHeureFin(newDateHeureFin);

                    // Rafraîchir le tableau
                    table.refresh();
                    modifStage.close();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Erreur",
                            "Erreur lors de la modification");
                }
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Erreur",
                        "Veuillez vérifier les dates/heures saisies");
            }
        });

        annulerBtn.setOnAction(e -> modifStage.close());

        HBox buttonsBox = new HBox(10, sauvegarderBtn, annulerBtn);

        layout.getChildren().addAll(
                titleLabel, infoLabel, new Separator(),
                new Label("Date:"), datePicker,
                debutBox, finBox, buttonsBox
        );

        Scene scene = new Scene(layout, 400, 350);
        modifStage.setScene(scene);
        modifStage.show();
    }
    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        updateInterface();
        chargerStatistiques();
    }

    private void updateInterface() {
        if (utilisateur != null) {
            welcomeLabel.setText("Administration - " + utilisateur.getPrenom() + " " + utilisateur.getNom());
        }
    }

    private void chargerStatistiques() {
        List<Object[]> stats = adminService.getStatistiques();
        StringBuilder sb = new StringBuilder();

        sb.append("📊 STATISTIQUES DU SYSTÈME\n");
        sb.append("==========================\n\n");

        for (Object[] stat : stats) {
            sb.append(String.format("%-20s : %d\n", stat[0], stat[1]));
        }

        sb.append("\n==========================================\n");
        sb.append("Dernière mise à jour: " + new java.util.Date());

        statsArea.setText(sb.toString());
    }

    @FXML
    private void handleGestionUtilisateurs() {
        ouvrirGestionUtilisateurs();
    }

    @FXML
    private void handleGestionSalles() {
        ouvrirGestionSalles();
    }

    @FXML
    private void handleRapports() {
        ouvrirRapports();
    }

    @FXML
    private void handleActualiser() {
        chargerStatistiques();
        showAlert(Alert.AlertType.INFORMATION, "Actualisation", "Statistiques actualisées");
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

    // === GESTION UTILISATEURS ===
    private void ouvrirGestionUtilisateurs() {
        Stage gestionStage = new Stage();
        gestionStage.setTitle("Gestion des Utilisateurs");

        VBox mainLayout = new VBox(10);
        mainLayout.setPadding(new javafx.geometry.Insets(20));

        Label titleLabel = new Label("Gestion des Utilisateurs");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Tableau des utilisateurs
        TableView<Object[]> table = new TableView<>();

        TableColumn<Object[], Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty((Integer) data.getValue()[0]).asObject());

        TableColumn<Object[], String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[1]));

        TableColumn<Object[], String> roleCol = new TableColumn<>("Rôle");
        roleCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[2]));

        TableColumn<Object[], String> nomCol = new TableColumn<>("Nom");
        nomCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[3]));

        TableColumn<Object[], String> prenomCol = new TableColumn<>("Prénom");
        prenomCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[4]));

        TableColumn<Object[], String> telCol = new TableColumn<>("Téléphone");
        telCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[5]));

        TableColumn<Object[], Date> dateCol = new TableColumn<>("Date création");
        dateCol.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>((Date) data.getValue()[6]));

        table.getColumns().addAll(idCol, emailCol, roleCol, nomCol, prenomCol, telCol, dateCol);

        // Charger les données
        List<Object[]> utilisateurs = adminService.getTousUtilisateurs();
        table.getItems().addAll(utilisateurs);

        // Boutons d'action
        HBox buttonsBox = new HBox(10);
        Button modifierBtn = new Button("Modifier");
        Button supprimerBtn = new Button("Supprimer");
        Button actualiserBtn = new Button("Actualiser");
        Button fermerBtn = new Button("Fermer");

        modifierBtn.setOnAction(e -> {
            Object[] selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                ouvrirModificationUtilisateur(selected);
            } else {
                showAlert(Alert.AlertType.WARNING, "Aucun sélection", "Veuillez sélectionner un utilisateur");
            }
        });

        supprimerBtn.setOnAction(e -> {
            Object[] selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                int id = (int) selected[0];
                String email = (String) selected[1];

                Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
                confirmation.setTitle("Confirmation suppression");
                confirmation.setHeaderText("Supprimer l'utilisateur");
                confirmation.setContentText("Êtes-vous sûr de vouloir supprimer l'utilisateur : " + email + " ?");

                if (confirmation.showAndWait().get() == ButtonType.OK) {
                    boolean success = adminService.supprimerUtilisateur(id);
                    if (success) {
                        showAlert(Alert.AlertType.INFORMATION, "Succès", "Utilisateur supprimé avec succès");
                        table.getItems().remove(selected);
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la suppression");
                    }
                }
            } else {
                showAlert(Alert.AlertType.WARNING, "Aucun sélection", "Veuillez sélectionner un utilisateur");
            }
        });

        actualiserBtn.setOnAction(e -> {
            table.getItems().clear();
            table.getItems().addAll(adminService.getTousUtilisateurs());
            showAlert(Alert.AlertType.INFORMATION, "Actualisation", "Liste actualisée");
        });

        fermerBtn.setOnAction(e -> gestionStage.close());

        buttonsBox.getChildren().addAll(modifierBtn, supprimerBtn, actualiserBtn, fermerBtn);

        // Statistiques
        Label statsLabel = new Label();
        statsLabel.setText(String.format(
                "Statistiques : %d admins | %d enseignants | %d étudiants",
                adminService.getNombreUtilisateursParRole("ADMIN"),
                adminService.getNombreUtilisateursParRole("ENSEIGNANT"),
                adminService.getNombreUtilisateursParRole("ETUDIANT")
        ));

        mainLayout.getChildren().addAll(titleLabel, statsLabel, table, buttonsBox);

        Scene scene = new Scene(mainLayout, 900, 600);
        gestionStage.setScene(scene);
        gestionStage.show();
    }

    private void ouvrirModificationUtilisateur(Object[] utilisateur) {
        Stage modifStage = new Stage();
        modifStage.setTitle("Modifier Utilisateur");

        VBox layout = new VBox(10);
        layout.setPadding(new javafx.geometry.Insets(20));

        Label titleLabel = new Label("Modification Utilisateur");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField emailField = new TextField((String) utilisateur[1]);
        emailField.setPromptText("Email");

        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("ADMIN", "ENSEIGNANT", "ETUDIANT");
        roleCombo.setValue((String) utilisateur[2]);

        TextField nomField = new TextField((String) utilisateur[3]);
        nomField.setPromptText("Nom");

        TextField prenomField = new TextField((String) utilisateur[4]);
        prenomField.setPromptText("Prénom");

        TextField telField = new TextField((String) utilisateur[5]);
        telField.setPromptText("Téléphone");

        Button sauvegarderBtn = new Button("Sauvegarder");
        Button annulerBtn = new Button("Annuler");

        sauvegarderBtn.setOnAction(e -> {
            int id = (int) utilisateur[0];
            boolean success = adminService.modifierUtilisateur(
                    id,
                    emailField.getText(),
                    roleCombo.getValue(),
                    nomField.getText(),
                    prenomField.getText(),
                    telField.getText()
            );

            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Utilisateur modifié avec succès");
                modifStage.close();
            } else {
                showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la modification");
            }
        });

        annulerBtn.setOnAction(e -> modifStage.close());

        HBox buttonsBox = new HBox(10, sauvegarderBtn, annulerBtn);

        layout.getChildren().addAll(
                titleLabel,
                new Label("Email:"), emailField,
                new Label("Rôle:"), roleCombo,
                new Label("Nom:"), nomField,
                new Label("Prénom:"), prenomField,
                new Label("Téléphone:"), telField,
                buttonsBox
        );

        Scene scene = new Scene(layout, 400, 400);
        modifStage.setScene(scene);
        modifStage.show();
    }

    // === GESTION SALLES ===
    private void ouvrirGestionSalles() {
        Stage sallesStage = new Stage();
        sallesStage.setTitle("Gestion des Salles");

        VBox mainLayout = new VBox(10);
        mainLayout.setPadding(new javafx.geometry.Insets(20));

        Label titleLabel = new Label("Gestion des Salles de Tutorat");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Tableau des salles
        TableView<Object[]> table = new TableView<>();

        TableColumn<Object[], Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty((Integer) data.getValue()[0]).asObject());

        TableColumn<Object[], String> nomCol = new TableColumn<>("Nom");
        nomCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[1]));

        TableColumn<Object[], Integer> capaciteCol = new TableColumn<>("Capacité");
        capaciteCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty((Integer) data.getValue()[2]).asObject());

        TableColumn<Object[], String> equipCol = new TableColumn<>("Équipements");
        equipCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[3]));

        TableColumn<Object[], String> statutCol = new TableColumn<>("Statut");
        statutCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[4]));

        table.getColumns().addAll(idCol, nomCol, capaciteCol, equipCol, statutCol);

        SalleService salleService = new SalleService();
        List<Object[]> salles = salleService.getToutesSalles();
        table.getItems().addAll(salles);

        // Boutons d'action
        HBox buttonsBox = new HBox(10);
        Button ajouterBtn = new Button("Ajouter");
        Button modifierBtn = new Button("Modifier");
        Button supprimerBtn = new Button("Supprimer");
        Button actualiserBtn = new Button("Actualiser");
        Button fermerBtn = new Button("Fermer");

        ajouterBtn.setOnAction(e -> ouvrirAjoutSalle(salleService, table));
        modifierBtn.setOnAction(e -> {
            Object[] selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                ouvrirModificationSalle(selected, salleService, table);
            } else {
                showAlert(Alert.AlertType.WARNING, "Aucun sélection", "Veuillez sélectionner une salle");
            }
        });

        supprimerBtn.setOnAction(e -> {
            Object[] selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                int id = (int) selected[0];
                String nom = (String) selected[1];

                Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
                confirmation.setTitle("Confirmation suppression");
                confirmation.setHeaderText("Supprimer la salle");
                confirmation.setContentText("Êtes-vous sûr de vouloir supprimer la salle : " + nom + " ?");

                if (confirmation.showAndWait().get() == ButtonType.OK) {
                    boolean success = salleService.supprimerSalle(id);
                    if (success) {
                        showAlert(Alert.AlertType.INFORMATION, "Succès", "Salle supprimée avec succès");
                        table.getItems().remove(selected);
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la suppression");
                    }
                }
            } else {
                showAlert(Alert.AlertType.WARNING, "Aucun sélection", "Veuillez sélectionner une salle");
            }
        });

        actualiserBtn.setOnAction(e -> {
            table.getItems().clear();
            table.getItems().addAll(salleService.getToutesSalles());
            showAlert(Alert.AlertType.INFORMATION, "Actualisation", "Liste actualisée");
        });

        fermerBtn.setOnAction(e -> sallesStage.close());

        buttonsBox.getChildren().addAll(ajouterBtn, modifierBtn, supprimerBtn, actualiserBtn, fermerBtn);

        mainLayout.getChildren().addAll(titleLabel, table, buttonsBox);

        Scene scene = new Scene(mainLayout, 800, 500);
        sallesStage.setScene(scene);
        sallesStage.show();
    }

    private void ouvrirAjoutSalle(SalleService salleService, TableView<Object[]> table) {
        Stage ajoutStage = new Stage();
        ajoutStage.setTitle("Ajouter une Salle");

        VBox layout = new VBox(10);
        layout.setPadding(new javafx.geometry.Insets(20));

        Label titleLabel = new Label("Nouvelle Salle");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField nomField = new TextField();
        nomField.setPromptText("Ex: Salle A101");

        TextField capaciteField = new TextField();
        capaciteField.setPromptText("Ex: 30");

        TextField equipField = new TextField();
        equipField.setPromptText("Ex: Tableau, vidéoprojecteur");

        Button ajouterBtn = new Button("Ajouter");
        Button annulerBtn = new Button("Annuler");

        ajouterBtn.setOnAction(e -> {
            try {
                String nom = nomField.getText();
                int capacite = Integer.parseInt(capaciteField.getText());
                String equipements = equipField.getText();

                if (!nom.isEmpty() && capacite > 0) {
                    boolean success = salleService.ajouterSalle(nom, capacite, equipements);
                    if (success) {
                        showAlert(Alert.AlertType.INFORMATION, "Succès", "Salle ajoutée avec succès");
                        table.getItems().clear();
                        table.getItems().addAll(salleService.getToutesSalles());
                        ajoutStage.close();
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de l'ajout");
                    }
                } else {
                    showAlert(Alert.AlertType.WARNING, "Champs invalides", "Veuillez remplir tous les champs correctement");
                }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Erreur", "La capacité doit être un nombre");
            }
        });

        annulerBtn.setOnAction(e -> ajoutStage.close());

        HBox buttonsBox = new HBox(10, ajouterBtn, annulerBtn);

        layout.getChildren().addAll(
                titleLabel,
                new Label("Nom:"), nomField,
                new Label("Capacité:"), capaciteField,
                new Label("Équipements:"), equipField,
                buttonsBox
        );

        Scene scene = new Scene(layout, 400, 350);
        ajoutStage.setScene(scene);
        ajoutStage.show();
    }

    private void ouvrirModificationSalle(Object[] salle, SalleService salleService, TableView<Object[]> table) {
        Stage modifStage = new Stage();
        modifStage.setTitle("Modifier Salle");

        VBox layout = new VBox(10);
        layout.setPadding(new javafx.geometry.Insets(20));

        Label titleLabel = new Label("Modification Salle");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField nomField = new TextField((String) salle[1]);
        TextField capaciteField = new TextField(String.valueOf(salle[2]));
        TextField equipField = new TextField((String) salle[3]);

        CheckBox disponibleCheck = new CheckBox("Disponible");
        disponibleCheck.setSelected(((String) salle[4]).equals("Disponible"));

        Button sauvegarderBtn = new Button("Sauvegarder");
        Button annulerBtn = new Button("Annuler");

        sauvegarderBtn.setOnAction(e -> {
            try {
                int id = (int) salle[0];
                boolean success = salleService.modifierSalle(
                        id,
                        nomField.getText(),
                        Integer.parseInt(capaciteField.getText()),
                        equipField.getText(),
                        disponibleCheck.isSelected()
                );

                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Succès", "Salle modifiée avec succès");
                    table.getItems().clear();
                    table.getItems().addAll(salleService.getToutesSalles());
                    modifStage.close();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la modification");
                }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Erreur", "La capacité doit être un nombre");
            }
        });

        annulerBtn.setOnAction(e -> modifStage.close());

        HBox buttonsBox = new HBox(10, sauvegarderBtn, annulerBtn);

        layout.getChildren().addAll(
                titleLabel,
                new Label("Nom:"), nomField,
                new Label("Capacité:"), capaciteField,
                new Label("Équipements:"), equipField,
                disponibleCheck,
                buttonsBox
        );

        Scene scene = new Scene(layout, 400, 350);
        modifStage.setScene(scene);
        modifStage.show();
    }

    // === RAPPORTS ===
    private void ouvrirRapports() {
        Stage rapportsStage = new Stage();
        rapportsStage.setTitle("Rapports et Export");

        TabPane tabPane = new TabPane();

        // Tab 1: Statistiques détaillées
        Tab statsTab = new Tab("Statistiques Détaillées");
        VBox statsLayout = new VBox(10);
        statsLayout.setPadding(new javafx.geometry.Insets(20));

        Label statsTitle = new Label("Statistiques Mensuelles");
        statsTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TableView<Object[]> statsTable = new TableView<>();

        TableColumn<Object[], String> moisCol = new TableColumn<>("Mois");
        moisCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty((String) data.getValue()[0]));

        TableColumn<Object[], Integer> totalCol = new TableColumn<>("Total Demandes");
        totalCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty((Integer) data.getValue()[1]).asObject());

        TableColumn<Object[], Integer> valideesCol = new TableColumn<>("Validées");
        valideesCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty((Integer) data.getValue()[2]).asObject());

        TableColumn<Object[], Integer> rejeteesCol = new TableColumn<>("Rejetées");
        rejeteesCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty((Integer) data.getValue()[3]).asObject());

        TableColumn<Object[], Double> tauxCol = new TableColumn<>("Taux Validation");
        tauxCol.setCellValueFactory(data -> {
            int total = (Integer) data.getValue()[1];
            int validees = (Integer) data.getValue()[2];
            double taux = total > 0 ? (validees * 100.0 / total) : 0;
            return new javafx.beans.property.SimpleDoubleProperty(taux).asObject();
        });

        statsTable.getColumns().addAll(moisCol, totalCol, valideesCol, rejeteesCol, tauxCol);

        List<Object[]> stats = adminService.getStatistiquesAvancees();
        statsTable.getItems().addAll(stats);

        // Tab 2: Export
        Tab exportTab = new Tab("Export de Données");
        VBox exportLayout = new VBox(20);
        exportLayout.setPadding(new javafx.geometry.Insets(20));

        Label exportTitle = new Label("Exporter les Données");
        exportTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        VBox exportOptions = new VBox(10);
        exportOptions.setStyle("-fx-padding: 15; -fx-background-color: #f5f5f5; -fx-border-radius: 5;");

        Label formatLabel = new Label("Format d'export:");
        ToggleGroup formatGroup = new ToggleGroup();

        RadioButton pdfRadio = new RadioButton("PDF Rapport");
        pdfRadio.setToggleGroup(formatGroup);
        pdfRadio.setSelected(true);

        RadioButton excelRadio = new RadioButton("Excel (Données brutes)");
        excelRadio.setToggleGroup(formatGroup);

        Label donneesLabel = new Label("Données à exporter:");
        CheckBox usersCheck = new CheckBox("Utilisateurs");
        usersCheck.setSelected(true);
        CheckBox demandesCheck = new CheckBox("Demandes de tutorat");
        demandesCheck.setSelected(true);
        CheckBox sallesCheck = new CheckBox("Salles");
        CheckBox statsCheck = new CheckBox("Statistiques");

        Button exporterBtn = new Button("Exporter");
        exporterBtn.setOnAction(e -> {
            String format = pdfRadio.isSelected() ? "PDF" : "Excel";
            StringBuilder selection = new StringBuilder();
            if (usersCheck.isSelected()) selection.append("Utilisateurs, ");
            if (demandesCheck.isSelected()) selection.append("Demandes, ");
            if (sallesCheck.isSelected()) selection.append("Salles, ");
            if (statsCheck.isSelected()) selection.append("Statistiques, ");

            showAlert(Alert.AlertType.INFORMATION, "Export Simulation",
                    "Format: " + format + "\nDonnées: " + selection.toString());

            // Simulation d'export
            if (format.equals("PDF")) {
                System.out.println("Export PDF des données...");
            } else {
                System.out.println("Export Excel des données...");
            }
        });

        exportOptions.getChildren().addAll(formatLabel, pdfRadio, excelRadio,
                new Separator(), donneesLabel,
                usersCheck, demandesCheck, sallesCheck, statsCheck);

        exportLayout.getChildren().addAll(exportTitle, exportOptions, exporterBtn);

        // Assemblage
        statsLayout.getChildren().addAll(statsTitle, statsTable);
        statsTab.setContent(statsLayout);
        exportTab.setContent(exportLayout);

        tabPane.getTabs().addAll(statsTab, exportTab);

        Scene scene = new Scene(tabPane, 800, 600);
        rapportsStage.setScene(scene);
        rapportsStage.show();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}