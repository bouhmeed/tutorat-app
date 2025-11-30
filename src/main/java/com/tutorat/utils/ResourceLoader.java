// src/main/java/com/tutorat/utils/ResourceLoader.java
package com.tutorat.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.File;
import java.io.FileInputStream;

public class ResourceLoader {

    public static Parent loadFXML(String fxmlPath) {
        try {
            // Essai 1: Chargement normal depuis classpath
            try {
                return FXMLLoader.load(ResourceLoader.class.getResource(fxmlPath));
            } catch (Exception e1) {
                System.out.println("Échec chargement classpath: " + fxmlPath);

                // Essai 2: Chargement depuis src/main/resources
                File file = new File("src/main/resources" + fxmlPath);
                if (file.exists()) {
                    System.out.println("Chargement depuis: " + file.getAbsolutePath());
                    FXMLLoader loader = new FXMLLoader();
                    return loader.load(new FileInputStream(file));
                }

                // Essai 3: Chargement depuis répertoire courant
                file = new File("resources" + fxmlPath);
                if (file.exists()) {
                    FXMLLoader loader = new FXMLLoader();
                    return loader.load(new FileInputStream(file));
                }

                throw new RuntimeException("FXML non trouvé: " + fxmlPath);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur chargement FXML: " + fxmlPath, e);
        }
    }
}