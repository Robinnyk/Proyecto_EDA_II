package persona4.vista;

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
        historial.setPlaceholder(new Label("Ejecuta un recorrido para ver los pasos registrados."));
    }

    public void mostrar(Grafo grafo) {
        List<String> ids = grafo.getOrdenIds();
        double[][] costos = grafo.getMatrizAdyacencia();
        matriz.getItems().clear();
        matriz.getColumns().clear();
        // Cada fila almacena solo su índice. Las celdas visibles consultan la matriz real.
        double fraccion = 1.0 / (1 + ids.size());
        columna(matriz, "Origen ↓  /  Destino →", 160, fraccion, ids::get);
        for (int j = 0; j < ids.size(); j++) {
            final int destino = j;
            columna(matriz, ids.get(j), 78, fraccion, i -> numero(costos[i][destino]));
            matriz.getItems().add(j);
        }

        lista.getColumns().clear();
        columna(lista, "Nodo", 84, 0.13, id -> id);
        columna(lista, "Nombre", 165, 0.22, id -> grafo.getNodo(id).getNombre().replace('_', ' '));
        columna(lista, "Conexiones salientes", 340, 0.65, id -> {
            List<Arista> vecinos = grafo.getVecinos(id);
            if (vecinos.isEmpty()) {
                return "Sin salidas";
            }
            return vecinos.stream().map(a -> a.getDestino() + "  (costo " + numero(a.getCostoDistancia())
                    + ", cap. " + numero(a.getCapacidadMax()) + ", " + (a.isActiva() ? "activa" : "inactiva")
                    + ")").collect(Collectors.joining("      •      "));
        });
        lista.setItems(FXCollections.observableArrayList(ids));
    }

    public void mostrarHistorial(ResultadoVisual resultado) {
        historial.getItems().clear();
        historial.getColumns().clear();
        if (resultado == null) {
            return;
        }
        List<String> titulos = resultado.columnasHistorial();
        for (int i = 0; i < titulos.size(); i++) {
            final int indice = i;
            double ancho = switch (titulos.get(i)) {
                case "Acción", "Evento" -> 0.38;
                case "Cola FIFO", "Tiempo" -> 0.23;
                default -> 0.13;
            };
            columna(historial, titulos.get(i), 85, ancho, fila -> fila.get(indice));
        }
        historial.setItems(FXCollections.observableArrayList(resultado.historial()));
    }

    private static String numero(double costo) {
        String texto = Double.toString(costo);
        return texto.endsWith(".0") ? texto.substring(0, texto.length() - 2) : texto;
    }

    private <T> void columna(TableView<T> tabla, String titulo, double minimo, double proporcion,
                             Function<T, String> valor) {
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
                getStyleClass().removeAll("id-fila", "costo", "cero");
                if (!vacia && primera) {
                    getStyleClass().add("id-fila");
                } else if (!vacia && tabla == matriz) {
                    getStyleClass().add("0".equals(texto) ? "cero" : "costo");
                }
            }
        });
        tabla.getColumns().add(columna);
    }
}
