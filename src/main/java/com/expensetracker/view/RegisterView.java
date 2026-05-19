package com.expensetracker.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Registration screen view — matches the dark card aesthetic of LoginView.
 */
public class RegisterView {

    private final BorderPane root;
    private final TextField usernameField;
    private final PasswordField passwordField;
    private final PasswordField confirmPasswordField;
    private final TextField budgetField;
    private final Button registerButton;
    private final Hyperlink loginLink;
    private final Label errorLabel;
    private final Label successLabel;

    public RegisterView() {
        root = new BorderPane();

        VBox card = new VBox(18);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(460);
        card.setPadding(new Insets(44, 48, 44, 48));
        card.setAlignment(Pos.TOP_LEFT);

        // ── Header ───────────────────────────────────────────────────────
        Label logo = new Label("💳");
        logo.getStyleClass().add("auth-logo");

        Label title = new Label("Create Account");
        title.getStyleClass().add("auth-title");

        Label subtitle = new Label("Start tracking your expenses today");
        subtitle.getStyleClass().add("auth-subtitle");

        VBox header = new VBox(6, logo, title, subtitle);

        // ── Username ─────────────────────────────────────────────────────
        Label usernameLabel = new Label("Username");
        usernameLabel.getStyleClass().add("field-label");
        usernameField = new TextField();
        usernameField.setPromptText("Choose a username (min. 3 chars)");
        usernameField.getStyleClass().add("auth-field");
        VBox usernameBox = new VBox(6, usernameLabel, usernameField);

        // ── Password ─────────────────────────────────────────────────────
        Label passwordLabel = new Label("Password");
        passwordLabel.getStyleClass().add("field-label");
        passwordField = new PasswordField();
        passwordField.setPromptText("Min. 6 characters");
        passwordField.getStyleClass().add("auth-field");
        VBox passwordBox = new VBox(6, passwordLabel, passwordField);

        // ── Confirm Password ──────────────────────────────────────────────
        Label confirmLabel = new Label("Confirm Password");
        confirmLabel.getStyleClass().add("field-label");
        confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Re-enter your password");
        confirmPasswordField.getStyleClass().add("auth-field");
        VBox confirmBox = new VBox(6, confirmLabel, confirmPasswordField);

        // ── Monthly Budget ────────────────────────────────────────────────
        Label budgetLabel = new Label("Monthly Budget Limit ($)");
        budgetLabel.getStyleClass().add("field-label");
        budgetField = new TextField();
        budgetField.setPromptText("e.g. 2000.00  (optional)");
        budgetField.getStyleClass().add("auth-field");
        VBox budgetBox = new VBox(6, budgetLabel, budgetField);

        // ── Feedback Labels ───────────────────────────────────────────────
        errorLabel = new Label("");
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        successLabel = new Label("");
        successLabel.getStyleClass().add("success-label");
        successLabel.setVisible(false);
        successLabel.setManaged(false);

        // ── Register Button ────────────────────────────────────────────────
        registerButton = new Button("Create Account");
        registerButton.getStyleClass().add("btn-primary");
        registerButton.setMaxWidth(Double.MAX_VALUE);

        Separator sep = new Separator();
        sep.getStyleClass().add("auth-separator");

        loginLink = new Hyperlink("Already have an account? Sign in");
        loginLink.getStyleClass().add("auth-link");
        HBox linkRow = new HBox(loginLink);
        linkRow.setAlignment(Pos.CENTER);

        card.getChildren().addAll(
            header, usernameBox, passwordBox, confirmBox, budgetBox,
            errorLabel, successLabel, registerButton, sep, linkRow
        );

        StackPane centerPane = new StackPane(card);
        centerPane.getStyleClass().add("auth-root");
        root.setCenter(centerPane);
    }

    public BorderPane getRoot() { return root; }
    public TextField getUsernameField() { return usernameField; }
    public PasswordField getPasswordField() { return passwordField; }
    public PasswordField getConfirmPasswordField() { return confirmPasswordField; }
    public TextField getBudgetField() { return budgetField; }
    public Button getRegisterButton() { return registerButton; }
    public Hyperlink getLoginLink() { return loginLink; }

    public void showError(String message) {
        successLabel.setVisible(false);
        successLabel.setManaged(false);
        errorLabel.setText("⚠  " + message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    public void showSuccess(String message) {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        successLabel.setText("✓  " + message);
        successLabel.setVisible(true);
        successLabel.setManaged(true);
    }

    public void setLoading(boolean loading) {
        registerButton.setDisable(loading);
        registerButton.setText(loading ? "Creating account..." : "Create Account");
    }
}
