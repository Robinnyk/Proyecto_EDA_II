package algorithms;

import io.CargadorCSV;
import java.io.IOException;
import model.Grafo;

public class PruebaAlgoritmos {

    public static void main(String[] args) throws IOException {
        probarCaso("Red normal", "data/nodos.csv", "data/aristas.csv");
        probarCaso("Casos borde", "data/nodos_borde.csv", "data/aristas_borde.csv");
    }

    private static void probarCaso(String titulo, String rutaNodos, String rutaAristas) throws IOException {
        System.out.println("\n=== " + titulo + " ===");
        Grafo grafo = new CargadorCSV().cargarGrafo(rutaNodos, rutaAristas);
        AdaptadorGrafo red = new AdaptadorGrafo(grafo);

        if (red.obtenerNodos().isEmpty()) {
            System.out.println("Grafo vacío.");
            return;
        }

        String origen = red.obtenerNodos().get(0);
        var bfs = new RecorridoBFS().ejecutar(red, origen);
        var dfs = new RecorridoDFS().ejecutar(red, origen);

        System.out.println("Origen: " + origen);
        System.out.println("Alcanzables (BFS): " + bfs.distanciasSaltos().keySet());
        System.out.println("No alcanzables (BFS): " + bfs.nodosNoAlcanzables(red.obtenerNodos()));
        System.out.println("Conexo desde origen (DFS): " + dfs.conexoDesdeOrigen());
        System.out.println("Componentes: " + dfs.componentes());
        System.out.println("Nodos aislados: " + dfs.nodosAislados());
        System.out.println("Tiene ciclos: " + dfs.tieneCiclos());
    }
}