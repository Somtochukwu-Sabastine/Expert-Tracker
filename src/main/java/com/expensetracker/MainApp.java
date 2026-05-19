package com.expensetracker;

import atlantafx.base.theme.PrimerDark;
import com.expensetracker.controller.LoginController;
import com.expensetracker.database.DatabaseManager;
import com.expensetracker.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/**
 * Application entry point.
 * Bootstraps: database schema → AtlantaFX theme → Login screen.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // ── 1. Apply AtlantaFX PrimerDark theme globally ─────────────────
        Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());

        // ── 2. Initialize DB (creates schema if not present) ─────────────
        DatabaseManager.getInstance();

        // ── 3. Build Login screen ─────────────────────────────────────────
        LoginView loginView = new LoginView();
        new LoginController(loginView, primaryStage);

        Scene scene = new Scene(loginView.getRoot(), 520, 600);
        scene.getStylesheets().add(
                getClass().getResource("/com/expensetracker/css/style.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.setTitle("Expense Tracker — Login");
        primaryStage.setMinWidth(400);
        primaryStage.setMinHeight(500);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    @Override
    public void stop() {
        // Gracefully close the SQLite connection on app exit
        DatabaseManager.getInstance().closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
