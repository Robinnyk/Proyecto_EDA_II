package persona4.servicio;

import java.util.EnumMap;
import java.util.Map;
import model.Grafo;
import persona4.adaptador.AdaptadorResultados;
import persona4.modelo.Algoritmo;
import persona4.modelo.ResultadoVisual;

/** Registra únicamente las integraciones incluidas en la compilación actual. */
public final class ServicioAlgoritmos {
    private final Map<Algoritmo, AdaptadorResultados> adaptadores = new EnumMap<>(Algoritmo.class);
    private final ValidadorEntradas validador = new ValidadorEntradas();

    public ServicioAlgoritmos() {
        // La interfaz base también se puede compilar sin las fuentes de la Persona 2.
        try {
            AdaptadorResultados recorridos = Class.forName("persona4.adaptador.AdaptadorRecorridos")
                    .asSubclass(AdaptadorResultados.class).getConstructor().newInstance();
            adaptadores.put(Algoritmo.BFS, recorridos);
            adaptadores.put(Algoritmo.DFS, recorridos);
        } catch (ClassNotFoundException ausente) {
            // Sin el adaptador opcional, ambos recorridos permanecen deshabilitados.
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("No se pudo iniciar el adaptador de recorridos.", error);
        }
    }

    public boolean disponible(Algoritmo algoritmo) {
        return adaptadores.containsKey(algoritmo);
    }

    public ResultadoVisual ejecutar(Algoritmo algoritmo, Grafo grafo, String origen, String destino) {
        AdaptadorResultados adaptador = adaptadores.get(algoritmo);
        validador.validarEjecucion(grafo, algoritmo, adaptador != null, origen, destino);
        return adaptador.ejecutar(algoritmo, grafo, origen, destino);
    }
}
