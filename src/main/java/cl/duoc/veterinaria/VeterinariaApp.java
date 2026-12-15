package cl.duoc.veterinaria;

import cl.duoc.veterinaria.controller.PrincipalController;
import cl.duoc.veterinaria.dao.DuenioDAOImpl;
import cl.duoc.veterinaria.dao.MascotaDAOImpl;
import cl.duoc.veterinaria.repository.DuenioRepository;
import cl.duoc.veterinaria.repository.MascotaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Clase de inicio de JavaFX (IE 2.1.1).
 * Ciclo de vida: launch() -> init() -> start(Stage) -> stop().
 * Aquí se "arma" la aplicación: se crean los DAO concretos, se inyectan en los
 * Repository y estos se entregan al controlador principal. Así el controlador
 * nunca conoce el DAO ni la base de datos (IE 2.7.1).
 */
public class VeterinariaApp extends Application {

    private static final String RUTA_ESTILOS = "view/estilos.css";

    @Override
    public void start(Stage stage) throws IOException {
        MascotaRepository mascotaRepository = new MascotaRepository(new MascotaDAOImpl());
        DuenioRepository duenioRepository = new DuenioRepository(new DuenioDAOImpl());

        FXMLLoader loader = new FXMLLoader(obtenerVista("principal-view.fxml"));
        Parent raiz = loader.load();
        PrincipalController controlador = loader.getController();

        stage.setTitle("Veterinaria Patitas");
        stage.setScene(crearEscena(raiz));
        stage.setMinWidth(950);
        stage.setMinHeight(560);
        stage.show();

        // Se cargan los datos después de mostrar la ventana para que, si MySQL
        // no está iniciado, la alerta aparezca sobre la ventana principal.
        controlador.setRepositorios(mascotaRepository, duenioRepository);
    }

    /** Devuelve la URL de un archivo FXML ubicado en resources/cl/duoc/veterinaria/view. */
    public static URL obtenerVista(String nombreArchivo) {
        return VeterinariaApp.class.getResource("view/" + nombreArchivo);
    }

    /** Crea una escena aplicando la hoja de estilos común. */
    public static Scene crearEscena(Parent raiz) {
        Scene escena = new Scene(raiz);
        URL estilos = VeterinariaApp.class.getResource(RUTA_ESTILOS);
        if (estilos != null) {
            escena.getStylesheets().add(estilos.toExternalForm());
        }
        return escena;
    }
}
