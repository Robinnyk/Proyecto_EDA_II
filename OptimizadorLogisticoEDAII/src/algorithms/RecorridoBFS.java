package algorithms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RecorridoBFS {

    public record PasoBFS(
            int paso,
            String sale,
            String accion,
            String colaFifo,
            int nivelActual
    ) {}

    public record ResultadoBFS(
            String origen,
            List<PasoBFS> historial,
            Map<String, Integer> distanciasSaltos,
            Map<String, String> padres
    ) {
        public boolean esAlcanzable(String destino) {
            return destino != null && distanciasSaltos.containsKey(destino);
        }

        public List<String> nodosNoAlcanzables(List<String> todosLosNodos) {
            List<String> noAlcanzables = new ArrayList<>();
            for (String id : todosLosNodos) {
                if (!distanciasSaltos.containsKey(id)) {
                    noAlcanzables.add(id);
                }
            }
            return noAlcanzables;
        }

        public List<String> reconstruirRuta(String destino) {
            if (!esAlcanzable(destino)) {
                return List.of();
            }
            LinkedList<String> ruta = new LinkedList<>();
            String actual = destino;
            while (actual != null) {
                ruta.addFirst(actual);
                actual = padres.get(actual);
            }
            return ruta;
        }
    }

    public ResultadoBFS ejecutar(RedAdyacencia red, String origen) {
        List<PasoBFS> historial = new ArrayList<>();
        Map<String, Integer> distancias = new LinkedHashMap<>();
        Map<String, String> padres = new LinkedHashMap<>();

        List<String> todos = red.obtenerNodos();
        if (origen == null || !todos.contains(origen)) {
            return new ResultadoBFS(origen, historial, distancias, padres);
        }

        ColaPropia<String> cola = new ColaPropia<>();
        Set<String> visitados = new LinkedHashSet<>();

        visitados.add(origen);
        distancias.put(origen, 0);
        padres.put(origen, null);
        cola.encolar(origen);

        int paso = 1;
        historial.add(new PasoBFS(paso++, "—", "Descubrimos " + origen, cola.comoTexto(), 0));

        while (!cola.estaVacia()) {
            String actual = cola.desencolar();
            int nivelActual = distancias.get(actual);
            List<String> descubiertos = new ArrayList<>();

            List<String> vecinos = new ArrayList<>(red.obtenerVecinosActivos(actual));
            Collections.sort(vecinos);

            for (String vecino : vecinos) {
                if (!visitados.contains(vecino)) {
                    visitados.add(vecino);
                    distancias.put(vecino, nivelActual + 1);
                    padres.put(vecino, actual);
                    cola.encolar(vecino);
                    descubiertos.add(vecino);
                }
            }

            String accion;
            if (!descubiertos.isEmpty()) {
                List<String> etiquetas = new ArrayList<>();
                for (String v : descubiertos) {
                    etiquetas.add("d(" + v + ")=" + distancias.get(v));
                }
                accion = "D: " + String.join(" | ", descubiertos) + " -> " + String.join(", ", etiquetas);
            } else {
                accion = "D: Null (d=" + nivelActual + ")";
            }

            historial.add(new PasoBFS(paso++, actual, accion, cola.comoTexto(), nivelActual));
        }

        return new ResultadoBFS(origen, historial, distancias, padres);
    }
}