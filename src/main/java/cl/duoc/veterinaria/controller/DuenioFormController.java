package cl.duoc.veterinaria.controller;

import cl.duoc.veterinaria.exception.ValidacionException;
import cl.duoc.veterinaria.model.Duenio;
import cl.duoc.veterinaria.util.Validador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controlador del formulario de dueño (vista secundaria).
 * Valida RUT (módulo 11), nombre, teléfono y email antes de devolver el resultado.
 */
public class DuenioFormController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtEmail;
    @FXML private Label lblErrores;

    private Duenio resultado;

    @FXML
    private void initialize() {
        lblErrores.setText("");
    }

    public Optional<Duenio> getResultado() {
        return Optional.ofNullable(resultado);
    }

    @FXML
    private void onGuardar() {
        try {
            resultado = construirDuenio();
            cerrar();
        } catch (ValidacionException e) {
            lblErrores.setText(e.getMessage());
            // Agranda la ventana para que todos los errores se lean completos.
            lblErrores.getScene().getWindow().sizeToScene();
        }
    }

    @FXML
    private void onCancelar() {
        resultado = null;
        cerrar();
    }

    private Duenio construirDuenio() throws ValidacionException {
        List<String> errores = new ArrayList<>();

        String rut = txtRut.getText() == null ? "" : txtRut.getText().trim();
        if (!Validador.rutValido(rut)) {
            errores.add("El RUT no es válido. Use el formato 12345678-5 (con dígito verificador).");
        }
        String nombre = Validador.texto(txtNombre.getText(), "Nombre", 80, errores);
        String telefono = txtTelefono.getText() == null ? "" : txtTelefono.getText().replace(" ", "");
        if (!Validador.telefonoValido(telefono)) {
            errores.add("El teléfono debe tener entre 8 y 12 dígitos, por ejemplo +56912345678.");
        }
        String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();
        if (!email.isEmpty() && !Validador.emailValido(email)) {
            errores.add("El email no tiene un formato válido, por ejemplo nombre@correo.cl");
        }

        Validador.lanzarSiHayErrores(errores);
        return new Duenio(Validador.normalizarRut(rut), nombre, telefono, email.isEmpty() ? null : email);
    }

    private void cerrar() {
        Stage ventana = (Stage) txtRut.getScene().getWindow();
        ventana.close();
    }
}
