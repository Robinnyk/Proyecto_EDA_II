package persona4.vista;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/** Trazos vectoriales de 20 por 20 para los controles del FXML. */
public final class Icono extends Pane {
    private final SVGPath trazo = new SVGPath();
    private String nombre;

    public Icono() {
        setMinSize(20, 20);
        setPrefSize(20, 20);
        setMaxSize(20, 20);
        setMouseTransparent(true);
        trazo.setFill(Color.TRANSPARENT);
        trazo.setStroke(Color.web("#94A3B8"));
        trazo.setStrokeWidth(1.65);
        trazo.setStrokeLineCap(StrokeLineCap.ROUND);
        trazo.setStrokeLineJoin(StrokeLineJoin.ROUND);
        getChildren().add(trazo);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
        trazo.setContent(switch (nombre) {
            case "red" -> "M5 10 L14 4 M5 10 L14 16 M14 4 V16 "
                    + "M7 10 A2.5 2.5 0 1 0 2 10 A2.5 2.5 0 1 0 7 10 "
                    + "M17 4 A2.5 2.5 0 1 0 12 4 A2.5 2.5 0 1 0 17 4 "
                    + "M17 16 A2.5 2.5 0 1 0 12 16 A2.5 2.5 0 1 0 17 16";
            case "archivo" -> "M3 17 V3 H11 L16 8 V17 Z M11 3 V8 H16 M6 11 H13 M6 14 H11";
            case "cargar" -> "M3 13 V17 H17 V13 M10 13 V3 M5.5 7.5 L10 3 L14.5 7.5";
            case "ajustes" -> "M2 5 H6 M10 5 H18 M2 15 H11 M15 15 H18 "
                    + "M10 5 A2 2 0 1 0 6 5 A2 2 0 1 0 10 5 M15 15 A2 2 0 1 0 11 15 A2 2 0 1 0 15 15";
            case "ejecutar" -> "M5 3 L17 10 L5 17 Z";
            case "limpiar" -> "M8 17 L2 11 L11 2 L18 9 L10 17 H8 M6 7 L13 14 M10 17 H18";
            case "reiniciar" -> "M3 4 V9 H8 M3 9 A7 7 0 1 1 5 15";
            case "resultados" -> "M3 2 V17 H18 M7 13 V9 M11 13 V4 M15 13 V7";
            case "matriz" -> "M3 3 H17 V17 H3 Z M3 8 H17 M3 13 H17 M8 3 V17 M13 3 V17";
            case "lista" -> "M3 5 H4 M3 10 H4 M3 15 H4 M8 5 H17 M8 10 H17 M8 15 H17";
            case "pasos" -> "M2 4 H7 V9 H13 V15 H18 M15 12 L18 15 L15 18";
            case "metricas" -> "M2 11 H5 L8 3 L12 17 L15 9 H18";
            default -> throw new IllegalArgumentException("Icono desconocido " + nombre);
        });
    }
}
