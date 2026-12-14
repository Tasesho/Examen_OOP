package cl.fitcore.service;

import cl.fitcore.exception.PersistenciaException;
import cl.fitcore.model.Socio;
import cl.fitcore.repository.SocioRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Servicio de negocio para la gestión de socios de FitCore 24/7.
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public class SocioService {

    private final SocioRepository socioRepository;

    public SocioService(SocioRepository socioRepository) {
        this.socioRepository = Objects.requireNonNull(socioRepository, "SocioRepository no puede ser nulo");
    }

    public void guardarOActualizar(Socio socio) throws PersistenciaException {
        socioRepository.guardarOActualizar(socio);
    }

    public Optional<Socio> buscarPorRut(String rut) throws PersistenciaException {
        return socioRepository.buscarPorRut(rut);
    }

    public List<Socio> listarTodos() throws PersistenciaException {
        return socioRepository.listarTodos();
    }
}
