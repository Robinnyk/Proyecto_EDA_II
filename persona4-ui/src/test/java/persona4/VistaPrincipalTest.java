package persona4;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import javafx.application.Platform;
import javafx.event.EventType;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.PickResult;
import javafx.scene.shape.CubicCurve;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import persona4.modelo.Algoritmo;
import persona4.servicio.ServicioAlgoritmos;
import persona4.vista.LienzoGrafo;
import persona4.vista.PanelResultados;

/** Usa la escena real sin abrir una ventana ni automatizar el escritorio del usuario. */
class VistaPrincipalTest {
    private static FXMLLoader cargador;
    private static Parent raiz;

    @BeforeAll
    static void iniciar() throws Exception {
        Platform.startup(() -> Platform.setImplicitExit(false));
        enFx(() -> {
            cargador = new FXMLLoader(AplicacionUI.class.getResource("vista-principal.fxml"));
            raiz = cargador.load();
            new Scene(raiz, 1360, 860);
            return null;
        });
        // La carga por defecto del par normal se hace en otro hilo.
        esperarTarea();
    }

    @AfterAll
    static void cerrar() {
        Platform.exit();
    }

    @Test
    void presentaDatosRealesYRestableceElZoom() throws Exception {
        enFx(() -> {
            TableView<?> matriz = control("matriz");
            TableView<?> lista = control("lista");
            assertEquals(6, matriz.getColumns().size());
            assertEquals(5, matriz.getItems().size());
            assertEquals("10.5", matriz.getColumns().get(2).getCellData(0));
            assertEquals("0", matriz.getColumns().get(3).getCellData(1));
            assertEquals(5, lista.getItems().size());
            assertTrue(lista.getColumns().get(2).getCellData(1).toString().contains("inactiva"));
            LienzoGrafo lienzo = control("lienzo");
            lienzo.acercar();
            assertTrue(lienzo.zoomProperty().get() > 1);
            boton("botonReiniciar").fire();
            assertEquals(1, lienzo.zoomProperty().get());
            return null;
        });
    }

    @Test
    void elArrastreActualizaLaAristaYReiniciarRecuperaLaPosicion() throws Exception {
        enFx(() -> {
            raiz.applyCss();
            raiz.layout();
            LienzoGrafo lienzo = control("lienzo");
            Group dibujo = (Group) lienzo.getChildrenUnmodifiable().get(0);
            Node bodega = dibujo.getChildren().stream()
                    .filter(n -> n.getAccessibleText().startsWith("B01 (")).findFirst().orElseThrow();
            Group conexion = (Group) dibujo.getChildren().stream()
                    .filter(n -> n.getAccessibleText().startsWith("B01 → C01")).findFirst().orElseThrow();
            CubicCurve linea = (CubicCurve) conexion.getChildren().get(0);
            double xInicial = bodega.getLayoutX(), inicioArista = linea.getStartX();
            Point2D punto = bodega.localToScene(0, 0);
            mover(bodega, MouseEvent.MOUSE_PRESSED, punto);
            mover(bodega, MouseEvent.MOUSE_DRAGGED, punto.add(32, 14));
            mover(bodega, MouseEvent.MOUSE_RELEASED, punto.add(32, 14));
            assertEquals(xInicial + 32, bodega.getLayoutX(), 0.01);
            assertNotEquals(inicioArista, linea.getStartX());
            boton("botonReiniciar").fire();
            lienzo.layout();
            assertEquals(xInicial, bodega.getLayoutX(), 0.01);
            assertEquals(inicioArista, linea.getStartX(), 0.01);
            return null;
        });
    }

    private static void mover(Node nodo, EventType<MouseEvent> tipo, Point2D punto) {
        double x = punto.getX(), y = punto.getY();
        nodo.fireEvent(new MouseEvent(tipo, x, y, x, y, MouseButton.PRIMARY, 1,
                false, false, false, false, tipo != MouseEvent.MOUSE_RELEASED, false,
                false, true, false, false, new PickResult(nodo, x, y)));
    }

