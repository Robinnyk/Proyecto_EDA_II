package persona4;

import java.nio.file.Path;
import model.Grafo;
import model.Nodo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import persona4.modelo.Algoritmo;
import persona4.servicio.ValidadorEntradas;

import static org.junit.jupiter.api.Assertions.*;

class ValidadorEntradasTest {
    private static final Path DATOS = Path.of("..", "OptimizadorLogisticoEDAII", "data");
    private final ValidadorEntradas validador = new ValidadorEntradas();
    private final Grafo grafo = new Grafo();

    @BeforeEach
    void prepararGrafo() {
        grafo.agregarNodo(new Nodo("B01", "Bodega_Central_Norte", "bodega"));
    }

    @Test
    void exigeDosArchivosCsvLegiblesYDistintos() {
        Path nodos = DATOS.resolve("nodos.csv");
        Path aristas = DATOS.resolve("aristas.csv");
        assertDoesNotThrow(() -> validador.validarArchivos(nodos, aristas));
        assertThrows(IllegalArgumentException.class, () -> validador.validarArchivos(null, aristas));
        assertThrows(IllegalArgumentException.class, () -> validador.validarArchivos(nodos, null));
        assertThrows(IllegalArgumentException.class, () -> validador.validarArchivos(nodos, DATOS.resolve("./nodos.csv")));
        assertThrows(IllegalArgumentException.class, () -> validador.validarArchivos(nodos, DATOS.resolve("no_existe.csv")));
        assertThrows(IllegalArgumentException.class, () -> validador.validarArchivos(nodos, Path.of("pom.xml")));
    }

    @Test
    void impideEjecutarSinGrafoOConGrafoVacio() {
        assertThrows(IllegalArgumentException.class,
                () -> validador.validarEjecucion(null, Algoritmo.DFS, true, "B01", null));
        assertThrows(IllegalArgumentException.class,
                () -> validador.validarEjecucion(new Grafo(), Algoritmo.DFS, true, "B01", null));
    }

    @Test
    void exigeSeleccionDisponible() {
        assertThrows(IllegalArgumentException.class,
                () -> validador.validarEjecucion(grafo, null, true, "B01", "B01"));
        for (Algoritmo algoritmo : Algoritmo.values()) {
            assertThrows(IllegalArgumentException.class,
                    () -> validador.validarEjecucion(grafo, algoritmo, false, "B01", "B01"));
        }
    }

    @Test
    void bfsRequiereNodosValidosYAdmiteElMismoOrigenYDestino() {
        assertThrows(IllegalArgumentException.class,
                () -> validador.validarEjecucion(grafo, Algoritmo.BFS, true, null, "B01"));
        assertThrows(IllegalArgumentException.class,
                () -> validador.validarEjecucion(grafo, Algoritmo.BFS, true, "B01", "P02"));
        assertDoesNotThrow(() -> validador.validarEjecucion(grafo, Algoritmo.BFS, true, "B01", "B01"));
    }

    @Test
    void validaLosSelectoresSegunElAlgoritmoSinEjecutarlo() {
        for (Algoritmo algoritmo : new Algoritmo[]{Algoritmo.DFS, Algoritmo.PRIM}) {
            assertThrows(IllegalArgumentException.class,
                    () -> validador.validarEjecucion(grafo, algoritmo, true, "P02", null));
            assertDoesNotThrow(() -> validador.validarEjecucion(grafo, algoritmo, true, "B01", null));
        }
        assertDoesNotThrow(() -> validador.validarEjecucion(grafo, Algoritmo.KRUSKAL, true, null, null));
    }
}
