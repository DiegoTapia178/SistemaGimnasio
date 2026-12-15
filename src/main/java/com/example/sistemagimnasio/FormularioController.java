package com.example.sistemagimnasio;

import com.example.sistemagimnasio.database.ConexionDB;
import com.example.sistemagimnasio.model.Cliente;
import com.example.sistemagimnasio.model.Membresia;
import com.example.sistemagimnasio.model.MembresiaAnual;
import com.example.sistemagimnasio.model.MembresiaMensual;
import com.example.sistemagimnasio.repository.GimnasioRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import java.sql.SQLException;

public class FormularioController {

    @FXML private Label lblTituloForm;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtRut;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private ChoiceBox<String> cmbTipoForm;
    @FXML private HBox boxMensual;
    @FXML private ChoiceBox<String> cmbHorario;
    @FXML private ChoiceBox<Integer> cmbDias;
    @FXML private HBox boxAnual;
    @FXML private ChoiceBox<Integer> cmbCuotas;
    @FXML private CheckBox chkNutricional;
    @FXML private CheckBox chkEntrenador;
    @FXML private Label lblErrorForm;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private ImageView imgFoto;
    @FXML private Button btnFoto;
    private String rutaImagen;


    private GimnasioRepository repositorio;
    private boolean guardado = false;
    private Membresia original;

    @FXML
    public void initialize() {
        cmbTipoForm.getItems().addAll("Mensual", "Anual");
        cmbTipoForm.setValue("Mensual");
        cmbHorario.getItems().addAll("Mañana", "Tarde", "Completo");
        cmbHorario.setValue("Mañana");
        for (int i = 1; i <= 7; i++) {
            cmbDias.getItems().add(i);
        }
        cmbDias.setValue(1);
        for (int i = 1; i <= 12; i++) {
            cmbCuotas.getItems().add(i);
        }
        cmbCuotas.setValue(1);

        cmbTipoForm.valueProperty().addListener((obs, viejo, nuevo) -> actualizarTipo());
        actualizarTipo();

        btnGuardar.setOnAction(e -> guardar());
        btnCancelar.setOnAction(e -> cerrar());
        btnFoto.setOnAction(e -> elegirFoto());
    }

    public void setRepositorio(GimnasioRepository repositorio) {
        this.repositorio = repositorio;
    }

    public boolean isGuardado() {
        return guardado;
    }
    public void setMembresia(Membresia m) {
        original = m;
        lblTituloForm.setText("Editar membresía");
        txtNombre.setText(m.getNombreCliente());
        txtApellido.setText(m.getApellidoCliente());
        txtRut.setText(m.getRutCliente());
        txtTelefono.setText(m.getTelefonoCliente());
        txtCorreo.setText(m.getCorreoCliente());
        chkEntrenador.setSelected(m.isEntrenador());
        cmbTipoForm.setValue(m.getTipo());
        cmbTipoForm.setDisable(true);
        txtRut.setDisable(true);
        if (m instanceof MembresiaMensual mm) {
            cmbHorario.setValue(mm.getHorario());
            cmbDias.setValue(mm.getDiasPorSemana());
        } else {
            MembresiaAnual ma = (MembresiaAnual) m;
            cmbCuotas.setValue(ma.getCuotas());
            chkNutricional.setSelected(ma.isEvaluacionNutricional());
        }
        rutaImagen = m.getImagen();
        mostrarFoto();
    }

    private void actualizarTipo() {
        boolean mensual = "Mensual".equals(cmbTipoForm.getValue());
        boxMensual.setVisible(mensual);
        boxMensual.setManaged(mensual);
        boxAnual.setVisible(!mensual);
        boxAnual.setManaged(!mensual);
    }
    private void guardar() {
        try {
            Cliente cliente = new Cliente(
                    txtNombre.getText().trim(),
                    txtApellido.getText().trim(),
                    txtRut.getText().trim(),
                    txtTelefono.getText().trim(),
                    txtCorreo.getText().trim());
            boolean entrenador = chkEntrenador.isSelected();
            boolean mensual = "Mensual".equals(cmbTipoForm.getValue());
            boolean edicion = original != null;
            Membresia membresia;
            if (mensual) {
                membresia = edicion
                        ? new MembresiaMensual(original.getCodigo(), cliente, entrenador, original.getEstado(),
                        cmbHorario.getValue(), cmbDias.getValue())
                        : new MembresiaMensual(generarCodigo("MEN"), cliente, entrenador,
                        cmbHorario.getValue(), cmbDias.getValue());
            } else {
                membresia = edicion
                        ? new MembresiaAnual(original.getCodigo(), cliente, entrenador, original.getEstado(),
                        cmbCuotas.getValue(), chkNutricional.isSelected())
                        : new MembresiaAnual(generarCodigo("ANU"), cliente, entrenador,
                        cmbCuotas.getValue(), chkNutricional.isSelected());

            }
            membresia.setImagen(rutaImagen);
            if (edicion) {
                repositorio.actualizar(membresia);
            } else {
                repositorio.registrar(membresia);
            }
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException e) {
            lblErrorForm.setText(e.getMessage());
        } catch (SQLException e) {
            lblErrorForm.setText("Error al guardar en la base de datos");
        }
    }

    private String generarCodigo(String prefijo) {
        int numero = 1;
        String codigo = prefijo + "-" + String.format("%04d", numero);
        while (repositorio.buscarPorCodigo(codigo) != null) {
            numero++;
            codigo = prefijo + "-" + String.format("%04d", numero);
        }
        return codigo;
    }

    private void cerrar() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }
    private void elegirFoto() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Elegir foto del cliente");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg"));
        File archivo = selector.showOpenDialog(btnFoto.getScene().getWindow());
        if (archivo == null) {
            return;
        }
        try {
            Path carpeta = Path.of(ConexionDB.CARPETA, "imagenes");
            Files.createDirectories(carpeta);
            Path destino = carpeta.resolve(System.currentTimeMillis() + "_" + archivo.getName());
            Files.copy(archivo.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
            rutaImagen = destino.toString();
            mostrarFoto();
        } catch (IOException e) {
            lblErrorForm.setText("No se pudo copiar la imagen");
        }
    }

    private void mostrarFoto() {
        if (rutaImagen != null && new File(rutaImagen).exists()) {
            imgFoto.setImage(new Image(new File(rutaImagen).toURI().toString(), 70, 70, true, true));
        }
    }
}