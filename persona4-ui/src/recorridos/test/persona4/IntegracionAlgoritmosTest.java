package persona4;

import algorithms.AdaptadorGrafo;
import algorithms.RecorridoBFS;
import algorithms.RecorridoDFS;
import io.CargadorCSV;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import model.Grafo;
import org.junit.jupiter.api.Test;
import persona4.modelo.Algoritmo;
import persona4.modelo.ResultadoVisual;
import persona4.servicio.ServicioAlgoritmos;

import static org.junit.jupiter.api.Assertions.*;

/** Estas pruebas se compilan únicamente junto con los recorridos de la Persona 2. */
class IntegracionAlgoritmosTest {
    private final ServicioAlgoritmos servicio = new ServicioAlgoritmos();

    private Grafo cargar(String sufijo) throws IOException {
        Path datos = Path.of("..", "OptimizadorLogisticoEDAII", "data");
        return new CargadorCSV().cargarGrafo(datos.resolve("nodos" + sufijo + ".csv").toString(),
                datos.resolve("aristas" + sufijo + ".csv").toString());
    }

    @Test
    void ofreceSoloLosRecorridosIntegrados() throws IOException {
        Grafo grafo = cargar("");
        assertTrue(servicio.disponible(Algoritmo.BFS));
        assertTrue(servicio.disponible(Algoritmo.DFS));
        assertFalse(servicio.disponible(Algoritmo.KRUSKAL));
        assertFalse(servicio.disponible(Algoritmo.PRIM));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.ejecutar(Algoritmo.KRUSKAL, grafo, null, null));
    }

    @Test
    void bfsPresentaRutaSaltosEHistorialDelRecorridoReal() throws IOException {
        Grafo grafo = cargar("");
        var original = new RecorridoBFS().ejecutar(new AdaptadorGrafo(grafo), "B01");
        ResultadoVisual vista = servicio.ejecutar(Algoritmo.BFS, grafo, "B01", "P01");

        assertEquals(List.of("B01", "C01", "P01"), vista.ruta());
        assertEquals(2, vista.saltos());
        assertEquals(original.padres(), vista.padres());
        assertNull(vista.padres().get("B01"));
        assertEquals(original.historial().size(), vista.historial().size());
        assertEquals(original.historial().get(1).accion(), vista.historial().get(1).get(2));
        assertEquals(original.historial().get(1).colaFifo(), vista.historial().get(1).get(3));
        assertEquals(5, vista.metricas().aristas());
    }

    @Test
    void bfsDistingueCeroSaltosDeUnDestinoInalcanzable() throws IOException {
        Grafo grafo = cargar("_borde");
        ResultadoVisual mismo = servicio.ejecutar(Algoritmo.BFS, grafo, "P01", "P01");
        ResultadoVisual otro = servicio.ejecutar(Algoritmo.BFS, grafo, "B01", "P01");

        assertEquals(List.of("P01"), mismo.ruta());
        assertEquals(0, mismo.saltos());
        assertTrue(otro.ruta().isEmpty());
        assertNull(otro.saltos());
        assertFalse(otro.historial().isEmpty());
    }

    @Test
    void bfsRespetaDireccionYAristasInactivas() throws IOException {
        Grafo grafo = cargar("");
        assertTrue(servicio.ejecutar(Algoritmo.BFS, grafo, "P01", "B01").ruta().isEmpty());
        assertTrue(servicio.ejecutar(Algoritmo.BFS, grafo, "C01", "C02").ruta().isEmpty());
    }

    @Test
    void dfsMuestraLosTiemposYElOrdenDeDescubrimiento() throws IOException {
        Grafo grafo = cargar("");
        var original = new RecorridoDFS().ejecutar(new AdaptadorGrafo(grafo), "B01");
        ResultadoVisual vista = servicio.ejecutar(Algoritmo.DFS, grafo, "B01", null);

        assertEquals(List.of("B01", "C01", "P01", "C02", "P02"), vista.visitas());
        assertTrue(vista.conexoDesdeOrigen());
        assertFalse(vista.tieneCiclos());
        assertTrue(vista.aislados().isEmpty(), "Los puntos con aristas entrantes no están aislados");
        assertEquals(original.padres(), vista.padres());
        assertEquals(original.tiempoDescubrimiento(), vista.descubrimiento());
        assertEquals(original.tiempoFinalizacion(), vista.finalizacion());
        assertEquals(original.historial().size(), vista.historial().size());
        assertEquals(original.historial().get(0).evento(), vista.historial().get(0).get(2));
        assertEquals("—", vista.historial().get(0).get(4));
    }

    @Test
    void dfsRespetaGruposDelBosqueYNodoAislado() throws IOException {
        Grafo grafo = cargar("_borde");
        ResultadoVisual vista = servicio.ejecutar(Algoritmo.DFS, grafo, "B01", null);

        assertFalse(vista.conexoDesdeOrigen());
        assertEquals(List.of("P01"), vista.aislados());
        assertEquals(List.of(List.of("B01", "C01"), List.of("P01"), List.of("C02", "P02")),
                vista.componentes());
        assertEquals(5, vista.metricas().nodos());
        assertEquals(2, vista.metricas().aristas());
    }

    @Test
    void rechazaNodosInvalidosAntesDeEjecutarElRecorrido() throws IOException {
        Grafo grafo = cargar("");
        assertThrows(IllegalArgumentException.class,
                () -> servicio.ejecutar(Algoritmo.DFS, grafo, "INEXISTENTE", null));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.ejecutar(Algoritmo.BFS, grafo, "B01", null));
    }
}
