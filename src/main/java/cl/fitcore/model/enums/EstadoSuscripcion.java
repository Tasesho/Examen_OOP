package cl.fitcore.model.enums;

/**
 * Lista cerrada y ordenada del ciclo de vida de una suscripción (C6).
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public enum EstadoSuscripcion {
    PENDIENTE("Pendiente"),
    ACTIVA("Activa"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    EstadoSuscripcion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
