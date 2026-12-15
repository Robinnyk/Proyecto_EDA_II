package persona4.controlador;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javafx.beans.binding.Bindings;
import javafx.concurrent.Task;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import model.Arista;
import model.Grafo;
import persona4.modelo.Algoritmo;
import persona4.modelo.EstadoInterfaz;
import persona4.modelo.ResultadoVisual;
import persona4.servicio.ServicioAlgoritmos;
import persona4.servicio.ServicioCarga;
import persona4.vista.LienzoGrafo;
import persona4.vista.PanelResultados;
import persona4.vista.TablasAdyacencia;

public final class ControladorPrincipal {
    @FXML private Button archivoNodos, archivoAristas, botonCargar, botonEjecutar, botonLimpiar, botonReiniciar, zoom;
    @FXML private Label estadoCarga, detalleGrafo, vacioGrafo, avisoAlgoritmo, insignia;
    @FXML private ComboBox<Algoritmo> algoritmo;
    @FXML private ComboBox<String> origen, destino;
    @FXML private ProgressIndicator progreso;
    @FXML private Circle indicador;
    @FXML private StackPane superficie;
    @FXML private ScrollPane configuracion;
    @FXML private HBox superior;
    @FXML private VBox panelResultados, metricas;
    @FXML private LienzoGrafo lienzo;
    @FXML private PanelResultados resultados;
    @FXML private TableView<Integer> matriz;
    @FXML private TableView<String> lista;
    @FXML private TableView<List<String>> historial;

    private final EstadoInterfaz estado = new EstadoInterfaz();
    private final ServicioCarga lector = new ServicioCarga();
    private final ServicioAlgoritmos algoritmos = new ServicioAlgoritmos();
    private TablasAdyacencia tablas;
    private Path nodos, aristas;
    private boolean ocupado;
    private boolean seleccionPendiente;

    @FXML
    private void initialize() {
        tablas = new TablasAdyacencia(matriz, lista, historial);
        prepararVista();
        algoritmo.getItems().setAll(Algoritmo.values());
        algoritmo.setCellFactory(c -> celdaAlgoritmo());
        algoritmo.setButtonCell(celdaAlgoritmo());
        algoritmo.setValue(Algoritmo.BFS);
        algoritmo.valueProperty().addListener((o, anterior, actual) -> limpiar());
        origen.valueProperty().addListener((o, anterior, actual) -> limpiar());
        destino.valueProperty().addListener((o, anterior, actual) -> limpiar());
        prepararArchivos();
    }

    private void prepararVista() {
        configuracion.prefWidthProperty().bind(Bindings.max(222, Bindings.min(258, superior.widthProperty().multiply(0.19))));
        panelResultados.prefWidthProperty().bind(Bindings.max(252, Bindings.min(310, superior.widthProperty().multiply(0.22))));
        superior.heightProperty().addListener((o, anterior, alto) ->
                superior.pseudoClassStateChanged(PseudoClass.getPseudoClass("compacta"), alto.doubleValue() < 455));
        zoom.textProperty().bind(Bindings.createStringBinding(
                () -> Math.round(lienzo.zoomProperty().get() * 100) + "%", lienzo.zoomProperty()));
        // La retícula es una textura de fondo. No forma parte del grafo ni participa en el zoom.
        WritableImage punto = new WritableImage(20, 20);
        punto.getPixelWriter().setColor(10, 10, Color.web("#354861"));
        superficie.setBackground(new Background(
                new BackgroundFill[]{new BackgroundFill(Color.web("#0F172A"), null, null)},
                new BackgroundImage[]{new BackgroundImage(punto, BackgroundRepeat.REPEAT,
                        BackgroundRepeat.REPEAT, BackgroundPosition.DEFAULT, BackgroundSize.DEFAULT)}));
        progreso.managedProperty().bind(progreso.visibleProperty());
        avisoAlgoritmo.managedProperty().bind(avisoAlgoritmo.visibleProperty());
    }

