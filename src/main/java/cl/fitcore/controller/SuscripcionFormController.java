package cl.fitcore.controller;

import cl.fitcore.exception.PersistenciaException;
import cl.fitcore.exception.ReglaNegocioException;
import cl.fitcore.exception.ValidacionException;
import cl.fitcore.model.PlanConEntrenamiento;
import cl.fitcore.model.PlanSoloGimnasio;
import cl.fitcore.model.Socio;
import cl.fitcore.model.Suscripcion;
import cl.fitcore.model.enums.Especialidad;
import cl.fitcore.model.enums.EstadoSuscripcion;
import cl.fitcore.model.enums.ModalidadPago;
import cl.fitcore.model.enums.ZonaAcceso;
import cl.fitcore.service.SocioService;
import cl.fitcore.service.SuscripcionService;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Objects;

/**
 * Controlador de la vista secundaria de registro y edición de suscripciones (RF1, RF4, RF6, IE 2.6.1).
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public class SuscripcionFormController {

    private static FormularioBorrador borradorCreacion;
    private static final Duration DURACION_MENSAJE_ERROR = Duration.seconds(6);

    @FXML
    private Label lblTituloFormulario;

    @FXML
    private TextField txtCodigo;

    @FXML
    private RadioButton rbSoloGimnasio;

    @FXML
    private RadioButton rbConEntrenamiento;

    @FXML
    private CheckBox chkNuevoSocio;

    @FXML
    private ComboBox<Socio> cmbSociosExistentes;

    @FXML
    private TextField txtRutSocio;

    @FXML
    private TextField txtNombreSocio;

    @FXML
    private TextField txtTelefonoSocio;

    @FXML
    private Spinner<Integer> spnDuracion;

    @FXML
    private ComboBox<ModalidadPago> cmbModalidadPago;

    @FXML
    private ComboBox<EstadoSuscripcion> cmbEstado;

    @FXML
    private VBox boxCamposPsg;

    @FXML
    private ComboBox<ZonaAcceso> cmbZonaAcceso;

    @FXML
    private Spinner<Integer> spnPasesInvitado;

    @FXML
    private VBox boxCamposPce;

    @FXML
    private Spinner<Integer> spnSesionesSemanales;

    @FXML
    private ComboBox<Especialidad> cmbEspecialidad;

    @FXML
    private Label lblMensajeError;

    @FXML
    private Button btnGuardar;

    private final SuscripcionService suscripcionService;
    private final SocioService socioService;

    private boolean modoEdicion = false;
    private boolean guardadoExitoso = false;
    private String mensajeResultado = "";
    private final PauseTransition ocultarMensajeError = new PauseTransition(DURACION_MENSAJE_ERROR);

    public SuscripcionFormController(SuscripcionService suscripcionService, SocioService socioService) {
        this.suscripcionService = Objects.requireNonNull(suscripcionService);
        this.socioService = Objects.requireNonNull(socioService);
    }

    @FXML
    public void initialize() {
        ToggleGroup grupoTipo = new ToggleGroup();
        rbSoloGimnasio.setToggleGroup(grupoTipo);
        rbConEntrenamiento.setToggleGroup(grupoTipo);

        spnDuracion.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 12, 1));
        spnPasesInvitado.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 4, 0));
        spnSesionesSemanales.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 6, 2));

        cmbModalidadPago.setItems(FXCollections.observableArrayList(ModalidadPago.values()));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoSuscripcion.values()));
        cmbZonaAcceso.setItems(FXCollections.observableArrayList(ZonaAcceso.values()));
        cmbEspecialidad.setItems(FXCollections.observableArrayList(Especialidad.values()));

        cargarSociosRegistrados();

        grupoTipo.selectedToggleProperty().addListener((obs, ant, act) -> actualizarCamposPorTipo());
        chkNuevoSocio.selectedProperty().addListener((obs, ant, esNuevo) -> actualizarModoSocio(esNuevo));

        cmbSociosExistentes.valueProperty().addListener((obs, ant, socioSel) -> {
            if (!chkNuevoSocio.isSelected() && socioSel != null) {
                txtRutSocio.setText(socioSel.getRut());
                txtNombreSocio.setText(socioSel.getNombreCompleto());
                txtTelefonoSocio.setText(socioSel.getTelefono());
            }
        });

        lblMensajeError.setVisible(false);
        lblMensajeError.setManaged(false);
        ocultarMensajeError.setOnFinished(event -> ocultarErrorFormulario());
    }

    public void prepararModoCreacion() {
        this.modoEdicion = false;
        lblTituloFormulario.setText("Registrar Nueva Suscripción");
        txtCodigo.setDisable(false);
        txtCodigo.clear();

        rbSoloGimnasio.setSelected(true);
        actualizarCamposPorTipo();

        cmbModalidadPago.getSelectionModel().select(ModalidadPago.DEBITO_TRANSFERENCIA);
        cmbEstado.getSelectionModel().select(EstadoSuscripcion.PENDIENTE);
        cmbEstado.setDisable(true);

        cmbZonaAcceso.getSelectionModel().select(ZonaAcceso.CARDIO);
        cmbEspecialidad.getSelectionModel().select(Especialidad.FUERZA);

        boolean haySocios = !cmbSociosExistentes.getItems().isEmpty();
        chkNuevoSocio.setSelected(!haySocios);
        actualizarModoSocio(!haySocios);
        if (haySocios) {
            cmbSociosExistentes.getSelectionModel().selectFirst();
        }
        restaurarBorradorCreacion();
    }

    public void prepararModoEdicion(Suscripcion suscripcion) {
        this.modoEdicion = true;
        lblTituloFormulario.setText("Editar Suscripción " + suscripcion.getCodigo());

        txtCodigo.setText(suscripcion.getCodigo());
        txtCodigo.setDisable(true);

        spnDuracion.getValueFactory().setValue(suscripcion.getDuracionMeses());
        cmbModalidadPago.getSelectionModel().select(suscripcion.getModalidadPago());
        cmbEstado.setDisable(false);
        cmbEstado.getSelectionModel().select(suscripcion.getEstado());

        chkNuevoSocio.setSelected(false);
        actualizarModoSocio(false);
        cmbSociosExistentes.getSelectionModel().select(suscripcion.getSocio());
        txtRutSocio.setText(suscripcion.getSocio().getRut());
        txtNombreSocio.setText(suscripcion.getSocio().getNombreCompleto());
        txtTelefonoSocio.setText(suscripcion.getSocio().getTelefono());

        if (suscripcion instanceof PlanSoloGimnasio psg) {
            rbSoloGimnasio.setSelected(true);
            cmbZonaAcceso.getSelectionModel().select(psg.getZonaAcceso());
            spnPasesInvitado.getValueFactory().setValue(psg.getPasesInvitado());
        } else if (suscripcion instanceof PlanConEntrenamiento pce) {
            rbConEntrenamiento.setSelected(true);
            spnSesionesSemanales.getValueFactory().setValue(pce.getSesionesSemanales());
            cmbEspecialidad.getSelectionModel().select(pce.getEspecialidad());
        }
        actualizarCamposPorTipo();
    }

    private void cargarSociosRegistrados() {
        try {
            cmbSociosExistentes.setItems(FXCollections.observableArrayList(socioService.listarTodos()));
        } catch (PersistenciaException e) {
            mostrarErrorFormulario("No se pudo cargar la lista de socios: " + e.getMessage());
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esPsg = rbSoloGimnasio.isSelected();
        boxCamposPsg.setDisable(!esPsg);
        boxCamposPce.setDisable(esPsg);
    }

    private void actualizarModoSocio(boolean registrarNuevo) {
        cmbSociosExistentes.setDisable(registrarNuevo);
        txtRutSocio.setDisable(!registrarNuevo);
        txtNombreSocio.setDisable(!registrarNuevo);
        txtTelefonoSocio.setDisable(!registrarNuevo);

        if (registrarNuevo) {
            txtRutSocio.clear();
            txtNombreSocio.clear();
            txtTelefonoSocio.clear();
        } else if (cmbSociosExistentes.getValue() != null) {
            Socio s = cmbSociosExistentes.getValue();
            txtRutSocio.setText(s.getRut());
            txtNombreSocio.setText(s.getNombreCompleto());
            txtTelefonoSocio.setText(s.getTelefono());
        }
    }

    @FXML
    private void handleGuardar() {
        ocultarErrorFormulario();
        try {
            Socio socioAsociado;
            boolean esNuevoSocio = chkNuevoSocio.isSelected();

            if (esNuevoSocio) {
                socioAsociado = new Socio(
                    txtRutSocio.getText(),
                    txtNombreSocio.getText(),
                    txtTelefonoSocio.getText()
                );
            } else {
                socioAsociado = cmbSociosExistentes.getValue();
                if (socioAsociado == null) {
                    throw new ValidacionException("Debe seleccionar un socio existente o marcar 'Registrar nuevo socio'.");
                }
            }

            String codigo = txtCodigo.getText();
            int duracion = spnDuracion.getValue();
            ModalidadPago modalidad = cmbModalidadPago.getValue();
            EstadoSuscripcion estado = modoEdicion ? cmbEstado.getValue() : EstadoSuscripcion.PENDIENTE;

            Suscripcion suscripcion;
            if (rbSoloGimnasio.isSelected()) {
                ZonaAcceso zona = cmbZonaAcceso.getValue();
                int pases = spnPasesInvitado.getValue();
                suscripcion = new PlanSoloGimnasio(0, codigo, socioAsociado, duracion, modalidad, estado, zona, pases);
            } else {
                int sesiones = spnSesionesSemanales.getValue();
                Especialidad especialidad = cmbEspecialidad.getValue();
                suscripcion = new PlanConEntrenamiento(0, codigo, socioAsociado, duracion, modalidad, estado, sesiones, especialidad);
            }

            if (modoEdicion) {
                suscripcionService.actualizarSuscripcion(suscripcion, esNuevoSocio);
                mensajeResultado = "Suscripción " + suscripcion.getCodigo() + " actualizada correctamente.";
            } else {
                suscripcionService.registrarNuevaSuscripcion(suscripcion, esNuevoSocio);
                mensajeResultado = "Suscripción " + suscripcion.getCodigo() + " registrada exitosamente.";
            }

            guardadoExitoso = true;
            if (!modoEdicion) {
                borradorCreacion = null;
            }
            cerrarVentana();

        } catch (ValidacionException | ReglaNegocioException e) {
            mostrarErrorFormulario(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarErrorFormulario("No se pudo guardar en MySQL: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        guardadoExitoso = false;
        cerrarVentana();
    }

    private void mostrarErrorFormulario(String mensaje) {
        lblMensajeError.setText("Corrija lo siguiente: " + mensaje);
        lblMensajeError.setVisible(true);
        lblMensajeError.setManaged(true);
        ocultarMensajeError.playFromStart();
    }

    private void ocultarErrorFormulario() {
        ocultarMensajeError.stop();
        lblMensajeError.setText("");
        lblMensajeError.setVisible(false);
        lblMensajeError.setManaged(false);
    }

    /** Conserva el formulario de creación al cerrar la ventana, incluso con el botón X. */
    public void guardarBorradorCreacion() {
        if (modoEdicion || guardadoExitoso) {
            return;
        }
        Socio socio = cmbSociosExistentes.getValue();
        borradorCreacion = new FormularioBorrador(
            txtCodigo.getText(), rbConEntrenamiento.isSelected(), chkNuevoSocio.isSelected(),
            socio == null ? null : socio.getRut(), txtRutSocio.getText(), txtNombreSocio.getText(),
            txtTelefonoSocio.getText(), spnDuracion.getValue(), cmbModalidadPago.getValue(),
            cmbEstado.getValue(), cmbZonaAcceso.getValue(), spnPasesInvitado.getValue(),
            spnSesionesSemanales.getValue(), cmbEspecialidad.getValue()
        );
    }

    private void restaurarBorradorCreacion() {
        FormularioBorrador b = borradorCreacion;
        if (b == null) return;
        txtCodigo.setText(b.codigo());
        rbConEntrenamiento.setSelected(b.planConEntrenamiento());
        rbSoloGimnasio.setSelected(!b.planConEntrenamiento());
        chkNuevoSocio.setSelected(b.nuevoSocio());
        actualizarModoSocio(b.nuevoSocio());
        if (b.rutSocioSeleccionado() != null) {
            cmbSociosExistentes.getItems().stream()
                .filter(socio -> socio.getRut().equals(b.rutSocioSeleccionado()))
                .findFirst().ifPresent(socio -> cmbSociosExistentes.getSelectionModel().select(socio));
        }
        if (b.nuevoSocio()) {
            txtRutSocio.setText(b.rut());
            txtNombreSocio.setText(b.nombre());
            txtTelefonoSocio.setText(b.telefono());
        }
        spnDuracion.getValueFactory().setValue(b.duracion());
        cmbModalidadPago.getSelectionModel().select(b.modalidad());
        cmbEstado.getSelectionModel().select(b.estado());
        cmbZonaAcceso.getSelectionModel().select(b.zona());
        spnPasesInvitado.getValueFactory().setValue(b.pases());
        spnSesionesSemanales.getValueFactory().setValue(b.sesiones());
        cmbEspecialidad.getSelectionModel().select(b.especialidad());
        actualizarCamposPorTipo();
    }

    private record FormularioBorrador(String codigo, boolean planConEntrenamiento, boolean nuevoSocio,
            String rutSocioSeleccionado, String rut, String nombre, String telefono, int duracion,
            ModalidadPago modalidad, EstadoSuscripcion estado, ZonaAcceso zona, int pases,
            int sesiones, Especialidad especialidad) { }

    private void cerrarVentana() {
        Stage stage = (Stage) btnGuardar.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }
}
