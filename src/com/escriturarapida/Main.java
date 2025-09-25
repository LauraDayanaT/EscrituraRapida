package com.escriturarapida;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Entry point of the "Typing Speed Game" application.
 * (Punto de entrada de la aplicación "Juego de escritura rápida").
 *
 * This class initializes the primary stage (window) and loads the FXML layout.
 * (Esta clase inicializa la ventana principal y carga el archivo FXML).
 *
 * @autor Laura Dayana Tascon 2438545-2724
 */
public class Main extends Application {

    /**
     * Starts the JavaFX application by setting up the primary stage
     * and loading the FXML user interface.
     * (Inicia la aplicación JavaFX configurando la ventana principal
     * y cargando la interfaz de usuario FXML).
     *
     * @param stage the primary stage provided by the JavaFX runtime
     *              (la ventana principal proporcionada por JavaFX)
     * @throws Exception if the FXML file cannot be loaded
     *                   (si no se puede cargar el archivo FXML)
     */
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/game.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Escritura Rápida");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Launches the JavaFX application.
     * (Lanza la aplicación JavaFX).
     *
     * @param args command-line arguments (not used)
     *             (argumentos de línea de comandos, no se usan)
     */
    public static void main(String[] args) {
        launch();
    }
}
