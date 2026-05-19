package com.expensetracker.view;

import com.expensetracker.model.Expense;
import com.expensetracker.service.AuthService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.text.TextAlignment;

import java.util.List;

/**
 * Main Dashboard View.
 * Contains: Sidebar nav, KPI cards, arc progress meter,
 * category donut chart, and the expense transaction table.
 */
public class DashboardView {

    private final BorderPane root;

    // ── Sidebar nav buttons ──────────────────────────────────────────────
    private Button navDashboard;
    private Button navAddExpense;
    private Button navLogout;

    // ── KPI card labels ──────────────────────────────────────────────────
    private Label totalExpensesValue;
    private Label remainingBalanceValue;
    private Label dailyAverageValue;
    private Label budgetLimitValue;
    private Label usernameLabel;
    private Label monthLabel;

    // ── Arc progress ─────────────────────────────────────────────────────
    private Canvas arcCanvas;
    private Label arcPercentLabel;
    private Label arcSpentLabel;
    private Label arcLimitLabel;

    // ── Category chart ───────────────────────────────────────────────────
    private PieChart categoryChart;

    // ── Transaction table ─────────────────────────────────────────────────
    private TableView<Expense> expenseTable;
    private ObservableList<Expense> expenseData;
    private Button deleteButton;

    public DashboardView() {
        root = new BorderPane();
        root.getStyleClass().add("dashboard-root");

        root.setLeft(buildSidebar());
        root.setCenter(buildMainContent());
    }

    // ════════════════════════════════════════════════════════════════════
    //  SIDEBAR
    // ════════════════════════════════════════════════════════════════════
    private VBox buildSidebar() {
        VBox sidebar = new VBox();
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(72);
        sidebar.setAlignment(Pos.TOP_CENTER);
        sidebar.setPadding(new Insets(24, 0, 24, 0));
        sidebar.setSpacing(8);

        // App logo mark
        Label logoMark = new Label("💳");
        logoMark.getStyleClass().add("sidebar-logo");
        VBox.setMargin(logoMark, new Insets(0, 0, 24, 0));

        navDashboard = buildNavButton("📊", "Dashboard");
        navDashboard.getStyleClass().add("nav-active");

        navAddExpense = buildNavButton("➕", "Add Expense");

        // Spacer pushes logout to bottom
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        navLogout = buildNavButton("🚪", "Logout");
        navLogout.getStyleClass().add("nav-logout");

        sidebar.getChildren().addAll(logoMark, navDashboard, navAddExpense, spacer, navLogout);
        return sidebar;
    }

    private Button buildNavButton(String icon, String tooltip) {
        Button btn = new Button(icon);
        btn.getStyleClass().add("nav-btn");
        btn.setTooltip(new Tooltip(tooltip));
        btn.setPrefSize(52, 52);
        btn.setMinSize(52, 52);
        return btn;
    }

    // ════════════════════════════════════════════════════════════════════
    //  MAIN CONTENT AREA
    // ════════════════════════════════════════════════════════════════════
    private ScrollPane buildMainContent() {
        VBox content = new VBox(24);
        content.getStyleClass().add("main-content");
        content.setPadding(new Insets(32, 32, 32, 32));

        content.getChildren().addAll(
            buildHeader(),
            buildKpiRow(),
            buildChartsRow(),
            buildTransactionSection()
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("dashboard-scroll");
        return scrollPane;
    }

    // ── Header ───────────────────────────────────────────────────────────
    private HBox buildHeader() {
        usernameLabel = new Label("Hi, " + AuthService.getCurrentUser().getUsername() + " 👋");
        usernameLabel.getStyleClass().add("dashboard-greeting");

        monthLabel = new Label(getCurrentMonthLabel());
        monthLabel.getStyleClass().add("dashboard-month");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox();
        VBox leftStack = new VBox(4, usernameLabel, monthLabel);
        header.getChildren().addAll(leftStack, spacer);
        return header;
    }

    private String getCurrentMonthLabel() {
        java.time.LocalDate now = java.time.LocalDate.now();
        return now.getMonth().getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH)
               + " " + now.getYear() + " Overview";
    }

    // ── KPI Cards Row ─────────────────────────────────────────────────────
    private HBox buildKpiRow() {
        totalExpensesValue  = new Label("$0.00");
        remainingBalanceValue = new Label("$0.00");
        dailyAverageValue   = new Label("$0.00");
        budgetLimitValue    = new Label("$0.00");

        HBox row = new HBox(16);
        row.getChildren().addAll(
            buildKpiCard("💸", "Total This Month",   totalExpensesValue,   "kpi-red"),
            buildKpiCard("💰", "Remaining Balance",  remainingBalanceValue, "kpi-green"),
            buildKpiCard("📅", "Daily Average",      dailyAverageValue,    "kpi-blue"),
            buildKpiCard("🎯", "Budget Limit",        budgetLimitValue,     "kpi-purple")
        );
        for (javafx.scene.Node n : row.getChildren()) {
            HBox.setHgrow(n, Priority.ALWAYS);
        }
        return row;
    }

