package cl.fitcore.persistence.dao.jdbc;

import cl.fitcore.config.DatabaseConfig;
import cl.fitcore.exception.PersistenciaException;
import cl.fitcore.exception.ValidacionException;
import cl.fitcore.model.Socio;
import cl.fitcore.persistence.dao.SocioDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC concreta de SocioDAO utilizando sentencias parametrizadas
 * y cierre garantizado de recursos mediante try-with-resources (IE 3.2.2, IE 3.3.1).
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public class SocioDAOJdbc implements SocioDAO {

    private static final String SQL_INSERT =
        "INSERT INTO socio (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE =
        "UPDATE socio SET nombre_completo = ?, telefono = ? WHERE rut = ?";
    private static final String SQL_SELECT_BY_RUT =
        "SELECT rut, nombre_completo, telefono FROM socio WHERE rut = ?";
    private static final String SQL_SELECT_ALL =
        "SELECT rut, nombre_completo, telefono FROM socio ORDER BY nombre_completo ASC";

    @Override
    public void insertar(Socio socio) throws PersistenciaException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {

            ps.setString(1, socio.getRut());
            ps.setString(2, socio.getNombreCompleto());
            ps.setString(3, socio.getTelefono());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se pudo insertar el socio en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error SQL al registrar el socio (" + socio.getRut() + "): " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Socio socio) throws PersistenciaException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, socio.getNombreCompleto());
            ps.setString(2, socio.getTelefono());
            ps.setString(3, socio.getRut());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se encontró el socio con RUT " + socio.getRut() + " para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error SQL al actualizar el socio (" + socio.getRut() + "): " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Socio> buscarPorRut(String rut) throws PersistenciaException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_RUT)) {

            ps.setString(1, Socio.normalizarRut(rut));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearSocio(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al consultar el socio por RUT: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Socio> listarTodos() throws PersistenciaException {
        List<Socio> socios = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                socios.add(mapearSocio(rs));
            }
            return socios;
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al listar los socios registrados: " + e.getMessage(), e);
        }
    }

    private Socio mapearSocio(ResultSet rs) throws SQLException, ValidacionException {
        return new Socio(
            rs.getString("rut"),
            rs.getString("nombre_completo"),
            rs.getString("telefono")
        );
    }
}
