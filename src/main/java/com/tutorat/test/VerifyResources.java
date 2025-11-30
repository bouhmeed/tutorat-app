// src/main/java/com/tutorat/test/VerifyResources.java
package com.tutorat.test;

import java.io.File;

public class VerifyResources {
    public static void main(String[] args) {
        System.out.println("=== VÉRIFICATION RESSOURCES ===");

        // Vérifier le dossier de sortie
        String outputPath = "out/production/Tutorat/views/";
        File outputDir = new File(outputPath);

        if (outputDir.exists()) {
            System.out.println("✅ Dossier de sortie existe: " + outputPath);
            File[] files = outputDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    System.out.println("   📄 " + file.getName());
                }
            }
        } else {
            System.out.println("❌ Dossier de sortie manquant: " + outputPath);
        }

        // Vérifier les chemins classpath
        System.out.println("\n=== CHEMINS CLASSPATH ===");
        String classpath = System.getProperty("java.class.path");
        String[] paths = classpath.split(";");
        for (String path : paths) {
            if (path.contains("Tutorat")) {
                System.out.println("📁 " + path);
            }
        }
    }
}