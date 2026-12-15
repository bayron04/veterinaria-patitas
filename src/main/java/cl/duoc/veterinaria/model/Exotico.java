package cl.duoc.veterinaria.model;

import java.time.LocalDate;

/**
 * Subclase de Mascota para animales exóticos (conejo, hurón, loro, iguana...).
 * Su atención es especializada: la consulta cuesta un 60 % más y, si la especie
 * requiere permiso del SAG, se suma la revisión de documentación.
 */
public class Exotico extends Mascota {

    private static final double FACTOR_ESPECIALISTA = 1.6;
    private static final double RECARGO_PERMISO = 5000;

    private String especie;
    private boolean requierePermiso;

    /** Constructor para un exótico nuevo. */
    public Exotico(String nombre, LocalDate fechaNacimiento, double peso, Duenio duenio,
                   String especie, boolean requierePermiso) {
        this(0, nombre, fechaNacimiento, peso, duenio, especie, requierePermiso);
    }

    /** Constructor completo, con id. */
    public Exotico(int id, String nombre, LocalDate fechaNacimiento, double peso, Duenio duenio,
                   String especie, boolean requierePermiso) {
        super(id, nombre, fechaNacimiento, peso, duenio);
        this.especie = especie;
        this.requierePermiso = requierePermiso;
    }

    @Override
    public String getTipo() {
        return "Exótico";
    }

    @Override
    public String getDetalle() {
        return "Especie: " + especie + (requierePermiso ? " · Requiere permiso SAG" : "");
    }

    @Override
    public String getRecomendacion() {
        return "Atención con especialista, control de temperatura del hábitat y dieta específica de "
                + especie.toLowerCase() + ".";
    }

    @Override
    public double calcularCostoConsulta() {
        double costo = CONSULTA_BASE * FACTOR_ESPECIALISTA;
        if (requierePermiso) {
            costo += RECARGO_PERMISO;
        }
        return costo;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public boolean isRequierePermiso() {
        return requierePermiso;
    }

    public void setRequierePermiso(boolean requierePermiso) {
        this.requierePermiso = requierePermiso;
    }
}
