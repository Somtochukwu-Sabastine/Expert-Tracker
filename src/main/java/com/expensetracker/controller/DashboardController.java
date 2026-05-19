package com.expensetracker.controller;

import com.expensetracker.database.ExpenseDAO;
import com.expensetracker.database.UserDAO;
import com.expensetracker.model.Expense;
import com.expensetracker.service.AuthService;
import com.expensetracker.service.BudgetAlertService;
import com.expensetracker.view.AddExpenseView;
import com.expensetracker.view.DashboardView;
import com.expensetracker.view.LoginView;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;

/**
 * Dashboard controller — wires all business logic to the DashboardView.
 * Handles data refresh, add/delete expense flow, budget alerts, and logout.
 */
public class DashboardController {

    private final DashboardView view;
    private final Stage stage;
    private final ExpenseDAO expenseDAO;
    private final UserDAO userDAO;
    private final BudgetAlertService budgetAlertService;

    private boolean alertShownThisSession = false;

    public DashboardController(DashboardView view, Stage stage) {
        this.view = view;
        this.stage = stage;
        this.expenseDAO = new ExpenseDAO();
        this.userDAO = new UserDAO();
        this.budgetAlertService = new BudgetAlertService();

        bindActions();
        refreshDashboard();
    }

    private void bindActions() {
        view.getNavAddExpense().setOnAction(e -> openAddExpenseModal());
        view.getNavLogout().setOnAction(e -> handleLogout());
        view.getDeleteButton().setOnAction(e -> handleDeleteExpense());
    }

    // ════════════════════════════════════════════════════════════════════
    //  DATA REFRESH — rebuilds all KPIs, arc, chart, and table
    // ════════════════════════════════════════════════════════════════════
    public void refreshDashboard() {
        int userId = AuthService.getCurrentUserId();
        double budgetLimit = AuthService.getCurrentUser().getMonthlyBudgetLimit();

        new Thread(() -> {
            // Run database queries in the background to prevent UI freezing
            List<Expense> monthlyExpenses = expenseDAO.getExpensesThisMonth(userId);
            double total = expenseDAO.getTotalThisMonth(userId);
            int activeDays = expenseDAO.getActiveDaysThisMonth(userId);
            List<Expense> allExpenses = expenseDAO.getExpensesByUser(userId);

            double remaining = budgetLimit - total;
            double daily = activeDays > 0 ? total / activeDays : 0.0;
            double ratio = budgetLimit > 0 ? total / budgetLimit : 0.0;
            boolean alertTriggered = budgetAlertService.isBudgetAlertTriggered();

            // ── Update UI on JavaFX thread ────────────────────────────────────
            Platform.runLater(() -> {
                view.updateKpis(total, remaining, daily, budgetLimit);
                view.updateArc(ratio, total, budgetLimit);
                view.updateCategoryChart(monthlyExpenses);
                view.updateTable(allExpenses);

                // Check budget alert
                if (!alertShownThisSession && alertTriggered) {
                    alertShownThisSession = true;
                    showBudgetAlert(total, budgetLimit, ratio);
                }
            });
        }).start();
    }

    // ════════════════════════════════════════════════════════════════════
    //  ADD EXPENSE FLOW
    // ════════════════════════════════════════════════════════════════════
    private void openAddExpenseModal() {
        AddExpenseView dialog = new AddExpenseView();

        // Apply CSS to dialog pane
        DialogPane dp = dialog.getDialogPane();
        dp.getStylesheets().add(getClass().getResource("/com/expensetracker/css/style.css").toExternalForm());

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == dialog.getSaveButtonType()) {
            String title    = dialog.getExpenseTitle();
            double amount   = dialog.getExpenseAmount();
            String category = dialog.getExpenseCategory();
            String date     = dialog.getExpenseDate();

            boolean saved = expenseDAO.addExpense(
                AuthService.getCurrentUserId(), title, amount, category, date
            );

            if (saved) {
                // Reset alert flag so it can re-trigger if new expense pushes over threshold
                alertShownThisSession = false;
                refreshDashboard();
            } else {
                showErrorAlert("Save Failed", "Could not save the expense. Please try again.");
            }
        }
    }

    // ════════════════════════════════════════════════════════════════════
    //  DELETE EXPENSE FLOW
    // ════════════════════════════════════════════════════════════════════
    private void handleDeleteExpense() {
        Expense selected = view.getExpenseTable().getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Transaction");
        confirm.setHeaderText("Delete \"" + selected.getTitle() + "\"?");
        confirm.setContentText("This action cannot be undone.");
        confirm.getDialogPane().getStylesheets()
               .add(getClass().getResource("/com/expensetracker/css/style.css").toExternalForm());

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean deleted = expenseDAO.deleteExpense(selected.getId(), AuthService.getCurrentUserId());
                if (deleted) {
                    alertShownThisSession = false;
                    refreshDashboard();
                }
            }
        });
    }

    // ════════════════════════════════════════════════════════════════════
    //  BUDGET ALERT MODAL — fires when spending >= 95% of limit
    // ════════════════════════════════════════════════════════════════════
    private void showBudgetAlert(double spent, double limit, double ratio) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("⚠ Budget Alert");
            alert.setHeaderText("You've used " + String.format("%.0f%%", ratio * 100) + " of your budget!");
            alert.setContentText(
                String.format(
                    "You have spent $%.2f of your $%.2f monthly limit.\n" +
                    "Remaining: $%.2f\n\n" +
                    "Consider reviewing your spending to stay within budget.",
                    spent, limit, limit - spent
                )
            );
            alert.getDialogPane().getStylesheets()
                 .add(getClass().getResource("/com/expensetracker/css/style.css").toExternalForm());
            alert.getDialogPane().getStyleClass().add("budget-alert-dialog");
            alert.showAndWait();
        });
    }

    // ════════════════════════════════════════════════════════════════════
    //  LOGOUT FLOW
    // ════════════════════════════════════════════════════════════════════
    private void handleLogout() {
        AuthService.logout();

        LoginView loginView = new LoginView();
        new LoginController(loginView, stage);
        Scene scene = new Scene(loginView.getRoot(), 520, 600);
        scene.getStylesheets().add(
            getClass().getResource("/com/expensetracker/css/style.css").toExternalForm()
        );
        stage.setScene(scene);
        stage.setTitle("Expense Tracker — Login");
        stage.centerOnScreen();
    }

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setTitle(title);
        alert.getDialogPane().getStylesheets()
             .add(getClass().getResource("/com/expensetracker/css/style.css").toExternalForm());
        alert.showAndWait();
    }
}
