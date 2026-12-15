package cl.duoc.veterinaria.model;

import java.util.Locale;

/**
 * Interfaz que define el contrato de "algo que se puede cobrar" (IE 1.4).
 * Cada tipo de mascota implementa su propia forma de calcular el costo.
 */
public interface Cobrable {

    Locale LOCALE_CHILE = Locale.forLanguageTag("es-CL");

    /** Costo de una consulta veterinaria normal. */
    double calcularCostoConsulta();

    /** Método por defecto: reutiliza el cálculo polimórfico y lo formatea. */
    default String getCostoFormateado() {
        return formatearPesos(calcularCostoConsulta());
    }

    /** Formatea un monto en pesos chilenos, por ejemplo 15000 -> "$15.000". */
    static String formatearPesos(double monto) {
        return String.format(LOCALE_CHILE, "$%,.0f", monto);
    }
}
