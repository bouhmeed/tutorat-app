package com.tutorat;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.File;
import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Méthode 1: Chargement absolu
        File fxmlFile = new File("src/main/resources/views/login.fxml");
        if (fxmlFile.exists()) {
            System.out.println("FXML trouvé: " + fxmlFile.getAbsolutePath());
            Parent root = FXMLLoader.load(fxmlFile.toURI().toURL());
            primaryStage.setTitle("Système de Gestion de Tutorat");
            primaryStage.setScene(new Scene(root, 400, 400));
            primaryStage.show();
        } else {
            // Méthode 2: Interface manuelle de secours
            showManualInterface(primaryStage);
        }
    }



    private void showManualInterface(Stage primaryStage) {
        // Votre interface manuelle ici
        javafx.scene.layout.VBox root = new javafx.scene.layout.VBox(20);
        root.setPadding(new javafx.geometry.Insets(20));

        javafx.scene.control.Label label = new javafx.scene.control.Label("Système de Tutorat - Mode Manuel");
        label.setStyle("-fx-font-size: 18px;");

        javafx.scene.control.Button button = new javafx.scene.control.Button("Continuer sans FXML");
        button.setOnAction(e -> {
            System.out.println("Application en mode manuel");
        });

        root.getChildren().addAll(label, button);
        primaryStage.setScene(new javafx.scene.Scene(root, 400, 300));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}