package com.expensetracker.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Thread-safe Singleton DatabaseManager.
 * Uses double-checked locking to ensure only one Connection instance exists.
 * Automatically initializes the SQLite schema on first connection.
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:expense_tracker.db";
    private static volatile DatabaseManager instance;
    private Connection connection;

    // Private constructor — enforces Singleton
    private DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
            this.connection = DriverManager.getConnection(DB_URL);
            initializeSchema();
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Failed to initialize the database connection: " + e.getMessage(), e);
        }
    }

    /**
     * Double-checked locking Singleton accessor.
     */
    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null) {
                    instance = new DatabaseManager();
                }
            }
        }
        return instance;
    }

    /**
     * Returns the active JDBC connection, reconnecting if necessary.
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get database connection: " + e.getMessage(), e);
        }
        return connection;
    }

    /**
     * Initializes the database schema on first startup.
     * Creates users and expenses tables with relational constraints.
     */
    private void initializeSchema() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            // Enable foreign key enforcement
            stmt.execute("PRAGMA foreign_keys = ON;");

            // Users table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
                    username            TEXT    NOT NULL UNIQUE,
                    password_hash       TEXT    NOT NULL,
                    monthly_budget_limit REAL   NOT NULL DEFAULT 0.0
                );
            """);

            // Expenses table — user_id FK references users(id)
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS expenses (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id     INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                    title       TEXT    NOT NULL,
                    amount      REAL    NOT NULL,
                    category    TEXT    NOT NULL,
                    date        TEXT    NOT NULL
                );
            """);
        }
    }

    /**
     * Closes the connection gracefully (call on app shutdown).
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing DB connection: " + e.getMessage());
        }
    }
}
