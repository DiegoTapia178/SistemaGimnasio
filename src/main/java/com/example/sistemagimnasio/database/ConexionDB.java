package com.example.sistemagimnasio.database;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionDB {

    public static final String CARPETA = obtenerCarpeta();
    public static final String URL = "jdbc:sqlite:" + CARPETA +File.separator + "gimnasio.db";

    private static String obtenerCarpeta(){
        String rutaApp = System.getProperty("jpackage.app-path");
        if (rutaApp != null){
            return System.getProperty("user.home") + File.separator + "IronGym";
        }
        return System.getProperty("user.dir");
    }

    public static Connection conectar() throws SQLException{
        new File(CARPETA).mkdirs();
        Connection conexion = DriverManager.getConnection(URL);
        try(Statement sentencia = conexion.createStatement()){
            sentencia.execute("PRAGMA foreign_keys = ON");
        }
        return conexion;
    }


    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.out.println("Error al cerrar la conexion: " + e.getMessage());
            }
        }
    }

    public static void crearTabla() throws SQLException {
        String sqlClientes = "CREATE TABLE IF NOT EXISTS clientes (" + "rut TEXT PRIMARY KEY, " + "nombre TEXT NOT NULL, " + "apellido TEXT NOT NULL, " + "telefono TEXT NOT NULL, " + "correo TEXT NOT NULL)";

        String sqlMembresias = "CREATE TABLE IF NOT EXISTS membresias (" + "codigo TEXT PRIMARY KEY, " + "tipo TEXT NOT NULL, " + "rut_cliente TEXT NOT NULL, " + "entrenador INTEGER NOT NULL, " + "estado TEXT NOT NULL, " + "horario TEXT, " + "dias_por_semana INTEGER, " + "cuotas INTEGER, " + "evaluacion_nutricional INTEGER, " + "imagen TEXT, " + "FOREIGN KEY (rut_cliente) REFERENCES clientes(rut)) ";

        Connection conexion = null;

        try {
            conexion = conectar();
            try (Statement sentencia = conexion.createStatement()) {
                sentencia.execute(sqlClientes);
                sentencia.execute(sqlMembresias);
                try {
                    sentencia.execute("ALTER TABLE membresias ADD COLUMN imagen TEXT");
                } catch (SQLException e) {
                }
            }
        } finally {
            cerrar(conexion);
        }
    }
}
