package cl.fitcore.exception;

/**
 * Excepción específica cuando una operación infringe una regla de negocio
 * (código duplicado, límite por socio o capacidad máxima por tipo de plan).
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public class ReglaNegocioException extends Exception {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
