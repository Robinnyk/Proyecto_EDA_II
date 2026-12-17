package persona4.vista;

import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.geometry.VPos;
import javafx.scene.Group;
import javafx.scene.control.Tooltip;
import javafx.scene.paint.Color;
import javafx.scene.shape.CubicCurve;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;
import model.Arista;

/** Conexión dirigida con una etiqueta de costo. Su geometría solo depende de la vista. */
final class AristaVisual extends Group {
    private static final Color ACTIVA = Color.web("#64748B");
    private static final Color INACTIVA = Color.web("#94A3B8");
    private static final Color EXPANSION = Color.web("#A855F7");
    private static final Color FONDO = Color.web("#0F172A");

    private final Arista arista;
    private final NodoVisual origen;
    private final NodoVisual destino;
    private final double carril;
    private final boolean unicaActiva;
    private final CubicCurve linea = new CubicCurve();
    private final Polygon punta = new Polygon();
    private final Rectangle fondo = new Rectangle();
    private final Text costo = new Text();
    private final Group etiqueta = new Group(fondo, costo);
    private Point2D centro;

    AristaVisual(Arista arista, NodoVisual origen, NodoVisual destino,
                 double carril, boolean unicaActiva) {
        this.arista = arista;
        this.origen = origen;
        this.destino = destino;
        this.carril = carril;
        this.unicaActiva = unicaActiva;
        linea.setFill(null);
        linea.setStrokeLineCap(StrokeLineCap.ROUND);
        if (!arista.isActiva()) {
            linea.getStrokeDashArray().addAll(6.0, 6.0);
        }
        String peso = Double.toString(arista.getCostoDistancia());
        costo.setText(peso.endsWith(".0") ? peso.substring(0, peso.length() - 2) : peso);
        costo.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 12));
        costo.setTextOrigin(VPos.CENTER);
        double ancho = costo.getLayoutBounds().getWidth();
        costo.setX(-ancho / 2);
        fondo.setWidth(Math.max(28, ancho + 16));
        fondo.setHeight(22);
        fondo.setX(-fondo.getWidth() / 2);
        fondo.setY(-11);
        fondo.setArcWidth(10);
        fondo.setArcHeight(10);
        getChildren().addAll(linea, punta, etiqueta);
        resaltar(Map.of(), null);

        String detalle = arista.getOrigen() + " → " + arista.getDestino()
                + (arista.isActiva() ? " · Activa" : " · Inactiva")
                + "\nCosto " + peso + "  ·  Capacidad " + arista.getCapacidadMax();
        Tooltip ayuda = new Tooltip(detalle);
        ayuda.setShowDelay(Duration.millis(250));
        Tooltip.install(this, ayuda);
        setAccessibleText(detalle);

        // Al arrastrar un nodo solo se actualizan las aristas incidentes.
        observar(origen);
        if (origen != destino) {
            observar(destino);
        }
        actualizar();
    }

    private void observar(NodoVisual nodo) {
        nodo.layoutXProperty().addListener(obs -> actualizar());
        nodo.layoutYProperty().addListener(obs -> actualizar());
    }

    void resaltar(Map<String, String> padres, Color recorrido) {
        punta.setVisible(true);
        // Si hay dos aristas activas en la misma dirección, el par de IDs no las distingue.
        boolean marcada = recorrido != null && unicaActiva
                && arista.getOrigen().equals(padres.get(arista.getDestino()));
        pintar(marcada ? recorrido : null);
    }

    void resaltarBosque(Set<Arista> seleccionadas, Arista evaluada) {
        punta.setVisible(false);
        pintar(seleccionadas.contains(arista) ? EXPANSION : null);
        if (arista == evaluada) fondo.setStroke(Color.WHITE);
    }

    private void pintar(Color destacado) {
        boolean marcada = destacado != null;
        Color color = marcada ? destacado : arista.isActiva() ? ACTIVA : INACTIVA;
        linea.setStroke(color);
        linea.setStrokeWidth(marcada ? 3.3 : 1.9);
        punta.setFill(color);
        fondo.setStroke(marcada ? color : FONDO.interpolate(color, 0.52));
        fondo.setFill(FONDO.interpolate(color, marcada ? 0.20 : 0.09));
        costo.setFill(arista.isActiva() ? Color.web("#F8FAFC") : Color.web("#94A3B8"));
    }

    private void actualizar() {
        Point2D a = new Point2D(origen.getLayoutX(), origen.getLayoutY());
        Point2D b = new Point2D(destino.getLayoutX(), destino.getLayoutY());
        if (origen == destino || a.distance(b) < 1) {
            double alto = 84 + 42 * carril;
            dibujar(a.add(-18, -20), a.add(-66, -alto), a.add(66, -alto), a.add(19, -23));
            return;
        }

        // Cada carril curva la línea hacia un lado para separar aristas paralelas u opuestas.
        Point2D eje = b.subtract(a).normalize();
        Point2D normal = new Point2D(-eje.getY(), eje.getX());
        double desvio = carril == 0 ? Math.max(0, 110 - a.distance(b)) : carril * 54;
        Point2D control = a.midpoint(b).add(normal.multiply(desvio * 2));
        Point2D inicio = a.add(control.subtract(a).normalize().multiply(NodoVisual.RADIO + 2));
        Point2D fin = b.add(control.subtract(b).normalize().multiply(NodoVisual.RADIO + 5));
        // Dos puntos de control colineales con los extremos mantienen la punta tangente.
        dibujar(inicio, inicio.add(control.subtract(inicio).multiply(2.0 / 3)),
                fin.add(control.subtract(fin).multiply(2.0 / 3)), fin);
    }

    private void dibujar(Point2D inicio, Point2D c1, Point2D c2, Point2D fin) {
        linea.setStartX(inicio.getX());
        linea.setStartY(inicio.getY());
        linea.setControlX1(c1.getX());
        linea.setControlY1(c1.getY());
        linea.setControlX2(c2.getX());
        linea.setControlY2(c2.getY());
        linea.setEndX(fin.getX());
        linea.setEndY(fin.getY());

        Point2D direccion = fin.subtract(c2).normalize();
        Point2D base = fin.subtract(direccion.multiply(11));
        Point2D lado = new Point2D(-direccion.getY(), direccion.getX()).multiply(5);
        Point2D izq = base.add(lado);
        Point2D der = base.subtract(lado);
        punta.getPoints().setAll(fin.getX(), fin.getY(), izq.getX(), izq.getY(), der.getX(), der.getY());
        // Valor de la curva de Bézier a mitad del trazado.
        centro = inicio.add(fin).add(c1.add(c2).multiply(3)).multiply(0.125);
        etiqueta.setLayoutX(centro.getX());
        etiqueta.setLayoutY(centro.getY());
    }

    /** Prueba posiciones próximas al centro sin tapar los nodos ni los costos ya situados. */
    void ubicarEtiqueta(List<Bounds> ocupados) {
        Point2D eje = new Point2D(linea.getEndX() - linea.getStartX(),
                linea.getEndY() - linea.getStartY()).normalize();
        Point2D normal = new Point2D(-eje.getY(), eje.getX());
        double ancho = fondo.getWidth() + 6;
        for (double offset : new double[]{0, 24, -24, 44, -44}) {
            Point2D punto = centro.add(normal.multiply(offset));
            Bounds zona = new BoundingBox(punto.getX() - ancho / 2, punto.getY() - 14, ancho, 28);
            if (ocupados.stream().noneMatch(zona::intersects) || offset == -44) {
                etiqueta.setLayoutX(punto.getX());
                etiqueta.setLayoutY(punto.getY());
                ocupados.add(zona);
                return;
            }
        }
    }
}
