package com.dsavisualizer;

import com.dsavisualizer.controller.DashboardController;
import com.dsavisualizer.util.ThemeManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Application entry point.
 * A JavaFX program extends {@link Application}; the framework calls start()
 * on the JavaFX Application Thread once the toolkit is ready.
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        ThemeManager themeManager = new ThemeManager();
        DashboardController dashboard = new DashboardController(themeManager);

        Scene scene = new Scene(dashboard.getRoot(), 1200, 760);
        themeManager.apply(scene);

        stage.setTitle("Advanced DSA Visualizer");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
