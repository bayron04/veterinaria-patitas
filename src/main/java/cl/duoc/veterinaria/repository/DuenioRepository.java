package cl.duoc.veterinaria.repository;

import cl.duoc.veterinaria.dao.DuenioDAO;
import cl.duoc.veterinaria.exception.AccesoDatosException;
import cl.duoc.veterinaria.exception.ValidacionException;
import cl.duoc.veterinaria.model.Duenio;
import cl.duoc.veterinaria.util.Validador;

import java.util.List;

/**
 * Repository de dueños: centraliza las operaciones y aplica las reglas de negocio
 * (RUT válido y no repetido) antes de llegar al DAO.
 */
public class DuenioRepository {

    private final DuenioDAO dao;

    public DuenioRepository(DuenioDAO dao) {
        this.dao = dao;
    }

    public List<Duenio> obtenerTodos() throws AccesoDatosException {
        return dao.listarTodos();
    }

    /** Inserta si es nuevo o actualiza si ya existe. */
    public void guardar(Duenio duenio) throws ValidacionException, AccesoDatosException {
        Validador.validar(duenio);
        duenio.setRut(Validador.normalizarRut(duenio.getRut()));

        if (duenio.getId() == 0) {
            if (dao.buscarPorRut(duenio.getRut()).isPresent()) {
                throw new ValidacionException("Ya existe un dueño registrado con el RUT " + duenio.getRut() + ".");
            }
            dao.insertar(duenio);
        } else if (!dao.actualizar(duenio)) {
            throw new AccesoDatosException("El dueño ya no existe en la base de datos.");
        }
    }

    public void eliminar(Duenio duenio) throws AccesoDatosException {
        if (!dao.eliminar(duenio.getId())) {
            throw new AccesoDatosException("El dueño ya había sido eliminado.");
        }
    }
}
