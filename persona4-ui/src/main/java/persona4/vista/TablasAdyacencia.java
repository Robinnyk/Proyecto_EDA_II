package persona4.vista;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import model.Arista;
import model.Grafo;
import persona4.modelo.ResultadoVisual;

/** Todas las tablas conservan el orden del modelo y permiten consultar textos largos. */
public final class TablasAdyacencia {
    private final TableView<Integer> matriz;
    private final TableView<String> lista;
    private final TableView<List<String>> historial;

    public TablasAdyacencia(TableView<Integer> matriz, TableView<String> lista,
                            TableView<List<String>> historial) {
        this.matriz = matriz;
        this.lista = lista;
        this.historial = historial;
        matriz.setPlaceholder(new Label("Carga una red para consultar su matriz."));
        lista.setPlaceholder(new Label("Carga una red para consultar sus conexiones."));
        historial.setPlaceholder(new Label("Ejecuta un algoritmo para ver los pasos registrados."));
    }

    public void mostrar(Grafo grafo) {
        List<String> ids = grafo.getOrdenIds();
        double[][] costos = grafo.getMatrizAdyacencia();
        BigDecimal[] salidas = new BigDecimal[ids.size()];
        BigDecimal[] entradas = new BigDecimal[ids.size()];
        Arrays.fill(salidas, BigDecimal.ZERO);
        Arrays.fill(entradas, BigDecimal.ZERO);
        // Ambas tablas suman cada costo visible una vez, incluso si hay aristas paralelas.
        for (int i = 0; i < ids.size(); i++) {
            for (int j = 0; j < ids.size(); j++) {
                if (costos[i][j] == 0) continue;
                BigDecimal peso = BigDecimal.valueOf(costos[i][j]);
                salidas[i] = salidas[i].add(peso);
                entradas[j] = entradas[j].add(peso);
            }
        }
        mostrarMatriz(ids, costos, salidas, entradas);
        mostrarLista(grafo, ids, salidas, entradas);
    }

    private void mostrarLista(Grafo grafo, List<String> ids, BigDecimal[] salidas, BigDecimal[] entradas) {
        lista.getItems().clear();
        lista.getColumns().clear();
        columna(lista, "Nodo", 84, 0.09, id -> id);
        columna(lista, "Nombre", 165, 0.18, id -> grafo.getNodo(id).getNombre().replace('_', ' '));
        columna(lista, "Conexiones salientes", 340, 0.49, id -> {
            List<Arista> vecinos = grafo.getVecinos(id);
            if (vecinos.isEmpty()) {
                return "Sin salidas";
            }
            return vecinos.stream().map(a -> a.getDestino() + "  (costo " + numero(a.getCostoDistancia())
                    + ", cap. " + numero(a.getCapacidadMax()) + ", " + (a.isActiva() ? "activa" : "inactiva")
                    + ")").collect(Collectors.joining("      •      "));
        });
        columna(lista, "Σ salidas", 100, 0.12, id -> numero(salidas[grafo.getIndice(id)]))
                .getStyleClass().add("suma-pesos");
        columna(lista, "Σ entradas", 105, 0.12, id -> numero(entradas[grafo.getIndice(id)]))
                .getStyleClass().add("suma-pesos");
        lista.setItems(FXCollections.observableArrayList(ids));
    }

    private void mostrarMatriz(List<String> ids, double[][] costos, BigDecimal[] salidas, BigDecimal[] entradas) {
        matriz.getItems().clear();
        matriz.getColumns().clear();
        int n = ids.size();
        if (n == 0) return;

        columna(matriz, "Origen ↓  /  Destino →", 160, 0.18,
                i -> i == n ? "Σ entradas" : ids.get(i));
        for (int j = 0; j < n; j++) {
            final int destino = j;
            columna(matriz, ids.get(j), 78, 0.66 / n,
                    i -> i == n ? numero(entradas[destino]) : numero(costos[i][destino]));
        }
        columna(matriz, "Σ salidas", 110, 0.16, i -> i == n ? "" : numero(salidas[i]))
                .getStyleClass().add("suma-pesos");
        for (int i = 0; i <= n; i++) matriz.getItems().add(i);
    }

