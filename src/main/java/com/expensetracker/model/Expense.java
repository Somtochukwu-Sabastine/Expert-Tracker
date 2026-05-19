package com.expensetracker.model;

/**
 * Model class representing an expense transaction.
 */
public class Expense {

    private int id;
    private int userId;
    private String title;
    private double amount;
    private String category;
    private String date; // stored as ISO-8601 string: YYYY-MM-DD

    public Expense() {}

    public Expense(int id, int userId, String title, double amount, String category, String date) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    @Override
    public String toString() {
        return "Expense{id=" + id + ", title='" + title + "', amount=" + amount + ", category='" + category + "', date='" + date + "'}";
    }
}
