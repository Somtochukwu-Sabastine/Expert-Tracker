package com.expensetracker.database;

import com.expensetracker.model.Expense;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for all expense-related database operations.
 * All queries are strictly scoped to a specific user_id for data isolation.
 */
public class ExpenseDAO {

    private final Connection connection;

    public ExpenseDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Inserts a new expense, automatically binding the logged-in user's ID.
     */
    public boolean addExpense(int userId, String title, double amount, String category, String date) {
        String sql = "INSERT INTO expenses (user_id, title, amount, category, date) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, title);
            ps.setDouble(3, amount);
            ps.setString(4, category);
            ps.setString(5, date);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Add expense error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns all expenses for a given user, ordered by date descending.
     */
    public List<Expense> getExpensesByUser(int userId) {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT id, user_id, title, amount, category, date FROM expenses WHERE user_id = ? ORDER BY date DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    expenses.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Get expenses error: " + e.getMessage());
        }
        return expenses;
    }

    /**
     * Returns expenses for the current calendar month for a given user.
     */
    public List<Expense> getExpensesThisMonth(int userId) {
        List<Expense> expenses = new ArrayList<>();
        String sql = """
            SELECT id, user_id, title, amount, category, date
            FROM expenses
            WHERE user_id = ?
              AND strftime('%Y-%m', date) = strftime('%Y-%m', 'now')
            ORDER BY date DESC
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    expenses.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Get monthly expenses error: " + e.getMessage());
        }
        return expenses;
    }

    /**
     * Computes the total amount spent this month for a user.
     */
    public double getTotalThisMonth(int userId) {
        String sql = """
            SELECT COALESCE(SUM(amount), 0)
            FROM expenses
            WHERE user_id = ?
              AND strftime('%Y-%m', date) = strftime('%Y-%m', 'now')
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Total month query error: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * Returns the number of days in the current month that have at least one expense.
     */
    public int getActiveDaysThisMonth(int userId) {
        String sql = """
            SELECT COUNT(DISTINCT date)
            FROM expenses
            WHERE user_id = ?
              AND strftime('%Y-%m', date) = strftime('%Y-%m', 'now')
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Active days query error: " + e.getMessage());
        }
        return 1;
    }

    /**
     * Deletes an expense by ID, only if it belongs to the current user (security guard).
     */
    public boolean deleteExpense(int expenseId, int userId) {
        String sql = "DELETE FROM expenses WHERE id = ? AND user_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, expenseId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Delete expense error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Maps a ResultSet row to an Expense object.
     */
    private Expense mapRow(ResultSet rs) throws SQLException {
        return new Expense(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("title"),
            rs.getDouble("amount"),
            rs.getString("category"),
            rs.getString("date")
        );
    }
}
