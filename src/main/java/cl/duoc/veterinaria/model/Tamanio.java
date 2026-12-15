package cl.duoc.veterinaria.model;

/**
 * Tamaño de un perro. Cada valor guarda su etiqueta y el recargo de la consulta.
 */
public enum Tamanio {
    PEQUENO("Pequeño", 0),
    MEDIANO("Mediano", 4000),
    GRANDE("Grande", 8000);

    private final String etiqueta;
    private final double recargo;

    Tamanio(String etiqueta, double recargo) {
        this.etiqueta = etiqueta;
        this.recargo = recargo;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public double getRecargo() {
        return recargo;
    }

    /** Se usa en los ComboBox para mostrar "Pequeño" en vez de "PEQUENO". */
    @Override
    public String toString() {
        return etiqueta;
    }
}
