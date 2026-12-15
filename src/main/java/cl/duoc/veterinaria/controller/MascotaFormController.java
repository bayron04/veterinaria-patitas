package cl.duoc.veterinaria.controller;

import cl.duoc.veterinaria.VeterinariaApp;
import cl.duoc.veterinaria.exception.AccesoDatosException;
import cl.duoc.veterinaria.exception.ValidacionException;
import cl.duoc.veterinaria.model.Duenio;
import cl.duoc.veterinaria.model.Exotico;
import cl.duoc.veterinaria.model.Gato;
import cl.duoc.veterinaria.model.Mascota;
import cl.duoc.veterinaria.model.Perro;
import cl.duoc.veterinaria.model.Tamanio;
import cl.duoc.veterinaria.repository.DuenioRepository;
import cl.duoc.veterinaria.util.Validador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controlador del formulario de mascota (vista secundaria, IE 2.6.1).
 * Muestra los campos comunes y, según el tipo elegido, los campos propios
 * de Perro, Gato o Exótico. Valida todo antes de devolver el resultado.
 */
public class MascotaFormController {

    private static final String PERRO = "Perro";
    private static final String GATO = "Gato";
    private static final String EXOTICO = "Exótico";

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtNombre;
    @FXML private DatePicker dpFechaNacimiento;
    @FXML private TextField txtPeso;
    @FXML private ComboBox<Duenio> cmbDuenio;
    @FXML private GridPane panelPerro;
    @FXML private TextField txtRaza;
    @FXML private ComboBox<Tamanio> cmbTamanio;
    @FXML private GridPane panelGato;
    @FXML private CheckBox chkInterior;
    @FXML private GridPane panelExotico;
    @FXML private TextField txtEspecie;
    @FXML private CheckBox chkPermiso;
    @FXML private Label lblErrores;

