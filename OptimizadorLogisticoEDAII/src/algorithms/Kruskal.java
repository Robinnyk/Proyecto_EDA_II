package algorithms;

import model.Arista;
import model.Grafo;

/** Kruskal procesa las conexiones activas de menor a mayor costo. */
public class Kruskal {

    public ResultadoMST ejecutar(Grafo grafo) {
        RegistroMST registro = new RegistroMST();
        UnionFind grupos = new UnionFind(grafo.getOrdenIds().size());
        var todas = grafo.getTodasLasAristas();
        Arista[] candidatas = new Arista[todas.size()];
        int cantidad = 0;
        for (Arista arista : todas) {
            if (registro.esCandidata(arista)) {
                candidatas[cantidad++] = arista;
            }
        }

        ordenar(candidatas, new Arista[cantidad], 0, cantidad);
        for (int i = 0; i < cantidad; i++) {
            Arista arista = candidatas[i];
            int u = grafo.getIndice(arista.getOrigen());
            int v = grafo.getIndice(arista.getDestino());
            // Una conexión entre dos nodos del mismo grupo cerraría un ciclo.
            if (grupos.union(u, v)) {
                registro.elegir(arista, grupos.getComponentes() == 1
                        ? "Todos los nodos quedan conectados."
                        : "Une dos grupos. Quedan " + grupos.getComponentes() + " componentes.");
            } else {
                registro.paso("RECHAZADA_CICLO", arista, "Los nodos ya están conectados.");
            }
        }
        return registro.terminar("Kruskal", grupos.getComponentes());
    }

    /** Ordenamiento por mezcla. El intervalo incluye el inicio y excluye el fin. */
    private static void ordenar(Arista[] aristas, Arista[] auxiliar, int inicio, int fin) {
        if (fin - inicio < 2) return;
        int medio = inicio + (fin - inicio) / 2;
        ordenar(aristas, auxiliar, inicio, medio);
        ordenar(aristas, auxiliar, medio, fin);

        // En un empate se conserva el orden de las aristas del grafo.
        int izquierda = inicio;
        int derecha = medio;
        for (int i = inicio; i < fin; i++) {
            if (derecha == fin || (izquierda < medio
                    && aristas[izquierda].getCostoDistancia() <= aristas[derecha].getCostoDistancia())) {
                auxiliar[i] = aristas[izquierda++];
            } else {
                auxiliar[i] = aristas[derecha++];
            }
        }
        for (int i = inicio; i < fin; i++) {
            aristas[i] = auxiliar[i];
        }
    }
}
