package cl.duoc.veterinaria.model;

import java.time.LocalDate;

/**
 * Subclase de Mascota. Agrega raza y tamaño, y redefine el costo:
 * los perros más grandes pagan un recargo por manejo y dosis de medicamentos.
 */
public class Perro extends Mascota {

    private String raza;
    private Tamanio tamanio;

    /** Constructor para un perro nuevo. */
    public Perro(String nombre, LocalDate fechaNacimiento, double peso, Duenio duenio,
                 String raza, Tamanio tamanio) {
        this(0, nombre, fechaNacimiento, peso, duenio, raza, tamanio);
    }

    /** Constructor completo, con id. */
    public Perro(int id, String nombre, LocalDate fechaNacimiento, double peso, Duenio duenio,
                 String raza, Tamanio tamanio) {
        super(id, nombre, fechaNacimiento, peso, duenio);
        this.raza = raza;
        this.tamanio = tamanio;
    }

    @Override
    public String getTipo() {
        return "Perro";
    }

    @Override
    public String getDetalle() {
        return "Raza: " + raza + " · Tamaño: " + tamanio.getEtiqueta();
    }

    @Override
    public String getRecomendacion() {
        return "Paseos diarios, vacuna antirrábica anual y desparasitación cada 3 meses.";
    }

    @Override
    public double calcularCostoConsulta() {
        return CONSULTA_BASE + tamanio.getRecargo();
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }

    public Tamanio getTamanio() {
        return tamanio;
    }

    public void setTamanio(Tamanio tamanio) {
        this.tamanio = tamanio;
    }
}
