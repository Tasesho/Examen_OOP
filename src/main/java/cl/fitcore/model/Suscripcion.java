package cl.fitcore.model;

import cl.fitcore.exception.ValidacionException;
import cl.fitcore.model.enums.EstadoSuscripcion;
import cl.fitcore.model.enums.ModalidadPago;
import java.util.Objects;

/**
 * Clase abstracta base que representa una suscripción 24/7 en FitCore (C1, C2, C5, C6).
 * Define los atributos comunes, validaciones de dominio y el contrato polimórfico de cálculo.
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public abstract class Suscripcion implements Facturable {

    public static final String PATRON_CODIGO = "^PSG-\\d{4}$";
    public static final int DURACION_MINIMA = 1;
    public static final int DURACION_MAXIMA = 12;

    private int id;
    private final String codigo;
    private Socio socio;
    private int duracionMeses;
    private ModalidadPago modalidadPago;
    private EstadoSuscripcion estado;

    protected Suscripcion(String codigo, Socio socio, int duracionMeses, ModalidadPago modalidadPago)
            throws ValidacionException {
        this(0, codigo, socio, duracionMeses, modalidadPago, EstadoSuscripcion.PENDIENTE);
    }

    protected Suscripcion(int id, String codigo, Socio socio, int duracionMeses,
                          ModalidadPago modalidadPago, EstadoSuscripcion estado)
            throws ValidacionException {
        if (codigo == null || !codigo.trim().toUpperCase().matches(PATRON_CODIGO)) {
            throw new ValidacionException(
                "El código de suscripción debe seguir el formato PSG-0000 (ej. PSG-0001)."
            );
        }
        this.id = id;
        this.codigo = codigo.trim().toUpperCase();
        setSocio(socio);
        setDuracionMeses(duracionMeses);
        setModalidadPago(modalidadPago);
        setEstado(estado != null ? estado : EstadoSuscripcion.PENDIENTE);
    }

    public abstract double calcularCostoMensual();

    public abstract String getTipoPlanNombre();

    @Override
    public double calcularTotalPeriodo() {
        return calcularCostoMensual() * duracionMeses;
    }

    /**
     * Sobrecarga funcional (IE 1.2.1): proyecta el costo total para una cantidad
     * personalizada de meses sin modificar la duración contratada.
     */
    public double calcularTotalPeriodo(int mesesSimulados) throws ValidacionException {
        if (mesesSimulados < DURACION_MINIMA || mesesSimulados > DURACION_MAXIMA) {
            throw new ValidacionException(
                "La duración simulada debe estar entre " + DURACION_MINIMA + " y " + DURACION_MAXIMA + " meses."
            );
        }
        return calcularCostoMensual() * mesesSimulados;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public Socio getSocio() {
        return socio;
    }

    public final void setSocio(Socio socio) throws ValidacionException {
        if (socio == null) {
            throw new ValidacionException("Debe asociar un socio válido a la suscripción.");
        }
        this.socio = socio;
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    public final void setDuracionMeses(int duracionMeses) throws ValidacionException {
        if (duracionMeses < DURACION_MINIMA || duracionMeses > DURACION_MAXIMA) {
            throw new ValidacionException(
                "La duración debe estar entre " + DURACION_MINIMA + " y " + DURACION_MAXIMA + " meses."
            );
        }
        this.duracionMeses = duracionMeses;
    }

    public ModalidadPago getModalidadPago() {
        return modalidadPago;
    }

    public final void setModalidadPago(ModalidadPago modalidadPago) throws ValidacionException {
        if (modalidadPago == null) {
            throw new ValidacionException("Debe seleccionar una modalidad de pago válida.");
        }
        this.modalidadPago = modalidadPago;
    }

    public EstadoSuscripcion getEstado() {
        return estado;
    }

    public final void setEstado(EstadoSuscripcion estado) throws ValidacionException {
        if (estado == null) {
            throw new ValidacionException("Debe seleccionar un estado válido para la suscripción.");
        }
        this.estado = estado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Suscripcion that)) return false;
        return Objects.equals(codigo, that.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}
