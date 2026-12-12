package com.cyberguard.controllers;

import com.cyberguard.services.impl.IncidentServiceImpl;
import com.cyberguard.services.impl.RapportServiceImpl;
import com.cyberguard.models.Incident;
import com.cyberguard.models.Priorite;
import com.cyberguard.models.Statut;
import com.cyberguard.services.IncidentService;
import com.cyberguard.services.RapportService;
import com.cyberguard.utils.Alertes;
import com.cyberguard.utils.SceneManager;
import com.cyberguard.utils.Session;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;

public class RapportController {
    private final IncidentService service = new IncidentServiceImpl();
    private final RapportService rapports = new RapportServiceImpl();

    @FXML private TableView<Incident> table;
    @FXML private ComboBox<Object> filtreStatut;
    @FXML private ComboBox<Object> filtrePriorite;

    @FXML
    private void initialize() {
        Colonnes.ajouter(table, "Titre", 260, Incident::getTitre);
        Colonnes.ajouter(table, "Priorité", 90, Incident::getPriorite);
        Colonnes.ajouter(table, "Statut", 90, Incident::getStatut);
        Colonnes.ajouter(table, "Date", 100, Incident::getDateCreation);
        Colonnes.ajouter(table, "Technicien", 150, Incident::getTechnicien);

        filtreStatut.getItems().add("Tous les statuts");
        filtreStatut.getItems().addAll((Object[]) Statut.values());
        filtrePriorite.getItems().add("Toutes les priorités");
        filtrePriorite.getItems().addAll((Object[]) Priorite.values());
        filtreStatut.getSelectionModel().selectFirst();
        filtrePriorite.getSelectionModel().selectFirst();

        Alertes.executer(() -> {
            FilteredList<Incident> liste =
                    new FilteredList<>(FXCollections.observableArrayList(service.lister(Session.get())));
            Runnable filtrer = () -> liste.setPredicate(i ->
                    accepte(filtreStatut.getValue(), i.getStatut())
                            && accepte(filtrePriorite.getValue(), i.getPriorite()));
            filtreStatut.valueProperty().addListener((o, a, b) -> filtrer.run());
            filtrePriorite.valueProperty().addListener((o, a, b) -> filtrer.run());
            table.setItems(liste);
        });
    }

    @FXML
    private void exporter() {
        FileChooser choix = new FileChooser();
        choix.setInitialFileName("rapport_incidents.pdf");
        choix.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
        File fichier = choix.showSaveDialog(SceneManager.stage());
        if (fichier == null) return;
        try {
            rapports.exporterPdf(List.copyOf(table.getItems()), fichier.toPath());
            Alertes.information("Rapport exporté : " + fichier.getAbsolutePath());
        } catch (IOException e) {
            Alertes.erreur("Export impossible : " + e.getMessage());
        }
    }

    private static boolean accepte(Object filtre, Object valeur) {
        return filtre instanceof String || filtre == valeur;
    }
}
