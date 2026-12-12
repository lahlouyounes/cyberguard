package com.cyberguard.controllers;

import com.cyberguard.models.Role;
import com.cyberguard.models.Utilisateur;
import com.cyberguard.utils.Alertes;
import com.cyberguard.utils.SceneManager;
import com.cyberguard.utils.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

/** Menu latéral : les entrées visibles dépendent du rôle. */
public class MainController {
    @FXML private BorderPane racine;
    @FXML private Label profil;
    @FXML private Button btnTableauBord;
    @FXML private Button btnIncidents;
    @FXML private Button btnTraitement;
    @FXML private Button btnRapports;

    @FXML
    private void initialize() {
        Utilisateur u = Session.get();
        profil.setText(u.nom() + "\n" + u.role());
        boolean admin = u.role() == Role.ADMIN;
        boolean technicien = u.role() == Role.TECHNICIEN;
        montrer(btnTableauBord, admin);
        montrer(btnRapports, admin);
        montrer(btnIncidents, !technicien);
        montrer(btnTraitement, technicien);
        if (admin) ouvrirTableauBord();
        else if (technicien) ouvrirTraitement();
        else ouvrirIncidents();
    }

    @FXML private void ouvrirTableauBord() { ouvrir("dashboard"); }
    @FXML private void ouvrirIncidents() { ouvrir("incidents"); }
    @FXML private void ouvrirTraitement() { ouvrir("traitement"); }
    @FXML private void ouvrirRapports() { ouvrir("rapports"); }

    @FXML
    private void seDeconnecter() {
        Session.fermer();
        SceneManager.afficherConnexion();
    }

    private void ouvrir(String vue) {
        Alertes.executer(() -> racine.setCenter(SceneManager.charger(SceneManager.chargeur(vue))));
    }

    private static void montrer(Button bouton, boolean visible) {
        bouton.setVisible(visible);
        bouton.setManaged(visible);
    }
}
