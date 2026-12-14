package cl.fitcore.model;

import cl.fitcore.exception.ValidacionException;
import cl.fitcore.model.enums.EstadoSuscripcion;
import cl.fitcore.model.enums.ModalidadPago;
import cl.fitcore.model.enums.ZonaAcceso;

/**
 * Subtipo 1 de suscripción: PlanSoloGimnasio (PSG).
 * Acceso 24/7 a instalaciones según zona elegida y pases mensuales de invitado.
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public class PlanSoloGimnasio extends Suscripcion {

    public static final double TARIFA_BASE = 25_000.0;
    public static final double RECARGO_ZONA_COMPLETA = 6_000.0;
    public static final double VALOR_PASE_INVITADO = 2_500.0;
    public static final double DESCUENTO_CONTADO = 2_000.0;
    public static final double RECARGO_CREDITO = 1_500.0;

    public static final int PASES_MINIMOS = 0;
    public static final int PASES_MAXIMOS = 4;

    private ZonaAcceso zonaAcceso;
    private int pasesInvitado;

    public PlanSoloGimnasio(String codigo, Socio socio, int duracionMeses, ModalidadPago modalidadPago,
                            ZonaAcceso zonaAcceso, int pasesInvitado) throws ValidacionException {
        super(codigo, socio, duracionMeses, modalidadPago);
        setZonaAcceso(zonaAcceso);
        setPasesInvitado(pasesInvitado);
    }

    public PlanSoloGimnasio(int id, String codigo, Socio socio, int duracionMeses, ModalidadPago modalidadPago,
                            EstadoSuscripcion estado, ZonaAcceso zonaAcceso, int pasesInvitado)
            throws ValidacionException {
        super(id, codigo, socio, duracionMeses, modalidadPago, estado);
        setZonaAcceso(zonaAcceso);
        setPasesInvitado(pasesInvitado);
    }

    @Override
    public double calcularCostoMensual() {
        double total = TARIFA_BASE;
        if (zonaAcceso == ZonaAcceso.COMPLETA) {
            total += RECARGO_ZONA_COMPLETA;
        }
        total += pasesInvitado * VALOR_PASE_INVITADO;

        total += switch (getModalidadPago()) {
            case CONTADO -> -DESCUENTO_CONTADO;
            case DEBITO_TRANSFERENCIA -> 0.0;
            case CREDITO -> RECARGO_CREDITO;
        };
        return total;
    }

    @Override
    public String getTipoPlanNombre() {
        return "Plan Solo Gimnasio (PSG)";
    }

    @Override
    public String generarDetalleCobro() {
        double recargoZona = (zonaAcceso == ZonaAcceso.COMPLETA) ? RECARGO_ZONA_COMPLETA : 0.0;
        double totalPases = pasesInvitado * VALOR_PASE_INVITADO;
        double ajustePago = switch (getModalidadPago()) {
            case CONTADO -> -DESCUENTO_CONTADO;
            case DEBITO_TRANSFERENCIA -> 0.0;
            case CREDITO -> RECARGO_CREDITO;
        };

        return String.format(
            "Código: %s | %s%n" +
            "Socio: %s%n" +
            "Base PSG: $%,.0f + Zona (%s): $%,.0f + Pases (%d): $%,.0f + Ajuste pago (%s): $%,.0f%n" +
            "Costo Mensual: $%,.0f x %d mes(es) = Total Período: $%,.0f",
            getCodigo(), getTipoPlanNombre(),
            getSocio(),
            TARIFA_BASE, zonaAcceso.getEtiqueta(), recargoZona, pasesInvitado, totalPases,
            getModalidadPago().getEtiqueta(), ajustePago,
            calcularCostoMensual(), getDuracionMeses(), calcularTotalPeriodo()
        );
    }

    public ZonaAcceso getZonaAcceso() {
        return zonaAcceso;
    }

    public final void setZonaAcceso(ZonaAcceso zonaAcceso) throws ValidacionException {
        if (zonaAcceso == null) {
            throw new ValidacionException("Debe seleccionar una zona de acceso (Cardio, Pesas o Completa).");
        }
        this.zonaAcceso = zonaAcceso;
    }

    public int getPasesInvitado() {
        return pasesInvitado;
    }

    public final void setPasesInvitado(int pasesInvitado) throws ValidacionException {
        if (pasesInvitado < PASES_MINIMOS || pasesInvitado > PASES_MAXIMOS) {
            throw new ValidacionException(
                "Los pases de invitado deben estar entre " + PASES_MINIMOS + " y " + PASES_MAXIMOS + " al mes."
            );
        }
        this.pasesInvitado = pasesInvitado;
    }
}
