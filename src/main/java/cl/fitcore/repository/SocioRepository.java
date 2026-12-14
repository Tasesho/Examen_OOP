package cl.fitcore.repository;

import cl.fitcore.exception.PersistenciaException;
import cl.fitcore.model.Socio;
import cl.fitcore.persistence.dao.SocioDAO;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Repositorio que centraliza las operaciones de acceso a datos de Socio
 * operando exclusivamente contra la interfaz SocioDAO (IE 2.7.1, IE 3.4.1).
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public class SocioRepository {

    private final SocioDAO socioDAO;

    public SocioRepository(SocioDAO socioDAO) {
        this.socioDAO = Objects.requireNonNull(socioDAO, "SocioDAO no puede ser nulo");
    }

    public void guardarOActualizar(Socio socio) throws PersistenciaException {
        Optional<Socio> existente = socioDAO.buscarPorRut(socio.getRut());
        if (existente.isPresent()) {
            socioDAO.actualizar(socio);
        } else {
            socioDAO.insertar(socio);
        }
    }

    public Optional<Socio> buscarPorRut(String rut) throws PersistenciaException {
        return socioDAO.buscarPorRut(rut);
    }

    public List<Socio> listarTodos() throws PersistenciaException {
        return socioDAO.listarTodos();
    }
}
