package cl.fitcore.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Clase dedicada a la gestión centralizada de la conexión JDBC con MySQL (IE 3.2.2).
 * Lee credenciales desde archivo local .env (excluido en Git) o variables de entorno,
 * usando los valores estándar de XAMPP como respaldo local.
 *
 * @author Benjamin Vasquez
 * @author Juan Chavez
 * @author Alan Apablaza
 */
public final class DatabaseConfig {

    private static final String DEFAULT_URL =
        "jdbc:mysql://localhost:3306/fitcore_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        Map<String, String> envFile = cargarArchivoEnv(Path.of(".env"));
        URL = resolverValor("DB_URL", envFile, DEFAULT_URL);
        USER = resolverValor("DB_USER", envFile, DEFAULT_USER);
        PASSWORD = resolverValor("DB_PASSWORD", envFile, DEFAULT_PASSWORD);
    }

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void cerrarConexion(Connection connection) {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ignored) {
            }
        }
    }

    private static String resolverValor(String clave, Map<String, String> envFile, String valorPorDefecto) {
        String envSistema = System.getenv(clave);
        if (envSistema != null && !envSistema.isBlank()) {
            return envSistema.trim();
        }
        if (envFile.containsKey(clave)) {
            return envFile.get(clave);
        }
        return valorPorDefecto;
    }

    private static Map<String, String> cargarArchivoEnv(Path rutaEnv) {
        Map<String, String> valores = new HashMap<>();
        if (!Files.exists(rutaEnv)) {
            return valores;
        }
        try (BufferedReader reader = Files.newBufferedReader(rutaEnv, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String limpia = linea.trim();
                if (limpia.isEmpty() || limpia.startsWith("#") || !limpia.contains("=")) {
                    continue;
                }
                int idx = limpia.indexOf('=');
                String k = limpia.substring(0, idx).trim();
                String v = limpia.substring(idx + 1).trim();
                valores.put(k, v);
            }
        } catch (IOException ignored) {
        }
        return valores;
    }
}
