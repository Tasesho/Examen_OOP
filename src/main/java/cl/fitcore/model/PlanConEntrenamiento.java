package cl.fitcore.model;

import cl.fitcore.exception.ValidacionException;
import cl.fitcore.model.enums.Especialidad;
import cl.fitcore.model.enums.EstadoSuscripcion;
import cl.fitcore.model.enums.ModalidadPago;

/**
 * Subtipo 2 de suscripción: PlanConEntrenamiento (PCE).
 * Acceso 24/7 más sesiones semanales guiadas por profesionales según especialidad.
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public class PlanConEntrenamiento extends Suscripcion {

    public static final double TARIFA_BASE = 45_000.0;
    public static final double VALOR_POR_SESION = 8_000.0;
    public static final double RECARGO_REHABILITACION = 5_000.0;
    public static final double DESCUENTO_CONTADO = 3_000.0;
    public static final double RECARGO_CREDITO = 2_000.0;

    public static final int SESIONES_MINIMAS = 1;
    public static final int SESIONES_MAXIMAS = 6;

    private int sesionesSemanales;
    private Especialidad especialidad;

    public PlanConEntrenamiento(String codigo, Socio socio, int duracionMeses, ModalidadPago modalidadPago,
                                int sesionesSemanales, Especialidad especialidad) throws ValidacionException {
        super(codigo, socio, duracionMeses, modalidadPago);
        setSesionesSemanales(sesionesSemanales);
        setEspecialidad(especialidad);
    }

    public PlanConEntrenamiento(int id, String codigo, Socio socio, int duracionMeses, ModalidadPago modalidadPago,
                                EstadoSuscripcion estado, int sesionesSemanales, Especialidad especialidad)
            throws ValidacionException {
        super(id, codigo, socio, duracionMeses, modalidadPago, estado);
        setSesionesSemanales(sesionesSemanales);
        setEspecialidad(especialidad);
    }

    @Override
    public double calcularCostoMensual() {
        double total = TARIFA_BASE + (sesionesSemanales * VALOR_POR_SESION);
        if (especialidad == Especialidad.REHABILITACION) {
            total += RECARGO_REHABILITACION;
        }

        total += switch (getModalidadPago()) {
            case CONTADO -> -DESCUENTO_CONTADO;
            case DEBITO_TRANSFERENCIA -> 0.0;
            case CREDITO -> RECARGO_CREDITO;
        };
        return total;
    }

    @Override
    public String getTipoPlanNombre() {
        return "Plan Con Entrenamiento (PCE)";
    }

    @Override
    public String generarDetalleCobro() {
        double totalSesiones = sesionesSemanales * VALOR_POR_SESION;
        double recargoEsp = (especialidad == Especialidad.REHABILITACION) ? RECARGO_REHABILITACION : 0.0;
        double ajustePago = switch (getModalidadPago()) {
            case CONTADO -> -DESCUENTO_CONTADO;
            case DEBITO_TRANSFERENCIA -> 0.0;
            case CREDITO -> RECARGO_CREDITO;
        };

        return String.format(
            "Código: %s | %s%n" +
            "Socio: %s%n" +
            "Base PCE: $%,.0f + Sesiones (%d/sem): $%,.0f + Especialidad (%s): $%,.0f + Ajuste pago (%s): $%,.0f%n" +
            "Costo Mensual: $%,.0f x %d mes(es) = Total Período: $%,.0f",
            getCodigo(), getTipoPlanNombre(),
            getSocio(),
            TARIFA_BASE, sesionesSemanales, totalSesiones, especialidad.getEtiqueta(), recargoEsp,
            getModalidadPago().getEtiqueta(), ajustePago,
            calcularCostoMensual(), getDuracionMeses(), calcularTotalPeriodo()
        );
    }

    public int getSesionesSemanales() {
        return sesionesSemanales;
    }

    public final void setSesionesSemanales(int sesionesSemanales) throws ValidacionException {
        if (sesionesSemanales < SESIONES_MINIMAS || sesionesSemanales > SESIONES_MAXIMAS) {
            throw new ValidacionException(
                "Las sesiones semanales deben estar entre " + SESIONES_MINIMAS + " y " + SESIONES_MAXIMAS + "."
            );
        }
        this.sesionesSemanales = sesionesSemanales;
    }

    public Especialidad getEspecialidad() {
        return especialidad;
    }

    public final void setEspecialidad(Especialidad especialidad) throws ValidacionException {
        if (especialidad == null) {
            throw new ValidacionException("Debe seleccionar una especialidad (Fuerza, Funcional o Rehabilitación).");
        }
        this.especialidad = especialidad;
    }
}