    private VBox buildKpiCard(String icon, String title, Label valueLabel, String accentClass) {
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("kpi-icon");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("kpi-title");

        valueLabel.getStyleClass().addAll("kpi-value", accentClass);

        VBox card = new VBox(8, iconLabel, titleLabel, valueLabel);
        card.getStyleClass().add("kpi-card");
        card.setPadding(new Insets(20, 20, 20, 20));
        card.setMinWidth(0);
        return card;
    }

    // ── Charts Row ────────────────────────────────────────────────────────
    private HBox buildChartsRow() {
        HBox row = new HBox(16);

        // Arc progress panel
        VBox arcPanel = buildArcPanel();
        arcPanel.setPrefWidth(280);
        arcPanel.setMinWidth(260);

        // Category donut chart panel
        VBox chartPanel = buildChartPanel();
        HBox.setHgrow(chartPanel, Priority.ALWAYS);

        row.getChildren().addAll(arcPanel, chartPanel);
        return row;
    }

    private VBox buildArcPanel() {
        VBox panel = new VBox(12);
        panel.getStyleClass().add("panel-card");
        panel.setPadding(new Insets(24));
        panel.setAlignment(Pos.TOP_CENTER);

        Label panelTitle = new Label("Budget Usage");
        panelTitle.getStyleClass().add("panel-title");

        // Arc canvas (250×250)
        arcCanvas = new Canvas(220, 220);
        drawArc(0.0);

        arcPercentLabel = new Label("0%");
        arcPercentLabel.getStyleClass().add("arc-percent");

        arcSpentLabel = new Label("$0 spent");
        arcSpentLabel.getStyleClass().add("arc-meta");

        arcLimitLabel = new Label("of $0 limit");
        arcLimitLabel.getStyleClass().add("arc-meta");

        StackPane arcStack = new StackPane();
        VBox arcLabels = new VBox(2, arcPercentLabel, arcSpentLabel, arcLimitLabel);
        arcLabels.setAlignment(Pos.CENTER);
        arcStack.getChildren().addAll(arcCanvas, arcLabels);

        panel.getChildren().addAll(panelTitle, arcStack);
        return panel;
    }

    private VBox buildChartPanel() {
        VBox panel = new VBox(12);
        panel.getStyleClass().add("panel-card");
        panel.setPadding(new Insets(24));

        Label panelTitle = new Label("Spending by Category");
        panelTitle.getStyleClass().add("panel-title");

        categoryChart = new PieChart();
        categoryChart.getStyleClass().add("donut-chart");
        categoryChart.setLegendVisible(true);
        categoryChart.setLabelsVisible(false);
        categoryChart.setAnimated(true);
        categoryChart.setPrefHeight(220);
        VBox.setVgrow(categoryChart, Priority.ALWAYS);

        panel.getChildren().addAll(panelTitle, categoryChart);
        return panel;
    }

