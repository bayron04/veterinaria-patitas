package cl.duoc.veterinaria.dao;

import cl.duoc.veterinaria.exception.AccesoDatosException;
import cl.duoc.veterinaria.model.Duenio;
import cl.duoc.veterinaria.model.Exotico;
import cl.duoc.veterinaria.model.Gato;
import cl.duoc.veterinaria.model.Mascota;
import cl.duoc.veterinaria.model.Perro;
import cl.duoc.veterinaria.model.Tamanio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación concreta del DAO de mascotas con JDBC y MySQL (IE 3.3.1 / 3.4.1).
 *
 * La herencia del modelo (Mascota -> Perro, Gato, Exotico) se guarda con
 * "una tabla por subclase": la tabla mascota tiene los datos comunes y las
 * tablas perro, gato y exotico guardan solo los datos propios de cada tipo.
 * Por eso insertar y actualizar usan una TRANSACCIÓN: o se guardan las dos
 * filas (mascota + subtipo) o no se guarda ninguna.
 */
public class MascotaDAOImpl implements MascotaDAO {

    private static final String TIPO_PERRO = "PERRO";
    private static final String TIPO_GATO = "GATO";
    private static final String TIPO_EXOTICO = "EXOTICO";

    private static final String SQL_SELECT_BASE =
            "SELECT m.id, m.nombre, m.fecha_nacimiento, m.peso, m.tipo, "
            + "d.id AS duenio_id, d.rut, d.nombre AS duenio_nombre, d.telefono, d.email, "
            + "p.raza, p.tamanio, g.es_interior, e.especie, e.requiere_permiso "
            + "FROM mascota m "
            + "JOIN duenio d ON d.id = m.duenio_id "
            + "LEFT JOIN perro p ON p.mascota_id = m.id "
            + "LEFT JOIN gato g ON g.mascota_id = m.id "
            + "LEFT JOIN exotico e ON e.mascota_id = m.id ";

    private static final String SQL_LISTAR = SQL_SELECT_BASE + "ORDER BY m.nombre";
    private static final String SQL_BUSCAR_ID = SQL_SELECT_BASE + "WHERE m.id = ?";

    private static final String SQL_INSERTAR_MASCOTA =
            "INSERT INTO mascota (nombre, fecha_nacimiento, peso, tipo, duenio_id) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_INSERTAR_PERRO =
            "INSERT INTO perro (raza, tamanio, mascota_id) VALUES (?, ?, ?)";
    private static final String SQL_INSERTAR_GATO =
            "INSERT INTO gato (es_interior, mascota_id) VALUES (?, ?)";
    private static final String SQL_INSERTAR_EXOTICO =
            "INSERT INTO exotico (especie, requiere_permiso, mascota_id) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR_MASCOTA =
            "UPDATE mascota SET nombre = ?, fecha_nacimiento = ?, peso = ?, tipo = ?, duenio_id = ? WHERE id = ?";
    private static final String SQL_ACTUALIZAR_PERRO =
            "UPDATE perro SET raza = ?, tamanio = ? WHERE mascota_id = ?";
    private static final String SQL_ACTUALIZAR_GATO =
            "UPDATE gato SET es_interior = ? WHERE mascota_id = ?";
    private static final String SQL_ACTUALIZAR_EXOTICO =
            "UPDATE exotico SET especie = ?, requiere_permiso = ? WHERE mascota_id = ?";

    /** Al borrar la mascota, ON DELETE CASCADE elimina también la fila del subtipo. */
    private static final String SQL_ELIMINAR = "DELETE FROM mascota WHERE id = ?";

    // ------------------------------- CONSULTAS -------------------------------

