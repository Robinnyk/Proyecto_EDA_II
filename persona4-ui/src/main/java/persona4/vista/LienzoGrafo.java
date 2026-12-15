package persona4.vista;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
import model.Arista;
import model.Grafo;
import model.Nodo;

/** Vista interactiva. Las posiciones y los estilos se mantienen separados del grafo. */
public final class LienzoGrafo extends Region {
    private final Group contenido = new Group();
    private final Map<String, NodoVisual> nodos = new LinkedHashMap<>();
    private final List<AristaVisual> aristas = new ArrayList<>();
    private final List<List<NodoVisual>> niveles = new ArrayList<>();
    private final Map<NodoVisual, Point2D> manuales = new HashMap<>();
    private final ReadOnlyDoubleWrapper zoom = new ReadOnlyDoubleWrapper(1);
    private Point2D agarre;
    private boolean hayBucles;

    public LienzoGrafo() {
        setMinSize(0, 0);
        setPrefSize(540, 320);
        setPickOnBounds(true);
        contenido.setManaged(false);
        getChildren().add(contenido);
        Rectangle recorte = new Rectangle();
        recorte.widthProperty().bind(widthProperty());
        recorte.heightProperty().bind(heightProperty());
        setClip(recorte);
        setOnScroll(e -> {
            if (e.getDeltaY() != 0) {
                cambiarZoom(e.getDeltaY() > 0 ? 1.15 : 1 / 1.15, e.getX(), e.getY());
                e.consume();
            }
        });
        setOnMousePressed(e -> {
            if (e.isPrimaryButtonDown()) {
                agarre = new Point2D(e.getX() - contenido.getTranslateX(), e.getY() - contenido.getTranslateY());
                setCursor(Cursor.CLOSED_HAND);
            }
        });
        setOnMouseDragged(e -> {
            if (e.isPrimaryButtonDown() && agarre != null) {
                contenido.setTranslateX(e.getX() - agarre.getX());
                contenido.setTranslateY(e.getY() - agarre.getY());
            }
        });
        setOnMouseReleased(e -> {
            agarre = null;
            setCursor(Cursor.DEFAULT);
        });
    }

    public void mostrar(Grafo grafo) {
        contenido.getChildren().clear();
        nodos.clear();
        aristas.clear();
        niveles.clear();
        hayBucles = false;
        if (grafo != null) {
            for (Nodo nodo : grafo.getNodos().values()) {
                NodoVisual visual = new NodoVisual(nodo);
                habilitarArrastre(visual);
                nodos.put(nodo.getId(), visual);
            }
            agruparPorTipo(grafo);
            crearAristas(grafo.getTodasLasAristas());
            contenido.getChildren().addAll(aristas);
            contenido.getChildren().addAll(nodos.values());
        }
        restablecer();
    }

    private void habilitarArrastre(NodoVisual nodo) {
        nodo.setOnMousePressed(e -> {
            if (e.isPrimaryButtonDown()) {
                // Las coordenadas del grupo ya descuentan el zoom y el desplazamiento.
                agarre = contenido.sceneToLocal(e.getSceneX(), e.getSceneY())
                        .subtract(nodo.getLayoutX(), nodo.getLayoutY());
                nodo.toFront();
                nodo.setCursor(Cursor.CLOSED_HAND);
                e.consume();
            }
        });
        nodo.setOnMouseDragged(e -> {
            if (e.isPrimaryButtonDown() && agarre != null && getWidth() > 0 && getHeight() > 0) {
                Point2D p = contenido.sceneToLocal(e.getSceneX(), e.getSceneY()).subtract(agarre);
                nodo.setLayoutX(p.getX());
                nodo.setLayoutY(p.getY());
                manuales.put(nodo, new Point2D(p.getX() / getWidth(), p.getY() / getHeight()));
                e.consume();
            }
        });
        nodo.setOnMouseReleased(e -> nodo.setCursor(Cursor.OPEN_HAND));
    }

    // Los dos sentidos comparten espacio. Se agrupan antes de asignar carriles distintos.
    private record Par(String primero, String segundo) {
        static Par de(Arista a) {
            String u = a.getOrigen();
            String v = a.getDestino();
            return u.compareTo(v) <= 0 ? new Par(u, v) : new Par(v, u);
        }
    }

    private void crearAristas(List<Arista> conexiones) {
        Map<Par, List<Arista>> grupos = new LinkedHashMap<>();
        for (Arista a : conexiones) {
            grupos.computeIfAbsent(Par.de(a), clave -> new ArrayList<>()).add(a);
        }
        grupos.forEach((par, grupo) -> {
            boolean bucle = par.primero().equals(par.segundo());
            hayBucles |= bucle;
            Map<String, Integer> activasPorOrigen = new HashMap<>();
            for (Arista a : grupo) {
                if (a.isActiva()) {
                    activasPorOrigen.merge(a.getOrigen(), 1, Integer::sum);
                }
            }
            for (int i = 0; i < grupo.size(); i++) {
                Arista a = grupo.get(i);
                double carril = bucle ? i : i - (grupo.size() - 1) / 2.0;
                if (!a.getOrigen().equals(par.primero())) {
                    carril = -carril;
                }
                boolean unica = a.isActiva() && activasPorOrigen.get(a.getOrigen()) == 1;
                aristas.add(new AristaVisual(a, nodos.get(a.getOrigen()), nodos.get(a.getDestino()),
                        carril, unica));
            }
        });
    }

