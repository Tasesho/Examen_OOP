package cl.fitcore.persistence.dao;

import cl.fitcore.exception.PersistenciaException;
import cl.fitcore.model.Socio;
import java.util.List;
import java.util.Optional;

/**
 * Contrato DAO para las operaciones de persistencia de la entidad Socio (IE 2.7.1, IE 3.4.1).
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public interface SocioDAO {

    void insertar(Socio socio) throws PersistenciaException;

    void actualizar(Socio socio) throws PersistenciaException;

    Optional<Socio> buscarPorRut(String rut) throws PersistenciaException;

    List<Socio> listarTodos() throws PersistenciaException;
}
