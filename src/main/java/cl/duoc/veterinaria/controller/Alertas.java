package cl.duoc.veterinaria.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/**
 * Métodos auxiliares para mostrar mensajes al usuario.
 * Evita repetir el mismo código de Alert en cada controlador.
 */
public final class Alertas {

    private Alertas() {
    }

    public static void error(String encabezado, String mensaje) {
        mostrar(Alert.AlertType.ERROR, "Error", encabezado, mensaje);
    }

    public static void informacion(String encabezado, String mensaje) {
        mostrar(Alert.AlertType.INFORMATION, "Información", encabezado, mensaje);
    }

    /** Pide confirmación y devuelve true solo si el usuario presiona "Sí". */
    public static boolean confirmar(String encabezado, String mensaje) {
        ButtonType si = new ButtonType("Sí");
        ButtonType no = new ButtonType("No");
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, si, no);
        alerta.setTitle("Confirmar");
        alerta.setHeaderText(encabezado);
        return alerta.showAndWait().filter(boton -> boton == si).isPresent();
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String encabezado, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
