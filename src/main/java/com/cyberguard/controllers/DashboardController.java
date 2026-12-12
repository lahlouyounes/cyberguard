package com.cyberguard.controllers;

import com.cyberguard.services.impl.IncidentServiceImpl;
import com.cyberguard.models.Incident;
import com.cyberguard.models.Statut;
import com.cyberguard.services.IncidentService;
import com.cyberguard.utils.Alertes;
import com.cyberguard.utils.Session;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class DashboardController {
    private final IncidentService service = new IncidentServiceImpl();

    @FXML private Label total;
    @FXML private Label ouverts;
    @FXML private Label enCours;
    @FXML private Label resolus;

    @FXML
    private void initialize() {
        Alertes.executer(() -> {
            List<Incident> liste = service.lister(Session.get());
            total.setText(String.valueOf(liste.size()));
            ouverts.setText(compter(liste, Statut.OUVERT));
            enCours.setText(compter(liste, Statut.EN_COURS));
            resolus.setText(compter(liste, Statut.RESOLU));
        });
    }

    private static String compter(List<Incident> liste, Statut statut) {
        return String.valueOf(liste.stream().filter(i -> i.getStatut() == statut).count());
    }
}
