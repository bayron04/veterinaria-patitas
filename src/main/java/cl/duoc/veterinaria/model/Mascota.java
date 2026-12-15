package cl.duoc.veterinaria.model;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.Period;

/**
 * Clase abstracta base de la jerarquía (IE 1.4).
 * Define lo común a toda mascota y obliga a las subclases a implementar
 * su tipo, su detalle, su recomendación y su costo de consulta.
 * No se puede instanciar directamente: solo existen Perro, Gato o Exotico.
 */
public abstract class Mascota implements Cobrable {

    /** Valor base de una consulta, compartido por todas las subclases. */
    protected static final double CONSULTA_BASE = 15000;
    private static final double RECARGO_URGENCIA = 1.5;

    private int id;
    private String nombre;
    private LocalDate fechaNacimiento;
    private double peso;
    private Duenio duenio; // colaboración entre objetos: la mascota conoce a su dueño

    protected Mascota(int id, String nombre, LocalDate fechaNacimiento, double peso, Duenio duenio) {
        this.id = id;
        this.nombre = nombre;
        this.fechaNacimiento = fechaNacimiento;
        this.peso = peso;
        this.duenio = duenio;
    }

    // ----- Métodos abstractos: cada subclase los redefine (polimorfismo) -----

    /** Nombre del tipo para mostrar en pantalla: "Perro", "Gato" o "Exótico". */
    public abstract String getTipo();

    /** Datos propios del subtipo, por ejemplo la raza y el tamaño de un perro. */
    public abstract String getDetalle();

    /** Recomendación de cuidado diferente para cada tipo de mascota. */
    public abstract String getRecomendacion();

    // ----- Sobrecarga de métodos (IE 1.2.1) -----

    /**
     * Sobrecarga de calcularCostoConsulta(): misma operación, distinto parámetro.
     * Si es urgencia, se aplica un recargo del 50 % sobre el costo propio del tipo.
     */
    public double calcularCostoConsulta(boolean esUrgencia) {
        double costo = calcularCostoConsulta(); // llamada polimórfica
        if (esUrgencia) {
            costo = costo * RECARGO_URGENCIA;
        }
        return costo;
    }

    // ----- Lógica de negocio -----

    /** Edad legible: "3 años", "1 año" o "7 meses". */
    public String getEdadTexto() {
        if (fechaNacimiento == null) {
            return "-";
        }
        Period edad = Period.between(fechaNacimiento, LocalDate.now());
        if (edad.getYears() >= 1) {
            return edad.getYears() + (edad.getYears() == 1 ? " año" : " años");
        }
        int meses = edad.getMonths();
        return meses + (meses == 1 ? " mes" : " meses");
    }

    public String getNombreDuenio() {
        return duenio == null ? "" : duenio.getNombre();
    }

    /**
     * Indica si la mascota coincide con un texto de búsqueda.
     * Revisa nombre, tipo, dueño y detalle, sin importar mayúsculas ni tildes.
     */
    public boolean coincideCon(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = normalizar(texto);
        String[] campos = {nombre, getTipo(), getNombreDuenio(), getDetalle()};
        for (String campo : campos) {
            if (campo != null && normalizar(campo).contains(buscado)) {
                return true;
            }
        }
        return false;
    }

    private static String normalizar(String texto) {
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase().trim();
    }

    // ----- Getters y setters (encapsulamiento) -----

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public Duenio getDuenio() {
        return duenio;
    }

    public void setDuenio(Duenio duenio) {
        this.duenio = duenio;
    }

    @Override
    public String toString() {
        return getTipo() + " " + nombre;
    }
}
