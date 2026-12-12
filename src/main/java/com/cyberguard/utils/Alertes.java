package com.cyberguard.utils;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public final class Alertes {
    private Alertes() { }

    public static void erreur(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    public static void information(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    public static boolean confirmer(String message) {
        return new Alert(Alert.AlertType.CONFIRMATION, message)
                .showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    /** Exécute une action et affiche proprement l'erreur éventuelle. */
    public static boolean executer(Runnable action) {
        try {
            action.run();
            return true;
        } catch (RuntimeException e) {
            erreur(e.getMessage());
            return false;
        }
    }
}
