package cl.duoc.veterinaria.controller;

import cl.duoc.veterinaria.VeterinariaApp;
import cl.duoc.veterinaria.exception.AccesoDatosException;
import cl.duoc.veterinaria.exception.ValidacionException;
import cl.duoc.veterinaria.model.Cobrable;
import cl.duoc.veterinaria.model.Mascota;
import cl.duoc.veterinaria.repository.DuenioRepository;
import cl.duoc.veterinaria.repository.MascotaRepository;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Map;

/**
 * Controlador de la vista principal (patrón MVC, IE 2.3.1 / 2.4.1 / 2.5.1).
 * - Vista: principal-view.fxml (solo describe la pantalla).
 * - Controlador: esta clase (responde a los eventos del usuario).
 * - Modelo: Mascota y sus subclases, obtenidas SOLO a través del Repository.
 */
public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private TableView<Mascota> tablaMascotas;
    @FXML private TableColumn<Mascota, Integer> colId;
    @FXML private TableColumn<Mascota, String> colNombre;
    @FXML private TableColumn<Mascota, String> colTipo;
    @FXML private TableColumn<Mascota, String> colEdad;
    @FXML private TableColumn<Mascota, Double> colPeso;
    @FXML private TableColumn<Mascota, String> colDuenio;
    @FXML private TableColumn<Mascota, String> colDetalle;
    @FXML private TableColumn<Mascota, String> colCosto;
    @FXML private Label lblDetalle;
    @FXML private Label lblResumen;

    /** Colección observable: cuando cambia, la tabla se actualiza sola. */
    private final ObservableList<Mascota> mascotas = FXCollections.observableArrayList();
    private FilteredList<Mascota> mascotasFiltradas;

    private MascotaRepository mascotaRepository;
    private DuenioRepository duenioRepository;

    /** Lo llama JavaFX automáticamente después de inyectar los @FXML. Configura el estado inicial. */
    @FXML
    private void initialize() {
        configurarColumnas();

        // Filtrado dinámico: cada tecla en el buscador cambia el predicado (sin botón "Buscar").
        mascotasFiltradas = new FilteredList<>(mascotas, m -> true);
        txtBuscar.textProperty().addListener((obs, anterior, texto) ->
                mascotasFiltradas.setPredicate(mascota -> mascota.coincideCon(texto)));

        // SortedList permite seguir ordenando al hacer clic en los encabezados.
        SortedList<Mascota> mascotasOrdenadas = new SortedList<>(mascotasFiltradas);
        mascotasOrdenadas.comparatorProperty().bind(tablaMascotas.comparatorProperty());
        tablaMascotas.setItems(mascotasOrdenadas);

        // Editar y Eliminar solo se habilitan si hay una fila seleccionada.
        btnEditar.disableProperty().bind(tablaMascotas.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tablaMascotas.getSelectionModel().selectedItemProperty().isNull());

        tablaMascotas.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, seleccionada) -> mostrarDetalle(seleccionada));

        // Doble clic en una fila = editar.
        tablaMascotas.setRowFactory(tabla -> {
            TableRow<Mascota> fila = new TableRow<>();
            fila.setOnMouseClicked(evento -> {
                if (evento.getClickCount() == 2 && !fila.isEmpty()) {
                    abrirFormulario(fila.getItem());
                }
            });
            return fila;
        });

        mostrarDetalle(null);
        lblResumen.setText("Conectando con la base de datos...");
    }

    /** Recibe los Repository desde VeterinariaApp y carga los datos. */
    public void setRepositorios(MascotaRepository mascotaRepository, DuenioRepository duenioRepository) {
        this.mascotaRepository = mascotaRepository;
        this.duenioRepository = duenioRepository;
        cargarDatos();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        colNombre.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getNombre()));
        colTipo.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getTipo()));
        colEdad.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getEdadTexto()));
        colPeso.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getPeso()));
        colDuenio.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getNombreDuenio()));
        colDetalle.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getDetalle()));
        // Polimorfismo visible: cada fila calcula su costo según su propia clase.
        colCosto.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getCostoFormateado()));
    }

    // ------------------------------ EVENTOS ------------------------------

    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Mascota seleccionada = tablaMascotas.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            abrirFormulario(seleccionada);
        }
    }

    @FXML
    private void onEliminar() {
        Mascota seleccionada = tablaMascotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        boolean confirmado = Alertas.confirmar("¿Eliminar a " + seleccionada.getNombre() + "?",
                "Esta acción borrará la mascota de la base de datos y no se puede deshacer.");
        if (!confirmado) {
            return;
        }
        try {
            mascotaRepository.eliminar(seleccionada);
            cargarDatos();
        } catch (AccesoDatosException e) {
            Alertas.error("No se pudo eliminar", e.getMessage());
        }
    }

    @FXML
    private void onRefrescar() {
        txtBuscar.clear();
        cargarDatos();
    }

    // ------------------------------ NAVEGACIÓN ------------------------------

    /**
     * Abre el formulario en una ventana modal (IE 2.6.1).
     * Datos de ida: la mascota a editar (o null si es nueva).
     * Datos de vuelta: la mascota construida y validada por el formulario.
     */
    private void abrirFormulario(Mascota mascotaAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(VeterinariaApp.obtenerVista("mascota-form-view.fxml"));
            Parent raiz = loader.load();
            MascotaFormController formulario = loader.getController();
            formulario.inicializar(duenioRepository, mascotaAEditar);

            Stage ventana = new Stage();
            ventana.setTitle(mascotaAEditar == null ? "Nueva mascota" : "Editar mascota");
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.initOwner(tablaMascotas.getScene().getWindow());
            ventana.setScene(VeterinariaApp.crearEscena(raiz));
            ventana.setResizable(false);
            ventana.showAndWait(); // espera hasta que el formulario se cierre

            formulario.getResultado().ifPresent(this::guardarMascota);
        } catch (IOException e) {
            Alertas.error("No se pudo abrir el formulario", e.getMessage());
        }
    }

    private void guardarMascota(Mascota mascota) {
        try {
            boolean esNueva = mascota.getId() == 0;
            mascotaRepository.guardar(mascota);
            cargarDatos();
            seleccionarPorId(mascota.getId());
            lblDetalle.setText((esNueva ? "Mascota registrada: " : "Cambios guardados: ") + mascota.getNombre());
        } catch (ValidacionException e) {
            Alertas.error("Datos inválidos", e.getMessage());
        } catch (AccesoDatosException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    // ------------------------------ ACTUALIZACIÓN DE LA VISTA ------------------------------

    private void cargarDatos() {
        try {
            mascotas.setAll(mascotaRepository.obtenerTodas());
            actualizarResumen();
        } catch (AccesoDatosException e) {
            mascotas.clear();
            lblResumen.setText("Sin conexión con la base de datos.");
            Alertas.error("No se pudo conectar con la base de datos",
                    e.getMessage() + "\n\nRevise que MySQL esté iniciado y que exista la base veterinaria_db.");
        }
    }

    private void seleccionarPorId(int id) {
        for (Mascota mascota : tablaMascotas.getItems()) {
            if (mascota.getId() == id) {
                tablaMascotas.getSelectionModel().select(mascota);
                tablaMascotas.scrollTo(mascota);
                return;
            }
        }
    }

    private void mostrarDetalle(Mascota mascota) {
        if (mascota == null) {
            lblDetalle.setText("Seleccione una mascota para ver su recomendación de cuidado.");
            return;
        }
        lblDetalle.setText(mascota.getNombre() + " (" + mascota.getTipo() + "): " + mascota.getRecomendacion()
                + "  |  Consulta normal: " + mascota.getCostoFormateado()
                + " · Urgencia: " + Cobrable.formatearPesos(mascota.calcularCostoConsulta(true)));
    }

    private void actualizarResumen() {
        StringBuilder porTipo = new StringBuilder();
        for (Map.Entry<String, Integer> entrada : mascotaRepository.contarPorTipo().entrySet()) {
            porTipo.append(entrada.getKey()).append(": ").append(entrada.getValue()).append("   ");
        }
        lblResumen.setText("Total: " + mascotaRepository.cantidad() + " mascotas   |   " + porTipo
                + "|   Ingreso estimado (1 consulta c/u): "
                + Cobrable.formatearPesos(mascotaRepository.calcularTotalConsultas()));
    }
}
