package com.cyberguard.controllers;

import com.cyberguard.services.impl.IncidentServiceImpl;
import com.cyberguard.models.Incident;
import com.cyberguard.models.Priorite;
import com.cyberguard.models.Statut;
import com.cyberguard.services.IncidentService;
import com.cyberguard.utils.Alertes;
import com.cyberguard.utils.Session;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class IncidentFormController {
    private final IncidentService service = new IncidentServiceImpl();
    private Incident incident;

    @FXML private TextField titre;
    @FXML private TextArea description;
    @FXML private ComboBox<Priorite> priorite;
    @FXML private VBox zoneSuivi;
    @FXML private ComboBox<Statut> statut;
    @FXML private TextArea solution;

    @FXML
    private void initialize() {
        priorite.getItems().setAll(Priorite.values());
        statut.getItems().setAll(Statut.values());
        priorite.setValue(Priorite.MOYENNE);
    }

    /** null : nouvel incident ; sinon modification (administrateur). */
    void editer(Incident i) {
        incident = i;
        zoneSuivi.setVisible(i != null);
        zoneSuivi.setManaged(i != null);
        if (i != null) {
            titre.setText(i.getTitre());
            description.setText(i.getDescription());
            priorite.setValue(i.getPriorite());
            statut.setValue(i.getStatut());
            solution.setText(i.getSolution());
        }
        titre.getScene().getWindow().sizeToScene();
    }

    @FXML
    private void enregistrer() {
        boolean ok = Alertes.executer(() -> {
            if (incident == null) {
                service.declarer(Session.get(), titre.getText(), description.getText(), priorite.getValue());
            } else {
                service.modifier(Session.get(), incident.getId(), titre.getText(), description.getText(),
                        priorite.getValue(), statut.getValue(), solution.getText());
            }
        });
        if (ok) annuler();
    }

    @FXML
    private void annuler() {
        titre.getScene().getWindow().hide();
    }
}
