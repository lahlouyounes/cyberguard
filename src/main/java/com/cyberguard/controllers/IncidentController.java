package com.cyberguard.controllers;

import com.cyberguard.services.impl.IncidentServiceImpl;
import com.cyberguard.models.Incident;
import com.cyberguard.models.Role;
import com.cyberguard.models.Utilisateur;
import com.cyberguard.services.IncidentService;
import com.cyberguard.utils.Alertes;
import com.cyberguard.utils.SceneManager;
import com.cyberguard.utils.Session;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class IncidentController {
    private final IncidentService service = new IncidentServiceImpl();

    @FXML private TableView<Incident> table;
    @FXML private Label details;
    @FXML private Button btnModifier;
    @FXML private Button btnSupprimer;
    @FXML private Button btnAssigner;

    @FXML
    private void initialize() {
        Colonnes.ajouter(table, "Titre", 260, Incident::getTitre);
        Colonnes.ajouter(table, "Priorité", 90, Incident::getPriorite);
        Colonnes.ajouter(table, "Statut", 90, Incident::getStatut);
        Colonnes.ajouter(table, "Date", 100, Incident::getDateCreation);
        Colonnes.ajouter(table, "Déclarant", 130, Incident::getDeclarant);
        Colonnes.ajouter(table, "Technicien", 130, Incident::getTechnicien);

        BooleanBinding rien = table.getSelectionModel().selectedItemProperty().isNull();
        boolean admin = Session.get().role() == Role.ADMIN;
        for (Button b : new Button[] {btnModifier, btnSupprimer, btnAssigner}) {
            b.disableProperty().bind(rien);
            b.setVisible(admin);
            b.setManaged(admin);
        }
        table.getSelectionModel().selectedItemProperty().addListener((obs, avant, i) ->
                details.setText(i == null ? "" : "Description : " + i.getDescription()
                        + (i.getSolution() == null ? "" : "\nSolution : " + i.getSolution())));
        actualiser();
    }

    @FXML
    private void actualiser() {
        Alertes.executer(() -> table.getItems().setAll(service.lister(Session.get())));
    }

    @FXML
    private void nouveau() {
        ouvrirFormulaire(null);
    }

    @FXML
    private void modifier() {
        ouvrirFormulaire(table.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void supprimer() {
        Incident i = table.getSelectionModel().getSelectedItem();
        if (Alertes.confirmer("Supprimer l'incident « " + i.getTitre() + " » ?")) {
            Alertes.executer(() -> service.supprimer(Session.get(), i.getId()));
            actualiser();
        }
    }

    @FXML
    private void assigner() {
        Incident i = table.getSelectionModel().getSelectedItem();
        Alertes.executer(() -> {
            var techniciens = service.listerTechniciens();
            if (techniciens.isEmpty()) {
                Alertes.erreur("Aucun technicien enregistré.");
                return;
            }
            ChoiceDialog<Utilisateur> choix = new ChoiceDialog<>(techniciens.get(0), techniciens);
            choix.setTitle("Assigner");
            choix.setHeaderText("Assigner « " + i.getTitre() + " »");
            choix.setContentText("Technicien :");
            choix.showAndWait().ifPresent(t -> service.assigner(Session.get(), i.getId(), t.id()));
        });
        actualiser();
    }

    private void ouvrirFormulaire(Incident incident) {
        FXMLLoader chargeur = SceneManager.chargeur("formulaire");
        Scene scene = new Scene(SceneManager.charger(chargeur));
        scene.getStylesheets().addAll(table.getScene().getStylesheets());
        Stage fenetre = new Stage();
        fenetre.initOwner(SceneManager.stage());
        fenetre.initModality(Modality.WINDOW_MODAL);
        fenetre.setTitle(incident == null ? "Nouvel incident" : "Modifier l'incident");
        fenetre.setScene(scene);
        chargeur.<IncidentFormController>getController().editer(incident);
        fenetre.showAndWait();
        actualiser();
    }
}
