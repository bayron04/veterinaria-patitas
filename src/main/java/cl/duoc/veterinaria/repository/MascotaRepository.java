package cl.duoc.veterinaria.repository;

import cl.duoc.veterinaria.dao.MascotaDAO;
import cl.duoc.veterinaria.exception.AccesoDatosException;
import cl.duoc.veterinaria.exception.ValidacionException;
import cl.duoc.veterinaria.model.Mascota;
import cl.duoc.veterinaria.util.Validador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Repository de mascotas (IE 2.7.1).
 * Es el ÚNICO punto que usa el controlador para trabajar con mascotas.
 * Recibe el DAO por constructor (inyección de dependencia): depende de la
 * INTERFAZ MascotaDAO, no de MySQL. Si mañana se cambia a otra base de datos,
 * esta clase y el controlador no cambian (IE 3.4.1).
 *
 * Mantiene una colección en memoria (List) sincronizada con la base de datos
 * para hacer búsquedas y cálculos sin volver a consultar (IE 1.6.1).
 */
public class MascotaRepository {

    private final MascotaDAO dao;
    private final List<Mascota> mascotas = new ArrayList<>();

    public MascotaRepository(MascotaDAO dao) {
        this.dao = dao;
    }

    /** Recarga desde la base de datos y devuelve una vista de solo lectura. */
    public List<Mascota> obtenerTodas() throws AccesoDatosException {
        mascotas.clear();
        mascotas.addAll(dao.listarTodos());
        return Collections.unmodifiableList(mascotas);
    }

    /** Busca por id en la colección cargada. */
    public Optional<Mascota> buscar(int id) {
        return mascotas.stream()
                .filter(m -> m.getId() == id)
                .findFirst();
    }

    /** Sobrecarga: busca por texto (nombre, tipo, dueño o detalle). */
    public List<Mascota> buscar(String texto) {
        List<Mascota> resultado = new ArrayList<>();
        for (Mascota mascota : mascotas) {
            if (mascota.coincideCon(texto)) {
                resultado.add(mascota);
            }
        }
        return resultado;
    }

    /** Inserta si es nueva (id = 0) o actualiza si ya existe. */
    public void guardar(Mascota mascota) throws ValidacionException, AccesoDatosException {
        Validador.validar(mascota);
        if (mascota.getId() == 0) {
            dao.insertar(mascota);
            mascotas.add(mascota);
        } else {
            boolean actualizada = dao.actualizar(mascota);
            if (!actualizada) {
                throw new AccesoDatosException("La mascota ya no existe en la base de datos.");
            }
            mascotas.replaceAll(m -> m.getId() == mascota.getId() ? mascota : m);
        }
    }

    public void eliminar(Mascota mascota) throws AccesoDatosException {
        boolean eliminada = dao.eliminar(mascota.getId());
        if (!eliminada) {
            throw new AccesoDatosException("La mascota ya había sido eliminada.");
        }
        mascotas.removeIf(m -> m.getId() == mascota.getId());
    }

    /** Cantidad de mascotas por tipo, ordenado alfabéticamente: {Exótico=1, Gato=2, Perro=3}. */
    public Map<String, Integer> contarPorTipo() {
        Map<String, Integer> conteo = new TreeMap<>();
        for (Mascota mascota : mascotas) {
            conteo.merge(mascota.getTipo(), 1, Integer::sum);
        }
        return conteo;
    }

    /**
     * Suma el costo de una consulta para todas las mascotas.
     * Ejemplo de POLIMORFISMO: se llama al mismo método sobre una lista de Mascota
     * y cada objeto ejecuta la versión de su propia clase (Perro, Gato o Exotico).
     */
    public double calcularTotalConsultas() {
        double total = 0;
        for (Mascota mascota : mascotas) {
            total += mascota.calcularCostoConsulta();
        }
        return total;
    }

    public int cantidad() {
        return mascotas.size();
    }
}
