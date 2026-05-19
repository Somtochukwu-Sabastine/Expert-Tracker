package com.expensetracker.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;

/**
 * Add Expense modal overlay view.
 * Displayed as a dialog window over the dashboard.
 */
public class AddExpenseView extends Dialog<ButtonType> {

    private final TextField titleField;
    private final TextField amountField;
    private final ComboBox<String> categoryCombo;
    private final DatePicker datePicker;
    private final Label errorLabel;
    private final ButtonType saveButtonType;

    public static final String[] CATEGORIES = {
        "Dining", "Rent", "Transport", "Utilities",
        "Groceries", "Entertainment", "Healthcare",
        "Shopping", "Education", "Other"
    };

    public AddExpenseView() {
        setTitle("Add New Expense");
        setHeaderText(null);
        getDialogPane().getStyleClass().add("expense-dialog");

        // ── Form fields ──────────────────────────────────────────────────
        Label titleLabel = new Label("Description *");
        titleLabel.getStyleClass().add("field-label");
        titleField = new TextField();
        titleField.setPromptText("e.g. Lunch at restaurant");
        titleField.getStyleClass().add("auth-field");
        VBox titleBox = new VBox(6, titleLabel, titleField);

        Label amountLabel = new Label("Amount ($) *");
        amountLabel.getStyleClass().add("field-label");
        amountField = new TextField();
        amountField.setPromptText("e.g. 24.99");
        amountField.getStyleClass().add("auth-field");
        VBox amountBox = new VBox(6, amountLabel, amountField);

        Label categoryLabel = new Label("Category *");
        categoryLabel.getStyleClass().add("field-label");
        categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll(CATEGORIES);
        categoryCombo.setValue("Dining");
        categoryCombo.getStyleClass().add("auth-field");
        categoryCombo.setMaxWidth(Double.MAX_VALUE);
        VBox categoryBox = new VBox(6, categoryLabel, categoryCombo);

        Label dateLabel = new Label("Date *");
        dateLabel.getStyleClass().add("field-label");
        datePicker = new DatePicker(LocalDate.now());
        datePicker.getStyleClass().add("auth-field");
        datePicker.setMaxWidth(Double.MAX_VALUE);
        VBox dateBox = new VBox(6, dateLabel, datePicker);

        // ── Error label ───────────────────────────────────────────────────
        errorLabel = new Label("");
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        errorLabel.setWrapText(true);

        // ── Layout ────────────────────────────────────────────────────────
        // Amount and category side by side
        HBox row2 = new HBox(16, amountBox, categoryBox);
        HBox.setHgrow(amountBox, Priority.ALWAYS);
        HBox.setHgrow(categoryBox, Priority.ALWAYS);

        VBox formContent = new VBox(16, titleBox, row2, dateBox, errorLabel);
        formContent.setPadding(new Insets(24, 28, 8, 28));
        formContent.setMinWidth(440);

        getDialogPane().setContent(formContent);

        // ── Buttons ────────────────────────────────────────────────────────
        saveButtonType = new ButtonType("Save Expense", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, cancelType);

        // Style the save button
        Button saveBtn = (Button) getDialogPane().lookupButton(saveButtonType);
        saveBtn.getStyleClass().add("btn-primary");

        Button cancelBtn = (Button) getDialogPane().lookupButton(cancelType);
        cancelBtn.getStyleClass().add("btn-secondary");

        // Prevent dialog from closing on save (validation runs in controller)
        saveBtn.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            if (!isValid()) event.consume();
        });
    }

    private boolean isValid() {
        String title = titleField.getText().trim();
        String amountText = amountField.getText().trim();

        if (title.isEmpty()) {
            showError("Description cannot be empty.");
            return false;
        }
        if (amountText.isEmpty()) {
            showError("Amount cannot be empty.");
            return false;
        }
        try {
            double amount = Double.parseDouble(amountText);
            if (amount <= 0) { showError("Amount must be greater than zero."); return false; }
        } catch (NumberFormatException e) {
            showError("Please enter a valid numeric amount.");
            return false;
        }
        if (datePicker.getValue() == null) {
            showError("Please select a valid date.");
            return false;
        }
        clearError();
        return true;
    }

    public void showError(String message) {
        errorLabel.setText("⚠  " + message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    public void clearError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    // ── Getters ────────────────────────────────────────────────────────────
    public String getExpenseTitle() { return titleField.getText().trim(); }
    public double getExpenseAmount() { return Double.parseDouble(amountField.getText().trim()); }
    public String getExpenseCategory() { return categoryCombo.getValue(); }
    public String getExpenseDate() { return datePicker.getValue().toString(); }
    public ButtonType getSaveButtonType() { return saveButtonType; }
}
