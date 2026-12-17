package persona4;

import algorithms.AdaptadorGrafo;
import algorithms.RecorridoBFS;
import algorithms.RecorridoDFS;
import io.CargadorCSV;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import model.Arista;
import model.Grafo;
import model.Nodo;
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

    private static void verificarPeso(String esperado, ResultadoVisual vista) {
        BigDecimal peso = vista.metricas().pesoTotal();
        assertNotNull(peso);
        assertEquals(0, new BigDecimal(esperado).compareTo(peso),
                () -> "Se esperaba un peso de " + esperado + " y se obtuvo " + peso);
    }

    private static List<String> pilas(ResultadoVisual vista) {
        return vista.historial().stream().map(fila -> fila.get(5)).toList();
    }

    private static void verificarColas(ResultadoVisual vista, List<String> estados) {
        assertEquals(estados.size() - 1, vista.historial().size());
        for (int i = 0; i < vista.historial().size(); i++) {
            List<String> fila = vista.historial().get(i);
            assertEquals(estados.get(i), fila.get(1), "Cola antes del paso " + (i + 1));
            assertEquals(estados.get(i + 1), fila.get(5), "Cola después del paso " + (i + 1));
        }
    }

    @Test
    void ofreceLosDosRecorridosIntegrados() {
        assertTrue(servicio.disponible(Algoritmo.BFS));
        assertTrue(servicio.disponible(Algoritmo.DFS));
    }

    @Test
    void bfsPresentaRutaSaltosEHistorialDelRecorridoReal() throws IOException {
        Grafo grafo = cargar("");
        var original = new RecorridoBFS().ejecutar(new AdaptadorGrafo(grafo), "B01");
        ResultadoVisual vista = servicio.ejecutar(Algoritmo.BFS, grafo, "B01", "P01");

        assertEquals(List.of("B01", "C01", "P01"), vista.ruta());
        assertEquals(2, vista.saltos());
        verificarPeso("16.5", vista);
        assertEquals(List.of("B01", "C01", "C02", "P01", "P02"), vista.visitas());
        assertEquals(List.of("B01", "B01", "C01", "C02", "P01", "P02"), vista.nodosHistorial());
        assertEquals(original.padres(), vista.padres());
        assertNull(vista.padres().get("B01"));
        assertEquals(original.historial().size(), vista.historial().size());
        assertEquals(List.of("Paso", "Cola antes", "Sale", "Acción", "Nivel", "Cola después (frente a la izquierda)"),
                vista.columnasHistorial());
        verificarColas(vista, List.of("[]", "[B01]", "[C01, C02]", "[C02, P01]", "[P01, P02]", "[P02]", "[]"));
        for (RecorridoBFS.PasoBFS paso : original.historial()) {
            List<String> fila = vista.historial().get(paso.paso() - 1);
            assertEquals(Integer.toString(paso.paso()), fila.get(0));
            assertEquals(paso.sale(), fila.get(2));
            assertEquals(paso.accion(), fila.get(3));
            assertEquals(Integer.toString(paso.nivelActual()), fila.get(4));
            assertEquals("[ ]".equals(paso.colaFifo()) ? "[]" : paso.colaFifo(), fila.get(5));
        }
        assertEquals(5, vista.metricas().aristas());
    }

    @Test
    void bfsDistingueCeroSaltosDeUnDestinoInalcanzable() throws IOException {
        Grafo grafo = cargar("_borde");
        ResultadoVisual mismo = servicio.ejecutar(Algoritmo.BFS, grafo, "P01", "P01");
        ResultadoVisual otro = servicio.ejecutar(Algoritmo.BFS, grafo, "B01", "P01");

        assertEquals(List.of("P01"), mismo.ruta());
        assertEquals(0, mismo.saltos());
        verificarPeso("0", mismo);
        verificarColas(mismo, List.of("[]", "[P01]", "[]"));
        assertTrue(otro.ruta().isEmpty());
        assertNull(otro.metricas().pesoTotal());
        assertEquals(List.of("B01", "C01"), otro.visitas());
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
        // C02 se descubre desde B01, aunque P01 lo precede en el orden de visita.
        verificarPeso("42.5", vista);
        assertTrue(vista.conexoDesdeOrigen());
        assertFalse(vista.tieneCiclos());
        assertTrue(vista.aislados().isEmpty(), "Los puntos con aristas entrantes no están aislados");
        assertEquals(original.padres(), vista.padres());
        assertEquals(original.tiempoDescubrimiento(), vista.descubrimiento());
        assertEquals(original.tiempoFinalizacion(), vista.finalizacion());
        assertEquals(original.historial().size(), vista.historial().size());
        assertEquals(original.historial().stream().map(RecorridoDFS.PasoDFS::nodo).toList(), vista.nodosHistorial());
        assertEquals(original.historial().get(0).evento(), vista.historial().get(0).get(2));
        assertEquals("—", vista.historial().get(0).get(4));
        assertEquals(List.of("Paso", "Nodo", "Evento", "Tiempo", "Padre", "Pila (tope a la derecha)"),
                vista.columnasHistorial());
        assertEquals(List.of("[B01]", "[B01, C01]", "[B01, C01, P01]", "[B01, C01]", "[B01]",
                "[B01, C02]", "[B01, C02, P02]", "[B01, C02]", "[B01]", "[]"), pilas(vista));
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
        verificarPeso("13", vista);
        assertEquals(List.of("[B01]", "[B01, C01]", "[B01]", "[]", "[P01]", "[]",
                "[C02]", "[C02, P02]", "[C02]", "[]"), pilas(vista));
    }

    @Test
    void dfsConservaLaPilaAlDetectarUnCicloYUnLazo() {
        Grafo grafo = new Grafo();
        for (String id : List.of("A", "B")) grafo.agregarNodo(new Nodo(id, id, "centro"));
        grafo.agregarArista(new Arista("A", "B", 1, 10, true));
        grafo.agregarArista(new Arista("B", "A", 1, 10, true));
        grafo.agregarArista(new Arista("B", "B", 1, 10, true));
        grafo.reconstruirMatriz();

        ResultadoVisual vista = servicio.ejecutar(Algoritmo.DFS, grafo, "A", null);
        assertTrue(vista.tieneCiclos());
        assertEquals(List.of("[A]", "[A, B]", "[A, B]", "[A, B]", "[A]", "[]"), pilas(vista));
    }

    @Test
    void sumaDecimalesSinContarElCicloNiLaAristaInactiva() {
        Grafo grafo = new Grafo();
        for (String id : List.of("A", "B", "C")) grafo.agregarNodo(new Nodo(id, id, "centro"));
        grafo.agregarArista(new Arista("A", "B", 0.1, 10, true));
        grafo.agregarArista(new Arista("B", "C", 0.2, 10, true));
        grafo.agregarArista(new Arista("C", "A", 5, 10, true));
        grafo.agregarArista(new Arista("A", "B", 7, 10, false));
        grafo.reconstruirMatriz();

        ResultadoVisual dfs = servicio.ejecutar(Algoritmo.DFS, grafo, "A", null);
        assertTrue(dfs.tieneCiclos());
        verificarPeso("0.3", dfs);
        verificarPeso("0.3", servicio.ejecutar(Algoritmo.BFS, grafo, "A", "C"));
    }

    @Test
    void soloLasParalelasDeDistintoPesoEnElRecorridoImpidenSumar() throws IOException {
        Grafo grafo = cargar("");
        grafo.agregarArista(new Arista("B01", "C01", 8, 10, true));
        grafo.reconstruirMatriz();

        assertNull(servicio.ejecutar(Algoritmo.BFS, grafo, "B01", "P01").metricas().pesoTotal());
        assertNull(servicio.ejecutar(Algoritmo.DFS, grafo, "B01", null).metricas().pesoTotal());
        verificarPeso("26", servicio.ejecutar(Algoritmo.BFS, grafo, "B01", "P02"));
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
