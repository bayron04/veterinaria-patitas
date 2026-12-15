package cl.duoc.veterinaria.dao;

import cl.duoc.veterinaria.exception.AccesoDatosException;
import cl.duoc.veterinaria.model.Duenio;

import java.util.Optional;

/**
 * Contrato de acceso a datos para dueños.
 * Además del CRUD, permite buscar por RUT.
 */
public interface DuenioDAO extends CrudDAO<Duenio> {

    Optional<Duenio> buscarPorRut(String rut) throws AccesoDatosException;
}
