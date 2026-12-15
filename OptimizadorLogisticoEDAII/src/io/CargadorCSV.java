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

                String id = partes[0].trim();
                String nombre = partes[1].trim();
                String tipo = partes[2].trim();

                if (id.isEmpty()) {
                    System.err.println("Nodo sin ID ignorado: " + linea);
                    continue;
                }

                Nodo nodo = new Nodo(id, nombre, tipo);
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
                String costoTexto = partes[2].trim();
                String capacidadTexto = partes[3].trim();
                String activaTexto = partes[4].trim();

                if (origen.isEmpty() || destino.isEmpty()) {
                    System.err.println("Arista con origen o destino vacío ignorada: " + linea);
                    continue;
                }

                double costo;
                double capacidad;
                try {
                    costo = Double.parseDouble(costoTexto);
                    capacidad = Double.parseDouble(capacidadTexto);
                } catch (NumberFormatException e) {
                    System.err.println("Arista con costo o capacidad no numéricos ignorada: " + linea);
                    continue;
                }

                if (!Double.isFinite(costo) || !Double.isFinite(capacidad) || costo < 0 || capacidad <= 0) {
                    System.err.println("Arista con valores fuera de rango ignorada: " + linea);
                    continue;
                }

                boolean activa = Boolean.parseBoolean(activaTexto);

                Arista arista = new Arista(origen, destino, costo, capacidad, activa);
                grafo.agregarArista(arista);
            }
        }
    }
}