package com.example.vettrack.controller;

import com.example.vettrack.model.Mascota;
import com.example.vettrack.repository.VetTrackRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<Mascota> tablaMascotas;
    @FXML private TableColumn<Mascota, String> colCodigo;
    @FXML private TableColumn<Mascota, String> colTipo;
    @FXML private TableColumn<Mascota, String> colNombre;
    @FXML private TableColumn<Mascota, Integer> colEdad;
    @FXML private TableColumn<Mascota, Double> colPeso;
    @FXML private TableColumn<Mascota, String> colEstado;
    @FXML private TableColumn<Mascota, String> colTutor;
    @FXML private TableColumn<Mascota, Integer> colCosto;
    @FXML private Label lblTotalFichas;
    @FXML private Label lblTotalRecaudado;

    private final VetTrackRepository repository = new VetTrackRepository();
    private final ObservableList<Mascota> listaMascotas = FXCollections.observableArrayList();
    private FilteredList<Mascota> listaFiltrada;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltros();
        cargarDatosDesdeBD();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigoFicha()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoMascota()));
        colNombre.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colEdad.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getEdadMeses()));
        colPeso.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getPesoKg()));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado()));
        colTutor.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTutorNombre()));
        colCosto.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().calcularCostoAtencion()));
    }

    private void configurarFiltros() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("TODOS", "PERRO", "GATO", "AVE_EXOTICA"));
        cmbFiltroTipo.setValue("TODOS");

        listaFiltrada = new FilteredList<>(listaMascotas, m -> true);
        tablaMascotas.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(mascota -> {
            boolean coincideTipo = tipoSeleccionado == null
                    || "TODOS".equals(tipoSeleccionado)
                    || mascota.getTipoMascota().equalsIgnoreCase(tipoSeleccionado);

            boolean coincideTexto = texto.isEmpty()
                    || mascota.getCodigoFicha().toLowerCase().contains(texto)
                    || mascota.getNombre().toLowerCase().contains(texto)
                    || mascota.getTutorNombre().toLowerCase().contains(texto);

            return coincideTipo && coincideTexto;
        });

        actualizarResumen();
    }

    private void cargarDatosDesdeBD() {
        try {
            listaMascotas.setAll(repository.obtenerTodasLasMascotas());
            aplicarFiltros();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar las mascotas desde MySQL:\n" + e.getMessage());
        }
    }

    private void actualizarResumen() {
        int cantidad = listaFiltrada.size();
        int suma = 0;
        for (Mascota m : listaFiltrada) {
            suma += m.calcularCostoAtencion();
        }
        lblTotalFichas.setText("Fichas: " + cantidad);
        lblTotalRecaudado.setText("Total estimado: $" + suma);
    }

    @FXML
    private void limpiarFiltros() {
        txtBuscar.clear();
        cmbFiltroTipo.setValue("TODOS");
    }

    @FXML
    private void abrirNuevaFicha() {
        abrirFormulario(null);
    }

    @FXML
    private void abrirEditarFicha() {
        Mascota seleccionada = tablaMascotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona una mascota en la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    private void abrirFormulario(Mascota mascotaEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vettrack/views/formulario-view.fxml"));
            Scene scene = new Scene(loader.load());

            FormularioController controller = loader.getController();
            controller.setRepository(repository);
            controller.setMascotaEditar(mascotaEditar);

            Stage stage = new Stage();
            stage.setTitle(mascotaEditar == null ? "Nueva Ficha Clínica" : "Editar Ficha Clínica");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatosDesdeBD();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de vista", "No se pudo abrir el formulario:\n" + e.getMessage());
        }
    }

    @FXML
    private void eliminarFicha() {
        Mascota seleccionada = tablaMascotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona una ficha para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la ficha " + seleccionada.getCodigoFicha() + "?");
        confirmacion.setContentText("Mascota: " + seleccionada.getNombre());

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarMascota(seleccionada.getCodigoFicha());
                cargarDatosDesdeBD();
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void verDetalleClinico() {
        Mascota m = tablaMascotas.getSelectionModel().getSelectedItem();
        if (m == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona una mascota para ver su detalle.");
            return;
        }

        String info = "Código: " + m.getCodigoFicha() + "\n"
                + "Nombre: " + m.getNombre() + " (" + m.getTipoMascota() + ")\n"
                + "Tutor: " + m.getTutorNombre() + "\n"
                + "Estado: " + m.getEstado() + "\n"
                + "Resumen: " + m.generarResumenClinico() + "\n"
                + "Aislamiento: " + (m.requiereAislamiento() ? "Sí" : "No") + "\n"
                + "Costo atención: $" + m.calcularCostoAtencion();

        mostrarAlerta(Alert.AlertType.INFORMATION, "Detalle Clínico", info);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}