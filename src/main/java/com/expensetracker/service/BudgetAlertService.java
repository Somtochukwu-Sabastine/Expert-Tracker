package com.expensetracker.service;

import com.expensetracker.database.ExpenseDAO;

/**
 * Budget alert evaluator utility.
 * Computes current monthly spend against the user's budget limit
 * and triggers a 95% threshold warning when breached.
 */
public class BudgetAlertService {

    private static final double ALERT_THRESHOLD = 0.95;
    private final ExpenseDAO expenseDAO;

    public BudgetAlertService() {
        this.expenseDAO = new ExpenseDAO();
    }

    /**
     * Returns true if the user's monthly spend has reached or exceeded 95% of their budget limit.
     */
    public boolean isBudgetAlertTriggered() {
        if (!AuthService.isLoggedIn()) return false;

        double limit = AuthService.getCurrentUser().getMonthlyBudgetLimit();
        if (limit <= 0) return false;

        double spent = expenseDAO.getTotalThisMonth(AuthService.getCurrentUserId());
        return spent >= (limit * ALERT_THRESHOLD);
    }

    /**
     * Returns the current spending percentage (0.0 – 1.0+) relative to the budget limit.
     */
    public double getSpendingRatio() {
        if (!AuthService.isLoggedIn()) return 0.0;
        double limit = AuthService.getCurrentUser().getMonthlyBudgetLimit();
        if (limit <= 0) return 0.0;
        double spent = expenseDAO.getTotalThisMonth(AuthService.getCurrentUserId());
        return spent / limit;
    }

    /**
     * Returns the absolute amount spent this month.
     */
    public double getSpentAmount() {
        if (!AuthService.isLoggedIn()) return 0.0;
        return expenseDAO.getTotalThisMonth(AuthService.getCurrentUserId());
    }

    /**
     * Returns the remaining budget (can be negative if over budget).
     */
    public double getRemainingBudget() {
        if (!AuthService.isLoggedIn()) return 0.0;
        double limit = AuthService.getCurrentUser().getMonthlyBudgetLimit();
        return limit - getSpentAmount();
    }
}
