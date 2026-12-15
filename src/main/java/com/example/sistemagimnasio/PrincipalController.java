package com.example.sistemagimnasio;

import javafx.scene.control.TableRow;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Optional;
import com.example.sistemagimnasio.model.MembresiaAnual;
import com.example.sistemagimnasio.model.MembresiaMensual;
import com.example.sistemagimnasio.dao.MembresiaDAOImpl;
import com.example.sistemagimnasio.model.Membresia;
import com.example.sistemagimnasio.repository.GimnasioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.scene.control.TableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.File;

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
    @FXML private TableColumn<Membresia, String> colCorreo;
    @FXML private TableColumn<Membresia, String> colEntrenador;
    @FXML private TableColumn<Membresia, String> colEstado;
    @FXML private TableColumn<Membresia, String> colPrecio;
    @FXML private TableColumn<Membresia, String> colFoto;

    private GimnasioRepository repositorio;
    private final ObservableList<Membresia> datos = FXCollections.observableArrayList();
    private FilteredList<Membresia> filtrados;

    @FXML
    public void initialize() {
        try {
            repositorio = new GimnasioRepository(new MembresiaDAOImpl());
        } catch (SQLException e) {
            lblMensaje.setText("Error al conectar con la base de datos");
            return;
        }
        configurarColumnas();
        configurarColoresFilas();
        configurarFiltros();
        cargarTabla();
    }

    private void configurarColumnas() {
        colFoto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getImagen()));
        colFoto.setCellFactory(col -> new TableCell<Membresia, String>() {
            private final ImageView vista = new ImageView();

            @Override
            protected void updateItem(String ruta, boolean vacio) {
                super.updateItem(ruta, vacio);
                if (vacio || ruta == null || !new File(ruta).exists()) {
                    setGraphic(null);
                } else {
                    vista.setImage(new Image(new File(ruta).toURI().toString(), 36, 36, true, true));
                    setGraphic(vista);
                }
            }
        });
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNombreCliente() + " " + c.getValue().getApellidoCliente()));
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRutCliente()));
        colCorreo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCorreoCliente()));
        colEntrenador.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEntrenadorTexto()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("$%,.0f", c.getValue().getPrecio())));
    }

    private void cargarTabla() {
        datos.setAll(repositorio.listarTodos());
        actualizarIndicadores();
    }

    private void configurarFiltros() {
        cmbTipo.getItems().addAll("Todos", "Mensual", "Anual");
        cmbTipo.setValue("Todos");
        filtrados = new FilteredList<>(datos, m -> true);
        tablaMembresias.setItems(filtrados);
        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> aplicarFiltro());
        cmbTipo.valueProperty().addListener((obs, viejo, nuevo) -> aplicarFiltro());
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        String tipo = cmbTipo.getValue();
        filtrados.setPredicate(m -> {
            boolean okTipo = tipo == null || tipo.equals("Todos") || m.getTipo().equals(tipo);
            boolean okTexto = texto.isEmpty()
                    || m.getCodigo().toLowerCase().contains(texto)
                    || m.getNombreCliente().toLowerCase().contains(texto)
                    || m.getApellidoCliente().toLowerCase().contains(texto)
                    || m.getRutCliente().toLowerCase().contains(texto);
            return okTipo && okTexto;
        });
    }

    private void actualizarIndicadores() {
        double suma = 0;
        for (Membresia m : datos) {
            suma += m.getPrecio();
        }
        lblTotal.setText(String.valueOf(datos.size()));
        lblSuma.setText(String.format("$%,.0f", suma));
        lblCupos.setText(repositorio.contarVigentes("Mensual") + "/" + repositorio.getCupoMaximo("Mensual")
                + " · " + repositorio.contarVigentes("Anual") + "/" + repositorio.getCupoMaximo("Anual"));
    }
    @FXML
    private void abrirFormulario() {
        mostrarFormulario(null);
    }

    private void mostrarFormulario(Membresia aEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("formulario-view.fxml"));
            Scene escena = new Scene(loader.load());
            escena.getStylesheets().add(HelloApplication.class.getResource("styles.css").toExternalForm());
            FormularioController form = loader.getController();
            form.setRepositorio(repositorio);
            if (aEditar != null) {
                form.setMembresia(aEditar);
            }
            Stage ventana = new Stage();
            ventana.setTitle(aEditar == null ? "Nueva membresía" : "Editar membresía");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(escena);
            ventana.showAndWait();
            if (form.isGuardado()) {
                cargarTabla();
                lblMensaje.setText(aEditar == null ? "Membresía registrada" : "Membresía actualizada");
            }
        } catch (IOException e) {
            lblMensaje.setText("No se pudo abrir el formulario");
        }
    }
    @FXML
    private void avanzarEstado() {
        Membresia m = tablaMembresias.getSelectionModel().getSelectedItem();
        if (m == null) {
            lblMensaje.setText("Selecciona una membresía de la tabla");
            return;
        }
        if (m.estaVencida()) {
            lblMensaje.setText("Una membresía vencida no se puede modificar");
            return;
        }
        String nuevo = m.getSiguienteEstado();
        Membresia copia;
        if (m instanceof MembresiaMensual mm) {
            copia = new MembresiaMensual(m.getCodigo(), m.getCliente(), m.isEntrenador(),
                    nuevo, mm.getHorario(), mm.getDiasPorSemana());
        } else {
            MembresiaAnual ma = (MembresiaAnual) m;
            copia = new MembresiaAnual(m.getCodigo(), m.getCliente(), m.isEntrenador(),
                    nuevo, ma.getCuotas(), ma.isEvaluacionNutricional());
        }
        copia.setImagen(m.getImagen());
        try {
            repositorio.actualizar(copia);
            cargarTabla();
            lblMensaje.setText("Estado cambiado a: " + nuevo);
        } catch (IllegalArgumentException e) {
            lblMensaje.setText(e.getMessage());
        } catch (SQLException e) {
            lblMensaje.setText("Error al actualizar en la base de datos");
        }
    }
    @FXML
    private void eliminarMembresia() {
        Membresia m = tablaMembresias.getSelectionModel().getSelectedItem();
        if (m == null) {
            lblMensaje.setText("Selecciona una membresía de la tabla");
            return;
        }
        if (m.estaVencida()) {
            lblMensaje.setText("Una membresía vencida no se puede eliminar");
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar membresía");
        alerta.setHeaderText("¿Eliminar la membresía " + m.getCodigo() + "?");
        alerta.setContentText("Cliente: " + m.getNombreCliente() + " " + m.getApellidoCliente()
                + ". Esta acción no se puede deshacer.");
        Optional<ButtonType> respuesta = alerta.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repositorio.eliminar(m);
                cargarTabla();
                lblMensaje.setText("Membresía eliminada");
            } catch (IllegalArgumentException e) {
                lblMensaje.setText(e.getMessage());
            } catch (SQLException e) {
                lblMensaje.setText("Error al eliminar en la base de datos");
            }
        }
    }
    @FXML
    private void editarMembresia() {
        Membresia m = tablaMembresias.getSelectionModel().getSelectedItem();
        if (m == null) {
            lblMensaje.setText("Selecciona una membresía de la tabla");
            return;
        }
        if (m.estaVencida()) {
            lblMensaje.setText("Una membresía vencida no se puede editar");
            return;
        }
        mostrarFormulario(m);
    }
    private void configurarColoresFilas() {
        tablaMembresias.setRowFactory(tv -> new TableRow<Membresia>() {
            @Override
            protected void updateItem(Membresia m, boolean vacio) {
                super.updateItem(m, vacio);
                getStyleClass().removeAll("fila-reciente", "fila-activo", "fila-vencer", "fila-vencido");
                if (vacio || m == null) {
                    return;
                }
                switch (m.getEstado()) {
                    case "Recientemente suscrito" -> getStyleClass().add("fila-reciente");
                    case "Activo" -> getStyleClass().add("fila-activo");
                    case "A punto de vencer" -> getStyleClass().add("fila-vencer");
                    case "Vencido" -> getStyleClass().add("fila-vencido");
                    default -> { }
                }
            }
        });
    }
}