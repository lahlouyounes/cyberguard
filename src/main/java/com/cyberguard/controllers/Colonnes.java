package com.cyberguard.controllers;

import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/** Construction des colonnes communes aux trois listes. */
final class Colonnes {
    private Colonnes() { }

    static <T> void ajouter(TableView<T> table, String titre, double largeur, Function<T, Object> valeur) {
        TableColumn<T, String> colonne = new TableColumn<>(titre);
        colonne.setPrefWidth(largeur);
        colonne.setCellValueFactory(c -> {
            Object v = valeur.apply(c.getValue());
            return new ReadOnlyStringWrapper(v == null ? "—" : v.toString());
        });
        table.getColumns().add(colonne);
    }
}
