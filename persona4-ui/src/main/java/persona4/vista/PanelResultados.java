package persona4.vista;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.Grafo;
import model.Arista;
import persona4.modelo.Algoritmo;
import persona4.modelo.BosqueVisual;
import persona4.modelo.Metricas;
import persona4.modelo.ResultadoVisual;

/** Presenta exclusivamente datos devueltos por el adaptador. */
public final class PanelResultados extends VBox {
    public PanelResultados() {
        getStyleClass().add("contenido");
        setSpacing(12);
    }

    public void mensaje(String titulo, String detalle) {
        setAlignment(Pos.CENTER);
        Icono icono = new Icono();
        icono.setNombre("pasos");
        icono.setScaleX(1.3);
        icono.setScaleY(1.3);
        StackPane fondo = new StackPane(icono);
        fondo.getStyleClass().add("ilustracion");
        getChildren().setAll(fondo, texto(titulo, "destacado"), texto(detalle, "explicacion"));
    }

    public void mostrar(ResultadoVisual r, Grafo grafo) {
        getChildren().clear();
        setAlignment(Pos.TOP_LEFT);
        if (r.bosque() != null) {
            mostrarBosque(r);
        } else if (r.algoritmo() == Algoritmo.BFS) {
            mostrarBfs(r, grafo);
            getChildren().addAll(new Separator(), texto("Nodos visitados (" + r.visitas().size() + ")", "campo"),
                    texto(String.join(" · ", r.visitas()), "secundario"));
        } else if (r.algoritmo() == Algoritmo.DFS) {
            mostrarDfs(r);
        }
    }

    private void mostrarBosque(ResultadoVisual resultado) {
        BosqueVisual bosque = resultado.bosque();
        getChildren().addAll(texto(bosque.conexo() ? "Árbol de expansión mínima" : "Bosque de expansión mínima", "campo"),
                texto("Costo total", "secundario"), texto(Double.toString(bosque.costoTotal()), "costo-bosque"));
        if (resultado.origen() != null) getChildren().add(par("Nodo inicial", resultado.origen()));
        getChildren().addAll(par("Red conexa", siNo(bosque.conexo())),
                par("Componentes", Integer.toString(bosque.componentes())),
                par("Aristas elegidas", Integer.toString(bosque.cantidadAristas())),
                texto(bosque.mensaje(), bosque.conexo() ? "secundario" : "aviso"),
                new Separator(), texto("Enlaces no dirigidos", "campo"));
        for (Arista arista : bosque.seleccionadas()) {
            getChildren().add(par(arista.getOrigen() + " — " + arista.getDestino(),
                    Double.toString(arista.getCostoDistancia())));
        }
        if (bosque.seleccionadas().isEmpty()) getChildren().add(texto("Sin aristas elegidas.", "secundario"));
    }

    private void mostrarBfs(ResultadoVisual r, Grafo grafo) {
        getChildren().addAll(par("Origen", r.origen()), par("Destino", r.destino()), new Separator());
        if (r.ruta().isEmpty()) {
            getChildren().addAll(texto("Sin ruta", "aviso"), texto("No hay una ruta activa de "
                    + r.origen() + " a " + r.destino() + ".", "secundario"));
            return;
        }
        getChildren().addAll(texto("Ruta encontrada", "exito"),
                texto(String.join("  →  ", r.ruta()), "destacado"),
                par("Número de saltos", r.saltos().toString()), new Separator());
        for (String id : r.ruta()) {
            Label codigo = texto(id, "codigo");
            codigo.setMinWidth(38);
            Label nombre = texto(grafo.getNodo(id).getNombre().replace('_', ' '), "secundario");
            HBox parada = new HBox(8, codigo, nombre);
            parada.setAlignment(Pos.CENTER_LEFT);
            getChildren().add(parada);
        }
    }

