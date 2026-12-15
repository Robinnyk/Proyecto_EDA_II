package io;

import java.io.IOException;
import model.Grafo;

public class PruebaCasosBorde {
    public static void main(String[] args) {
        CargadorCSV cargador = new CargadorCSV();
        try {
            Grafo grafo = cargador.cargarGrafo(
                "OptimizadorLogisticoEDAII/data/nodos_borde.csv",
                "OptimizadorLogisticoEDAII/data/aristas_borde.csv"
            );
            System.out.println("Nodos cargados (casos borde): " + grafo.getNodos().size());
            grafo.imprimirListaAdyacencia();
        } catch (IOException e) {
            System.err.println("Error cargando archivos de prueba: " + e.getMessage());
        }
    }
}