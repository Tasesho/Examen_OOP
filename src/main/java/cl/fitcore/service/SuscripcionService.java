package cl.fitcore.service;

import cl.fitcore.exception.PersistenciaException;
import cl.fitcore.exception.ReglaNegocioException;
import cl.fitcore.model.PlanConEntrenamiento;
import cl.fitcore.model.PlanSoloGimnasio;
import cl.fitcore.model.Suscripcion;
import cl.fitcore.model.enums.EstadoSuscripcion;
import cl.fitcore.repository.SocioRepository;
import cl.fitcore.repository.SuscripcionRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Servicio de negocio que valida y aplica las reglas de FitCore 24/7:
 * - Código único e inmutable.
 * - Máximo 3 suscripciones por socio.
 * - Capacidad máxima vigente: 20 PlanSoloGimnasio (PSG) y 10 PlanConEntrenamiento (PCE).
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public class SuscripcionService {

    private final SuscripcionRepository suscripcionRepository;
    private final SocioRepository socioRepository;

    public SuscripcionService(SuscripcionRepository suscripcionRepository, SocioRepository socioRepository) {
        this.suscripcionRepository = Objects.requireNonNull(suscripcionRepository);
        this.socioRepository = Objects.requireNonNull(socioRepository);
    }

    public void registrarNuevaSuscripcion(Suscripcion nueva, boolean registrarNuevoSocio)
            throws ReglaNegocioException, PersistenciaException {

        if (suscripcionRepository.buscarPorCodigo(nueva.getCodigo()).isPresent()) {
            throw new ReglaNegocioException(
                "Ya existe una suscripción registrada con el código " + nueva.getCodigo() + "."
            );
        }

        int actualesSocio = suscripcionRepository.contarPorRutSocio(nueva.getSocio().getRut());
        if (actualesSocio >= SuscripcionRepository.MAX_SUSCRIPCIONES_POR_SOCIO) {
            throw new ReglaNegocioException(
                "El socio " + nueva.getSocio().getNombreCompleto() + " ya alcanzó el límite máximo de "
                    + SuscripcionRepository.MAX_SUSCRIPCIONES_POR_SOCIO + " suscripciones."
            );
        }

        if (nueva.getEstado() != EstadoSuscripcion.FINALIZADA) {
            validarCapacidadPorTipo(nueva);
        }

        if (registrarNuevoSocio) {
            socioRepository.guardarOActualizar(nueva.getSocio());
        }

        suscripcionRepository.registrar(nueva);
    }

    public void actualizarSuscripcion(Suscripcion editada, boolean actualizarDatosSocio)
            throws ReglaNegocioException, PersistenciaException {

        Optional<Suscripcion> originalOpt = suscripcionRepository.buscarPorCodigo(editada.getCodigo());
        if (originalOpt.isEmpty()) {
            throw new ReglaNegocioException(
                "No se encontró la suscripción " + editada.getCodigo() + " para editar."
            );
        }
        Suscripcion original = originalOpt.get();
        editada.setId(original.getId());

        boolean cambioSocio = !original.getSocio().getRut().equals(editada.getSocio().getRut());
        if (cambioSocio) {
            int actualesNuevoSocio = suscripcionRepository.contarPorRutSocio(editada.getSocio().getRut());
            if (actualesNuevoSocio >= SuscripcionRepository.MAX_SUSCRIPCIONES_POR_SOCIO) {
                throw new ReglaNegocioException(
                    "El socio seleccionado ya alcanzó el máximo de "
                        + SuscripcionRepository.MAX_SUSCRIPCIONES_POR_SOCIO + " suscripciones."
                );
            }
        }

        boolean ocupabaCupoAntes = original.getEstado() != EstadoSuscripcion.FINALIZADA
            && original.getClass().equals(editada.getClass());
        boolean ocupaCupoAhora = editada.getEstado() != EstadoSuscripcion.FINALIZADA;

        if (ocupaCupoAhora && !ocupabaCupoAntes) {
            validarCapacidadPorTipo(editada);
        }

        if (actualizarDatosSocio) {
            socioRepository.guardarOActualizar(editada.getSocio());
        }

        suscripcionRepository.actualizar(editada);
    }

    public void eliminarSuscripcion(String codigo) throws PersistenciaException {
        suscripcionRepository.eliminarPorCodigo(codigo);
    }

    public List<Suscripcion> listarTodas() throws PersistenciaException {
        return suscripcionRepository.listarTodas();
    }

    public List<Suscripcion> buscarSuscripciones(String criterioTexto) throws PersistenciaException {
        return buscarSuscripciones(criterioTexto, null);
    }

    /**
     * Sobrecarga funcional (IE 1.2.1): filtra por texto y opcionalmente por estado.
     */
    public List<Suscripcion> buscarSuscripciones(String criterioTexto, EstadoSuscripcion estadoFiltro)
            throws PersistenciaException {
        String filtro = (criterioTexto == null) ? "" : criterioTexto.trim().toLowerCase();
        return suscripcionRepository.listarTodas().stream()
            .filter(s -> estadoFiltro == null || s.getEstado() == estadoFiltro)
            .filter(s -> filtro.isEmpty()
                || s.getCodigo().toLowerCase().contains(filtro)
                || s.getSocio().getRut().toLowerCase().contains(filtro)
                || s.getSocio().getNombreCompleto().toLowerCase().contains(filtro))
            .collect(Collectors.toList());
    }

    private void validarCapacidadPorTipo(Suscripcion suscripcion)
            throws ReglaNegocioException, PersistenciaException {
        int vigentesActuales = suscripcionRepository.contarVigentesPorTipo(suscripcion);
        if (suscripcion instanceof PlanSoloGimnasio
                && vigentesActuales >= SuscripcionRepository.CAPACIDAD_MAX_PSG) {
            throw new ReglaNegocioException(
                "Se alcanzó la capacidad máxima vigente de " + SuscripcionRepository.CAPACIDAD_MAX_PSG
                    + " planes Solo Gimnasio (PSG)."
            );
        }
        if (suscripcion instanceof PlanConEntrenamiento
                && vigentesActuales >= SuscripcionRepository.CAPACIDAD_MAX_PCE) {
            throw new ReglaNegocioException(
                "Se alcanzó la capacidad máxima vigente de " + SuscripcionRepository.CAPACIDAD_MAX_PCE
                    + " planes Con Entrenamiento (PCE)."
            );
        }
    }
}