    private void mostrarDfs(ResultadoVisual r) {
        getChildren().addAll(texto("Orden de visita", "campo"),
                texto(String.join(" → ", r.visitas()), "orden"),
                par("Alcanza toda la red", siNo(r.conexoDesdeOrigen())),
                par("Ciclos dirigidos", siNo(r.tieneCiclos())),
                par("Nodos aislados", r.aislados().isEmpty() ? "Ninguno" : String.join(", ", r.aislados())),
                new Separator(), texto("Grupos del bosque DFS", "campo"));
        for (List<String> grupo : r.componentes()) {
            getChildren().add(texto(String.join(" · ", grupo), "secundario"));
        }
        GridPane tiempos = new GridPane();
        tiempos.setId("tiemposDfs");
        tiempos.setHgap(12);
        tiempos.setVgap(7);
        tiempos.addRow(0, texto("Nodo", "campo"), texto("Padre", "campo"),
                texto("d", "campo"), texto("f", "campo"), texto("d/f", "campo"));
        int fila = 1;
        for (String id : r.visitas()) {
            String d = r.descubrimiento().get(id).toString();
            String f = r.finalizacion().get(id).toString();
            tiempos.addRow(fila++, texto(id, "codigo"), new Label(Objects.toString(r.padres().get(id), "—")),
                    new Label(d), new Label(f), new Label(d + "/" + f));
        }
        getChildren().addAll(new Separator(), tiempos, texto("d = descubrimiento · f = finalización", "secundario"));
    }

    private static String siNo(boolean valor) {
        return valor ? "Sí" : "No";
    }

    private HBox par(String clave, String valor) {
        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        HBox fila = new HBox(8, texto(clave, "secundario"), espacio, texto(valor, "campo"));
        fila.setAlignment(Pos.CENTER_LEFT);
        return fila;
    }

    private static Label texto(String contenido, String estilo) {
        Label etiqueta = new Label(contenido);
        etiqueta.setWrapText(true);
        etiqueta.setMinHeight(Region.USE_PREF_SIZE);
        etiqueta.getStyleClass().add(estilo);
        return etiqueta;
    }

    public static void mostrarMetricas(VBox panel, ResultadoVisual resultado) {
        if (resultado == null) {
            panel.getChildren().setAll(texto("Ejecuta un algoritmo para medir su rendimiento.", "secundario"));
            return;
        }
        Metricas m = resultado.metricas();
        HBox valores = new HBox(14,
                medida("Tiempo de " + resultado.algoritmo(), String.format(Locale.ROOT, "%.4f ms", m.milisegundos())),
                medida("Variación de memoria", String.format(Locale.ROOT, "%+.2f KiB", m.memoriaBytes() / 1024.0)),
                medida("Nodos", Integer.toString(m.nodos())),
                medida("Aristas totales", Integer.toString(m.aristas())),
                medidaPeso(resultado));
        panel.getChildren().setAll(valores, texto("Solo se mide la ejecución del algoritmo. "
                + "La variación de memoria de la JVM es aproximada y puede ser negativa.", "secundario"));
    }

    private static VBox medidaPeso(ResultadoVisual resultado) {
        var peso = resultado.metricas().pesoTotal();
        String valor;
        String detalle;
        if (resultado.algoritmo() == Algoritmo.BFS && resultado.ruta().isEmpty()) {
            valor = "Sin ruta";
            detalle = "No hay una ruta activa entre el origen y el destino.";
        } else if (peso == null) {
            valor = "Indeterminado";
            detalle = "No se pudo identificar un peso único para cada conexión del recorrido.";
        } else {
            valor = peso.stripTrailingZeros().toPlainString();
            detalle = switch (resultado.algoritmo()) {
                case BFS -> "Suma de los pesos de la ruta encontrada entre el origen y el destino.";
                case DFS -> "Cada arista de padre a hijo se cuenta una sola vez en todos los grupos del recorrido.";
                case KRUSKAL, PRIM -> "Suma de los pesos de las aristas seleccionadas.";
            };
        }
        VBox caja = medida("Suma de pesos", valor);
        caja.setId("pesoTotal");
        Tooltip.install(caja, new Tooltip(detalle));
        return caja;
    }

    private static VBox medida(String titulo, String valor) {
        VBox caja = new VBox(5, texto(titulo, "secundario"), texto(valor, "magnitud"));
        caja.setPrefWidth(190);
        caja.getStyleClass().add("medida");
        HBox.setHgrow(caja, Priority.ALWAYS);
        return caja;
    }
}