    private ListCell<Algoritmo> celdaAlgoritmo() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Algoritmo a, boolean vacia) {
                super.updateItem(a, vacia);
                if (vacia || a == null) {
                    setText(null);
                    return;
                }
                String nombre = switch (a) {
                    case BFS -> "BFS · Anchura";
                    case DFS -> "DFS · Profundidad";
                    default -> a.toString();
                };
                setText(algoritmos.disponible(a) ? nombre : a + " · No disponible");
            }
        };
    }

    private void prepararArchivos() {
        Path directorio = Path.of("../OptimizadorLogisticoEDAII/data").toAbsolutePath().normalize();
        if (!Files.isDirectory(directorio)) {
            directorio = Path.of("OptimizadorLogisticoEDAII/data").toAbsolutePath().normalize();
        }
        if (Files.isRegularFile(directorio.resolve("nodos.csv"))) nodos = directorio.resolve("nodos.csv");
        if (Files.isRegularFile(directorio.resolve("aristas.csv"))) aristas = directorio.resolve("aristas.csv");
        actualizarArchivos();
        limpiar();
        if (nodos != null && aristas != null) cargar();
    }

    @FXML private void seleccionarNodos() { seleccionarArchivo(true); }
    @FXML private void seleccionarAristas() { seleccionarArchivo(false); }

    private void seleccionarArchivo(boolean esNodo) {
        FileChooser selector = new FileChooser();
        selector.setTitle(esNodo ? "Seleccionar nodos.csv" : "Seleccionar aristas.csv");
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos CSV", "*.csv", "*.CSV"));
        Path actual = esNodo ? nodos : aristas;
        if (actual != null && Files.isDirectory(actual.getParent())) {
            selector.setInitialDirectory(actual.getParent().toFile());
        }
        File archivo = selector.showOpenDialog(botonCargar.getScene().getWindow());
        if (archivo == null) return;
        if (esNodo) nodos = archivo.toPath();
        else aristas = archivo.toPath();
        actualizarArchivos();
        seleccionPendiente = true;
        informar("Selección pendiente de carga", "#F59E0B");
        actualizarControles();
    }

    private void actualizarArchivos() {
        rotular(archivoNodos, nodos, "nodos");
        rotular(archivoAristas, aristas, "aristas");
    }

    private void rotular(Button boton, Path ruta, String tipo) {
        boton.setText(ruta == null ? "Elegir " + tipo + ".csv" : ruta.getFileName().toString());
        boton.setTooltip(new Tooltip("Seleccionar archivo de " + tipo + (ruta == null ? "" : "\n" + ruta)));
    }

    @FXML private void cargar() {
        Path rutaNodos = nodos;
        Path rutaAristas = aristas;
        seleccionPendiente = true;
        informar("Cargando la red…", "#60A5FA");
        enSegundoPlano(() -> lector.cargar(rutaNodos, rutaAristas), this::mostrarGrafo);
    }

    private void mostrarGrafo(Grafo grafo) {
        estado.cargar(grafo);
        seleccionPendiente = false;
        List<String> ids = grafo.getOrdenIds();
        List<Arista> todas = grafo.getTodasLasAristas();
        long activas = todas.stream().filter(Arista::isActiva).count();
        long inactivas = todas.size() - activas;
        detalleGrafo.setText(activas + (activas == 1 ? " activa" : " activas") + "  ·  " +
                inactivas + (inactivas == 1 ? " inactiva" : " inactivas"));
        informar(ids.isEmpty() ? "El archivo no contiene nodos válidos" :
                ids.size() + (ids.size() == 1 ? " nodo" : " nodos") + "  ·  " +
                todas.size() + (todas.size() == 1 ? " arista" : " aristas"), ids.isEmpty() ? "#F59E0B" : "#22C55E");
        vacioGrafo.setVisible(ids.isEmpty());
        vacioGrafo.setText("No se encontraron nodos válidos.");
        lienzo.mostrar(grafo);
        tablas.mostrar(grafo);
        origen.getItems().setAll(ids);
        destino.getItems().setAll(ids);
        origen.setValue(ids.isEmpty() ? null : ids.get(0));
        destino.setValue(ids.isEmpty() ? null : ids.get(ids.size() - 1));
        limpiar();
    }

    @FXML private void ejecutar() {
        Algoritmo a = algoritmo.getValue();
        Grafo grafo = estado.grafo();
        String inicio = origen.getValue();
        String fin = destino.getValue();
        resultados.mensaje("Ejecutando " + a, "El recorrido se procesa en segundo plano.");
        enSegundoPlano(() -> algoritmos.ejecutar(a, grafo, inicio, fin), this::mostrarResultado);
    }

    private void mostrarResultado(ResultadoVisual r) {
        estado.mostrar(r);
        resultados.mostrar(r, estado.grafo());
        tablas.mostrarHistorial(r);
        PanelResultados.mostrarMetricas(metricas, r);
        if (r.algoritmo() == Algoritmo.BFS) {
            // Se resalta solo la ruta que reconstruyó la Persona 2, no todo el árbol de padres.
            Map<String, String> ruta = new HashMap<>();
            for (String id : r.ruta()) ruta.put(id, r.padres().get(id));
            lienzo.resaltar(r.origen(), r.destino(), ruta, Set.copyOf(r.ruta()), Color.web("#22C55E"));
        } else if (r.algoritmo() == Algoritmo.DFS) {
            lienzo.resaltar(r.origen(), null, r.padres(), Set.copyOf(r.visitas()), Color.web("#F59E0B"));
        }
    }

    @FXML private void limpiar() {
        estado.limpiarResultados();
        tablas.mostrarHistorial(null);
        PanelResultados.mostrarMetricas(metricas, null);
        Algoritmo a = algoritmo.getValue();
        boolean disponible = algoritmos.disponible(a);
        insignia.setText(a == null ? "" : a.toString());
        insignia.getStyleClass().setAll("insignia", a == Algoritmo.BFS ? "bfs" : a == Algoritmo.DFS ? "dfs" : "arbol");
        avisoAlgoritmo.setVisible(!disponible);
        avisoAlgoritmo.setText(a == Algoritmo.BFS || a == Algoritmo.DFS
                ? "Faltan los recorridos. Usa iniciar.ps1 con la revisión del equipo."
                : "Pendiente de la implementación de la Persona 3.");
        if (!disponible) {
            resultados.mensaje("Sin implementación", avisoAlgoritmo.getText());
        } else if (estado.grafo() == null || estado.grafo().getNodos().isEmpty()) {
            resultados.mensaje("Sin datos", "Carga una red con al menos un nodo para comenzar.");
        } else {
            resultados.mensaje("Listo para ejecutar", a == Algoritmo.BFS
                    ? "Elige origen y destino para encontrar la ruta con menos saltos."
                    : "Elige el origen para explorar la red en profundidad.");
        }
        lienzo.resaltar(disponible ? origen.getValue() : null, disponible && a == Algoritmo.BFS
                ? destino.getValue() : null, Map.of(), Set.of(), null);
        actualizarControles();
    }

    private void actualizarControles() {
        boolean vacio = estado.grafo() == null || estado.grafo().getNodos().isEmpty();
        Algoritmo a = algoritmo.getValue();
        boolean bloqueado = ocupado || vacio || seleccionPendiente || !algoritmos.disponible(a);
        archivoNodos.setDisable(ocupado);
        archivoAristas.setDisable(ocupado);
        algoritmo.setDisable(ocupado);
        botonCargar.setDisable(ocupado || nodos == null || aristas == null);
        origen.setDisable(bloqueado || a == Algoritmo.KRUSKAL);
        destino.setDisable(bloqueado || a != Algoritmo.BFS);
        botonEjecutar.setDisable(bloqueado || (a != Algoritmo.KRUSKAL && origen.getValue() == null)
                || (a == Algoritmo.BFS && destino.getValue() == null));
        botonLimpiar.setDisable(ocupado || estado.resultado() == null);
        botonReiniciar.setDisable(vacio);
        progreso.setVisible(ocupado);
    }

    /** Las operaciones lentas se ejecutan en un hilo temporal. Solo JavaFX modifica la escena. */
    private <T> void enSegundoPlano(Callable<T> operacion, Consumer<T> mostrar) {
        ocupado = true;
        actualizarControles();
        Task<T> tarea = new Task<>() {
            @Override protected T call() throws Exception { return operacion.call(); }
        };
        tarea.setOnSucceeded(e -> {
            try {
                mostrar.accept(tarea.getValue());
            } catch (RuntimeException error) {
                mostrarError(error);
            } finally {
                ocupado = false;
                actualizarControles();
            }
        });
        tarea.setOnFailed(e -> {
            ocupado = false;
            mostrarError(tarea.getException());
            actualizarControles();
        });
        Thread hilo = new Thread(tarea, "operacion-logistica");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void mostrarError(Throwable error) {
        limpiar();
        if (seleccionPendiente) informar("Error de carga · revisa los CSV", "#EF4444");
        String detalle = error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
        if (seleccionPendiente && estado.grafo() != null) detalle += " Se conserva la red anterior.";
        resultados.mensaje("No se pudo completar", detalle);
    }

    private void informar(String texto, String color) {
        indicador.setFill(Color.web(color));
        estadoCarga.setText(texto);
    }

    @FXML private void acercar() { lienzo.acercar(); }
    @FXML private void alejar() { lienzo.alejar(); }
    @FXML private void reiniciar() { lienzo.restablecer(); }
}
