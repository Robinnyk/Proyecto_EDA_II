package persona4.adaptador;

import algorithms.AdaptadorGrafo;
import algorithms.RecorridoBFS;
import algorithms.RecorridoDFS;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import model.Arista;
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
        // La cola que deja un paso es la que recibe el siguiente, antes de desencolar.
        String colaAntes = "[]";
        for (RecorridoBFS.PasoBFS paso : resultado.historial()) {
            String colaDespues = "[ ]".equals(paso.colaFifo()) ? "[]" : paso.colaFifo();
            filas.add(List.of(Integer.toString(paso.paso()), colaAntes, paso.sale(), paso.accion(),
                    Integer.toString(paso.nivelActual()), colaDespues));
            colaAntes = colaDespues;
        }
        List<String> ruta = resultado.reconstruirRuta(destino);
        return new ResultadoVisual(Algoritmo.BFS, resultado.origen(), destino,
                ruta, resultado.distanciasSaltos().get(destino),
                List.copyOf(resultado.distanciasSaltos().keySet()), resultado.padres(), Map.of(), Map.of(),
                false, false, List.of(), List.of(),
                List.of("Paso", "Cola antes", "Sale", "Acción", "Nivel", "Cola después (frente a la izquierda)"), filas,
                medicion.metricas().conPesoTotal(sumarPesos(grafo, ruta, resultado.padres())),
                resultado.historial().stream().map(p -> p.paso() == 1 ? resultado.origen() : p.sale()).toList(), null);
    }

    private ResultadoVisual ejecutarDfs(Grafo grafo, String origen) {
        AdaptadorGrafo red = new AdaptadorGrafo(grafo);
        // El DFS mantiene un reloj interno. Cada petición usa su propia instancia.
        RecorridoDFS dfs = new RecorridoDFS();
        var medicion = medidor.medir(grafo, () -> dfs.ejecutar(red, origen));
        RecorridoDFS.ResultadoDFS resultado = medicion.resultado();

        List<List<String>> filas = new ArrayList<>();
        List<String> pila = new ArrayList<>();
        int tiempoAnterior = 0;
        String estadoPila = "[]";
        for (RecorridoDFS.PasoDFS paso : resultado.historial()) {
            // El reloj avanza al descubrir o finalizar. Un ciclo, incluso un lazo,
            // conserva el tiempo y la pila del paso anterior.
            if (paso.tiempo() != tiempoAnterior) {
                if (paso.tiempo() == resultado.tiempoDescubrimiento().get(paso.nodo())) {
                    pila.add(paso.nodo());
                } else if (paso.tiempo() == resultado.tiempoFinalizacion().get(paso.nodo())) {
                    pila.remove(pila.size() - 1);
                }
                estadoPila = pila.toString();
                tiempoAnterior = paso.tiempo();
            }
            filas.add(List.of(Integer.toString(paso.paso()), paso.nodo(), paso.evento(),
                    Integer.toString(paso.tiempo()), Objects.toString(paso.padre(), "—"), estadoPila));
        }
        // Los tiempos de descubrimiento ya identifican el orden de visita del bosque DFS.
        List<String> visitas = resultado.tiempoDescubrimiento().entrySet().stream()
                .sorted(Map.Entry.comparingByValue()).map(Map.Entry::getKey).toList();
        return new ResultadoVisual(Algoritmo.DFS, origen, null, List.of(), null,
                visitas, resultado.padres(), resultado.tiempoDescubrimiento(),
                resultado.tiempoFinalizacion(), resultado.conexoDesdeOrigen(), resultado.tieneCiclos(),
                resultado.nodosAislados(), resultado.componentes(),
                List.of("Paso", "Nodo", "Evento", "Tiempo", "Padre", "Pila (tope a la derecha)"), filas,
                medicion.metricas().conPesoTotal(sumarPesos(grafo, visitas, resultado.padres())),
                resultado.historial().stream().map(RecorridoDFS.PasoDFS::nodo).toList(), null);
    }

    /** Cada nodo aporta solo la arista que lo descubrió en la ruta BFS o el bosque DFS. */
    private static BigDecimal sumarPesos(Grafo grafo, List<String> nodos, Map<String, String> padres) {
        if (nodos.isEmpty()) return null;
        Set<String> incluidos = new HashSet<>(nodos);
        Map<String, Double> pesos = new HashMap<>();
        for (String padre : incluidos) {
            for (Arista arista : grafo.getVecinos(padre)) {
                String hijo = arista.getDestino();
                if (!arista.isActiva() || !incluidos.contains(hijo) || !padre.equals(padres.get(hijo))) continue;
                double peso = arista.getCostoDistancia();
                // El recorrido devuelve identificadores y no distingue entre aristas paralelas.
                Double anterior = pesos.putIfAbsent(hijo, peso);
                if (!Double.isFinite(peso) || (anterior != null && anterior != peso)) return null;
            }
        }
        BigDecimal suma = BigDecimal.ZERO;
        for (String hijo : incluidos) {
            if (padres.get(hijo) == null) continue;
            Double peso = pesos.get(hijo);
            if (peso == null) return null;
            suma = suma.add(BigDecimal.valueOf(peso));
        }
        return suma;
    }
}
