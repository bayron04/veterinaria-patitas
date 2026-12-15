/**
 * Descriptor del módulo de la aplicación (IE 2.1.1).
 * - requires: módulos de JavaFX y de JDBC que usa el proyecto.
 * - opens: permite que FXML inyecte los atributos @FXML de los controladores
 *          y que javafx.base lea las propiedades del modelo.
 * - exports: el paquete principal para que JavaFX pueda crear la clase Application.
 *
 * El driver de MySQL (mysql-connector-j) no necesita "requires": java.sql lo
 * descubre automáticamente como proveedor del servicio java.sql.Driver.
 */
module cl.duoc.veterinaria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.veterinaria.controller to javafx.fxml;
    opens cl.duoc.veterinaria.model to javafx.base;

    exports cl.duoc.veterinaria;
}
