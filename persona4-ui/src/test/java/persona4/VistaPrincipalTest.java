package persona4;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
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
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.CubicCurve;
import model.Arista;
import model.Grafo;
import model.Nodo;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import persona4.modelo.Algoritmo;
import persona4.servicio.ServicioAlgoritmos;
import persona4.servicio.ServicioCarga;
import persona4.vista.LienzoGrafo;
import persona4.vista.PanelResultados;
import persona4.vista.ResaltadoGrafo;
import persona4.vista.TablasAdyacencia;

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
            assertEquals("Nodos", ((Label) boton("archivoNodos").getGraphic()).getText());
            assertEquals("Aristas", ((Label) boton("archivoAristas").getGraphic()).getText());
            TableView<?> matriz = control("matriz");
            TableView<?> lista = control("lista");
            verificarSumas(matriz, lista, List.of("25.5", "6", "11", "0", "0"),
                    List.of("0", "10.5", "15", "6", "11"));
            assertEquals("10.5", matriz.getColumns().get(2).getCellData(0));
            assertEquals("0", matriz.getColumns().get(3).getCellData(1));
            assertTrue(lista.getColumns().get(2).getCellData(1).toString().contains("inactiva"));
            LienzoGrafo lienzo = control("lienzo");
            lienzo.acercar();
            assertTrue(lienzo.zoomProperty().get() > 1);
            boton("botonReiniciar").fire();
            assertEquals(1, lienzo.zoomProperty().get());
            return null;
        });
    }

    private static void verificarSumas(TableView<?> matriz, TableView<?> lista,
                                       List<String> salidas, List<String> entradas) {
        int n = salidas.size();
        assertEquals(n + 2, matriz.getColumns().size());
        assertEquals(n + 1, matriz.getItems().size());
        var ultimaColumna = matriz.getColumns().get(n + 1);
        assertEquals("Σ salidas", ultimaColumna.getText());
        assertEquals("Σ entradas", matriz.getColumns().get(0).getCellData(n));
        assertEquals("", ultimaColumna.getCellData(n));
        assertEquals(n, lista.getItems().size());
        assertEquals(5, lista.getColumns().size());
        assertEquals("Σ salidas", lista.getColumns().get(3).getText());
        assertEquals("Σ entradas", lista.getColumns().get(4).getText());
        for (int i = 0; i < n; i++) {
            assertEquals(salidas.get(i), ultimaColumna.getCellData(i), "Salida del nodo " + i);
            assertEquals(entradas.get(i), matriz.getColumns().get(i + 1).getCellData(n), "Entrada del nodo " + i);
            assertEquals(matriz.getColumns().get(0).getCellData(i), lista.getColumns().get(0).getCellData(i));
            assertEquals(salidas.get(i), lista.getColumns().get(3).getCellData(i));
            assertEquals(entradas.get(i), lista.getColumns().get(4).getCellData(i));
        }
    }

    @Test
    void sumaSoloLosPesosVisiblesSinErrorDecimalYRecalculaAlCargarOtraRed() throws Exception {
        enFx(() -> {
            TableView<Integer> matriz = new TableView<>();
            TableView<String> lista = new TableView<>();
            TablasAdyacencia tablas = new TablasAdyacencia(matriz, lista, new TableView<>());
            Grafo grafo = new Grafo();
            grafo.agregarNodo(new Nodo("A", "A", "centro"));
            grafo.agregarNodo(new Nodo("B", "B", "centro"));
            grafo.agregarArista(new Arista("A", "B", 8, 10, true));
            grafo.agregarArista(new Arista("A", "B", 0.1, 10, true));
            grafo.agregarArista(new Arista("A", "A", 0.2, 10, true));
            grafo.agregarArista(new Arista("B", "B", 0.2, 10, true));
            grafo.agregarArista(new Arista("B", "A", 0, 10, true));
            grafo.agregarArista(new Arista("B", "A", 5, 10, false));
            grafo.reconstruirMatriz();
            tablas.mostrar(grafo);
            assertEquals("0.1", matriz.getColumns().get(2).getCellData(0));
            verificarSumas(matriz, lista, List.of("0.3", "0.2"), List.of("0.2", "0.3"));

            Grafo aislado = new Grafo();
            aislado.agregarNodo(new Nodo("A", "A", "centro"));
            aislado.reconstruirMatriz();
            tablas.mostrar(aislado);
            verificarSumas(matriz, lista, List.of("0"), List.of("0"));
            tablas.mostrar(new Grafo());
            assertTrue(matriz.getItems().isEmpty());
            assertTrue(lista.getItems().isEmpty());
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
            if (disponible) assertEquals("Sin ruta", valorPeso().getText());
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
                ComboBox<?> origen = control("origen");
                assertEquals(!disponible || a == Algoritmo.KRUSKAL, origen.isDisabled());
                if (!disponible && (a == Algoritmo.PRIM || a == Algoritmo.KRUSKAL)) {
                    Label aviso = control("avisoAlgoritmo");
                    assertTrue(aviso.isVisible());
                    assertEquals("Algoritmo pendiente de integración", aviso.getText());
                }
            }
            selector.setValue(Algoritmo.BFS);
            return null;
        });
    }

    @Test
    void sincronizaLaTablaConElGrafoYControlaLaReproduccion() throws Exception {
        if (!new ServicioAlgoritmos().disponible(Algoritmo.BFS)) {
            assertTrue(enFx(() -> boton("reproducir").isDisabled()));
            return;
        }
        enFx(() -> {
            ComboBox<Algoritmo> selector = control("algoritmo");
            selector.setValue(Algoritmo.BFS);
            ComboBox<String> origen = control("origen");
            ComboBox<String> destino = control("destino");
            origen.setValue("B01");
            destino.setValue("P02");
            TabPane pestanas = control("pestanas");
            pestanas.getSelectionModel().select(2);
            boton("botonEjecutar").fire();
            return null;
        });
        esperarTarea();
        enFx(() -> {
            TableView<?> tabla = control("historial");
            LienzoGrafo lienzo = control("lienzo");
            Group red = (Group) lienzo.getChildrenUnmodifiable().get(0);
            Group conexion = (Group) red.getChildren().stream()
                    .filter(n -> n.getAccessibleText().startsWith("B01 → C01")).findFirst().orElseThrow();
            CubicCurve linea = (CubicCurve) conexion.getChildren().get(0);
            boton("pasoSiguiente").fire();
            assertEquals(0, tabla.getSelectionModel().getSelectedIndex());
            var colaAntes = tabla.getColumns().get(1);
            var colaDespues = tabla.getColumns().get(5);
            assertEquals("[]", colaAntes.getCellData(0));
            assertEquals("[B01]", colaDespues.getCellData(0));
            assertEquals(Color.web("#64748B"), linea.getStroke());
            boton("pasoSiguiente").fire();
            int fila = tabla.getSelectionModel().getSelectedIndex();
            assertEquals("[B01]", colaAntes.getCellData(fila));
            assertEquals("[C01, C02]", colaDespues.getCellData(fila));
            assertEquals(Color.web("#22C55E"), linea.getStroke());
            boton("pasoAnterior").fire();
            assertEquals("[B01]", colaDespues.getCellData(tabla.getSelectionModel().getSelectedIndex()));
            assertEquals(Color.web("#64748B"), linea.getStroke());
            boton("reproducir").fire();
            assertFalse(boton("pausar").isDisabled());
            boton("pausar").fire();
            assertFalse(boton("reproducir").isDisabled());
            tabla.getSelectionModel().select(3);
            assertEquals("Paso 4 de 6", ((Label) control("contadorPasos")).getText());
            assertEquals("[C02, P01]", colaAntes.getCellData(3));
            assertEquals("[P01, P02]", colaDespues.getCellData(3));
            captura("paso-bfs", 1000, 650);
            boton("reiniciarPasos").fire();
            assertEquals(0, tabla.getSelectionModel().getSelectedIndex());
            ((Slider) control("velocidad")).setValue(3);
            boton("reproducir").fire();
            return null;
        });
        for (int i = 0; i < 100; i++) {
            if (enFx(() -> ((TableView<?>) control("historial")).getSelectionModel().getSelectedIndex() > 0)) break;
            Thread.sleep(30);
        }
        enFx(() -> {
            TableView<?> tabla = control("historial");
            assertTrue(tabla.getSelectionModel().getSelectedIndex() > 0);
            boton("verResultado").fire();
            assertEquals(-1, tabla.getSelectionModel().getSelectedIndex());
            assertTrue(boton("pausar").isDisabled());
            boton("botonLimpiar").fire();
            assertTrue(boton("reproducir").isDisabled());
            assertTrue(tabla.getItems().isEmpty());
            ((Slider) control("velocidad")).setValue(1);
            return null;
        });
    }

    @Test
    void muestraElBosqueCuandoLaCompilacionIncluyeExpansion() throws Exception {
        ServicioAlgoritmos servicio = new ServicioAlgoritmos();
        boolean expansion = getClass().getResource("/persona4/adaptador/AdaptadorExpansion.class") != null;
        Path datos = Path.of("../OptimizadorLogisticoEDAII/data");
        var grafo = new ServicioCarga().cargar(datos.resolve("nodos_borde.csv"), datos.resolve("aristas_borde.csv"));
        for (Algoritmo a : new Algoritmo[]{Algoritmo.KRUSKAL, Algoritmo.PRIM}) {
            assertEquals(expansion, servicio.disponible(a));
            String inicio = a == Algoritmo.PRIM ? "C01" : null;
            if (!expansion) {
                assertThrows(IllegalArgumentException.class, () -> servicio.ejecutar(a, grafo, inicio, null));
                continue;
            }
            var resultado = servicio.ejecutar(a, grafo, inicio, null);
            enFx(() -> {
                LienzoGrafo lienzo = new LienzoGrafo();
                lienzo.mostrar(grafo);
                ResaltadoGrafo colores = new ResaltadoGrafo(lienzo);
                PanelResultados panel = new PanelResultados();
                panel.mostrar(resultado, grafo);
                assertTrue(panel.getChildren().stream().anyMatch(n -> n instanceof Label l
                        && l.getText().equals("Bosque de expansión mínima")));
                TableView<List<String>> tabla = new TableView<>();
                new TablasAdyacencia(new TableView<>(), new TableView<>(), tabla).mostrarHistorial(resultado);
                assertEquals(5, tabla.getColumns().size());
                assertEquals(resultado.bosque().pasos().size(), tabla.getItems().size());
                colores.resultado(resultado);
                Group red = (Group) lienzo.getChildrenUnmodifiable().get(0);
                assertEquals(2, aristasMoradas(lienzo));
                var flechas = red.getChildren().stream().map(n -> ((Group) n).getChildren().get(1))
                        .filter(Polygon.class::isInstance).toList();
                assertEquals(2, flechas.size());
                assertTrue(flechas.stream().noneMatch(Node::isVisible));
                colores.paso(resultado, 0);
                assertEquals(a == Algoritmo.PRIM ? 0 : 1, aristasMoradas(lienzo));
                lienzo.limpiarResaltado();
                assertTrue(flechas.stream().allMatch(Node::isVisible));
                return null;
            });
        }
    }

    private static long aristasMoradas(LienzoGrafo lienzo) {
        Group red = (Group) lienzo.getChildrenUnmodifiable().get(0);
        return red.getChildren().stream().map(n -> ((Group) n).getChildren().get(0))
                .filter(n -> n instanceof CubicCurve linea && Color.web("#A855F7").equals(linea.getStroke()))
                .count();
    }

    @Test
    void ejecutaKruskalYPrimDesdeLaVentanaConLosCsvDeEjemplo() throws Exception {
        if (!new ServicioAlgoritmos().disponible(Algoritmo.KRUSKAL)) return;
        for (Algoritmo a : new Algoritmo[]{Algoritmo.KRUSKAL, Algoritmo.PRIM}) {
            enFx(() -> {
                ComboBox<Algoritmo> selector = control("algoritmo");
                ComboBox<String> origen = control("origen");
                ComboBox<String> destino = control("destino");
                selector.setValue(a);
                origen.setValue(null);
                destino.setValue(null);
                assertTrue(destino.isDisabled());
                assertEquals(a == Algoritmo.KRUSKAL, origen.isDisabled());
                assertEquals(a == Algoritmo.PRIM, boton("botonEjecutar").isDisabled());
                // P02 solo tiene una entrada en la red dirigida.
                if (a == Algoritmo.PRIM) origen.setValue("P02");
                assertFalse(boton("botonEjecutar").isDisabled());
                TabPane pestanas = control("pestanas");
                pestanas.getSelectionModel().select(2);
                boton("botonEjecutar").fire();
                return null;
            });
            esperarTarea();
            enFx(() -> {
                PanelResultados resultados = control("resultados");
                TableView<List<String>> historial = control("historial");
                assertEquals("42.5", ((Label) resultados.lookup(".costo-bosque")).getText());
                assertEquals("42.5", valorPeso().getText());
                var filas = historial.getItems();
                assertFalse(filas.isEmpty());
                List<String> fin = filas.get(filas.size() - 1);
                assertEquals("FIN", fin.get(1));
                assertEquals("42.5", fin.get(3));
                if (a == Algoritmo.PRIM) assertTrue(filas.get(0).get(4).contains("P02"));
                captura(a.toString(), 1360, 900);
                LienzoGrafo lienzo = control("lienzo");
                assertEquals(4, aristasMoradas(lienzo));
                int seleccionadas = 0;
                for (int i = 0; i < filas.size(); i++) {
                    boton("pasoSiguiente").fire();
                    assertEquals(i, historial.getSelectionModel().getSelectedIndex());
                    if ("SELECCIONADA".equals(filas.get(i).get(1))) seleccionadas++;
                    assertEquals(seleccionadas, aristasMoradas(lienzo));
                }
                assertEquals(4, seleccionadas);
                boton("botonLimpiar").fire();
                assertEquals(0, aristasMoradas(lienzo));
                assertTrue(historial.getItems().isEmpty());
                assertTrue(boton("reproducir").isDisabled());
                assertNull(resultados.lookup(".costo-bosque"));
                assertNull(valorPeso());
                ComboBox<String> origen = control("origen");
                ComboBox<String> destino = control("destino");
                ComboBox<Algoritmo> selector = control("algoritmo");
                origen.setValue("B01");
                destino.setValue("P02");
                selector.setValue(Algoritmo.BFS);
                return null;
            });
        }
    }

    @Test
    void muestraLosPasosRealesYLimpiaLaVista() throws Exception {
        enFx(() -> {
            ComboBox<Algoritmo> selector = control("algoritmo");
            selector.setValue(Algoritmo.BFS);
            ComboBox<String> origen = control("origen");
            ComboBox<String> destino = control("destino");
            origen.setValue("B01");
            destino.setValue("P02");
            TabPane pestanas = control("pestanas");
            pestanas.getSelectionModel().select(0);
            captura("inicio", 1360, 860);
            pestanas.getSelectionModel().select(1);
            captura("lista", 1360, 860);
            pestanas.getSelectionModel().select(0);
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
                if (a == Algoritmo.DFS) {
                    assertEquals(6, historial.getColumns().size());
                    var pila = historial.getColumns().get(5);
                    assertEquals("Pila (tope a la derecha)", pila.getText());
                    historial.getSelectionModel().select(2);
                    assertEquals("[B01, C01, P01]", pila.getCellData(2));
                    boton("pasoSiguiente").fire();
                    assertEquals("[B01, C01]", pila.getCellData(historial.getSelectionModel().getSelectedIndex()));
                    boton("pasoAnterior").fire();
                    assertEquals("[B01, C01, P01]", pila.getCellData(historial.getSelectionModel().getSelectedIndex()));
                    assertEquals("[]", pila.getCellData(9));
                    PanelResultados resultados = control("resultados");
                    GridPane tiempos = (GridPane) resultados.lookup("#tiemposDfs");
                    assertNotNull(tiempos);
                    assertEquals(5, tiempos.getColumnCount());
                    assertEquals(List.of("d/f", "1/10", "2/5", "3/4", "6/9", "7/8"),
                            tiempos.getChildren().stream()
                                    .filter(celda -> GridPane.getColumnIndex(celda) == 4)
                                    .sorted(Comparator.comparingInt(GridPane::getRowIndex))
                                    .map(celda -> ((Label) celda).getText()).toList());
                } else {
                    assertEquals(6, historial.getColumns().size());
                    assertEquals("Cola antes", historial.getColumns().get(1).getText());
                    assertEquals("Cola después (frente a la izquierda)", historial.getColumns().get(5).getText());
                    assertEquals("[]", historial.getColumns().get(5).getCellData(5));
                }
                pestanas.getSelectionModel().select(3);
                captura("compacta-" + a, 1000, 650);
                assertEquals(a == Algoritmo.BFS ? "26" : "42.5", valorPeso().getText());
                boton("botonLimpiar").fire();
                assertNull(valorPeso());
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

    private static Label valorPeso() {
        Parent metricas = control("metricas");
        return (Label) metricas.lookup("#pesoTotal .magnitud");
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
