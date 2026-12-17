package persona4;

import static org.junit.jupiter.api.Assertions.*;

import algorithms.Kruskal;
import algorithms.Prim;
import algorithms.ResultadoMST;
import algorithms.UnionFind;
import java.util.ArrayList;
import java.util.List;
import model.Arista;
import model.Grafo;
import model.Nodo;
import org.junit.jupiter.api.Test;

class AlgoritmosExpansionTest {
    @Test
    void unionFindSoloDescuentaComponentesAlUnirGruposDistintos() {
        UnionFind grupos = new UnionFind(4);
        assertEquals(4, grupos.getComponentes());
        assertTrue(grupos.union(0, 1));
        assertTrue(grupos.union(2, 3));
        assertNotEquals(grupos.find(0), grupos.find(3));
        assertTrue(grupos.union(1, 2));
        assertEquals(grupos.find(0), grupos.find(3));
        assertFalse(grupos.union(3, 0));
        assertFalse(grupos.union(2, 2));
        assertEquals(1, grupos.getComponentes());
    }

    @Test
    void distingueUnGrafoVacioDeTresNodosAislados() {
        Grafo grafo = new Grafo();
        for (ResultadoMST r : List.of(new Kruskal().ejecutar(grafo), new Prim().ejecutar(grafo))) {
            assertEquals(0, r.getComponentes());
            assertEquals("SIN_NODOS", r.getPasos().get(0).getAccion());
            assertTrue(r.getAristasSeleccionadas().isEmpty());
        }

        for (String id : List.of("A", "B", "C")) grafo.agregarNodo(new Nodo(id, id, "centro"));
        for (ResultadoMST r : List.of(new Kruskal().ejecutar(grafo), new Prim().ejecutar(grafo))) {
            assertFalse(r.isConexo());
            assertEquals(3, r.getComponentes());
            assertEquals(0.0, r.getCostoTotal());
            assertTrue(r.getAristasSeleccionadas().isEmpty());
        }
        assertThrows(IllegalArgumentException.class, () -> new Prim().ejecutarDesde(grafo, "X"));
    }

    @Test
    void encuentraElMismoMinimoConEmpatesYCostoCeroDesdeCualquierInicio() {
        Grafo grafo = new Grafo();
        for (String id : List.of("A", "B", "C", "D", "E")) grafo.agregarNodo(new Nodo(id, id, "centro"));
        Arista ab = conectar(grafo, "A", "B", 0);
        Arista ac = conectar(grafo, "A", "C", 1);
        Arista bc = conectar(grafo, "B", "C", 1);
        Arista cd = conectar(grafo, "C", "D", 3);
        Arista de = conectar(grafo, "D", "E", 2);
        conectar(grafo, "E", "C", 5);
        conectar(grafo, "A", "D", 8);
        conectar(grafo, "A", "E", 9);
        grafo.reconstruirMatriz();

        List<ResultadoMST> resultados = new ArrayList<>();
        resultados.add(new Kruskal().ejecutar(grafo));
        Prim prim = new Prim();
        assertSame(ab, prim.ejecutar(grafo).getAristasSeleccionadas().get(0));
        for (String inicio : grafo.getOrdenIds()) {
            ResultadoMST r = prim.ejecutarDesde(grafo, inicio);
            Arista primera = r.getAristasSeleccionadas().get(0);
            assertTrue(inicio.equals(primera.getOrigen()) || inicio.equals(primera.getDestino()));
            resultados.add(r);
        }

        // El árbol mínimo incluye AB, CD, DE y exactamente una de las dos aristas de costo 1.
        for (ResultadoMST r : resultados) {
            List<Arista> elegidas = r.getAristasSeleccionadas();
            assertTrue(r.isConexo());
            assertEquals(6.0, r.getCostoTotal());
            assertEquals(4, elegidas.size());
            assertTrue(elegidas.containsAll(List.of(ab, cd, de)));
            assertNotEquals(elegidas.contains(ac), elegidas.contains(bc));
        }
    }

    @Test
    void primReemplazaLaCandidataCaraYAmbosSumanSoloLasElegidas() {
        Grafo grafo = new Grafo();
        for (String id : List.of("A", "B", "C")) grafo.agregarNodo(new Nodo(id, id, "centro"));
        Arista cara = conectar(grafo, "A", "B", 0.8);
        Arista ac = conectar(grafo, "A", "C", 0.2);
        Arista bc = conectar(grafo, "B", "C", 0.1);

        ResultadoMST prim = new Prim().ejecutarDesde(grafo, "A");
        ResultadoMST kruskal = new Kruskal().ejecutar(grafo);
        assertEquals(List.of(ac, bc), prim.getAristasSeleccionadas());
        assertEquals(List.of(bc, ac), kruskal.getAristasSeleccionadas());
        assertTrue(prim.getPasos().stream().anyMatch(p -> p.getAccion().equals("CANDIDATA")
                && p.getArista() == cara && p.getCostoAcumulado() == 0.0));
        assertEquals(0.3, prim.getCostoTotal());
        assertEquals(0.3, kruskal.getCostoTotal());
    }

    private static Arista conectar(Grafo grafo, String origen, String destino, double costo) {
        Arista arista = new Arista(origen, destino, costo, 100, true);
        assertTrue(grafo.agregarArista(arista));
        return arista;
    }
}
