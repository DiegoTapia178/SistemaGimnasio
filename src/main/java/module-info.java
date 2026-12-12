module com.example.sistemagimnasio {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.example.sistemagimnasio to javafx.fxml;
    opens com.example.sistemagimnasio.model to javafx.base;

    exports com.example.sistemagimnasio;
}
