package cl.fitcore.model.enums;

/**
 * Especialidades disponibles para PlanConEntrenamiento (PCE).
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public enum Especialidad {
    FUERZA("Fuerza"),
    FUNCIONAL("Funcional"),
    REHABILITACION("Rehabilitación");

    private final String etiqueta;

    Especialidad(String etiqueta) {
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
