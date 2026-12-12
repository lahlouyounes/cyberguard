package com.cyberguard.controllers;

import com.cyberguard.services.impl.AuthentificationServiceImpl;
import com.cyberguard.services.AuthentificationService;
import com.cyberguard.utils.SceneManager;
import com.cyberguard.utils.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {
    private final AuthentificationService service = new AuthentificationServiceImpl();

    @FXML private TextField email;
    @FXML private PasswordField motDePasse;
    @FXML private Label message;

    @FXML
    private void seConnecter() {
        try {
            Session.ouvrir(service.connecter(email.getText(), motDePasse.getText()));
            SceneManager.afficherPrincipal();
        } catch (RuntimeException e) {
            message.setText(e.getMessage());
        }
    }
}
