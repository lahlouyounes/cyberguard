package com.cyberguard.utils;

import java.io.IOException;
import java.io.UncheckedIOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class SceneManager {
    private static Stage stage;

    private SceneManager() { }

    public static void init(Stage s) {
        stage = s;
        stage.setTitle("CyberGuard");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
    }

    public static Stage stage() { return stage; }

    public static void afficherConnexion() { afficher("login"); }

    public static void afficherPrincipal() { afficher("main"); }

    public static FXMLLoader chargeur(String vue) {
        return new FXMLLoader(SceneManager.class.getResource("/views/" + vue + ".fxml"));
    }

    public static Parent charger(FXMLLoader chargeur) {
        try {
            return chargeur.load();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void afficher(String vue) {
        Parent racine = charger(chargeur(vue));
        if (stage.getScene() == null) {
            Scene scene = new Scene(racine, 1050, 680);
            scene.getStylesheets().add(SceneManager.class.getResource("/css/style.css").toExternalForm());
            stage.setScene(scene);
        } else {
            stage.getScene().setRoot(racine);
        }
    }
}
