package algorithms;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.Arista;
import model.Grafo;

public class Prim {

    private static class AristaNoDirigida {
        final String u;
        final String v;
        final Arista original;
        final double costo;

        AristaNoDirigida(String u, String v, Arista original) {
            this.u = u;
            this.v = v;
            this.original = original;
            this.costo = original.getCostoDistancia();
        }
    }

    public ResultadoMST ejecutar(Grafo grafo) {
        List<String> ordenIds = grafo.getOrdenIds();
        String inicio = ordenIds.isEmpty() ? null : ordenIds.get(0);
        return ejecutarDesde(grafo, inicio);
    }

    public ResultadoMST ejecutarDesde(Grafo grafo, String nodoInicio) {
        List<String> ordenIds = grafo.getOrdenIds();
        int n = ordenIds.size();
        List<PasoAlgoritmo> pasos = new ArrayList<>();
        List<Arista> seleccionadas = new ArrayList<>();
        double costoTotal = 0.0;
        int pasoNum = 1;

        if (n == 0) {
            pasos.add(new PasoAlgoritmo(pasoNum, "SIN_NODOS", null, 0.0, "El grafo no contiene nodos."));
            return new ResultadoMST("Prim", seleccionadas, 0.0, true, 0,
                    "Grafo vacío.", pasos);
        }

        Map<String, List<AristaNoDirigida>> adyacenciaNoDirigida = new LinkedHashMap<>();
        for (String id : ordenIds) {
            adyacenciaNoDirigida.put(id, new ArrayList<>());
        }

        for (Arista arista : grafo.getTodasLasAristas()) {
            if (!arista.isActiva()) {
                continue;
            }
            String orig = arista.getOrigen();
            String dest = arista.getDestino();
            if (!adyacenciaNoDirigida.containsKey(orig) || !adyacenciaNoDirigida.containsKey(dest)) {
                continue;
            }
            if (orig.equals(dest)) {
                pasos.add(new PasoAlgoritmo(pasoNum++, "OMITIDA_LAZO", arista, costoTotal,
                        "Auto-lazo ignorado para MST no dirigido."));
                continue;
            }
            adyacenciaNoDirigida.get(orig).add(new AristaNoDirigida(orig, dest, arista));
            adyacenciaNoDirigida.get(dest).add(new AristaNoDirigida(dest, orig, arista));
        }

        Set<String> visitados = new HashSet<>();
        int componentes = 0;

        String actualInicio = (nodoInicio != null && adyacenciaNoDirigida.containsKey(nodoInicio))
                ? nodoInicio
                : ordenIds.get(0);

        while (visitados.size() < n) {
            if (visitados.contains(actualInicio)) {
                actualInicio = null;
                for (String candidato : ordenIds) {
                    if (!visitados.contains(candidato)) {
                        actualInicio = candidato;
                        break;
                    }
                }
                if (actualInicio == null) {
                    break;
                }
            }

            componentes++;
            visitados.add(actualInicio);
            pasos.add(new PasoAlgoritmo(pasoNum++, "INICIO_COMPONENTE", null, costoTotal,
                    "Inicia componente #" + componentes + " desde el nodo " + actualInicio + "."));

            while (true) {
                AristaNoDirigida mejorArista = null;
                String siguienteNodo = null;

                for (String desde : visitados) {
                    for (AristaNoDirigida candidata : adyacenciaNoDirigida.get(desde)) {
                        if (!visitados.contains(candidata.v)) {
                            if (mejorArista == null || candidata.costo < mejorArista.costo) {
                                mejorArista = candidata;
                                siguienteNodo = candidata.v;
                            }
                        }
                    }
                }

                if (mejorArista == null) {
                    break;
                }

                visitados.add(siguienteNodo);
                seleccionadas.add(mejorArista.original);
                costoTotal += mejorArista.costo;
                pasos.add(new PasoAlgoritmo(pasoNum++, "SELECCIONADA", mejorArista.original, costoTotal,
                        "Conecta " + mejorArista.u + " con nuevo nodo " + siguienteNodo + "."));
            }
        }

        boolean conexo = (componentes <= 1);
        String mensaje = conexo
                ? "Grafo conexo: árbol de expansión mínima (MST) completo."
                : "AVISO: El grafo es desconexo (" + componentes
                        + " componentes). Se construyó un bosque de expansión mínima.";

        pasos.add(new PasoAlgoritmo(pasoNum, "FIN", null, costoTotal, mensaje));

        return new ResultadoMST("Prim", seleccionadas, costoTotal, conexo, componentes, mensaje, pasos);
    }
}