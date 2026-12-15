package algorithms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Arista;
import model.Grafo;

public class Kruskal {

    public ResultadoMST ejecutar(Grafo grafo) {
        List<String> ordenIds = grafo.getOrdenIds();
        int n = ordenIds.size();
        List<PasoAlgoritmo> pasos = new ArrayList<>();
        List<Arista> seleccionadas = new ArrayList<>();
        double costoTotal = 0.0;
        int pasoNum = 1;

        if (n == 0) {
            pasos.add(new PasoAlgoritmo(pasoNum, "SIN_NODOS", null, 0.0, "El grafo no contiene nodos."));
            return new ResultadoMST("Kruskal", seleccionadas, 0.0, true, 0,
                    "Grafo vacío.", pasos);
        }

        Map<String, Integer> indicePorId = new LinkedHashMap<>();
        for (int i = 0; i < n; i++) {
            indicePorId.put(ordenIds.get(i), i);
        }

        List<Arista> candidatas = new ArrayList<>();
        for (Arista arista : grafo.getTodasLasAristas()) {
            if (!arista.isActiva()) {
                continue;
            }
            if (!indicePorId.containsKey(arista.getOrigen()) || !indicePorId.containsKey(arista.getDestino())) {
                continue;
            }
            if (arista.getOrigen().equals(arista.getDestino())) {
                pasos.add(new PasoAlgoritmo(pasoNum++, "OMITIDA_LAZO", arista, costoTotal,
                        "Auto-lazo ignorado para MST no dirigido."));
                continue;
            }
            candidatas.add(arista);
        }

        candidatas.sort(Comparator.comparingDouble(Arista::getCostoDistancia));

        UnionFind uf = new UnionFind(n);
        for (Arista arista : candidatas) {
            int u = indicePorId.get(arista.getOrigen());
            int v = indicePorId.get(arista.getDestino());

            if (uf.union(u, v)) {
                seleccionadas.add(arista);
                costoTotal += arista.getCostoDistancia();
                pasos.add(new PasoAlgoritmo(pasoNum++, "SELECCIONADA", arista, costoTotal,
                        "Une componentes distintas (" + arista.getOrigen() + " y " + arista.getDestino() + ")."));
            } else {
                pasos.add(new PasoAlgoritmo(pasoNum++, "RECHAZADA_CICLO", arista, costoTotal,
                        "Formaría ciclo entre " + arista.getOrigen() + " y " + arista.getDestino() + "."));
            }
        }

        int componentes = uf.getComponentes();
        boolean conexo = (componentes <= 1);
        String mensaje = conexo
                ? "Grafo conexo: árbol de expansión mínima (MST) completo."
                : "AVISO: El grafo es desconexo (" + componentes
                        + " componentes). Se construyó un bosque de expansión mínima.";

        pasos.add(new PasoAlgoritmo(pasoNum, "FIN", null, costoTotal, mensaje));

        return new ResultadoMST("Kruskal", seleccionadas, costoTotal, conexo, componentes, mensaje, pasos);
    }
}