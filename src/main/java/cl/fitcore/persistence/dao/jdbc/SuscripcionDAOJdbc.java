package cl.fitcore.persistence.dao.jdbc;

import cl.fitcore.config.DatabaseConfig;
import cl.fitcore.exception.PersistenciaException;
import cl.fitcore.exception.ValidacionException;
import cl.fitcore.model.PlanConEntrenamiento;
import cl.fitcore.model.PlanSoloGimnasio;
import cl.fitcore.model.Socio;
import cl.fitcore.model.Suscripcion;
import cl.fitcore.model.enums.Especialidad;
import cl.fitcore.model.enums.EstadoSuscripcion;
import cl.fitcore.model.enums.ModalidadPago;
import cl.fitcore.model.enums.ZonaAcceso;
import cl.fitcore.persistence.dao.SuscripcionDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC concreta de SuscripcionDAO para esquema normalizado en 3FN
 * (tabla padre suscripcion + subtablas plan_solo_gimnasio y plan_con_entrenamiento).
 * Todas las operaciones usan PreparedStatement, transacciones atómicas y cierre seguro.
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public class SuscripcionDAOJdbc implements SuscripcionDAO {

    public static final String TIPO_SOLO_GIMNASIO = "SOLO_GIMNASIO";
    public static final String TIPO_CON_ENTRENAMIENTO = "CON_ENTRENAMIENTO";

    private static final String SQL_INSERT_BASE =
        "INSERT INTO suscripcion (codigo, rut_socio, tipo_plan, duracion_meses, modalidad_pago, estado) " +
        "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_INSERT_PSG =
        "INSERT INTO plan_solo_gimnasio (id_suscripcion, zona_acceso, pases_invitado) VALUES (?, ?, ?)";

    private static final String SQL_INSERT_PCE =
        "INSERT INTO plan_con_entrenamiento (id_suscripcion, sesiones_semanales, especialidad) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE_BASE =
        "UPDATE suscripcion SET rut_socio = ?, tipo_plan = ?, duracion_meses = ?, modalidad_pago = ?, estado = ? " +
        "WHERE id = ?";

    private static final String SQL_DELETE_PSG =
        "DELETE FROM plan_solo_gimnasio WHERE id_suscripcion = ?";

    private static final String SQL_DELETE_PCE =
        "DELETE FROM plan_con_entrenamiento WHERE id_suscripcion = ?";

    private static final String SQL_DELETE_BY_CODIGO =
        "DELETE FROM suscripcion WHERE codigo = ?";

    private static final String SQL_SELECT_JOIN =
        "SELECT s.id, s.codigo, s.tipo_plan, s.duracion_meses, s.modalidad_pago, s.estado, " +
        "       so.rut, so.nombre_completo, so.telefono, " +
        "       psg.zona_acceso, psg.pases_invitado, " +
        "       pce.sesiones_semanales, pce.especialidad " +
        "FROM suscripcion s " +
        "INNER JOIN socio so ON s.rut_socio = so.rut " +
        "LEFT JOIN plan_solo_gimnasio psg ON s.id = psg.id_suscripcion " +
        "LEFT JOIN plan_con_entrenamiento pce ON s.id = pce.id_suscripcion ";

    private static final String SQL_COUNT_BY_RUT =
        "SELECT COUNT(*) FROM suscripcion WHERE rut_socio = ?";

    private static final String SQL_COUNT_VIGENTES_TIPO =
        "SELECT COUNT(*) FROM suscripcion WHERE tipo_plan = ? AND estado <> 'FINALIZADA'";

    @Override
    public void insertar(Suscripcion suscripcion) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            String tipoCodigo = obtenerCodigoTipo(suscripcion);
            int idGenerado;

            try (PreparedStatement psBase = conn.prepareStatement(SQL_INSERT_BASE, Statement.RETURN_GENERATED_KEYS)) {
                psBase.setString(1, suscripcion.getCodigo());
                psBase.setString(2, suscripcion.getSocio().getRut());
                psBase.setString(3, tipoCodigo);
                psBase.setInt(4, suscripcion.getDuracionMeses());
                psBase.setString(5, suscripcion.getModalidadPago().name());
                psBase.setString(6, suscripcion.getEstado().name());

                int filasBase = psBase.executeUpdate();
                if (filasBase == 0) {
                    throw new PersistenciaException("No se insertó el registro base de la suscripción.");
                }

                try (ResultSet keys = psBase.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new PersistenciaException("No se pudo obtener el ID autogenerado de la suscripción.");
                    }
                    idGenerado = keys.getInt(1);
                    suscripcion.setId(idGenerado);
                }
            }

            insertarDetalleSubtipo(conn, idGenerado, suscripcion);
            conn.commit();
        } catch (SQLException e) {
            revertirTransaccion(conn);
            throw new PersistenciaException("Error SQL al guardar la suscripción " + suscripcion.getCodigo() + ": " + e.getMessage(), e);
        } catch (PersistenciaException e) {
            revertirTransaccion(conn);
            throw e;
        } finally {
            restaurarYCerrar(conn);
        }
    }

    @Override
    public void actualizar(Suscripcion suscripcion) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            String tipoCodigo = obtenerCodigoTipo(suscripcion);

            try (PreparedStatement psBase = conn.prepareStatement(SQL_UPDATE_BASE)) {
                psBase.setString(1, suscripcion.getSocio().getRut());
                psBase.setString(2, tipoCodigo);
                psBase.setInt(3, suscripcion.getDuracionMeses());
                psBase.setString(4, suscripcion.getModalidadPago().name());
                psBase.setString(5, suscripcion.getEstado().name());
                psBase.setInt(6, suscripcion.getId());

                int filasBase = psBase.executeUpdate();
                if (filasBase == 0) {
                    throw new PersistenciaException("No se encontró la suscripción con ID " + suscripcion.getId() + " para actualizar.");
                }
            }

            try (PreparedStatement psDelPsg = conn.prepareStatement(SQL_DELETE_PSG);
                 PreparedStatement psDelPce = conn.prepareStatement(SQL_DELETE_PCE)) {
                psDelPsg.setInt(1, suscripcion.getId());
                psDelPsg.executeUpdate();

                psDelPce.setInt(1, suscripcion.getId());
                psDelPce.executeUpdate();
            }

            insertarDetalleSubtipo(conn, suscripcion.getId(), suscripcion);
            conn.commit();
        } catch (SQLException e) {
            revertirTransaccion(conn);
            throw new PersistenciaException("Error SQL al actualizar la suscripción " + suscripcion.getCodigo() + ": " + e.getMessage(), e);
        } catch (PersistenciaException e) {
            revertirTransaccion(conn);
            throw e;
        } finally {
            restaurarYCerrar(conn);
        }
    }

    @Override
    public void eliminarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE_BY_CODIGO)) {

            ps.setString(1, codigo.trim().toUpperCase());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se encontró ninguna suscripción con código " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error SQL al eliminar la suscripción " + codigo + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Suscripcion> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = SQL_SELECT_JOIN + "WHERE s.codigo = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearSuscripcion(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al consultar la suscripción " + codigo + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<Suscripcion> listarTodas() throws PersistenciaException {
        String sql = SQL_SELECT_JOIN + "ORDER BY s.codigo ASC";
        List<Suscripcion> lista = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearSuscripcion(rs));
            }
            return lista;
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al cargar las suscripciones desde MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarPorRutSocio(String rutSocio) throws PersistenciaException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_COUNT_BY_RUT)) {

            ps.setString(1, Socio.normalizarRut(rutSocio));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar suscripciones del socio: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarVigentesPorTipo(String tipoPlanCodigo) throws PersistenciaException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_COUNT_VIGENTES_TIPO)) {

            ps.setString(1, tipoPlanCodigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar capacidad vigente por tipo de plan: " + e.getMessage(), e);
        }
    }

    private void insertarDetalleSubtipo(Connection conn, int idSuscripcion, Suscripcion suscripcion)
            throws SQLException, PersistenciaException {
        if (suscripcion instanceof PlanSoloGimnasio psg) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_PSG)) {
                ps.setInt(1, idSuscripcion);
                ps.setString(2, psg.getZonaAcceso().name());
                ps.setInt(3, psg.getPasesInvitado());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo guardar el detalle de PlanSoloGimnasio.");
                }
            }
        } else if (suscripcion instanceof PlanConEntrenamiento pce) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_PCE)) {
                ps.setInt(1, idSuscripcion);
                ps.setInt(2, pce.getSesionesSemanales());
                ps.setString(3, pce.getEspecialidad().name());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo guardar el detalle de PlanConEntrenamiento.");
                }
            }
        } else {
            throw new PersistenciaException("Tipo de suscripción no soportado en persistencia.");
        }
    }

    private Suscripcion mapearSuscripcion(ResultSet rs) throws SQLException, ValidacionException, PersistenciaException {
        Socio socio = new Socio(
            rs.getString("rut"),
            rs.getString("nombre_completo"),
            rs.getString("telefono")
        );

        int id = rs.getInt("id");
        String codigo = rs.getString("codigo");
        String tipoPlan = rs.getString("tipo_plan");
        int duracion = rs.getInt("duracion_meses");
        ModalidadPago modalidad = ModalidadPago.valueOf(rs.getString("modalidad_pago"));
        EstadoSuscripcion estado = EstadoSuscripcion.valueOf(rs.getString("estado"));

        if (TIPO_SOLO_GIMNASIO.equals(tipoPlan)) {
            ZonaAcceso zona = ZonaAcceso.valueOf(rs.getString("zona_acceso"));
            int pases = rs.getInt("pases_invitado");
            return new PlanSoloGimnasio(id, codigo, socio, duracion, modalidad, estado, zona, pases);
        } else if (TIPO_CON_ENTRENAMIENTO.equals(tipoPlan)) {
            int sesiones = rs.getInt("sesiones_semanales");
            Especialidad especialidad = Especialidad.valueOf(rs.getString("especialidad"));
            return new PlanConEntrenamiento(id, codigo, socio, duracion, modalidad, estado, sesiones, especialidad);
        }

        throw new PersistenciaException("Tipo de plan desconocido en base de datos: " + tipoPlan);
    }

    private String obtenerCodigoTipo(Suscripcion suscripcion) throws PersistenciaException {
        if (suscripcion instanceof PlanSoloGimnasio) {
            return TIPO_SOLO_GIMNASIO;
        }
        if (suscripcion instanceof PlanConEntrenamiento) {
            return TIPO_CON_ENTRENAMIENTO;
        }
        throw new PersistenciaException("Subtipo de suscripción no reconocido.");
    }

    private void revertirTransaccion(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void restaurarYCerrar(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
            DatabaseConfig.cerrarConexion(conn);
        }
    }
}
