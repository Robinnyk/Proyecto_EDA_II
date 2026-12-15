package persona4.adaptador;

import algorithms.AdaptadorGrafo;
import algorithms.RecorridoBFS;
import algorithms.RecorridoDFS;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import model.Grafo;
import persona4.modelo.Algoritmo;
import persona4.modelo.ResultadoVisual;
import persona4.servicio.MedidorRendimiento;

/** Traduce los resultados de la Persona 2 después de medir cada recorrido. */
public final class AdaptadorRecorridos implements AdaptadorResultados {
    private final MedidorRendimiento medidor = new MedidorRendimiento();

    @Override
    public ResultadoVisual ejecutar(Algoritmo algoritmo, Grafo grafo, String origen, String destino) {
        return switch (algoritmo) {
            case BFS -> ejecutarBfs(grafo, origen, destino);
            case DFS -> ejecutarDfs(grafo, origen);
            default -> throw new IllegalArgumentException("Recorrido no admitido: " + algoritmo);
        };
    }

    private ResultadoVisual ejecutarBfs(Grafo grafo, String origen, String destino) {
        AdaptadorGrafo red = new AdaptadorGrafo(grafo);
        RecorridoBFS bfs = new RecorridoBFS();
        var medicion = medidor.medir(grafo, () -> bfs.ejecutar(red, origen));
        RecorridoBFS.ResultadoBFS resultado = medicion.resultado();

        List<List<String>> filas = new ArrayList<>();
        for (RecorridoBFS.PasoBFS paso : resultado.historial()) {
            filas.add(List.of(Integer.toString(paso.paso()), paso.sale(), paso.accion(),
                    paso.colaFifo(), Integer.toString(paso.nivelActual())));
        }
        return new ResultadoVisual(Algoritmo.BFS, resultado.origen(), destino,
                resultado.reconstruirRuta(destino), resultado.distanciasSaltos().get(destino),
                List.of(), resultado.padres(), Map.of(), Map.of(),
                false, false, List.of(), List.of(),
                List.of("Paso", "Sale", "Acción", "Cola FIFO", "Nivel"), filas, medicion.metricas());
    }

    private ResultadoVisual ejecutarDfs(Grafo grafo, String origen) {
        AdaptadorGrafo red = new AdaptadorGrafo(grafo);
        // El DFS mantiene un reloj interno. Cada petición usa su propia instancia.
        RecorridoDFS dfs = new RecorridoDFS();
        var medicion = medidor.medir(grafo, () -> dfs.ejecutar(red, origen));
        RecorridoDFS.ResultadoDFS resultado = medicion.resultado();

        List<List<String>> filas = new ArrayList<>();
        for (RecorridoDFS.PasoDFS paso : resultado.historial()) {
            filas.add(List.of(Integer.toString(paso.paso()), paso.nodo(), paso.evento(),
                    Integer.toString(paso.tiempo()), Objects.toString(paso.padre(), "—")));
        }
        // Los tiempos de descubrimiento ya identifican el orden de visita del bosque DFS.
        List<String> visitas = resultado.tiempoDescubrimiento().entrySet().stream()
                .sorted(Map.Entry.comparingByValue()).map(Map.Entry::getKey).toList();
        return new ResultadoVisual(Algoritmo.DFS, origen, null, List.of(), null,
                visitas, resultado.padres(), resultado.tiempoDescubrimiento(),
                resultado.tiempoFinalizacion(), resultado.conexoDesdeOrigen(), resultado.tieneCiclos(),
                resultado.nodosAislados(), resultado.componentes(),
                List.of("Paso", "Nodo", "Evento", "Tiempo", "Padre"), filas, medicion.metricas());
    }
}
