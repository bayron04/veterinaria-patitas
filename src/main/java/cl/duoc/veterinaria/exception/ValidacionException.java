package cl.duoc.veterinaria.exception;

/**
 * Excepción propia para datos ingresados que no cumplen las reglas del negocio.
 * Es "checked": quien llama está obligado a manejarla (IE 1.5.1).
 */
public class ValidacionException extends Exception {

    private static final long serialVersionUID = 1L;

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
