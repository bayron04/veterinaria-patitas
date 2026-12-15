package cl.duoc.veterinaria.dao;

import cl.duoc.veterinaria.exception.AccesoDatosException;

import java.util.List;
import java.util.Optional;

/**
 * Contrato genérico de acceso a datos (IE 2.7.1).
 * Define QUÉ operaciones existen, sin decir CÓMO se guardan los datos.
 *
 * @param <T> tipo de entidad del modelo (Mascota, Duenio...)
 */
public interface CrudDAO<T> {

    List<T> listarTodos() throws AccesoDatosException;

    Optional<T> buscarPorId(int id) throws AccesoDatosException;

    /** Inserta la entidad y devuelve el id generado por la base de datos. */
    int insertar(T entidad) throws AccesoDatosException;

    /** Devuelve true si se actualizó una fila. */
    boolean actualizar(T entidad) throws AccesoDatosException;

    /** Devuelve true si se eliminó una fila. */
    boolean eliminar(int id) throws AccesoDatosException;
}
