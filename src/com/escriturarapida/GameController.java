package com.escriturarapida;

import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

import java.io.*;

/**
 * Controller class for the "Typing Speed Game".
 * (Clase controladora para el "Juego de escritura rápida").
 *
 * Manages user input, game logic, timing, and UI updates.
 * (Maneja la entrada del usuario, la lógica del juego, el temporizador y las actualizaciones de la interfaz).
 *
 * @autor Laura Dayana Tascon 2438545-2724
 */
public class GameController {

    // --- UI Components ---
    @FXML
    private Label lblLevel;      // Muestra el nivel actual
    @FXML
    private Label lblTimer;      // Muestra el tiempo restante
    @FXML
    private Label lblRecord;     // Muestra el récord máximo
    @FXML
    private Label lblWord;       // Muestra la palabra que debe escribir el usuario
    @FXML
    private TextField txtInput;  // Campo de texto para que el usuario escriba
    @FXML
    private Button btnSubmit;    // Botón para validar palabra
    @FXML
    private Button btnRestart;   // Botón para reiniciar el juego
    @FXML
    private Button btnFinish;    // Botón para finalizar el juego
    @FXML
    private Label lblFeedback;   // Mensajes de retroalimentación
    @FXML
    private ProgressBar progressBar; // Barra de progreso del tiempo

    @FXML
    private Pane floatingPane;   // contenedor invisible para avisos flotantes

    // --- Constantes de configuración ---
    private static final int TIEMPO_BASE = 20;
    private static final int REDUCCION_CADA_5_NIVELES = 2;
    private static final int TIEMPO_MINIMO = 2;
    private static final String RECORD_FILE = "record.txt";

    // --- Datos del juego ---
    private String[] palabras = {
            "linux", "programacion", "clases",
            "pantalla", "univalle", "sistemas",
            "codigo", "app", "teclado",
            "redes", "mouse", "run", "memory",
    };

    private int nivel = 1;         // Nivel actual
    private int aciertos = 0;      // Número de respuestas correctas
    private int errores = 0;       // Número de errores
    private int record = 0;        // Récord persistente
    private double tiempoRestante; // Tiempo restante en segundos
    private double tiempoInicial;  // Tiempo inicial por nivel
    private Timeline timeline;     // Controlador de cuenta regresiva

