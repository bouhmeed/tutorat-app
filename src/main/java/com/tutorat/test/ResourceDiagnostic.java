// src/main/java/com/tutorat/test/ResourceDiagnostic.java
package com.tutorat.test;

import java.io.File;
import java.net.URL;

public class ResourceDiagnostic {
    public static void main(String[] args) {
        System.out.println("=== DIAGNOSTIC DES RESSOURCES FXML ===");

        // Chemins à tester
        String[] pathsToTest = {
                "/views/login.fxml",
                "/views/signup.fxml",
                "views/login.fxml",
                "views/signup.fxml",
                "src/main/resources/views/login.fxml",
                "src/main/resources/views/signup.fxml"
        };

        // Test 1: Via getResource()
        System.out.println("\n1. TEST getResource():");
        ClassLoader classLoader = ResourceDiagnostic.class.getClassLoader();

        for (String path : pathsToTest) {
            URL resource = classLoader.getResource(path);
            if (resource != null) {
                System.out.println("✅ GETRESOURCE TROUVÉ: " + path);
                System.out.println("   → " + resource);
            } else {
                System.out.println("❌ GETRESOURCE NON TROUVÉ: " + path);
            }
        }

        // Test 2: Via Class.getResource()
        System.out.println("\n2. TEST Class.getResource():");
        for (String path : pathsToTest) {
            URL resource = ResourceDiagnostic.class.getResource(path);
            if (resource != null) {
                System.out.println("✅ CLASS GETRESOURCE TROUVÉ: " + path);
                System.out.println("   → " + resource);
            } else {
                System.out.println("❌ CLASS GETRESOURCE NON TROUVÉ: " + path);
            }
        }

        // Test 3: Vérification fichier physique
        System.out.println("\n3. TEST FICHIERS PHYSIQUES:");
        String baseDir = System.getProperty("user.dir");
        System.out.println("Répertoire courant: " + baseDir);

        String[] physicalPaths = {
                "src/main/resources/views/login.fxml",
                "src/main/resources/views/signup.fxml",
                "target/classes/views/login.fxml",
                "target/classes/views/signup.fxml",
                "out/production/Tutorat/views/login.fxml",
                "out/production/Tutorat/views/signup.fxml"
        };

        for (String path : physicalPaths) {
            File file = new File(baseDir, path);
            if (file.exists()) {
                System.out.println("✅ FICHIER EXISTE: " + path);
                System.out.println("   → " + file.getAbsolutePath());
            } else {
                System.out.println("❌ FICHIER N'EXISTE PAS: " + path);
            }
        }

        // Test 4: Classpath
        System.out.println("\n4. CLASSPATH:");
        String classpath = System.getProperty("java.class.path");
        String[] classpathEntries = classpath.split(File.pathSeparator);
        for (String entry : classpathEntries) {
            if (entry.contains("Tutorat")) {
                System.out.println("📁 " + entry);
            }
        }
    }
}