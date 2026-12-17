package persona4.modelo;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Datos que la tarea de ejecución entrega a la interfaz.
 * En BFS, una ruta inexistente tiene una lista vacía y saltos nulos. En DFS,
 * destino y saltos no se aplican. Las colecciones sin uso quedan vacías.
 * Los recorridos identifican el nodo de cada paso en nodosHistorial.
 * Solo Kruskal y Prim entregan un bosque, con su propia conectividad no dirigida.
 */
public record ResultadoVisual(
        Algoritmo algoritmo, String origen, String destino,
        List<String> ruta, Integer saltos, List<String> visitas,
        Map<String, String> padres,
        Map<String, Integer> descubrimiento, Map<String, Integer> finalizacion,
        boolean conexoDesdeOrigen, boolean tieneCiclos,
        List<String> aislados, List<List<String>> componentes,
        List<String> columnasHistorial, List<List<String>> historial,
        Metricas metricas, List<String> nodosHistorial, BosqueVisual bosque) {

    public ResultadoVisual {
        ruta = List.copyOf(ruta);
        visitas = List.copyOf(visitas);
        // Una raíz tiene padre null, valor que Map.copyOf no admite.
        padres = Collections.unmodifiableMap(new LinkedHashMap<>(padres));
        descubrimiento = Collections.unmodifiableMap(new LinkedHashMap<>(descubrimiento));
        finalizacion = Collections.unmodifiableMap(new LinkedHashMap<>(finalizacion));
        aislados = List.copyOf(aislados);
        componentes = componentes.stream().map(List::copyOf).toList();
        columnasHistorial = List.copyOf(columnasHistorial);
        historial = historial.stream().map(List::copyOf).toList();
        nodosHistorial = List.copyOf(nodosHistorial);
    }
}
