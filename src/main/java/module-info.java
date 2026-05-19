module com.expensetracker {
    // JavaFX modules
    requires javafx.controls;
    requires javafx.graphics;

    // AtlantaFX dark theme
    requires atlantafx.base;

    // Database
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    // Security — BCrypt password hashing
    requires jbcrypt;

    // Open model package so JavaFX TableView reflection can access properties
    opens com.expensetracker.model to javafx.base;

    // Exports
    exports com.expensetracker;
    exports com.expensetracker.model;
    exports com.expensetracker.controller;
    exports com.expensetracker.view;
    exports com.expensetracker.service;
    exports com.expensetracker.database;
}
