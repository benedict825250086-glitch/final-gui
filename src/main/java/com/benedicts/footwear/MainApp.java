package com.benedicts.footwear;

import com.benedicts.footwear.util.SceneNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        SceneNavigator.init(primaryStage);
        SceneNavigator.showAuthPortal();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
