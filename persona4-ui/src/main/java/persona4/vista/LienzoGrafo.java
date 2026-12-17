package persona4.vista;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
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
    private final Map<NodoVisual, Point2D> manuales = new HashMap<>();
    private final ReadOnlyDoubleWrapper zoom = new ReadOnlyDoubleWrapper(1);
    private Point2D agarre;
    private double margenBucles;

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
        margenBucles = 0;
        if (grafo != null) {
            // Solo ordenamos los elementos de la vista. La matriz conserva el orden del CSV.
            List<Nodo> orden = grafo.getNodos().values().stream()
                    .sorted(Comparator.comparingInt(LienzoGrafo::ordenTipo)).toList();
            for (Nodo nodo : orden) {
                NodoVisual visual = new NodoVisual(nodo);
                habilitarArrastre(visual);
                nodos.put(nodo.getId(), visual);
            }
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
                requestLayout();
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
            if (bucle) {
                margenBucles = Math.max(margenBucles, 44 + 32 * (grupo.size() - 1));
            }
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

    private static int ordenTipo(Nodo nodo) {
        return switch (nodo.getTipo().toLowerCase(Locale.ROOT)) {
            case "bodega" -> 0;
            case "centro" -> 1;
            case "punto_entrega" -> 2;
            default -> 3;
        };
    }

    @Override
    protected void layoutChildren() {
        double ancho = getWidth();
        double alto = getHeight();
        if (ancho <= 0 || alto <= 0 || nodos.isEmpty()) {
            return;
        }
        double superior = Math.min(margenBucles, alto / 3);
        double radio = Math.max(0, Math.min(ancho, alto - superior) / 2 - 39);
        if (nodos.size() == 1) radio = 0;
        double paso = 2 * Math.PI / nodos.size();
        List<Bounds> ocupados = new ArrayList<>();
        int i = 0;
        // Desde la izquierda, alternar ambos sentidos separa las dos ramas de la red de ejemplo.
        for (NodoVisual nodo : nodos.values()) {
            int posicion = i % 2 == 0 ? -i / 2 : (i + 1) / 2;
            double angulo = Math.PI + posicion * paso;
            ubicar(nodo, ancho / 2 + radio * Math.cos(angulo),
                    (alto + superior) / 2 + radio * Math.sin(angulo));
            ocupados.add(new BoundingBox(nodo.getLayoutX() - 32, nodo.getLayoutY() - 32, 64, 64));
            i++;
        }
        for (AristaVisual arista : aristas) {
            arista.ubicarEtiqueta(ocupados);
        }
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

    /** Los resultados del equipo devuelven las aristas originales, incluso entre nodos paralelos. */
    public void resaltarBosque(Collection<Arista> seleccionadas, Arista evaluada) {
        Set<Arista> referencias = Collections.newSetFromMap(new IdentityHashMap<>());
        referencias.addAll(seleccionadas);
        nodos.values().forEach(nodo -> nodo.destacar(false, false, null));
        aristas.forEach(arista -> arista.resaltarBosque(referencias, evaluada));
    }

    /** El anillo del paso actual es independiente de los colores del origen y del destino. */
    public void marcarActual(String id) {
        nodos.forEach((codigo, nodo) -> nodo.marcarActual(codigo.equals(id)));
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
