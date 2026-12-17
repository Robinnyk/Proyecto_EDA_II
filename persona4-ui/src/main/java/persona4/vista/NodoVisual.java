package persona4.vista;

import javafx.geometry.VPos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.control.Tooltip;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;
import model.Nodo;

/** El centro de este grupo es la posición del nodo. El modelo no guarda coordenadas. */
final class NodoVisual extends Group {
    static final double RADIO = 26;
    private static final Color BASE = Color.web("#3B82F6");
    private static final Color ORIGEN = Color.web("#22C55E");
    private static final Color DESTINO = Color.web("#EF4444");
    private static final Color FONDO = Color.web("#0F172A");

    private final Circle aro = new Circle(RADIO + 5);
    private final Circle disco = new Circle(RADIO);
    private final Circle actual = new Circle(RADIO + 10, Color.TRANSPARENT);
    private boolean marcado;

    NodoVisual(Nodo nodo) {
        Text codigo = new Text(nodo.getId());
        codigo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        codigo.setFill(Color.web("#F8FAFC"));
        codigo.setTextOrigin(VPos.CENTER);
        double ancho = codigo.getLayoutBounds().getWidth();
        codigo.setX(-ancho / 2);
        if (ancho > 43) {
            codigo.setScaleX(43 / ancho);
        }
        actual.setMouseTransparent(true);
        actual.setStroke(Color.web("#F8FAFC"));
        actual.setStrokeWidth(2);
        getChildren().addAll(aro, disco, codigo, actual);
        destacar(false, false, null);
        setCursor(Cursor.OPEN_HAND);
        setOnMouseEntered(e -> aro.setVisible(true));
        setOnMouseExited(e -> aro.setVisible(marcado));
        setAccessibleText(nodo.toString());
        Tooltip detalle = new Tooltip(nodo.getId() + " · " + nodo.getNombre().replace('_', ' ')
                + "\n" + nodo.getTipo().replace('_', ' '));
        detalle.setShowDelay(Duration.millis(250));
        Tooltip.install(this, detalle);
    }

    void destacar(boolean origen, boolean destino, Color recorrido) {
        marcarActual(false);
        Color color = recorrido == null ? BASE : recorrido;
        if (origen || destino) {
            color = origen ? ORIGEN : DESTINO;
        }
        marcado = origen || destino || recorrido != null;
        disco.setFill(FONDO.interpolate(color, marcado ? 0.25 : 0.18));
        disco.setStroke(color);
        disco.setStrokeWidth(marcado ? 2.6 : 1.8);
        aro.setFill(FONDO.interpolate(color, 0.09));
        // Una ruta de cero saltos puede comenzar y terminar en el mismo nodo.
        aro.setStroke(origen && destino ? DESTINO : color.deriveColor(0, 1, 1, 0.45));
        aro.setStrokeWidth(origen && destino ? 2.6 : 1.2);
        aro.setVisible(marcado || isHover());
    }

    void marcarActual(boolean visible) {
        actual.setVisible(visible);
    }
}
