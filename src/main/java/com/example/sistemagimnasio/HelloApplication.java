package com.example.sistemagimnasio;

import com.example.sistemagimnasio.database.ConexionDB;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        System.setProperty("org.sqlite.tmpdir", System.getProperty("user.dir"));
        ConexionDB.crearTabla();
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("principal-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1280, 800);
        scene.getStylesheets().add(HelloApplication.class.getResource("styles.css").toExternalForm());
        stage.setTitle("Iron Gym");
        stage.setScene(scene);
        stage.show();
    }
}
