package cl.fitcore.persistence.dao;

import cl.fitcore.exception.PersistenciaException;
import cl.fitcore.model.Suscripcion;
import java.util.List;
import java.util.Optional;

/**
 * Contrato DAO para las operaciones CRUD de la jerarquía Suscripcion (IE 2.7.1, IE 3.4.1).
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public interface SuscripcionDAO {

    void insertar(Suscripcion suscripcion) throws PersistenciaException;

    void actualizar(Suscripcion suscripcion) throws PersistenciaException;

    void eliminarPorCodigo(String codigo) throws PersistenciaException;

    Optional<Suscripcion> buscarPorCodigo(String codigo) throws PersistenciaException;

    List<Suscripcion> listarTodas() throws PersistenciaException;

    int contarPorRutSocio(String rutSocio) throws PersistenciaException;

    int contarVigentesPorTipo(String tipoPlanCodigo) throws PersistenciaException;
}