    /**
     * Initializes the game after FXML is loaded.
     * (Inicializa el juego después de cargar el FXML).
     * - Carga el récord guardado
     * - Configura los botones y teclado
     * - Inicia el primer nivel
     */
    @FXML
    private void initialize() {
        cargarRecord();
        actualizarRecord();
        lblFeedback.setText("Bienvenido al juego 👋");

        // Eventos de botones
        btnSubmit.setOnAction(e -> validarPalabra());
        btnRestart.setOnAction(e -> reiniciarJuego());
        btnFinish.setOnAction(e -> finalizarJuego("🏁 Juego finalizado por el usuario"));

        // Validar al presionar Enter
        txtInput.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                validarPalabra();
            }
        });

        iniciarNivel();
    }

    /**
     * Starts a new level with a random word and countdown timer.
     * (Inicia un nuevo nivel con una palabra aleatoria y un temporizador).
     */
    private void iniciarNivel() {
        lblLevel.setText("Nivel: " + nivel);
        mostrarPalabraAleatoria();

        // Tiempo ajustado por nivel
        tiempoInicial = TIEMPO_BASE - ((nivel - 1) / 5) * REDUCCION_CADA_5_NIVELES;
        if (tiempoInicial < TIEMPO_MINIMO) tiempoInicial = TIEMPO_MINIMO;
        tiempoRestante = tiempoInicial;

        lblFeedback.setText("⏳ Tiempo asignado: " + tiempoInicial + " s");

        // Reiniciar temporizador si ya existía
        if (timeline != null) {
            timeline.stop();
        }
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> actualizarTiempo()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        actualizarLabelTimer();
    }

    /**
     * Updates countdown timer each second.
     * Ends the game if time reaches zero.
     * (Actualiza el temporizador y finaliza el juego si llega a cero).
     */
    private void actualizarTiempo() {
        tiempoRestante -= 1;
        actualizarLabelTimer();

        if (tiempoRestante <= 0) {
            timeline.stop();
            finalizarJuego("⏰ ¡Tiempo agotado!");
        }
    }

    /**
     * Updates the timer label and progress bar.
     * (Actualiza la etiqueta del tiempo y la barra de progreso).
     */
    private void actualizarLabelTimer() {
        lblTimer.setText(String.format("%.0f s", tiempoRestante));
        double progreso = tiempoRestante / tiempoInicial;
        progressBar.setProgress(Math.max(progreso, 0));
    }

    /**
     * Shows a random word from the list.
     * (Muestra una palabra aleatoria de la lista).
     */
    private void mostrarPalabraAleatoria() {
        int index = (int) (Math.random() * palabras.length);
        lblWord.setText(palabras[index]);
    }

    /**
     * Validates user input with the displayed word.
     * (Valida la entrada del usuario con la palabra mostrada).
     * - Si es correcta: sube de nivel y reinicia el temporizador
     * - Si es incorrecta: suma error y muestra la palabra correcta
     */
    private void validarPalabra() {
        String palabraMostrada = lblWord.getText();
        String entradaUsuario = txtInput.getText().trim();

        if (entradaUsuario.equals(palabraMostrada)) {
            lblFeedback.setText("✅ Correcto");
            mostrarAvisoFlotante("🔥 ¡Bien hecho!");
            aciertos++;
            nivel++;
            txtInput.clear();

            PauseTransition pause = new PauseTransition(Duration.seconds(0.03));
            pause.setOnFinished(e -> iniciarNivel());
            pause.play();
        } else {
            lblFeedback.setText("❌ Incorrecto. La palabra era: " + palabraMostrada);
            errores++;
            mostrarAvisoFlotante("⚡ Error");
        }
    }

    /**
     * Ends the game and shows summary.
     * (Finaliza el juego y muestra un resumen).
     *
     * @param motivo reason for ending (razón de finalización).
     */
    private void finalizarJuego(String motivo) {
        if (timeline != null) {
            timeline.stop();
        }

        txtInput.setDisable(true);
        btnSubmit.setDisable(true);

        if (nivel > record) {
            record = nivel;
            guardarRecord();
            actualizarRecord();
        }

        String resumen = motivo +
                "\n📊 Resumen:" +
                "\n✔️ Aciertos: " + aciertos +
                "\n❌ Errores: " + errores +
                "\n🏆 Nivel alcanzado: " + nivel +
                "\n🏅 Récord: " + record;

        lblFeedback.setText(resumen);
        /*
          alert when the player is the one who ends the game
         */
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Resumen del juego");
        alert.setHeaderText(motivo);
        alert.setContentText(resumen);
        alert.showAndWait();
    }

    /**
     * Resets the game to initial state.
     * (Reinicia el juego al estado inicial).
     */
    private void reiniciarJuego() {
        if (timeline != null) {
            timeline.stop();
        }

        nivel = 1;
        aciertos = 0;
        errores = 0;

        txtInput.setDisable(false);
        btnSubmit.setDisable(false);
        txtInput.clear();
        lblFeedback.setText("Juego reiniciado 🔄");

        iniciarNivel();
    }

    /**
     * Updates record label.
     * (Actualiza la etiqueta del récord).
     */
    private void actualizarRecord() {
        lblRecord.setText("🏅 Récord: " + record);
    }

    /**
     * Loads record from file.
     * (Carga el récord desde archivo).
     */
    private void cargarRecord() {
        try (BufferedReader reader = new BufferedReader(new FileReader(RECORD_FILE))) {
            String linea = reader.readLine();
            if (linea != null) {
                record = Integer.parseInt(linea.trim());
            }
        } catch (IOException | NumberFormatException e) {
            record = 0;
        }
    }

    /**
     * Saves current record to file.
     * (Guarda el récord actual en archivo).
     */
    private void guardarRecord() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RECORD_FILE))) {
            writer.write(String.valueOf(record));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    /**
     *
     * metodo para mostrar el feedback de la respuesta correcta de manera flotante
     */
    private void mostrarAvisoFlotante(String mensaje) {
        Label aviso = new Label(mensaje);
        aviso.setStyle("-fx-text-fill: blue; -fx-font-size: 20px; -fx-font-weight: bold;");


        double centerX = (floatingPane.getWidth() - aviso.prefWidth(-1)) / 2;
        aviso.setLayoutX(centerX);
        aviso.setLayoutY(Math.random() * 150 + 20);

        floatingPane.getChildren().add(aviso);

        FadeTransition fade = new FadeTransition(Duration.seconds(2), aviso);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(e -> floatingPane.getChildren().remove(aviso));
        fade.play();
    }
}