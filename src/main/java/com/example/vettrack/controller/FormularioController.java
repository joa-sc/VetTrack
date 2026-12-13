package com.example.vettrack.controller;

import com.example.vettrack.model.*;
import com.example.vettrack.repository.VetTrackRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.Optional;

public class FormularioController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEdad;
    @FXML private TextField txtPeso;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<Tutor> cmbTutor;

    @FXML private VBox boxPerro;
    @FXML private ComboBox<String> cmbTamanoPerro;
    @FXML private CheckBox chkVacuna;

    @FXML private VBox boxGato;
    @FXML private ComboBox<String> cmbEstiloGato;
    @FXML private CheckBox chkEsterilizado;

    @FXML private VBox boxAve;
    @FXML private ComboBox<String> cmbEspecieAve;
    @FXML private CheckBox chkJaulaPropia;

    private VetTrackRepository repository;
    private Mascota mascotaEditar;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("PERRO", "GATO", "AVE_EXOTICA"));
        cmbTipo.setValue("PERRO");
        cmbEstado.setItems(FXCollections.observableArrayList(Mascota.ESTADOS));
        cmbEstado.setValue("Ingresado");

        cmbTamanoPerro.setItems(FXCollections.observableArrayList("Pequeño", "Mediano", "Grande"));
        cmbTamanoPerro.setValue("Mediano");

        cmbEstiloGato.setItems(FXCollections.observableArrayList("Indoor", "Outdoor"));
        cmbEstiloGato.setValue("Indoor");

        cmbEspecieAve.setItems(FXCollections.observableArrayList("Loro", "Canario", "Cacatúa", "Ninfa"));
        cmbEspecieAve.setValue("Loro");

        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> cambiarSeccionTipo(newVal));
        cambiarSeccionTipo("PERRO");
    }

    public void setRepository(VetTrackRepository repository) {
        this.repository = repository;
        cargarTutores(null);
    }

    private void cargarTutores(String rutSeleccionar) {
        try {
            cmbTutor.setItems(FXCollections.observableArrayList(repository.obtenerTodosLosTutores()));
            if (rutSeleccionar != null) {
                for (Tutor t : cmbTutor.getItems()) {
                    if (t.getRut().equalsIgnoreCase(rutSeleccionar)) {
                        cmbTutor.setValue(t);
                        return;
                    }
                }
            }
            if (!cmbTutor.getItems().isEmpty() && mascotaEditar == null) {
                cmbTutor.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los tutores:\n" + e.getMessage());
        }
    }

    @FXML
    private void abrirNuevoTutor() {
        Dialog<Tutor> dialog = new Dialog<>();
        dialog.setTitle("Nuevo Tutor");
        dialog.setHeaderText("Registrar tutor en la clínica");

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        TextField txtRut = new TextField();
        txtRut.setPromptText("12345678-9");

        TextField txtNombreTutor = new TextField();
        txtNombreTutor.setPromptText("Nombre y apellido");

        TextField txtTelefono = new TextField();
        txtTelefono.setPromptText("987654321");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("RUT:"), 0, 0);
        grid.add(txtRut, 1, 0);
        grid.add(new Label("Nombre:"), 0, 1);
        grid.add(txtNombreTutor, 1, 1);
        grid.add(new Label("Teléfono:"), 0, 2);
        grid.add(txtTelefono, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(boton -> {
            if (boton == btnGuardar) {
                try {
                    return new Tutor(txtRut.getText(), txtNombreTutor.getText(), txtTelefono.getText());
                } catch (DatoInvalidoException e) {
                    mostrarError(e.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<Tutor> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() != null) {
            try {
                Tutor nuevoTutor = resultado.get();
                repository.registrarTutor(nuevoTutor);
                cargarTutores(nuevoTutor.getRut());
            } catch (DatoInvalidoException e) {
                mostrarError(e.getMessage());
            } catch (SQLException e) {
                mostrarError("Error al guardar tutor en MySQL:\n" + e.getMessage());
            }
        }
    }

    public void setMascotaEditar(Mascota mascota) {
        this.mascotaEditar = mascota;
        if (mascota == null) {
            return;
        }

        lblTituloFormulario.setText("Editar Ficha Clínica (" + mascota.getCodigoFicha() + ")");
        txtCodigo.setText(mascota.getCodigoFicha());
        txtCodigo.setDisable(true);
        cmbTipo.setValue(mascota.getTipoMascota());
        cmbTipo.setDisable(true);

        txtNombre.setText(mascota.getNombre());
        txtEdad.setText(String.valueOf(mascota.getEdadMeses()));
        txtPeso.setText(String.valueOf(mascota.getPesoKg()));
        cmbEstado.setValue(mascota.getEstado());

        for (Tutor t : cmbTutor.getItems()) {
            if (t.getRut().equalsIgnoreCase(mascota.getTutor().getRut())) {
                cmbTutor.setValue(t);
                break;
            }
        }

        if (mascota instanceof Perro p) {
            cmbTamanoPerro.setValue(p.getRazaTamano());
            chkVacuna.setSelected(p.isVacunaAntirrabica());
        } else if (mascota instanceof Gato g) {
            cmbEstiloGato.setValue(g.getEstiloVida());
            chkEsterilizado.setSelected(g.isEsterilizado());
        } else if (mascota instanceof AveExotica a) {
            cmbEspecieAve.setValue(a.getEspecieAve());
            chkJaulaPropia.setSelected(a.isJaulaPropia());
        }
    }

    private void cambiarSeccionTipo(String tipo) {
        boolean esPerro = "PERRO".equals(tipo);
        boolean esGato = "GATO".equals(tipo);
        boolean esAve = "AVE_EXOTICA".equals(tipo);

        boxPerro.setVisible(esPerro);
        boxPerro.setManaged(esPerro);

        boxGato.setVisible(esGato);
        boxGato.setManaged(esGato);

        boxAve.setVisible(esAve);
        boxAve.setManaged(esAve);
    }

    @FXML
    private void guardar() {
        try {
            String codigo = txtCodigo.getText();
            String tipo = cmbTipo.getValue();
            String nombre = txtNombre.getText();
            String estado = cmbEstado.getValue();
            Tutor tutor = cmbTutor.getValue();

            int edad;
            double peso;
            try {
                edad = Integer.parseInt(txtEdad.getText().trim());
                peso = Double.parseDouble(txtPeso.getText().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                throw new DatoInvalidoException("Edad debe ser un número entero y peso un número válido (ej. 5.5).");
            }

            Mascota nueva = switch (tipo) {
                case "PERRO" -> new Perro(codigo, nombre, edad, peso, estado, tutor,
                        cmbTamanoPerro.getValue(), chkVacuna.isSelected());
                case "GATO" -> new Gato(codigo, nombre, edad, peso, estado, tutor,
                        cmbEstiloGato.getValue(), chkEsterilizado.isSelected());
                case "AVE_EXOTICA" -> new AveExotica(codigo, nombre, edad, peso, estado, tutor,
                        cmbEspecieAve.getValue(), chkJaulaPropia.isSelected());
                default -> throw new DatoInvalidoException("Seleccione un tipo de mascota.");
            };

            if (mascotaEditar == null) {
                repository.registrarMascota(nueva);
            } else {
                repository.actualizarMascota(nueva);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (DatoInvalidoException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error al guardar en MySQL:\n" + e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Validación / Aviso");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }
}