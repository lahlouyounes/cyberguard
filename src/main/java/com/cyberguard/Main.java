package com.cyberguard;

import com.cyberguard.utils.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        SceneManager.init(stage);
        SceneManager.afficherConnexion();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