    @Test
    void informaSiNoHayRutaActivaOElRecorridoNoEstaDisponible() throws Exception {
        boolean disponible = new ServicioAlgoritmos().disponible(Algoritmo.BFS);
        enFx(() -> {
            ComboBox<Algoritmo> selector = control("algoritmo");
            ComboBox<String> origen = control("origen");
            ComboBox<String> destino = control("destino");
            selector.setValue(Algoritmo.BFS);
            origen.setValue("C01");
            destino.setValue("C02");
            boton("botonEjecutar").fire();
            return null;
        });
        esperarTarea();
        enFx(() -> {
            PanelResultados resultados = control("resultados");
            String esperado = disponible ? "Sin ruta" : "Sin implementación";
            assertTrue(resultados.getChildren().stream()
                    .anyMatch(n -> n instanceof Label etiqueta && esperado.equals(etiqueta.getText())));
            ComboBox<String> origen = control("origen");
            ComboBox<String> destino = control("destino");
            origen.setValue("B01");
            destino.setValue("P02");
            assertTrue(boton("botonLimpiar").isDisabled());
            return null;
        });
    }

    @Test
    void cambiaControlesSegunLaDisponibilidad() throws Exception {
        enFx(() -> {
            ComboBox<Algoritmo> selector = control("algoritmo");
            ComboBox<String> destino = control("destino");
            for (Algoritmo a : Algoritmo.values()) {
                selector.setValue(a);
                boolean disponible = new ServicioAlgoritmos().disponible(a);
                assertEquals(!disponible, boton("botonEjecutar").isDisabled());
                assertEquals(!disponible || a != Algoritmo.BFS, destino.isDisabled());
            }
            selector.setValue(Algoritmo.BFS);
            return null;
        });
    }

    @Test
    void muestraLosPasosRealesYLimpiaLaVista() throws Exception {
        enFx(() -> {
            ComboBox<Algoritmo> selector = control("algoritmo");
            selector.setValue(Algoritmo.BFS);
            TabPane pestanas = control("pestanas");
            pestanas.getSelectionModel().select(0);
            captura("inicio", 1360, 860);
            return null;
        });
        if (!new ServicioAlgoritmos().disponible(Algoritmo.BFS)) {
            assertTrue(enFx(() -> boton("botonEjecutar").isDisabled()));
            return;
        }
        for (Algoritmo a : new Algoritmo[]{Algoritmo.BFS, Algoritmo.DFS}) {
            enFx(() -> {
                ComboBox<Algoritmo> selector = control("algoritmo");
                selector.setValue(a);
                boton("botonEjecutar").fire();
                return null;
            });
            esperarTarea();
            enFx(() -> {
                TableView<?> historial = control("historial");
                assertEquals(a == Algoritmo.BFS ? 6 : 10, historial.getItems().size());
                TabPane pestanas = control("pestanas");
                pestanas.getSelectionModel().select(2);
                captura(a.toString(), 1360, 860);
                pestanas.getSelectionModel().select(3);
                captura("compacta-" + a, 1000, 650);
                boton("botonLimpiar").fire();
                assertTrue(historial.getItems().isEmpty());
                assertTrue(boton("botonLimpiar").isDisabled());
                assertFalse(boton("botonEjecutar").isDisabled());
                return null;
            });
        }
    }

    private static void esperarTarea() throws Exception {
        for (int i = 0; i < 200; i++) {
            if (enFx(() -> !boton("botonCargar").isDisabled())) return;
            Thread.sleep(25);
        }
        fail("La operación de JavaFX no finalizó a tiempo.");
    }

    private static Button boton(String nombre) {
        return control(nombre);
    }

    @SuppressWarnings("unchecked")
    private static <T> T control(String nombre) {
        return (T) cargador.getNamespace().get(nombre);
    }

    private static <T> T enFx(Callable<T> accion) throws Exception {
        FutureTask<T> tarea = new FutureTask<>(accion);
        Platform.runLater(tarea);
        return tarea.get(20, TimeUnit.SECONDS);
    }

    // Capturas opcionales de la propia escena, únicamente dentro de la salida de Maven.
    private static void captura(String nombre, int ancho, int alto) throws IOException {
        raiz.resize(ancho, alto);
        raiz.applyCss();
        raiz.layout();
        LienzoGrafo lienzo = control("lienzo");
        assertTrue(lienzo.getWidth() >= 300 && lienzo.getHeight() >= 100);
        if (!Boolean.getBoolean("capturas")) return;
        WritableImage imagen = raiz.snapshot(null, null);
        int w = (int) imagen.getWidth(), h = (int) imagen.getHeight();
        BufferedImage salida = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) salida.setRGB(x, y, imagen.getPixelReader().getArgb(x, y));
        }
        ImageIO.write(salida, "png", Path.of(System.getProperty("salida.ui"), nombre + ".png").toFile());
    }
}
