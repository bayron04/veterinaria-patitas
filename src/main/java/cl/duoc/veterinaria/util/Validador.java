package cl.duoc.veterinaria.util;

import cl.duoc.veterinaria.exception.ValidacionException;
import cl.duoc.veterinaria.model.Duenio;
import cl.duoc.veterinaria.model.Exotico;
import cl.duoc.veterinaria.model.Mascota;
import cl.duoc.veterinaria.model.Perro;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Reglas de validación reutilizables (IE 1.2.1 e IE 2.6.1).
 * Los métodos acumulan los errores en una lista para mostrarlos todos juntos.
 * Incluye ejemplos de sobrecarga: texto(...) y validar(...).
 */
public final class Validador {

    private static final int LARGO_MAXIMO_POR_DEFECTO = 100;
    private static final String PATRON_EMAIL = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";
    private static final String PATRON_TELEFONO = "^\\+?\\d{8,12}$";

    private Validador() {
        // Clase utilitaria: no se instancia.
    }

    // ---------- Validaciones de campos (usadas por los formularios) ----------

    /** Valida que un texto sea obligatorio y no supere el largo máximo. Devuelve el texto sin espacios extra. */
    public static String texto(String valor, String campo, int largoMaximo, List<String> errores) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            errores.add("El campo \"" + campo + "\" es obligatorio.");
        } else if (limpio.length() > largoMaximo) {
            errores.add("El campo \"" + campo + "\" admite máximo " + largoMaximo + " caracteres.");
        }
        return limpio;
    }

    /** Sobrecarga: igual que la anterior pero con el largo máximo por defecto. */
    public static String texto(String valor, String campo, List<String> errores) {
        return texto(valor, campo, LARGO_MAXIMO_POR_DEFECTO, errores);
    }

    /**
     * Convierte un texto a número decimal positivo. Acepta coma o punto decimal.
     * Si el formato es incorrecto se captura NumberFormatException y se informa al usuario.
     */
    public static double decimalPositivo(String valor, String campo, double maximo, List<String> errores) {
        if (valor == null || valor.isBlank()) {
            errores.add("El campo \"" + campo + "\" es obligatorio.");
            return 0;
        }
        try {
            double numero = Double.parseDouble(valor.trim().replace(',', '.'));
            if (numero <= 0 || numero > maximo) {
                errores.add("El campo \"" + campo + "\" debe ser mayor que 0 y menor o igual a " + maximo + ".");
            }
            return numero;
        } catch (NumberFormatException e) {
            errores.add("El campo \"" + campo + "\" debe ser un número, por ejemplo 12.5");
            return 0;
        }
    }

    /** Valida que una fecha exista y no esté en el futuro. */
    public static void fechaPasada(LocalDate fecha, String campo, List<String> errores) {
        if (fecha == null) {
            errores.add("Debe seleccionar la " + campo + ".");
        } else if (fecha.isAfter(LocalDate.now())) {
            errores.add("La " + campo + " no puede ser una fecha futura.");
        }
    }

    /** Si hay errores acumulados, lanza una ValidacionException con todos los mensajes. */
    public static void lanzarSiHayErrores(List<String> errores) throws ValidacionException {
        if (!errores.isEmpty()) {
            throw new ValidacionException(String.join("\n", errores));
        }
    }

    // ---------- Reglas propias de Chile ----------

    /**
     * Valida un RUT chileno con el algoritmo módulo 11.
     * Ejemplo válido: 12345678-5 o 12.345.678-5
     */
    public static boolean rutValido(String rut) {
        if (rut == null) {
            return false;
        }
        String limpio = rut.replace(".", "").replace("-", "").trim().toUpperCase();
        if (!limpio.matches("\\d{7,8}[0-9K]")) {
            return false;
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char digitoVerificador = limpio.charAt(limpio.length() - 1);

        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        char esperado;
        if (resto == 11) {
            esperado = '0';
        } else if (resto == 10) {
            esperado = 'K';
        } else {
            esperado = (char) ('0' + resto);
        }
        return digitoVerificador == esperado;
    }

    /** Deja el RUT en formato estándar sin puntos: 12345678-5 */
    public static String normalizarRut(String rut) {
        String limpio = rut.replace(".", "").replace("-", "").trim().toUpperCase();
        return limpio.substring(0, limpio.length() - 1) + "-" + limpio.charAt(limpio.length() - 1);
    }

    public static boolean emailValido(String email) {
        return email != null && email.trim().matches(PATRON_EMAIL);
    }

    public static boolean telefonoValido(String telefono) {
        return telefono != null && telefono.replace(" ", "").matches(PATRON_TELEFONO);
    }

    // ---------- Validación de objetos completos (usada por los Repository) ----------

    /** Revisa una mascota antes de enviarla a la base de datos. */
    public static void validar(Mascota mascota) throws ValidacionException {
        List<String> errores = new ArrayList<>();
        if (mascota == null) {
            throw new ValidacionException("No hay datos de mascota para guardar.");
        }
        texto(mascota.getNombre(), "Nombre", 50, errores);
        fechaPasada(mascota.getFechaNacimiento(), "fecha de nacimiento", errores);
        if (mascota.getPeso() <= 0) {
            errores.add("El peso debe ser mayor que 0.");
        }
        if (mascota.getDuenio() == null || mascota.getDuenio().getId() <= 0) {
            errores.add("La mascota debe tener un dueño registrado.");
        }
        if (mascota instanceof Perro) {
            Perro perro = (Perro) mascota;
            texto(perro.getRaza(), "Raza", 50, errores);
            if (perro.getTamanio() == null) {
                errores.add("Debe indicar el tamaño del perro.");
            }
        } else if (mascota instanceof Exotico) {
            texto(((Exotico) mascota).getEspecie(), "Especie", 50, errores);
        }
        lanzarSiHayErrores(errores);
    }

    /** Sobrecarga: revisa un dueño antes de enviarlo a la base de datos. */
    public static void validar(Duenio duenio) throws ValidacionException {
        List<String> errores = new ArrayList<>();
        if (duenio == null) {
            throw new ValidacionException("No hay datos de dueño para guardar.");
        }
        if (!rutValido(duenio.getRut())) {
            errores.add("El RUT no es válido. Use el formato 12345678-5.");
        }
        texto(duenio.getNombre(), "Nombre", 80, errores);
        if (!telefonoValido(duenio.getTelefono())) {
            errores.add("El teléfono debe tener entre 8 y 12 dígitos, por ejemplo +56912345678.");
        }
        String email = duenio.getEmail();
        if (email != null && !email.isBlank() && !emailValido(email)) {
            errores.add("El email no tiene un formato válido, por ejemplo nombre@correo.cl");
        }
        lanzarSiHayErrores(errores);
    }
}
