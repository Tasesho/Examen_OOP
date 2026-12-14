package cl.fitcore.exception;

/**
 * Excepción específica para errores de formato, rango o obligatoriedad en datos de entrada (C7).
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public class ValidacionException extends Exception {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
