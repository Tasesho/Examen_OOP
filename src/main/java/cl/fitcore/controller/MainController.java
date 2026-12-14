package cl.fitcore.controller;

import cl.fitcore.exception.PersistenciaException;
import cl.fitcore.model.Suscripcion;
import cl.fitcore.service.SocioService;
import cl.fitcore.service.SuscripcionService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

/**
 * Controlador principal de la aplicación FitCore 24/7 (IE 2.3.1, IE 2.4.1, IE 2.5.1).
 * Gestiona la tabla observable, la búsqueda en tiempo real y la navegación hacia el formulario.
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public class MainController {

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<Suscripcion> tblSuscripciones;

    @FXML
    private TableColumn<Suscripcion, String> colCodigo;

    @FXML
    private TableColumn<Suscripcion, String> colTipo;

    @FXML
    private TableColumn<Suscripcion, String> colSocio;

    @FXML
    private TableColumn<Suscripcion, String> colDuracion;

    @FXML
    private TableColumn<Suscripcion, String> colModalidad;

    @FXML
    private TableColumn<Suscripcion, String> colEstado;

    @FXML
    private TableColumn<Suscripcion, String> colCostoMensual;

    @FXML
    private TableColumn<Suscripcion, String> colTotalPeriodo;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnEliminar;

    @FXML
    private TextArea txtDetalleCobro;

    @FXML
    private Label lblEstadoBarra;

    private final SuscripcionService suscripcionService;
    private final SocioService socioService;

    private final ObservableList<Suscripcion> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Suscripcion> listaFiltrada;

    public MainController(SuscripcionService suscripcionService, SocioService socioService) {
        this.suscripcionService = Objects.requireNonNull(suscripcionService);
        this.socioService = Objects.requireNonNull(socioService);
    }

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarBusquedaEnTiempoReal();
        configurarSeleccionTabla();
        cargarSuscripcionesDesdeBD();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getCodigo()));

        colTipo.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getTipoPlanNombre()));

        colSocio.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getSocio().toString()));

        colDuracion.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getDuracionMeses() + " mes(es)"));

        colModalidad.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getModalidadPago().getEtiqueta()));

        colEstado.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getEstado().getEtiqueta()));

        colCostoMensual.setCellValueFactory(data ->
            new SimpleStringProperty(String.format("$%,.0f", data.getValue().calcularCostoMensual())));

        colTotalPeriodo.setCellValueFactory(data ->
            new SimpleStringProperty(String.format("$%,.0f", data.getValue().calcularTotalPeriodo())));
    }

    private void configurarBusquedaEnTiempoReal() {
        listaFiltrada = new FilteredList<>(listaMaestra, s -> true);

        txtBuscar.textProperty().addListener((obs, valorAnterior, valorNuevo) -> {
            String criterio = (valorNuevo == null) ? "" : valorNuevo.trim().toLowerCase();
            listaFiltrada.setPredicate(suscripcion -> {
                if (criterio.isEmpty()) {
                    return true;
                }
                boolean coincideCodigo = suscripcion.getCodigo().toLowerCase().contains(criterio);
                boolean coincideRut = suscripcion.getSocio().getRut().toLowerCase().contains(criterio);
                boolean coincideNombre = suscripcion.getSocio().getNombreCompleto().toLowerCase().contains(criterio);
                return coincideCodigo || coincideRut || coincideNombre;
            });
            actualizarBarraEstado();
        });

        SortedList<Suscripcion> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tblSuscripciones.comparatorProperty());
        tblSuscripciones.setItems(listaOrdenada);
    }

    private void configurarSeleccionTabla() {
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);

        tblSuscripciones.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            boolean haySeleccion = seleccionada != null;
            btnEditar.setDisable(!haySeleccion);
            btnEliminar.setDisable(!haySeleccion);

            if (haySeleccion) {
                txtDetalleCobro.setText(seleccionada.generarDetalleCobro());
            } else {
                txtDetalleCobro.setText("Seleccione una suscripción en la tabla para visualizar el detalle de cobro.");
            }
        });
    }

    public void cargarSuscripcionesDesdeBD() {
        try {
            listaMaestra.setAll(suscripcionService.listarTodas());
            actualizarBarraEstado();
        } catch (PersistenciaException e) {
            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Error de conexión con MySQL",
                "No se pudieron cargar las suscripciones desde la base de datos.",
                e.getMessage() + "\nVerifique que MySQL esté iniciado en XAMPP y que exista la base fitcore_db."
            );
            lblEstadoBarra.setText("Sin conexión a base de datos.");
        }
    }

    @FXML
    private void handleNuevaSuscripcion() {
        abrirFormularioModal(null);
    }

    @FXML
    private void handleEditarSuscripcion() {
        Suscripcion seleccionada = tblSuscripciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                "Debe seleccionar una suscripción", "Elija una fila de la tabla antes de presionar Editar.");
            return;
        }
        abrirFormularioModal(seleccionada);
    }

    @FXML
    private void handleEliminarSuscripcion() {
        Suscripcion seleccionada = tblSuscripciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la suscripción " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText(
            "Socio asociado: " + seleccionada.getSocio() + "\n" +
            "Plan: " + seleccionada.getTipoPlanNombre() + "\n" +
            "Esta acción eliminará el registro de la base de datos de forma permanente."
        );

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                suscripcionService.eliminarSuscripcion(seleccionada.getCodigo());
                cargarSuscripcionesDesdeBD();
                lblEstadoBarra.setText("Suscripción " + seleccionada.getCodigo() + " eliminada correctamente.");
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar",
                    "No se pudo eliminar la suscripción.", e.getMessage());
            }
        }
    }

    @FXML
    private void handleLimpiarBusqueda() {
        txtBuscar.clear();
    }

    private void abrirFormularioModal(Suscripcion suscripcionAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/fitcore/view/suscripcion-form-view.fxml"));
            SuscripcionFormController formController = new SuscripcionFormController(suscripcionService, socioService);
            loader.setController(formController);

            Parent root = loader.load();
            if (suscripcionAEditar == null) {
                formController.prepararModoCreacion();
            } else {
                formController.prepararModoEdicion(suscripcionAEditar);
            }

            Stage stageModal = new Stage();
            stageModal.setTitle(suscripcionAEditar == null
                ? "FitCore 24/7 — Registrar Nueva Suscripción"
                : "FitCore 24/7 — Editar Suscripción " + suscripcionAEditar.getCodigo());
            stageModal.initModality(Modality.APPLICATION_MODAL);
            stageModal.initOwner(tblSuscripciones.getScene().getWindow());
            stageModal.setResizable(false);
            stageModal.setOnHidden(event -> formController.guardarBorradorCreacion());

            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/cl/fitcore/css/styles.css")).toExternalForm()
            );
            stageModal.setScene(scene);
            stageModal.showAndWait();

            if (formController.isGuardadoExitoso()) {
                cargarSuscripcionesDesdeBD();
                lblEstadoBarra.setText(formController.getMensajeResultado());
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz",
                "No se pudo abrir el formulario de suscripción.", e.getMessage());
        }
    }

    private void actualizarBarraEstado() {
        int visibles = (listaFiltrada != null) ? listaFiltrada.size() : listaMaestra.size();
        lblEstadoBarra.setText("Mostrando " + visibles + " de " + listaMaestra.size() + " suscripciones registradas.");
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String cabecera, String contenido) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(cabecera);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}
