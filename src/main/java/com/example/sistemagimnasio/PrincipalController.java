package com.example.sistemagimnasio;

import com.example.sistemagimnasio.dao.MembresiaDAOImpl;
import com.example.sistemagimnasio.model.Membresia;
import com.example.sistemagimnasio.repository.GimnasioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class PrincipalController {

    @FXML private Label lblTotal;
    @FXML private Label lblSuma;
    @FXML private Label lblCupos;
    @FXML private Label lblMensaje;
    @FXML private TextField txtBuscar;
    @FXML private ChoiceBox<String> cmbTipo;
    @FXML private TableView<Membresia> tablaMembresias;
    @FXML private TableColumn<Membresia, String> colCodigo;
    @FXML private TableColumn<Membresia, String> colTipo;
    @FXML private TableColumn<Membresia, String> colCliente;
    @FXML private TableColumn<Membresia, String> colRut;
    @FXML private TableColumn<Membresia, String> colEntrenador;
    @FXML private TableColumn<Membresia, String> colEstado;
    @FXML private TableColumn<Membresia, String> colPrecio;

    private GimnasioRepository repositorio;
    private final ObservableList<Membresia> datos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        try {
            repositorio = new GimnasioRepository(new MembresiaDAOImpl());
        } catch (SQLException e) {
            lblMensaje.setText("Error al conectar con la base de datos");
            return;
        }
        configurarColumnas();
        cargarTabla();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNombreCliente() + " " + c.getValue().getApellidoCliente()));
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRutCliente()));
        colEntrenador.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEntrenadorTexto()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("$%,.0f", c.getValue().getPrecio())));
    }

    private void cargarTabla() {
        datos.setAll(repositorio.listarTodos());
        tablaMembresias.setItems(datos);
    }
}