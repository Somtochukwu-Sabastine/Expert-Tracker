package com.expensetracker.controller;

import com.expensetracker.database.UserDAO;
import com.expensetracker.model.User;
import com.expensetracker.service.AuthService;
import com.expensetracker.view.DashboardView;
import com.expensetracker.view.LoginView;
import com.expensetracker.view.RegisterView;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Controller for the Login screen.
 * Handles credential validation, session initialization, and stage transition to Dashboard.
 */
public class LoginController {

    private final LoginView view;
    private final Stage stage;
    private final UserDAO userDAO;

    public LoginController(LoginView view, Stage stage) {
        this.view = view;
        this.stage = stage;
        this.userDAO = new UserDAO();
        bindActions();
    }

    private void bindActions() {
        // LOGIN button handler
        view.getLoginButton().setOnAction(e -> handleLogin());

        // Allow Enter key to submit
        view.getPasswordField().setOnAction(e -> handleLogin());

        // Navigate to Register screen
        view.getRegisterLink().setOnAction(e -> openRegisterView());
    }

    private void handleLogin() {
        String username = view.getUsernameField().getText().trim();
        String password = view.getPasswordField().getText();

        if (username.isEmpty() || password.isEmpty()) {
            view.showError("Please enter both username and password.");
            return;
        }

        // Disable UI while authenticating
        view.setLoading(true);

        // Run on background thread to avoid blocking the UI
        new Thread(() -> {
            User user = userDAO.authenticateUser(username, password);
            Platform.runLater(() -> {
                view.setLoading(false);
                if (user != null) {
                    AuthService.login(user);
                    openDashboard();
                } else {
                    view.showError("Invalid username or password.");
                    view.getPasswordField().clear();
                }
            });
        }).start();
    }

    private void openDashboard() {
        DashboardView dashboardView = new DashboardView();
        DashboardController dashboardController = new DashboardController(dashboardView, stage);
        Scene scene = new Scene(dashboardView.getRoot(), 1200, 750);
        scene.getStylesheets().add(getClass().getResource("/com/expensetracker/css/style.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Expense Tracker — " + AuthService.getCurrentUser().getUsername());
        stage.centerOnScreen();
    }

    private void openRegisterView() {
        RegisterView registerView = new RegisterView();
        new RegisterController(registerView, stage);
        Scene scene = new Scene(registerView.getRoot(), 520, 640);
        scene.getStylesheets().add(getClass().getResource("/com/expensetracker/css/style.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Expense Tracker — Create Account");
        stage.centerOnScreen();
    }
}
