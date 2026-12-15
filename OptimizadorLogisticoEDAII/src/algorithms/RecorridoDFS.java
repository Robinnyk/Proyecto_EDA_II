package algorithms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RecorridoDFS {

    public record PasoDFS(
            int paso,
            String nodo,
            String evento,
            int tiempo,
            String padre
    ) {}

    public record ResultadoDFS(
            boolean conexoDesdeOrigen,
            boolean tieneCiclos,
            List<String> nodosAislados,
            List<List<String>> componentes,
            Map<String, Integer> tiempoDescubrimiento,
            Map<String, Integer> tiempoFinalizacion,
            Map<String, String> padres,
            List<PasoDFS> historial
    ) {}

    private int reloj;
    private int numPaso;
    private boolean hayCiclo;

    public ResultadoDFS ejecutar(RedAdyacencia red, String origen) {
        reloj = 0;
        numPaso = 1;
        hayCiclo = false;

        List<String> nodos = new ArrayList<>(red.obtenerNodos());
        Map<String, Integer> estado = new HashMap<>(); // 0: no visitado, 1: en pila, 2: finalizado
        Map<String, Integer> descubrimiento = new LinkedHashMap<>();
        Map<String, Integer> finalizacion = new LinkedHashMap<>();
        Map<String, String> padres = new LinkedHashMap<>();
        List<PasoDFS> historial = new ArrayList<>();
        List<List<String>> componentes = new ArrayList<>();

        for (String n : nodos) {
            estado.put(n, 0);
            padres.put(n, null);
        }

        List<String> ordenInicio = new ArrayList<>();
        if (origen != null && nodos.contains(origen)) {
            ordenInicio.add(origen);
        }
        for (String n : nodos) {
            if (!n.equals(origen)) {
                ordenInicio.add(n);
            }
        }

        boolean conexoDesdeOrigen = false;
        for (String inicio : ordenInicio) {
            if (estado.get(inicio) == 0) {
                List<String> componente = new ArrayList<>();
                dfsRecursivo(red, inicio, estado, descubrimiento, finalizacion, padres, historial, componente);
                componentes.add(componente);
                if (inicio.equals(origen)) {
                    conexoDesdeOrigen = (componente.size() == nodos.size());
                }
            }
        }

        List<String> aislados = detectarAislados(red, nodos);
        return new ResultadoDFS(
                conexoDesdeOrigen,
                hayCiclo,
                aislados,
                componentes,
                descubrimiento,
                finalizacion,
                padres,
                historial
        );
    }

    private void dfsRecursivo(
            RedAdyacencia red,
            String u,
            Map<String, Integer> estado,
            Map<String, Integer> descubrimiento,
            Map<String, Integer> finalizacion,
            Map<String, String> padres,
            List<PasoDFS> historial,
            List<String> componente
    ) {
        estado.put(u, 1);
        descubrimiento.put(u, ++reloj);
        componente.add(u);
        historial.add(new PasoDFS(numPaso++, u, "Descubre (d=" + reloj + ")", reloj, padres.get(u)));

        List<String> vecinos = new ArrayList<>(red.obtenerVecinosActivos(u));
        Collections.sort(vecinos);

        for (String v : vecinos) {
            int estV = estado.getOrDefault(v, 0);
            if (estV == 0) {
                padres.put(v, u);
                dfsRecursivo(red, v, estado, descubrimiento, finalizacion, padres, historial, componente);
            } else if (estV == 1) {
                hayCiclo = true;
                historial.add(new PasoDFS(numPaso++, v, "Ciclo detectado desde " + u, reloj, u));
            }
        }

        estado.put(u, 2);
        finalizacion.put(u, ++reloj);
        historial.add(new PasoDFS(numPaso++, u, "Finaliza (f=" + reloj + ")", reloj, padres.get(u)));
    }

    private List<String> detectarAislados(RedAdyacencia red, List<String> nodos) {
        Set<String> conAristaEntrante = new HashSet<>();
        for (String u : nodos) {
            conAristaEntrante.addAll(red.obtenerVecinosActivos(u));
        }
        List<String> aislados = new ArrayList<>();
        for (String u : nodos) {
            boolean sinSalida = red.obtenerVecinosActivos(u).isEmpty();
            boolean sinEntrada = !conAristaEntrante.contains(u);
            if (sinSalida && sinEntrada) {
                aislados.add(u);
            }
        }
        return aislados;
    }
}