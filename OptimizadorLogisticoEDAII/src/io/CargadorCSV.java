package io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import model.Arista;
import model.Grafo;
import model.Nodo;

public class CargadorCSV {

    public Grafo cargarGrafo(String rutaNodosCsv, String rutaAristasCsv) throws IOException {
        Grafo grafo = new Grafo();
        cargarNodos(rutaNodosCsv, grafo);
        cargarAristas(rutaAristasCsv, grafo);
        grafo.reconstruirMatriz();
        return grafo;
    }

    private void cargarNodos(String rutaCsv, Grafo grafo) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(rutaCsv))) {
            String linea;
            boolean primeraLinea = true;

            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty()) {
                    continue;
                }
                if (primeraLinea) {
                    primeraLinea = false;
                    if (linea.toLowerCase().startsWith("id_nodo")) {
                        continue;
                    }
                }

                String[] partes = linea.split(",");
                if (partes.length < 3) {
                    System.err.println("Línea de nodo inválida ignorada: " + linea);
                    continue;
                }

                Nodo nodo = new Nodo(partes[0], partes[1], partes[2]);
                grafo.agregarNodo(nodo);
            }
        }
    }

    private void cargarAristas(String rutaCsv, Grafo grafo) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(rutaCsv))) {
            String linea;
            boolean primeraLinea = true;

            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty()) {
                    continue;
                }
                if (primeraLinea) {
                    primeraLinea = false;
                    if (linea.toLowerCase().startsWith("origen")) {
                        continue;
                    }
                }

                String[] partes = linea.split(",");
                if (partes.length < 5) {
                    System.err.println("Línea de arista inválida ignorada: " + linea);
                    continue;
                }

                String origen = partes[0].trim();
                String destino = partes[1].trim();
                double costo = Double.parseDouble(partes[2].trim());
                double capacidad = Double.parseDouble(partes[3].trim());
                boolean activa = Boolean.parseBoolean(partes[4].trim());

                Arista arista = new Arista(origen, destino, costo, capacidad, activa);
                grafo.agregarArista(arista);
            }
        }
    }
}