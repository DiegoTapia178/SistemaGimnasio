module com.example.sistemagimnasio {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.sistemagimnasio to javafx.fxml;
    exports com.example.sistemagimnasio;
}