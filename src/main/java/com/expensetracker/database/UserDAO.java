package com.expensetracker.database;

import com.expensetracker.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

/**
 * Data Access Object for all user-related database operations.
 * BCrypt is used exclusively — raw passwords are never stored or compared directly.
 */
public class UserDAO {

    private final Connection connection;

    public UserDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Registers a new user with a BCrypt-hashed password.
     * @return true if registration succeeded, false if username is taken.
     */
    public boolean registerUser(String username, String rawPassword, double budgetLimit) {
        String sql = "INSERT INTO users (username, password_hash, monthly_budget_limit) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            String hash = BCrypt.hashpw(rawPassword, BCrypt.gensalt(12));
            ps.setString(1, username);
            ps.setString(2, hash);
            ps.setDouble(3, budgetLimit);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            // SQLITE_CONSTRAINT = username already exists
            System.err.println("Registration error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Authenticates a user by verifying the raw password against the stored BCrypt hash.
     * @return the User object on success, null on failure.
     */
    public User authenticateUser(String username, String rawPassword) {
        String sql = "SELECT id, username, password_hash, monthly_budget_limit FROM users WHERE username = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (BCrypt.checkpw(rawPassword, storedHash)) {
                        User user = new User();
                        user.setId(rs.getInt("id"));
                        user.setUsername(rs.getString("username"));
                        user.setPasswordHash(storedHash);
                        user.setMonthlyBudgetLimit(rs.getDouble("monthly_budget_limit"));
                        return user;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Authentication error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Updates the monthly budget limit for a given user.
     */
    public boolean updateBudgetLimit(int userId, double newLimit) {
        String sql = "UPDATE users SET monthly_budget_limit = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDouble(1, newLimit);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Budget update error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Fetches a fresh User record by ID (used to refresh session state).
     */
    public User getUserById(int userId) {
        String sql = "SELECT id, username, password_hash, monthly_budget_limit FROM users WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getDouble("monthly_budget_limit")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Get user error: " + e.getMessage());
        }
        return null;
    }
}
