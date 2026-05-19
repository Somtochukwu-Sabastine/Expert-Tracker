package com.expensetracker.model;

/**
 * Model class representing a registered user.
 */
public class User {

    private int id;
    private String username;
    private String passwordHash;
    private double monthlyBudgetLimit;

    public User() {}

    public User(int id, String username, String passwordHash, double monthlyBudgetLimit) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.monthlyBudgetLimit = monthlyBudgetLimit;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public double getMonthlyBudgetLimit() { return monthlyBudgetLimit; }
    public void setMonthlyBudgetLimit(double monthlyBudgetLimit) { this.monthlyBudgetLimit = monthlyBudgetLimit; }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', budget=" + monthlyBudgetLimit + "}";
    }
}
