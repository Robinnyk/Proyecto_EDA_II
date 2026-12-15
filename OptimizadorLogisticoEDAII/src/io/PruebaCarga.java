package io;

import java.io.IOException;
import model.Grafo;

public class PruebaCarga {
    public static void main(String[] args) {
        CargadorCSV cargador = new CargadorCSV();
        try {
            Grafo grafo = cargador.cargarGrafo( "OptimizadorLogisticoEDAII/data/nodos.csv", "OptimizadorLogisticoEDAII/data/aristas.csv");
            System.out.println("Nodos cargados: " + grafo.getNodos().size());
            grafo.imprimirListaAdyacencia();
            grafo.imprimirMatrizAdyacencia();
        } catch (IOException e) {
            System.err.println("Error al leer los archivos CSV: " + e.getMessage());
        }
    }
}