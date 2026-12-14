package cl.fitcore.model.enums;

/**
 * Zonas de acceso para PlanSoloGimnasio (PSG).
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public enum ZonaAcceso {
    CARDIO("Cardio"),
    PESAS("Pesas"),
    COMPLETA("Completa");

    private final String etiqueta;

    ZonaAcceso(String etiqueta) {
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
