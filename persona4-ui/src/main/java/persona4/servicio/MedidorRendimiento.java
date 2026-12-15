package persona4.servicio;

import java.util.function.Supplier;
import model.Grafo;
import persona4.modelo.Metricas;

/** Mide una única invocación y conserva su resultado original para el adaptador. */
public final class MedidorRendimiento {
    public record Medicion<T>(T resultado, Metricas metricas) {
    }

    public <T> Medicion<T> medir(Grafo grafo, Supplier<T> algoritmo) {
        Runtime entorno = Runtime.getRuntime();
        long memoriaInicial = entorno.totalMemory() - entorno.freeMemory();
        long inicio = System.nanoTime();
        T resultado = algoritmo.get();
        long duracion = System.nanoTime() - inicio;
        long memoriaFinal = entorno.totalMemory() - entorno.freeMemory();

        // El conteo incluye las aristas inactivas y queda fuera del intervalo medido.
        int aristas = 0;
        for (String id : grafo.getOrdenIds()) {
            aristas += grafo.getVecinos(id).size();
        }
        Metricas metricas = new Metricas(duracion / 1_000_000.0, memoriaFinal - memoriaInicial,
                grafo.getNodos().size(), aristas);
        return new Medicion<>(resultado, metricas);
    }
}