    @Override
    public List<Mascota> listarTodos() throws AccesoDatosException {
        List<Mascota> mascotas = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mascotas.add(mapear(rs));
            }
            return mascotas;
        } catch (SQLException e) {
            throw new AccesoDatosException(
                    "No se pudo cargar la lista de mascotas. ¿Está iniciado MySQL en Laragon?", e);
        }
    }

    @Override
    public Optional<Mascota> buscarPorId(int id) throws AccesoDatosException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_BUSCAR_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo buscar la mascota con id " + id + ".", e);
        }
    }

    // ------------------------------- ESCRITURA -------------------------------

    @Override
    public int insertar(Mascota mascota) throws AccesoDatosException {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            conexion.setAutoCommit(false); // inicio de la transacción

            int idGenerado;
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_MASCOTA,
                    Statement.RETURN_GENERATED_KEYS)) {
                llenarDatosComunes(ps, mascota);
                verificarUnaFila(ps.executeUpdate(), "mascota");
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (!claves.next()) {
                        throw new SQLException("La base de datos no devolvió el id de la mascota.");
                    }
                    idGenerado = claves.getInt(1);
                }
            }

            insertarSubtipo(conexion, idGenerado, mascota);
            conexion.commit(); // ambas filas quedan guardadas
            mascota.setId(idGenerado);
            return idGenerado;
        } catch (SQLException e) {
            ConexionBD.deshacer(conexion); // si algo falló, no queda nada a medias
            throw new AccesoDatosException("No se pudo registrar la mascota: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    @Override
    public boolean actualizar(Mascota mascota) throws AccesoDatosException {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            conexion.setAutoCommit(false);

            try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_MASCOTA)) {
                llenarDatosComunes(ps, mascota);
                ps.setInt(6, mascota.getId());
                if (ps.executeUpdate() != 1) {
                    conexion.rollback();
                    return false; // no existe una mascota con ese id
                }
            }
            actualizarSubtipo(conexion, mascota);
            conexion.commit();
            return true;
        } catch (SQLException e) {
            ConexionBD.deshacer(conexion);
            throw new AccesoDatosException("No se pudo actualizar la mascota: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    @Override
    public boolean eliminar(int id) throws AccesoDatosException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo eliminar la mascota: " + e.getMessage(), e);
        }
    }

    // ------------------------------- AUXILIARES -------------------------------

    /** Parámetros 1 a 5, comunes a INSERT y UPDATE de la tabla mascota. */
    private void llenarDatosComunes(PreparedStatement ps, Mascota mascota) throws SQLException {
        ps.setString(1, mascota.getNombre());
        ps.setDate(2, Date.valueOf(mascota.getFechaNacimiento()));
        ps.setDouble(3, mascota.getPeso());
        ps.setString(4, codigoTipo(mascota));
        ps.setInt(5, mascota.getDuenio().getId());
    }

    private void insertarSubtipo(Connection conexion, int idMascota, Mascota mascota) throws SQLException {
        if (mascota instanceof Perro) {
            Perro perro = (Perro) mascota;
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_PERRO)) {
                ps.setString(1, perro.getRaza());
                ps.setString(2, perro.getTamanio().name());
                ps.setInt(3, idMascota);
                verificarUnaFila(ps.executeUpdate(), "perro");
            }
        } else if (mascota instanceof Gato) {
            Gato gato = (Gato) mascota;
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_GATO)) {
                ps.setBoolean(1, gato.isInterior());
                ps.setInt(2, idMascota);
                verificarUnaFila(ps.executeUpdate(), "gato");
            }
        } else if (mascota instanceof Exotico) {
            Exotico exotico = (Exotico) mascota;
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_EXOTICO)) {
                ps.setString(1, exotico.getEspecie());
                ps.setBoolean(2, exotico.isRequierePermiso());
                ps.setInt(3, idMascota);
                verificarUnaFila(ps.executeUpdate(), "exotico");
            }
        }
    }

    private void actualizarSubtipo(Connection conexion, Mascota mascota) throws SQLException {
        if (mascota instanceof Perro) {
            Perro perro = (Perro) mascota;
            try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_PERRO)) {
                ps.setString(1, perro.getRaza());
                ps.setString(2, perro.getTamanio().name());
                ps.setInt(3, perro.getId());
                verificarUnaFila(ps.executeUpdate(), "perro");
            }
        } else if (mascota instanceof Gato) {
            Gato gato = (Gato) mascota;
            try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_GATO)) {
                ps.setBoolean(1, gato.isInterior());
                ps.setInt(2, gato.getId());
                verificarUnaFila(ps.executeUpdate(), "gato");
            }
        } else if (mascota instanceof Exotico) {
            Exotico exotico = (Exotico) mascota;
            try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_EXOTICO)) {
                ps.setString(1, exotico.getEspecie());
                ps.setBoolean(2, exotico.isRequierePermiso());
                ps.setInt(3, exotico.getId());
                verificarUnaFila(ps.executeUpdate(), "exotico");
            }
        }
    }

    /** Verifica las filas afectadas por una escritura; si no es exactamente 1, aborta. */
    private void verificarUnaFila(int filasAfectadas, String tabla) throws SQLException {
        if (filasAfectadas != 1) {
            throw new SQLException("Se esperaba afectar 1 fila en la tabla " + tabla
                    + " y se afectaron " + filasAfectadas + ".");
        }
    }

    /** Código que se guarda en la columna mascota.tipo. */
    private String codigoTipo(Mascota mascota) {
        if (mascota instanceof Perro) {
            return TIPO_PERRO;
        } else if (mascota instanceof Gato) {
            return TIPO_GATO;
        }
        return TIPO_EXOTICO;
    }

    /** Convierte la fila actual del ResultSet en el objeto del subtipo que corresponde. */
    private Mascota mapear(ResultSet rs) throws SQLException {
        Duenio duenio = new Duenio(
                rs.getInt("duenio_id"),
                rs.getString("rut"),
                rs.getString("duenio_nombre"),
                rs.getString("telefono"),
                rs.getString("email"));

        int id = rs.getInt("id");
        String nombre = rs.getString("nombre");
        LocalDate fechaNacimiento = rs.getDate("fecha_nacimiento").toLocalDate();
        double peso = rs.getDouble("peso");
        String tipo = rs.getString("tipo");

        switch (tipo) {
            case TIPO_PERRO:
                return new Perro(id, nombre, fechaNacimiento, peso, duenio,
                        rs.getString("raza"), Tamanio.valueOf(rs.getString("tamanio")));
            case TIPO_GATO:
                return new Gato(id, nombre, fechaNacimiento, peso, duenio,
                        rs.getBoolean("es_interior"));
            case TIPO_EXOTICO:
                return new Exotico(id, nombre, fechaNacimiento, peso, duenio,
                        rs.getString("especie"), rs.getBoolean("requiere_permiso"));
            default:
                throw new SQLException("Tipo de mascota desconocido en la base de datos: " + tipo);
        }
    }
}
