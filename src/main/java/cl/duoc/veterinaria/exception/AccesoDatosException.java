package cl.duoc.veterinaria.exception;

/**
 * Excepción propia de la capa de persistencia.
 * Envuelve la SQLException original para que el controlador no dependa de JDBC
 * y pueda mostrar un mensaje entendible al usuario.
 */
public class AccesoDatosException extends Exception {

    private static final long serialVersionUID = 1L;

    public AccesoDatosException(String mensaje) {
        super(mensaje);
    }

    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
