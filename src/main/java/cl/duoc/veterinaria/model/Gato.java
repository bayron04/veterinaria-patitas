package cl.duoc.veterinaria.model;

import java.time.LocalDate;

/**
 * Subclase de Mascota. Los gatos que salen de casa requieren vacunas extra
 * (leucemia felina), por eso su consulta tiene un recargo.
 */
public class Gato extends Mascota {

    private static final double RECARGO_EXTERIOR = 3000;

    private boolean interior;

    /** Constructor para un gato nuevo. */
    public Gato(String nombre, LocalDate fechaNacimiento, double peso, Duenio duenio, boolean interior) {
        this(0, nombre, fechaNacimiento, peso, duenio, interior);
    }

    /** Constructor completo, con id. */
    public Gato(int id, String nombre, LocalDate fechaNacimiento, double peso, Duenio duenio,
                boolean interior) {
        super(id, nombre, fechaNacimiento, peso, duenio);
        this.interior = interior;
    }

    @Override
    public String getTipo() {
        return "Gato";
    }

    @Override
    public String getDetalle() {
        return interior ? "Vive solo en interior" : "Sale al exterior";
    }

    @Override
    public String getRecomendacion() {
        return interior
                ? "Control anual, vacuna triple felina y arenero limpio a diario."
                : "Control semestral, vacuna triple felina y de leucemia, antipulgas mensual.";
    }

    @Override
    public double calcularCostoConsulta() {
        if (interior) {
            return CONSULTA_BASE;
        }
        return CONSULTA_BASE + RECARGO_EXTERIOR;
    }

    public boolean isInterior() {
        return interior;
    }

    public void setInterior(boolean interior) {
        this.interior = interior;
    }
}
