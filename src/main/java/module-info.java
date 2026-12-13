module com.example.vettrack {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.vettrack to javafx.fxml;
    exports com.example.vettrack;
}