    private void agruparPorTipo(Grafo grafo) {
        int clasificados = 0;
        for (String tipo : List.of("bodega", "centro", "punto_entrega")) {
            List<NodoVisual> nivel = grafo.getNodos().values().stream()
                    .filter(n -> tipo.equalsIgnoreCase(n.getTipo()))
                    .map(n -> nodos.get(n.getId())).toList();
            if (!nivel.isEmpty()) {
                niveles.add(nivel);
                clasificados += nivel.size();
            }
        }
        if (clasificados != nodos.size() || niveles.size() < 2) {
            niveles.clear();
        }
    }

    @Override
    protected void layoutChildren() {
        double ancho = getWidth();
        double alto = getHeight();
        if (ancho <= 0 || alto <= 0 || nodos.isEmpty()) {
            return;
        }
        boolean horizontal = ancho >= alto;
        double eje = Math.max(ancho, alto);
        double transversal = Math.min(ancho, alto);
        // Si la red no usa los tipos logísticos conocidos, se distribuye en una cuadrícula.
        if (niveles.isEmpty() || niveles.stream().anyMatch(n -> n.size() > Math.max(3, transversal / 80))) {
            int columnas = Math.min(nodos.size(), (int) Math.ceil(Math.sqrt(nodos.size() * ancho / alto)));
            int filas = (int) Math.ceil((double) nodos.size() / columnas);
            int i = 0;
            for (NodoVisual nodo : nodos.values()) {
                int cantidad = Math.min(columnas, nodos.size() - (i / columnas) * columnas);
                ubicar(nodo, posicion(i % columnas, cantidad, ancho), posicion(i / columnas, filas, alto));
                i++;
            }
            return;
        }
        for (int i = 0; i < niveles.size(); i++) {
            List<NodoVisual> nivel = niveles.get(i);
            double principal = posicion(i, niveles.size(), eje);
            for (int j = 0; j < nivel.size(); j++) {
                double secundaria = posicion(j, nivel.size(), transversal);
                ubicar(nivel.get(j), horizontal ? principal : secundaria, horizontal ? secundaria : principal);
            }
        }
    }

    private double posicion(int indice, int cantidad, double longitud) {
        if (cantidad == 1) {
            return longitud / 2;
        }
        double margen = Math.max(hayBucles ? 84 : 48, longitud * (cantidad == 2 ? 0.21 : 0.13));
        margen = Math.min(margen, longitud / 4);
        return margen + indice * (longitud - 2 * margen) / (cantidad - 1);
    }

    private void ubicar(NodoVisual nodo, double x, double y) {
        Point2D punto = manuales.get(nodo);
        nodo.setLayoutX(punto == null ? x : punto.getX() * getWidth());
        nodo.setLayoutY(punto == null ? y : punto.getY() * getHeight());
    }

    public void resaltar(String origen, String destino, Map<String, String> padres,
                         Set<String> visitados, Color color) {
        nodos.forEach((id, nodo) -> nodo.destacar(id.equals(origen), id.equals(destino),
                visitados.contains(id) ? color : null));
        aristas.forEach(arista -> arista.resaltar(padres, color));
    }

    public void limpiarResaltado() {
        resaltar(null, null, Map.of(), Set.of(), null);
    }

    public ReadOnlyDoubleProperty zoomProperty() {
        return zoom.getReadOnlyProperty();
    }

    public void acercar() {
        cambiarZoom(1.2, getWidth() / 2, getHeight() / 2);
    }

    public void alejar() {
        cambiarZoom(1 / 1.2, getWidth() / 2, getHeight() / 2);
    }

    private void cambiarZoom(double factor, double x, double y) {
        // El punto bajo el cursor se mantiene fijo aunque cambie la escala.
        double nuevo = Math.max(0.4, Math.min(3, zoom.get() * factor));
        double relacion = nuevo / zoom.get();
        contenido.setTranslateX(x + (contenido.getTranslateX() - x) * relacion);
        contenido.setTranslateY(y + (contenido.getTranslateY() - y) * relacion);
        contenido.getTransforms().setAll(new Scale(nuevo, nuevo));
        zoom.set(nuevo);
    }

    public void restablecer() {
        manuales.clear();
        contenido.setTranslateX(0);
        contenido.setTranslateY(0);
        contenido.getTransforms().clear();
        zoom.set(1);
        requestLayout();
    }
}
