# 💳 Expense Tracker — JavaFX + AtlantaFX

A production-grade desktop expense tracking application built with **JavaFX 21**, **AtlantaFX PrimerDark** theme, **SQLite**, and **BCrypt** authentication.

---

## 🏗️ Project Structure

```
ExpenseTracker/
├── pom.xml
└── src/main/
    ├── java/
    │   ├── module-info.java
    │   └── com/expensetracker/
    │       ├── MainApp.java                     ← Entry point
    │       ├── model/
    │       │   ├── User.java
    │       │   └── Expense.java
    │       ├── database/
    │       │   ├── DatabaseManager.java          ← Singleton (double-checked locking)
    │       │   ├── UserDAO.java                  ← BCrypt auth + user ops
    │       │   └── ExpenseDAO.java               ← User-scoped expense queries
    │       ├── service/
    │       │   ├── AuthService.java              ← Global session state
    │       │   └── BudgetAlertService.java       ← 95% threshold evaluator
    │       ├── controller/
    │       │   ├── LoginController.java
    │       │   ├── RegisterController.java
    │       │   └── DashboardController.java
    │       └── view/
    │           ├── LoginView.java
    │           ├── RegisterView.java
    │           ├── DashboardView.java            ← Sidebar, KPIs, arc, chart, table
    │           └── AddExpenseView.java           ← Modal dialog
    └── resources/
        └── com/expensetracker/css/
            └── style.css                        ← Custom dark theme CSS
```

---

## 🚀 How to Run in IntelliJ IDEA

### Prerequisites
- **Java 21+** (already installed ✅)
- **IntelliJ IDEA** (Community or Ultimate)
- Internet connection for Maven to download dependencies

### Steps

1. **Open the project**
   - Launch IntelliJ IDEA
   - `File → Open` → Navigate to `ExpenseTracker/` folder
   - Select `pom.xml` → Click **"Open as Project"**

2. **Wait for Maven sync**
   - IntelliJ will auto-detect the Maven project
   - Watch the bottom status bar — it will download all dependencies
   - This takes ~1–2 minutes on first open

3. **Run the application**
   - Navigate to `src/main/java/com/expensetracker/MainApp.java`
   - Right-click → **Run 'MainApp.main()'**
   - Or press `Shift+F10` after opening `MainApp.java`

4. **Alternatively — use the Maven plugin**
   - Open the **Maven** panel (right sidebar)
   - `Plugins → javafx → javafx:run`

---

## 🔐 First-Time Use

1. The app opens on the **Login** screen
2. Click **"Don't have an account? Create one"**
3. Register with a username, password, and optional monthly budget
4. Log in — the dashboard loads with your data

---

## 🎯 Features

| Feature | Implementation |
|---|---|
| Secure auth | BCrypt (cost factor 12) — raw passwords never stored |
| Database | SQLite via Singleton `DatabaseManager` (double-checked locking) |
| Session | `AuthService` global state layer |
| Dashboard KPIs | Total spent, remaining budget, daily average, budget limit |
| Arc progress meter | Canvas-rendered, colour-shifts at 75% → 95% → 100% |
| Category donut chart | JavaFX `PieChart` with custom colour palette |
| Expense table | `TableView` scoped strictly to `user_id` |
| Budget alert | Non-blocking modal fires at ≥95% of monthly limit |
| Multi-user | Each user sees only their own data |
| Theme | AtlantaFX `PrimerDark` + custom glassmorphism CSS |

---

## 🛠️ Tech Stack

- **Java 21** + **JavaFX 21.0.2**
- **AtlantaFX 2.0.1** (PrimerDark theme)
- **SQLite** via `org.xerial:sqlite-jdbc:3.45.2.0`
- **jBCrypt 0.4** for password hashing
- **Ikonli** for icon font support
- **Maven** for dependency management

---

## ⚙️ Database

The SQLite database file `expense_tracker.db` is automatically created in the **directory where you run the application** (usually the project root in IntelliJ).

Schema is auto-initialized on startup — no manual SQL needed.

```sql
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS users (
    id                   INTEGER PRIMARY KEY AUTOINCREMENT,
    username             TEXT    NOT NULL UNIQUE,
    password_hash        TEXT    NOT NULL,
    monthly_budget_limit REAL    NOT NULL DEFAULT 0.0
);

CREATE TABLE IF NOT EXISTS expenses (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id  INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title    TEXT    NOT NULL,
    amount   REAL    NOT NULL,
    category TEXT    NOT NULL,
    date     TEXT    NOT NULL
);
```
