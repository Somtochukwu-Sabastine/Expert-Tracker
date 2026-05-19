package com.expensetracker.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/**
 * Login screen view — dark glassmorphism card layout.
 */
public class LoginView {

    private final BorderPane root;
    private final TextField usernameField;
    private final PasswordField passwordField;
    private final Button loginButton;
    private final Hyperlink registerLink;
    private final Label errorLabel;
    private final Label titleLabel;

    public LoginView() {
        root = new BorderPane();
        root.getStyleClass().add("auth-root");

        // ── Card Container ──────────────────────────────────────────────
        VBox card = new VBox(20);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(440);
        card.setPadding(new Insets(48, 48, 48, 48));
        card.setAlignment(Pos.TOP_LEFT);

        // ── Logo / Branding ─────────────────────────────────────────────
        Label logo = new Label("💳");
        logo.getStyleClass().add("auth-logo");

        titleLabel = new Label("Welcome Back");
        titleLabel.getStyleClass().add("auth-title");

        Label subtitle = new Label("Sign in to your Expense Tracker account");
        subtitle.getStyleClass().add("auth-subtitle");

        VBox header = new VBox(6, logo, titleLabel, subtitle);
        header.setAlignment(Pos.TOP_LEFT);

        // ── Username Field ───────────────────────────────────────────────
        Label usernameLabel = new Label("Username");
        usernameLabel.getStyleClass().add("field-label");
        usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.getStyleClass().add("auth-field");

        VBox usernameBox = new VBox(6, usernameLabel, usernameField);

        // ── Password Field ───────────────────────────────────────────────
        Label passwordLabel = new Label("Password");
        passwordLabel.getStyleClass().add("field-label");
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.getStyleClass().add("auth-field");

        VBox passwordBox = new VBox(6, passwordLabel, passwordField);

        // ── Error Label ──────────────────────────────────────────────────
        errorLabel = new Label("");
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // ── Login Button ─────────────────────────────────────────────────
        loginButton = new Button("Sign In");
        loginButton.getStyleClass().add("btn-primary");
        loginButton.setMaxWidth(Double.MAX_VALUE);

        // ── Register Link ─────────────────────────────────────────────────
        registerLink = new Hyperlink("Don't have an account? Create one");
        registerLink.getStyleClass().add("auth-link");

        HBox linkRow = new HBox(registerLink);
        linkRow.setAlignment(Pos.CENTER);

        // ── Divider ──────────────────────────────────────────────────────
        Separator sep = new Separator();
        sep.getStyleClass().add("auth-separator");

        card.getChildren().addAll(header, usernameBox, passwordBox, errorLabel, loginButton, sep, linkRow);

        BorderPane.setAlignment(card, Pos.CENTER);
        root.setCenter(card);
        BorderPane.setMargin(card, new Insets(0));

        // Center the card perfectly
        StackPane centerPane = new StackPane(card);
        centerPane.getStyleClass().add("auth-root");
        root.setCenter(centerPane);
    }

    public BorderPane getRoot() { return root; }
    public TextField getUsernameField() { return usernameField; }
    public PasswordField getPasswordField() { return passwordField; }
    public Button getLoginButton() { return loginButton; }
    public Hyperlink getRegisterLink() { return registerLink; }

    public void showError(String message) {
        errorLabel.setText("⚠  " + message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    public void clearError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    public void setLoading(boolean loading) {
        loginButton.setDisable(loading);
        loginButton.setText(loading ? "Signing in..." : "Sign In");
    }
}
