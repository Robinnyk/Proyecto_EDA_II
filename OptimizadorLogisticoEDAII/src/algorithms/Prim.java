package algorithms;

import model.Arista;
import model.Grafo;

/** Prim mantiene la conexión más barata que llega a cada nodo pendiente. */
public class Prim {
    // Cada posición del arreglo de vecinos encabeza su propia lista enlazada.
    private record Enlace(int vecino, Arista arista, Enlace siguiente) {}

    public ResultadoMST ejecutar(Grafo grafo) {
        var ids = grafo.getOrdenIds();
        return ejecutarDesde(grafo, ids.isEmpty() ? null : ids.get(0));
    }

    public ResultadoMST ejecutarDesde(Grafo grafo, String nodoInicio) {
        RegistroMST registro = new RegistroMST();
        var ids = grafo.getOrdenIds();
        int n = ids.size();
        if (n == 0) return registro.terminar("Prim", 0);
        int actual = grafo.getIndice(nodoInicio);
        if (actual < 0) throw new IllegalArgumentException("El nodo inicial no existe en el grafo.");

        Enlace[] vecinos = construirVecinos(grafo, registro);
        boolean[] visitado = new boolean[n];
        Arista[] mejor = new Arista[n];
        int componentes = 0;

        while (actual != -1) {
            if (mejor[actual] == null) {
                componentes++;
                registro.paso("INICIO_COMPONENTE", null,
                        "Comienza el grupo " + componentes + " en " + ids.get(actual) + ".");
            } else {
                registro.elegir(mejor[actual], "Se incorpora el nodo " + ids.get(actual) + ".");
            }
            visitado[actual] = true;

            // Solo los vecinos del nodo nuevo pueden mejorar su conexión.
            for (Enlace enlace = vecinos[actual]; enlace != null; enlace = enlace.siguiente) {
                int v = enlace.vecino;
                if (visitado[v]) continue;
                Arista candidata = enlace.arista;
                if (mejor[v] == null || candidata.getCostoDistancia() < mejor[v].getCostoDistancia()) {
                    String detalle = mejor[v] == null
                            ? "Primera conexión disponible para " + ids.get(v) + "."
                            : "Mejora la conexión a " + ids.get(v) + " de "
                                    + mejor[v].getCostoDistancia() + " a " + candidata.getCostoDistancia() + ".";
                    mejor[v] = candidata;
                    registro.paso("CANDIDATA", candidata, detalle);
                }
            }
            actual = siguienteNodo(visitado, mejor);
        }
        return registro.terminar("Prim", componentes);
    }

    private static Enlace[] construirVecinos(Grafo grafo, RegistroMST registro) {
        Enlace[] vecinos = new Enlace[grafo.getOrdenIds().size()];
        for (Arista arista : grafo.getTodasLasAristas()) {
            if (!registro.esCandidata(arista)) continue;
            int u = grafo.getIndice(arista.getOrigen());
            int v = grafo.getIndice(arista.getDestino());
            // Ambos sentidos comparten la arista original. El grafo dirigido se conserva intacto.
            vecinos[u] = new Enlace(v, arista, vecinos[u]);
            vecinos[v] = new Enlace(u, arista, vecinos[v]);
        }
        return vecinos;
    }

    private static int siguienteNodo(boolean[] visitado, Arista[] mejor) {
        int primeroPendiente = -1;
        int minimo = -1;
        for (int i = 0; i < visitado.length; i++) {
            if (visitado[i]) continue;
            if (primeroPendiente == -1) primeroPendiente = i;
            if (mejor[i] == null) continue;
            if (minimo == -1 || mejor[i].getCostoDistancia() < mejor[minimo].getCostoDistancia()) {
                minimo = i;
            }
        }
        // Sin conexión al árbol actual se empieza otra componente, incluso si es un nodo aislado.
        return minimo == -1 ? primeroPendiente : minimo;
    }
}