    // ── Transaction Table ─────────────────────────────────────────────────
    private VBox buildTransactionSection() {
        VBox section = new VBox(12);
        section.getStyleClass().add("panel-card");
        section.setPadding(new Insets(24));

        // Section header
        Label sectionTitle = new Label("Recent Transactions");
        sectionTitle.getStyleClass().add("panel-title");

        deleteButton = new Button("🗑  Delete Selected");
        deleteButton.getStyleClass().add("btn-danger");
        deleteButton.setDisable(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox sectionHeader = new HBox(sectionTitle, spacer, deleteButton);
        sectionHeader.setAlignment(Pos.CENTER_LEFT);

        // Table
        expenseData = FXCollections.observableArrayList();
        expenseTable = new TableView<>(expenseData);
        expenseTable.getStyleClass().add("expense-table");
        expenseTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        expenseTable.setPrefHeight(300);
        expenseTable.setPlaceholder(new Label("No transactions yet. Add your first expense!"));

        TableColumn<Expense, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setMaxWidth(120);
        dateCol.setMinWidth(100);

        TableColumn<Expense, String> titleCol = new TableColumn<>("Description");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Expense, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        categoryCol.setMaxWidth(140);
        categoryCol.setMinWidth(110);

        TableColumn<Expense, Double> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountCol.setMaxWidth(120);
        amountCol.setMinWidth(100);
        amountCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setGraphic(null); }
                else {
                    setText(String.format("$%.2f", item));
                    getStyleClass().add("amount-cell");
                }
            }
        });

        expenseTable.getColumns().addAll(dateCol, titleCol, categoryCol, amountCol);

        // Enable delete button when a row is selected
        expenseTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> deleteButton.setDisable(newVal == null)
        );

        section.getChildren().addAll(sectionHeader, expenseTable);
        return section;
    }

    // ════════════════════════════════════════════════════════════════════
    //  ARC PROGRESS METER RENDERER
    // ════════════════════════════════════════════════════════════════════
    public void drawArc(double ratio) {
        GraphicsContext gc = arcCanvas.getGraphicsContext2D();
        double w = arcCanvas.getWidth();
        double h = arcCanvas.getHeight();
        double cx = w / 2.0;
        double cy = h / 2.0;
        double outerR = 95;
        double strokeW = 18;

        gc.clearRect(0, 0, w, h);

        // Track (background arc)
        gc.setStroke(Color.web("#2a2d3e"));
        gc.setLineWidth(strokeW);
        gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        gc.strokeArc(cx - outerR, cy - outerR, outerR * 2, outerR * 2,
                     -210, 240, javafx.scene.shape.ArcType.OPEN);

        // Progress arc — colour shifts red when near limit
        double clampedRatio = Math.min(ratio, 1.0);
        Color progressColor;
        if (ratio >= 1.0)       progressColor = Color.web("#ff0844");
        else if (ratio >= 0.95) progressColor = Color.web("#ffb199");
        else if (ratio >= 0.75) progressColor = Color.web("#fee140");
        else                     progressColor = Color.web("#00f2fe");

        gc.setStroke(progressColor);
        double sweep = clampedRatio * 240;
        gc.strokeArc(cx - outerR, cy - outerR, outerR * 2, outerR * 2,
                     30, -sweep, javafx.scene.shape.ArcType.OPEN);
    }

    // ════════════════════════════════════════════════════════════════════
    //  UPDATE METHODS (called by controller)
    // ════════════════════════════════════════════════════════════════════
    public void updateKpis(double total, double remaining, double daily, double budget) {
        totalExpensesValue.setText(String.format("$%.2f", total));
        remainingBalanceValue.setText(String.format("$%.2f", remaining));
        dailyAverageValue.setText(String.format("$%.2f", daily));
        budgetLimitValue.setText(String.format("$%.2f", budget));

        // Colour code remaining balance
        remainingBalanceValue.getStyleClass().removeAll("kpi-green", "kpi-red");
        remainingBalanceValue.getStyleClass().add(remaining >= 0 ? "kpi-green" : "kpi-red");
    }

    public void updateArc(double ratio, double spent, double limit) {
        drawArc(ratio);
        arcPercentLabel.setText(String.format("%.0f%%", Math.min(ratio * 100, 999)));
        arcSpentLabel.setText(String.format("$%.2f spent", spent));
        arcLimitLabel.setText(String.format("of $%.2f limit", limit));
    }

    public void updateCategoryChart(List<Expense> expenses) {
        java.util.Map<String, Double> categoryTotals = new java.util.TreeMap<>();
        for (Expense e : expenses) {
            categoryTotals.merge(e.getCategory(), e.getAmount(), Double::sum);
        }
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        categoryTotals.forEach((cat, amount) ->
            pieData.add(new PieChart.Data(String.format("%s ($%.0f)", cat, amount), amount))
        );
        categoryChart.setData(pieData);

        // Apply donut hole effect via CSS — add colour classes
        String[] colours = {"#00f2fe", "#4facfe", "#f093fb", "#f5576c", "#43e97b", "#fa709a", "#fee140"};
        int i = 0;
        for (PieChart.Data data : categoryChart.getData()) {
            final int colorIndex = i % colours.length;
            if (data.getNode() != null) {
                data.getNode().setStyle("-fx-pie-color: " + colours[colorIndex] + ";");
            } else {
                data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                    if (newNode != null) {
                        newNode.setStyle("-fx-pie-color: " + colours[colorIndex] + ";");
                    }
                });
            }
            i++;
        }
    }

    public void updateTable(List<Expense> expenses) {
        expenseData.setAll(expenses);
    }

    // ── Getters for controller binding ───────────────────────────────────
    public BorderPane getRoot() { return root; }
    public Button getNavDashboard() { return navDashboard; }
    public Button getNavAddExpense() { return navAddExpense; }
    public Button getNavLogout() { return navLogout; }
    public Button getDeleteButton() { return deleteButton; }
    public TableView<Expense> getExpenseTable() { return expenseTable; }
}
