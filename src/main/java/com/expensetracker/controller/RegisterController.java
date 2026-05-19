package com.expensetracker.controller;

import com.expensetracker.database.UserDAO;
import com.expensetracker.view.LoginView;
import com.expensetracker.view.RegisterView;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Controller for the user registration screen.
 */
public class RegisterController {

    private final RegisterView view;
    private final Stage stage;
    private final UserDAO userDAO;

    public RegisterController(RegisterView view, Stage stage) {
        this.view = view;
        this.stage = stage;
        this.userDAO = new UserDAO();
        bindActions();
    }

    private void bindActions() {
        view.getRegisterButton().setOnAction(e -> handleRegister());
        view.getLoginLink().setOnAction(e -> openLoginView());
    }

    private void handleRegister() {
        String username = view.getUsernameField().getText().trim();
        String password = view.getPasswordField().getText();
        String confirmPassword = view.getConfirmPasswordField().getText();
        String budgetText = view.getBudgetField().getText().trim();

        // Validate inputs
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            view.showError("All fields are required.");
            return;
        }
        if (username.length() < 3) {
            view.showError("Username must be at least 3 characters.");
            return;
        }
        if (password.length() < 6) {
            view.showError("Password must be at least 6 characters.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            view.showError("Passwords do not match.");
            return;
        }

        double budget = 0.0;
        if (!budgetText.isEmpty()) {
            try {
                budget = Double.parseDouble(budgetText);
                if (budget < 0) { view.showError("Budget must be a positive number."); return; }
            } catch (NumberFormatException ex) {
                view.showError("Please enter a valid budget amount.");
                return;
            }
        }

        final double finalBudget = budget;
        view.setLoading(true);

        new Thread(() -> {
            boolean success = userDAO.registerUser(username, password, finalBudget);
            Platform.runLater(() -> {
                view.setLoading(false);
                if (success) {
                    view.showSuccess("Account created! Please log in.");
                    // Auto-redirect to login after 1.5s
                    new Thread(() -> {
                        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
                        Platform.runLater(this::openLoginView);
                    }).start();
                } else {
                    view.showError("Username already taken. Please choose another.");
                }
            });
        }).start();
    }

    private void openLoginView() {
        LoginView loginView = new LoginView();
        new LoginController(loginView, stage);
        Scene scene = new Scene(loginView.getRoot(), 520, 600);
        scene.getStylesheets().add(getClass().getResource("/com/expensetracker/css/style.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Expense Tracker — Login");
        stage.centerOnScreen();
    }
}
