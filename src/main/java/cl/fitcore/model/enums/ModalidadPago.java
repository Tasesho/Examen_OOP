package cl.fitcore.model.enums;

/**
 * Modalidades de pago disponibles en FitCore 24/7.
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public enum ModalidadPago {
    CONTADO("Contado"),
    DEBITO_TRANSFERENCIA("Débito/Transferencia"),
    CREDITO("Crédito");

    private final String etiqueta;

    ModalidadPago(String etiqueta) {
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
