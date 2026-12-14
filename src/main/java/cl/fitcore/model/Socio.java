package cl.fitcore.model;

import cl.fitcore.exception.ValidacionException;
import java.util.Objects;

/**
 * Entidad relacionada que representa a un socio de FitCore 24/7 (C4).
 * Un socio puede tener asociadas múltiples suscripciones (relación 1:N).
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public class Socio {

    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Socio(String rut, String nombreCompleto, String telefono) throws ValidacionException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public final void setRut(String rut) throws ValidacionException {
        String normalizado = normalizarRut(rut);
        if (!esRutChilenoValido(normalizado)) {
            throw new ValidacionException(
                "El RUT ingresado no es válido. Use formato chileno con guion y dígito verificador correcto (ej. 18456321-8)."
            );
        }
        this.rut = normalizado;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public final void setNombreCompleto(String nombreCompleto) throws ValidacionException {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new ValidacionException("El nombre completo del socio es obligatorio y no puede quedar vacío.");
        }
        String limpio = nombreCompleto.trim();
        if (limpio.length() < 3 || limpio.length() > 100) {
            throw new ValidacionException("El nombre completo debe tener entre 3 y 100 caracteres.");
        }
        this.nombreCompleto = limpio;
    }

    public String getTelefono() {
        return telefono;
    }

    public final void setTelefono(String telefono) throws ValidacionException {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new ValidacionException("El teléfono debe contener exactamente 9 dígitos numéricos (ej. 987654321).");
        }
        this.telefono = telefono.trim();
    }

    public static String normalizarRut(String rutBruto) {
        if (rutBruto == null) {
            return "";
        }
        return rutBruto.trim().replace(".", "").replace(" ", "").toUpperCase();
    }

    public static boolean esRutChilenoValido(String rutNormalizado) {
        if (rutNormalizado == null || !rutNormalizado.matches("^\\d{7,8}-[0-9K]$")) {
            return false;
        }
        String[] partes = rutNormalizado.split("-");
        String cuerpo = partes[0];
        char dvIngresado = partes[1].charAt(0);

        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            int digito = Character.getNumericValue(cuerpo.charAt(i));
            suma += digito * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }

        int resto = 11 - (suma % 11);
        char dvEsperado;
        if (resto == 11) {
            dvEsperado = '0';
        } else if (resto == 10) {
            dvEsperado = 'K';
        } else {
            dvEsperado = Character.forDigit(resto, 10);
        }

        return dvIngresado == dvEsperado;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Socio socio)) return false;
        return Objects.equals(rut, socio.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }
}
