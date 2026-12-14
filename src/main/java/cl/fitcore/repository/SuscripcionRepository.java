package cl.fitcore.repository;

import cl.fitcore.exception.PersistenciaException;
import cl.fitcore.model.PlanConEntrenamiento;
import cl.fitcore.model.PlanSoloGimnasio;
import cl.fitcore.model.Suscripcion;
import cl.fitcore.persistence.dao.SuscripcionDAO;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Repositorio que centraliza las operaciones de dominio sobre Suscripcion,
 * desacoplando las capas superiores de la implementación concreta de JDBC (IE 2.7.1, IE 3.4.1).
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public class SuscripcionRepository {

    public static final int MAX_SUSCRIPCIONES_POR_SOCIO = 3;
    public static final int CAPACIDAD_MAX_PSG = 20;
    public static final int CAPACIDAD_MAX_PCE = 10;

    private final SuscripcionDAO suscripcionDAO;

    public SuscripcionRepository(SuscripcionDAO suscripcionDAO) {
        this.suscripcionDAO = Objects.requireNonNull(suscripcionDAO, "SuscripcionDAO no puede ser nulo");
    }

    public void registrar(Suscripcion suscripcion) throws PersistenciaException {
        suscripcionDAO.insertar(suscripcion);
    }

    public void actualizar(Suscripcion suscripcion) throws PersistenciaException {
        suscripcionDAO.actualizar(suscripcion);
    }

    public void eliminarPorCodigo(String codigo) throws PersistenciaException {
        suscripcionDAO.eliminarPorCodigo(codigo);
    }

    public Optional<Suscripcion> buscarPorCodigo(String codigo) throws PersistenciaException {
        return suscripcionDAO.buscarPorCodigo(codigo);
    }

    public List<Suscripcion> listarTodas() throws PersistenciaException {
        return suscripcionDAO.listarTodas();
    }

    public int contarPorRutSocio(String rutSocio) throws PersistenciaException {
        return suscripcionDAO.contarPorRutSocio(rutSocio);
    }

    public int contarVigentesPorTipo(Suscripcion suscripcion) throws PersistenciaException {
        String tipoCodigo = (suscripcion instanceof PlanSoloGimnasio)
            ? "SOLO_GIMNASIO"
            : (suscripcion instanceof PlanConEntrenamiento)
                ? "CON_ENTRENAMIENTO"
                : "";
        return suscripcionDAO.contarVigentesPorTipo(tipoCodigo);
    }
}