    private DuenioRepository duenioRepository;
    private Mascota mascotaEnEdicion;
    private Mascota resultado;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(PERRO, GATO, EXOTICO));
        cmbTamanio.setItems(FXCollections.observableArrayList(Tamanio.values()));
        cmbTipo.valueProperty().addListener((obs, anterior, tipo) -> mostrarPanelDe(tipo));
        cmbTipo.getSelectionModel().selectFirst();
        lblErrores.setText("");
    }

    /**
     * Recibe los datos desde el controlador principal.
     * @param mascota mascota a editar, o null para registrar una nueva
     */
    public void inicializar(DuenioRepository duenioRepository, Mascota mascota) {
        this.duenioRepository = duenioRepository;
        this.mascotaEnEdicion = mascota;
        cargarDuenios(mascota == null ? null : mascota.getDuenio());
        if (mascota != null) {
            cargarDatosDe(mascota);
        }
    }

    /** Devuelve la mascota creada o editada; vacío si el usuario canceló. */
    public Optional<Mascota> getResultado() {
        return Optional.ofNullable(resultado);
    }

    // ------------------------------ EVENTOS ------------------------------

    @FXML
    private void onGuardar() {
        try {
            resultado = construirMascota();
            cerrar();
        } catch (ValidacionException e) {
            mostrarErrores(e.getMessage()); // el formulario sigue abierto para corregir
        }
    }

    /** Muestra todos los errores y agranda la ventana para que se lean completos. */
    private void mostrarErrores(String mensaje) {
        lblErrores.setText(mensaje);
        if (lblErrores.getScene() != null) {
            lblErrores.getScene().getWindow().sizeToScene();
        }
    }

    @FXML
    private void onCancelar() {
        resultado = null;
        cerrar();
    }

    /** Abre el formulario de dueño y, si se guarda, lo deja seleccionado. */
    @FXML
    private void onNuevoDuenio() {
        try {
            FXMLLoader loader = new FXMLLoader(VeterinariaApp.obtenerVista("duenio-form-view.fxml"));
            Parent raiz = loader.load();
            DuenioFormController formulario = loader.getController();

            Stage ventana = new Stage();
            ventana.setTitle("Nuevo dueño");
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.initOwner(txtNombre.getScene().getWindow());
            ventana.setScene(VeterinariaApp.crearEscena(raiz));
            ventana.setResizable(false);
            ventana.showAndWait();

            Optional<Duenio> nuevo = formulario.getResultado();
            if (nuevo.isPresent()) {
                duenioRepository.guardar(nuevo.get());
                cargarDuenios(nuevo.get());
            }
        } catch (IOException e) {
            Alertas.error("No se pudo abrir el formulario de dueño", e.getMessage());
        } catch (ValidacionException e) {
            Alertas.error("Datos del dueño inválidos", e.getMessage());
        } catch (AccesoDatosException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    // ------------------------------ LÓGICA DEL FORMULARIO ------------------------------

    /** Muestra solo el panel del tipo seleccionado (setManaged evita que ocupe espacio). */
    private void mostrarPanelDe(String tipo) {
        mostrar(panelPerro, PERRO.equals(tipo));
        mostrar(panelGato, GATO.equals(tipo));
        mostrar(panelExotico, EXOTICO.equals(tipo));
        if (panelPerro.getScene() != null) {
            panelPerro.getScene().getWindow().sizeToScene();
        }
    }

    private void mostrar(Node nodo, boolean visible) {
        nodo.setVisible(visible);
        nodo.setManaged(visible);
    }

    private void cargarDuenios(Duenio seleccionar) {
        try {
            cmbDuenio.setItems(FXCollections.observableArrayList(duenioRepository.obtenerTodos()));
            if (seleccionar != null) {
                cmbDuenio.setValue(seleccionar);
            }
        } catch (AccesoDatosException e) {
            mostrarErrores(e.getMessage());
        }
    }

    /** Llena el formulario con los datos de una mascota existente (modo edición). */
    private void cargarDatosDe(Mascota mascota) {
        lblTitulo.setText("Editar mascota #" + mascota.getId());
        cmbTipo.setValue(mascota.getTipo());
        cmbTipo.setDisable(true); // el tipo no cambia: cambiaría la clase del objeto
        txtNombre.setText(mascota.getNombre());
        dpFechaNacimiento.setValue(mascota.getFechaNacimiento());
        txtPeso.setText(String.valueOf(mascota.getPeso()));

        if (mascota instanceof Perro) {
            Perro perro = (Perro) mascota;
            txtRaza.setText(perro.getRaza());
            cmbTamanio.setValue(perro.getTamanio());
        } else if (mascota instanceof Gato) {
            chkInterior.setSelected(((Gato) mascota).isInterior());
        } else if (mascota instanceof Exotico) {
            Exotico exotico = (Exotico) mascota;
            txtEspecie.setText(exotico.getEspecie());
            chkPermiso.setSelected(exotico.isRequierePermiso());
        }
    }

    /**
     * Valida todos los campos y crea el objeto del subtipo correcto.
     * Si hay errores, lanza ValidacionException con todos los mensajes juntos.
     */
    private Mascota construirMascota() throws ValidacionException {
        List<String> errores = new ArrayList<>();
        String tipo = cmbTipo.getValue();

        String nombre = Validador.texto(txtNombre.getText(), "Nombre", 50, errores);
        LocalDate fechaNacimiento = dpFechaNacimiento.getValue();
        Validador.fechaPasada(fechaNacimiento, "fecha de nacimiento", errores);
        double peso = Validador.decimalPositivo(txtPeso.getText(), "Peso (kg)", 150, errores);
        Duenio duenio = cmbDuenio.getValue();
        if (duenio == null) {
            errores.add("Debe seleccionar un dueño (o crear uno con el botón +).");
        }

        if (PERRO.equals(tipo)) {
            Validador.texto(txtRaza.getText(), "Raza", 50, errores);
            if (cmbTamanio.getValue() == null) {
                errores.add("Debe seleccionar el tamaño del perro.");
            }
        } else if (EXOTICO.equals(tipo)) {
            Validador.texto(txtEspecie.getText(), "Especie", 50, errores);
        }

        Validador.lanzarSiHayErrores(errores);

        int id = (mascotaEnEdicion == null) ? 0 : mascotaEnEdicion.getId();
        switch (tipo) {
            case PERRO:
                return new Perro(id, nombre, fechaNacimiento, peso, duenio,
                        txtRaza.getText().trim(), cmbTamanio.getValue());
            case GATO:
                return new Gato(id, nombre, fechaNacimiento, peso, duenio, chkInterior.isSelected());
            default:
                return new Exotico(id, nombre, fechaNacimiento, peso, duenio,
                        txtEspecie.getText().trim(), chkPermiso.isSelected());
        }
    }

    private void cerrar() {
        Stage ventana = (Stage) txtNombre.getScene().getWindow();
        ventana.close();
    }
}