    public void mostrarHistorial(ResultadoVisual resultado) {
        historial.getItems().clear();
        historial.getColumns().clear();
        historial.setPlaceholder(new Label(resultado == null
                ? "Ejecuta un algoritmo para ver los pasos registrados."
                : "Historial pendiente de integración"));
        if (resultado == null) {
            return;
        }
        List<String> titulos = resultado.columnasHistorial();
        for (int i = 0; i < titulos.size(); i++) {
            final int indice = i;
            double ancho = switch (titulos.get(i)) {
                case "Acción" -> resultado.bosque() == null ? 0.27 : 0.20;
                case "Detalle" -> 0.38;
                case "Costo acumulado" -> 0.16;
                case "Arista" -> 0.18;
                case "Paso" -> resultado.bosque() == null ? 0.13 : 0.08;
                case "Cola antes" -> 0.15;
                case "Cola después (frente a la izquierda)" -> 0.25;
                case "Evento" -> 0.23;
                case "Nodo", "Tiempo", "Padre", "Sale", "Nivel" -> 0.10;
                case "Pila (tope a la derecha)" -> 0.34;
                default -> 0.13;
            };
            boolean accionBosque = resultado.bosque() != null && "Acción".equals(titulos.get(i));
            var campo = columna(historial, titulos.get(i), 85, ancho,
                    fila -> accionBosque ? nombreAccion(fila.get(indice)) : fila.get(indice));
            if (titulos.get(i).startsWith("Pila")) campo.getStyleClass().add("pila-dfs");
            if (titulos.get(i).startsWith("Cola después")) campo.getStyleClass().add("cola-bfs");
        }
        historial.setItems(FXCollections.observableArrayList(resultado.historial()));
    }

    private static String nombreAccion(String accion) {
        return switch (accion) {
            case "INICIO_COMPONENTE" -> "Inicio de componente";
            case "CANDIDATA" -> "Candidata";
            case "SELECCIONADA" -> "Seleccionada";
            case "RECHAZADA_CICLO" -> "Descartada por ciclo";
            case "OMITIDA_LAZO" -> "Lazo omitido";
            case "FIN" -> "Fin";
            default -> accion;
        };
    }

    private static String numero(double costo) {
        String texto = Double.toString(costo);
        return texto.endsWith(".0") ? texto.substring(0, texto.length() - 2) : texto;
    }

    private static String numero(BigDecimal suma) {
        return suma.stripTrailingZeros().toPlainString();
    }

    private <T> TableColumn<T, String> columna(TableView<T> tabla, String titulo, double minimo,
                                               double proporcion, Function<T, String> valor) {
        TableColumn<T, String> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(fila -> new ReadOnlyStringWrapper(valor.apply(fila.getValue())));
        columna.setSortable(false);
        columna.setReorderable(false);
        columna.setResizable(false);
        columna.prefWidthProperty().bind(Bindings.max(minimo, tabla.widthProperty().subtract(16).multiply(proporcion)));
        boolean primera = tabla.getColumns().isEmpty();
        columna.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String texto, boolean vacia) {
                super.updateItem(texto, vacia);
                setText(vacia ? null : texto);
                setTooltip(!vacia && texto != null && texto.length() > 14 ? new Tooltip(texto) : null);
                getStyleClass().removeAll("id-fila", "costo", "cero", "fila-entradas");
                if (!vacia && tabla == matriz && getIndex() == matriz.getItems().size() - 1) {
                    getStyleClass().add("fila-entradas");
                } else if (!vacia && primera) {
                    getStyleClass().add("id-fila");
                } else if (!vacia && tabla == matriz) {
                    getStyleClass().add("0".equals(texto) ? "cero" : "costo");
                }
            }
        });
        tabla.getColumns().add(columna);
        return columna;
    }
}
