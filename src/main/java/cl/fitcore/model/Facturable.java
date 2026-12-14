package cl.fitcore.model;

/**
 * Contrato común de facturación implementado por los distintos tipos de suscripción (C3).
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public interface Facturable {

    /**
     * Calcula el monto total del período contratado (costo mensual por duración en meses).
     *
     * @return monto total en pesos chilenos
     */
    double calcularTotalPeriodo();

    /**
     * Genera un resumen legible con el desglose del cálculo mensual y total.
     *
     * @return detalle formateado de cobro
     */
    String generarDetalleCobro();
}
