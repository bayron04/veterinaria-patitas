package cl.duoc.veterinaria.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase centralizada para la conexión a MySQL (IE 3.2.2).
 * Todos los parámetros de conexión están solo aquí.
 * Valores por defecto de Laragon: usuario root sin contraseña, puerto 3306.
 */
public final class ConexionBD {

    private static final String HOST = "localhost";
    private static final int PUERTO = 3306;
    private static final String BASE_DATOS = "veterinaria_db";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BASE_DATOS
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";

    private ConexionBD() {
        // Clase utilitaria: no se instancia.
    }

    /** Abre y devuelve una nueva conexión. Quien la pide es responsable de cerrarla. */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /**
     * Cierra una conexión abierta, si existe, sin lanzar errores.
     * Se usa en el bloque finally de las operaciones con transacción; las demás
     * operaciones cierran sus recursos automáticamente con try-with-resources.
     */
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }

    /** Deshace una transacción en curso, si existe. */
    public static void deshacer(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.rollback();
            } catch (SQLException e) {
                System.err.println("No se pudo deshacer la transacción: " + e.getMessage());
            }
        }
    }
}
