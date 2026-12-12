package com.cyberguard.controllers;

import com.cyberguard.services.impl.IncidentServiceImpl;
import com.cyberguard.models.Incident;
import com.cyberguard.models.Statut;
import com.cyberguard.services.IncidentService;
import com.cyberguard.utils.Alertes;
import com.cyberguard.utils.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

/** Écran du technicien : ses incidents assignés. */
public class TraitementController {
    private final IncidentService service = new IncidentServiceImpl();

    @FXML private TableView<Incident> table;
    @FXML private Label details;
    @FXML private TextArea solution;
    @FXML private Button btnPrendre;
    @FXML private Button btnResoudre;

    @FXML
    private void initialize() {
        Colonnes.ajouter(table, "Titre", 300, Incident::getTitre);
        Colonnes.ajouter(table, "Priorité", 100, Incident::getPriorite);
        Colonnes.ajouter(table, "Statut", 100, Incident::getStatut);
        Colonnes.ajouter(table, "Date", 110, Incident::getDateCreation);
        Colonnes.ajouter(table, "Déclarant", 160, Incident::getDeclarant);
        table.getSelectionModel().selectedItemProperty().addListener((obs, avant, i) -> afficher(i));
        afficher(null);
        actualiser();
    }

    @FXML
    private void actualiser() {
        Alertes.executer(() -> table.getItems().setAll(service.lister(Session.get())));
    }

    @FXML
    private void prendreEnCharge() {
        int id = table.getSelectionModel().getSelectedItem().getId();
        Alertes.executer(() -> service.prendreEnCharge(Session.get(), id));
        recharger(id);
    }

    @FXML
    private void marquerResolu() {
        int id = table.getSelectionModel().getSelectedItem().getId();
        if (Alertes.executer(() -> service.resoudre(Session.get(), id, solution.getText()))) {
            recharger(id);
        }
    }

    private void recharger(int id) {
        actualiser();
        table.getItems().stream().filter(i -> i.getId() == id).findFirst()
                .ifPresent(i -> table.getSelectionModel().select(i));
    }

    private void afficher(Incident i) {
        details.setText(i == null ? "Sélectionnez un incident." : "Description : " + i.getDescription());
        solution.setText(i == null || i.getSolution() == null ? "" : i.getSolution());
        solution.setDisable(i == null || i.getStatut() != Statut.EN_COURS);
        btnPrendre.setDisable(i == null || i.getStatut() != Statut.OUVERT);
        btnResoudre.setDisable(i == null || i.getStatut() != Statut.EN_COURS);
    }
}
