package cl.duoc.veterinaria.model;

import java.util.Objects;

/**
 * Dueño (tutor) de una o más mascotas.
 * Atributos privados y tipados, con constructores y métodos de acceso (IE 1.3.1).
 */
public class Duenio {

    private int id;
    private String rut;
    private String nombre;
    private String telefono;
    private String email;

    /** Constructor para un dueño nuevo (aún sin id de la base de datos). */
    public Duenio(String rut, String nombre, String telefono, String email) {
        this(0, rut, nombre, telefono, email);
    }

    /** Constructor completo, usado al leer desde la base de datos. */
    public Duenio(int id, String rut, String nombre, String telefono, String email) {
        this.id = id;
        this.rut = rut;
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /** Dos dueños son iguales si tienen el mismo id (sirve para seleccionar en ComboBox). */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Duenio)) {
            return false;
        }
        Duenio duenio = (Duenio) otro;
        return id == duenio.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /** Texto que se muestra en el ComboBox del formulario. */
    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
