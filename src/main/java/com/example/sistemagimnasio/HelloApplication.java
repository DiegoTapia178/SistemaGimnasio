package com.example.sistemagimnasio;

import com.example.sistemagimnasio.database.ConexionDB;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.image.Image;

import java.io.File;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        stage.getIcons().add(new Image(HelloApplication.class.getResourceAsStream("icono.png")));
        new File(ConexionDB.CARPETA).mkdirs();
        System.setProperty("org.sqlite.tmpdir" , ConexionDB.CARPETA);
        ConexionDB.crearTabla();
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("principal-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1440, 860);
        scene.getStylesheets().add(HelloApplication.class.getResource("styles.css").toExternalForm());
        stage.setTitle("Iron Gym");
        stage.setScene(scene);
        stage.show();
    }
}
