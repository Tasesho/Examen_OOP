package cl.fitcore.model;

import cl.fitcore.exception.ValidacionException;
import cl.fitcore.model.enums.Especialidad;
import cl.fitcore.model.enums.ModalidadPago;
import cl.fitcore.model.enums.ZonaAcceso;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias JUnit 5 para validar polimorfismo, cálculos de tarifa y reglas de dominio.
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
class SuscripcionModelTest {

    @Test
    void calculoPlanSoloGimnasioZonaCompletaConInvitadosYContado() throws ValidacionException {
        Socio socio = new Socio("18456321-5", "Camila Soto Rojas", "987654321");
        // Base 25.000 + Completa 6.000 + (2 * 2.500 = 5.000) - Contado 2.000 = 34.000
        Suscripcion plan = new PlanSoloGimnasio(
            "PSG-0001", socio, 6, ModalidadPago.CONTADO, ZonaAcceso.COMPLETA, 2
        );

        assertEquals(34_000.0, plan.calcularCostoMensual());
        assertEquals(204_000.0, plan.calcularTotalPeriodo());
        assertEquals(102_000.0, plan.calcularTotalPeriodo(3));
        assertTrue(plan.generarDetalleCobro().contains("PSG-0001"));
    }

    @Test
    void calculoPlanConEntrenamientoRehabilitacionYCredito() throws ValidacionException {
        Socio socio = new Socio("19876543-0", "Matias Contreras Silva", "912345678");
        // Base 45.000 + (3 * 8.000 = 24.000) + Rehabilitacion 5.000 + Credito 2.000 = 76.000
        Suscripcion plan = new PlanConEntrenamiento(
            "PSG-0002", socio, 4, ModalidadPago.CREDITO, 3, Especialidad.REHABILITACION
        );

        assertEquals(76_000.0, plan.calcularCostoMensual());
        assertEquals(304_000.0, plan.calcularTotalPeriodo());
    }

    @Test
    void rechazaCodigoInvalidoORutInvalido() throws ValidacionException {
        Socio socio = new Socio("18456321-5", "Camila Soto Rojas", "987654321");

        assertThrows(ValidacionException.class, () ->
            new PlanSoloGimnasio("ABC-123", socio, 3, ModalidadPago.CONTADO, ZonaAcceso.CARDIO, 1)
        );

        assertThrows(ValidacionException.class, () ->
            new Socio("18456321-0", "Nombre Prueba", "987654321")
        );
    }
}
