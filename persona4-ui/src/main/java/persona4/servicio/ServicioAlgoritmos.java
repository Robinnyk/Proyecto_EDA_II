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
        registrar("AdaptadorRecorridos", Algoritmo.BFS, Algoritmo.DFS);
        registrar("AdaptadorExpansion", Algoritmo.KRUSKAL, Algoritmo.PRIM);
    }

    /** Los adaptadores opcionales solo se compilan en los perfiles que tienen sus fuentes. */
    private void registrar(String clase, Algoritmo... algoritmos) {
        try {
            AdaptadorResultados adaptador = Class.forName("persona4.adaptador." + clase)
                    .asSubclass(AdaptadorResultados.class).getConstructor().newInstance();
            for (Algoritmo algoritmo : algoritmos) adaptadores.put(algoritmo, adaptador);
        } catch (ClassNotFoundException ausente) {
            // Las opciones ausentes se muestran deshabilitadas en el visor base.
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("No se pudo iniciar " + clase + ".", error);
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
