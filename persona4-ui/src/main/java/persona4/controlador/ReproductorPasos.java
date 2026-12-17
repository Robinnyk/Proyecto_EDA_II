package persona4.controlador;

import java.util.List;
import java.util.function.IntConsumer;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TableView;
import javafx.util.Duration;

/** La fila seleccionada determina el paso visible. El reloj solo avanza por el historial recibido. */
public final class ReproductorPasos {
    private final TableView<List<String>> tabla;
    private final Button anterior, siguiente, reproducir, pausar, reiniciar;
    private final Slider velocidad;
    private final Label contador;
    private final IntConsumer mostrarPaso;
    private final Timeline reloj = new Timeline();
    private boolean seleccionInterna;

    public ReproductorPasos(TableView<List<String>> tabla, Button anterior, Button siguiente,
                            Button reproducir, Button pausar, Button reiniciar, Slider velocidad,
                            Label contador, IntConsumer mostrarPaso) {
        this.tabla = tabla;
        this.anterior = anterior;
        this.siguiente = siguiente;
        this.reproducir = reproducir;
        this.pausar = pausar;
        this.reiniciar = reiniciar;
        this.velocidad = velocidad;
        this.contador = contador;
        this.mostrarPaso = mostrarPaso;

        velocidad.setMin(0.5);
        velocidad.setMax(3.0);
        velocidad.setValue(1.0);
        reloj.rateProperty().bind(velocidad.valueProperty());
        reloj.setCycleCount(Animation.INDEFINITE);
        reloj.getKeyFrames().add(new KeyFrame(Duration.seconds(1), e -> seleccionar(indice() + 1)));

        anterior.setOnAction(e -> irManual(indice() - 1));
        siguiente.setOnAction(e -> irManual(indice() + 1));
        reiniciar.setOnAction(e -> irManual(0));
        reproducir.setOnAction(e -> reproducir());
        pausar.setOnAction(e -> pausar());
        tabla.getSelectionModel().selectedIndexProperty().addListener((o, previo, actual) -> {
            // Una selección con el ratón o el teclado interrumpe la reproducción automática.
            if (!seleccionInterna) {
                reloj.stop();
                mostrarSeleccion();
            }
        });
        preparar();
    }

    /** Llamar al cargar o limpiar el historial. Conserva la vista final hasta elegir una fila. */
    public void preparar() {
        reloj.stop();
        tabla.getSelectionModel().clearSelection();
        if (cantidad() > 0) tabla.scrollTo(0);
        actualizarControles();
    }

    public void pausar() {
        reloj.pause();
        actualizarControles();
    }

    private void reproducir() {
        if (cantidad() == 0) return;
        if (indice() < 0 || indice() == cantidad() - 1) seleccionar(0);
        if (indice() < cantidad() - 1) reloj.play();
        actualizarControles();
    }

    private void irManual(int fila) {
        reloj.stop();
        seleccionar(fila);
    }

    private void seleccionar(int fila) {
        if (fila < 0 || fila >= cantidad()) {
            reloj.stop();
            actualizarControles();
            return;
        }
        seleccionInterna = true;
        try {
            tabla.getSelectionModel().clearAndSelect(fila);
        } finally {
            seleccionInterna = false;
        }
        tabla.scrollTo(fila);
        mostrarSeleccion();
    }

    private void mostrarSeleccion() {
        int fila = indice();
        if (fila >= cantidad() - 1) reloj.stop();
        if (fila >= 0 && fila < cantidad()) mostrarPaso.accept(fila);
        actualizarControles();
    }

    private int cantidad() {
        return tabla.getItems() == null ? 0 : tabla.getItems().size();
    }

    private int indice() {
        return tabla.getSelectionModel().getSelectedIndex();
    }

    private void actualizarControles() {
        int total = cantidad();
        int fila = indice();
        boolean activo = reloj.getStatus() == Animation.Status.RUNNING;
        anterior.setDisable(total == 0 || fila <= 0);
        siguiente.setDisable(total == 0 || fila >= total - 1);
        reproducir.setDisable(total == 0 || activo);
        pausar.setDisable(!activo);
        reiniciar.setDisable(total == 0);
        velocidad.setDisable(total == 0);
        contador.setText(fila >= 0 && fila < total
                ? "Paso " + (fila + 1) + " de " + total
                : total + (total == 1 ? " paso" : " pasos"));
    }
}
