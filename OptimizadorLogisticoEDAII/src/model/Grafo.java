package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Grafo {
    private final Map<String, Nodo> nodos;
    private final Map<String, List<Arista>> listaAdyacencia;

    private final List<String> ordenIds;
    private final Map<String, Integer> indicePorId;
    private double[][] matrizAdyacencia;

    public Grafo() {
        this.nodos = new LinkedHashMap<>();
        this.listaAdyacencia = new LinkedHashMap<>();
        this.ordenIds = new ArrayList<>();
        this.indicePorId = new LinkedHashMap<>();
        this.matrizAdyacencia = new double[0][0];
    }

    public void agregarNodo(Nodo nodo) {
        if (nodo == null || nodo.getId().isEmpty()) {
            return;
        }
        if (!nodos.containsKey(nodo.getId())) {
            nodos.put(nodo.getId(), nodo);
            listaAdyacencia.put(nodo.getId(), new ArrayList<>());
            indicePorId.put(nodo.getId(), ordenIds.size());
            ordenIds.add(nodo.getId());
        }
    }

    public boolean agregarArista(Arista arista) {
        if (arista == null) {
            return false;
        }
        if (!nodos.containsKey(arista.getOrigen()) || !nodos.containsKey(arista.getDestino())) {
            System.err.println("Arista ignorada por nodo inexistente: " + arista);
            return false;
        }
        listaAdyacencia.get(arista.getOrigen()).add(arista);
        return true;
    }

    public void reconstruirMatriz() {
        int n = ordenIds.size();
        matrizAdyacencia = new double[n][n];

        for (int i = 0; i < n; i++) {
            String origenId = ordenIds.get(i);
            for (Arista arista : listaAdyacencia.get(origenId)) {
                if (!arista.isActiva()) {
                    continue;
                }
                int j = indicePorId.get(arista.getDestino());
                double peso = arista.getCostoDistancia();

                if (matrizAdyacencia[i][j] == 0.0 || peso < matrizAdyacencia[i][j]) {
                    matrizAdyacencia[i][j] = peso;
                }
            }
        }
    }

    public Map<String, Nodo> getNodos() {
        return Collections.unmodifiableMap(nodos);
    }

    public Nodo getNodo(String id) {
        return nodos.get(id);
    }

    public List<Arista> getVecinos(String idNodo) {
        return listaAdyacencia.getOrDefault(idNodo, Collections.emptyList());
    }

    public List<Arista> getTodasLasAristas() {
        List<Arista> todas = new ArrayList<>();
        for (List<Arista> lista : listaAdyacencia.values()) {
            todas.addAll(lista);
        }
        return todas;
    }

    public List<String> getOrdenIds() {
        return Collections.unmodifiableList(ordenIds);
    }

    /** Posición de un nodo en el orden del grafo, o -1 si el ID no existe. */
    public int getIndice(String id) {
        return indicePorId.getOrDefault(id, -1);
    }

    public double[][] getMatrizAdyacencia() {
        return matrizAdyacencia;
    }

    public void imprimirListaAdyacencia() {
        System.out.println("=== LISTA DE ADYACENCIA ===");
        for (String id : ordenIds) {
            StringBuilder sb = new StringBuilder(id + " -> ");
            for (Arista a : listaAdyacencia.get(id)) {
                sb.append("[").append(a.getDestino())
                  .append(" (costo=").append(a.getCostoDistancia())
                  .append(", activa=").append(a.isActiva()).append(")] -> ");
            }
            sb.append("NULL");
            System.out.println(sb);
        }
    }

    public void imprimirMatrizAdyacencia() {
        System.out.println("\n=== MATRIZ DE ADYACENCIA (COSTOS, 0 = SIN ARISTA ACTIVA) ===");
        System.out.print("       ");
        for (String id : ordenIds) {
            System.out.printf("%7s", id);
        }
        System.out.println();

        for (int i = 0; i < ordenIds.size(); i++) {
            System.out.printf("%7s", ordenIds.get(i));
            for (int j = 0; j < ordenIds.size(); j++) {
                System.out.printf("%7.1f", matrizAdyacencia[i][j]);
            }
            System.out.println();
        }
    }

    public List<Arista> getVecinosActivos(String idNodo) {
    List<Arista> activos = new ArrayList<>();
        for (Arista arista : getVecinos(idNodo)) {
            if (arista.isActiva()) {
                activos.add(arista);
            }
        }
        return activos;
    }
}
