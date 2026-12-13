module com.example.vettrack {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.vettrack to javafx.fxml;
    opens com.example.vettrack.controller to javafx.fxml;
    opens com.example.vettrack.model to javafx.base;

    exports com.example.vettrack;
    exports com.example.vettrack.model;
    exports com.example.vettrack.dao;
    exports com.example.vettrack.repository;
    exports com.example.vettrack.controller;
}