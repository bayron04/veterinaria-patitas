package cl.duoc.veterinaria.dao;

import cl.duoc.veterinaria.exception.AccesoDatosException;
import cl.duoc.veterinaria.model.Duenio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación concreta del DAO de dueños usando JDBC y MySQL (IE 3.3.1 / 3.4.1).
 * Todas las sentencias son parametrizadas (PreparedStatement con "?").
 * Los recursos se cierran automáticamente con try-with-resources.
 */
public class DuenioDAOImpl implements DuenioDAO {

    private static final String SQL_LISTAR =
            "SELECT id, rut, nombre, telefono, email FROM duenio ORDER BY nombre";
    private static final String SQL_BUSCAR_ID =
            "SELECT id, rut, nombre, telefono, email FROM duenio WHERE id = ?";
    private static final String SQL_BUSCAR_RUT =
            "SELECT id, rut, nombre, telefono, email FROM duenio WHERE rut = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO duenio (rut, nombre, telefono, email) VALUES (?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE duenio SET rut = ?, nombre = ?, telefono = ?, email = ? WHERE id = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM duenio WHERE id = ?";

    @Override
    public List<Duenio> listarTodos() throws AccesoDatosException {
        List<Duenio> duenios = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                duenios.add(mapear(rs));
            }
            return duenios;
        } catch (SQLException e) {
            throw new AccesoDatosException(
                    "No se pudo obtener la lista de dueños. ¿Está iniciado MySQL en Laragon?", e);
        }
    }

    @Override
    public Optional<Duenio> buscarPorId(int id) throws AccesoDatosException {
        return buscarUno(SQL_BUSCAR_ID, id);
    }

    @Override
    public Optional<Duenio> buscarPorRut(String rut) throws AccesoDatosException {
        return buscarUno(SQL_BUSCAR_RUT, rut);
    }

    /** Ejecuta una consulta de un solo parámetro y devuelve, si existe, un dueño. */
    private Optional<Duenio> buscarUno(String sql, Object parametro) throws AccesoDatosException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setObject(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo buscar el dueño.", e);
        }
    }

    @Override
    public int insertar(Duenio duenio) throws AccesoDatosException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            llenarParametros(ps, duenio);
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new AccesoDatosException("No se registró el dueño (filas afectadas: " + filas + ").");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    duenio.setId(claves.getInt(1));
                }
            }
            return duenio.getId();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new AccesoDatosException("Ya existe un dueño registrado con el RUT " + duenio.getRut() + ".", e);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo registrar el dueño: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean actualizar(Duenio duenio) throws AccesoDatosException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            llenarParametros(ps, duenio);
            ps.setInt(5, duenio.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new AccesoDatosException("Ya existe otro dueño con el RUT " + duenio.getRut() + ".", e);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar el dueño: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(int id) throws AccesoDatosException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new AccesoDatosException("No se puede eliminar: el dueño tiene mascotas registradas.", e);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo eliminar el dueño: " + e.getMessage(), e);
        }
    }

    private void llenarParametros(PreparedStatement ps, Duenio duenio) throws SQLException {
        ps.setString(1, duenio.getRut());
        ps.setString(2, duenio.getNombre());
        ps.setString(3, duenio.getTelefono());
        String email = duenio.getEmail();
        if (email == null || email.isBlank()) {
            ps.setNull(4, java.sql.Types.VARCHAR);
        } else {
            ps.setString(4, email);
        }
    }

    /** Convierte la fila actual del ResultSet en un objeto Duenio. */
    private Duenio mapear(ResultSet rs) throws SQLException {
        return new Duenio(
                rs.getInt("id"),
                rs.getString("rut"),
                rs.getString("nombre"),
                rs.getString("telefono"),
                rs.getString("email"));
    }
}
