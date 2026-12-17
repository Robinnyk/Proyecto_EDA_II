package persona4;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import model.Arista;
import model.Grafo;
import model.Nodo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import persona4.adaptador.AdaptadorExpansion;
import persona4.modelo.Algoritmo;
import persona4.modelo.BosqueVisual;
import persona4.modelo.ResultadoVisual;
import persona4.servicio.ServicioCarga;

/** Ejercita las clases reales de la Persona 3 sin depender del selector de JavaFX. */
class AdaptadorExpansionTest {
    private final AdaptadorExpansion adaptador = new AdaptadorExpansion();

    private Grafo cargar(String sufijo) throws IOException {
        Path datos = Path.of("..", "OptimizadorLogisticoEDAII", "data");
        return new ServicioCarga().cargar(datos.resolve("nodos" + sufijo + ".csv"),
                datos.resolve("aristas" + sufijo + ".csv"));
    }

    @ParameterizedTest
    @EnumSource(value = Algoritmo.class, names = {"KRUSKAL", "PRIM"})
    void conservaLasAristasYElGrafoDirigidoAlConstruirElArbol(Algoritmo algoritmo) throws IOException {
        Grafo grafo = cargar("");
        List<Arista> originales = grafo.getTodasLasAristas();
        List<String> ids = List.copyOf(grafo.getOrdenIds());
        double[][] matriz = Arrays.stream(grafo.getMatrizAdyacencia())
                .map(fila -> fila.clone()).toArray(double[][]::new);

        // P02 solo tiene una entrada. Prim puede comenzar allí al tratar el enlace como no dirigido.
        String inicio = algoritmo == Algoritmo.PRIM ? "P02" : null;
        ResultadoVisual vista = adaptador.ejecutar(algoritmo, grafo, inicio, null);
        BosqueVisual bosque = vista.bosque();

        assertEquals(algoritmo, vista.algoritmo());
        assertEquals(inicio, vista.origen());
        assertTrue(bosque.conexo());
        assertEquals(1, bosque.componentes());
        assertEquals(42.5, bosque.costoTotal());
        assertEquals(new BigDecimal("42.5"), vista.metricas().pesoTotal());
        assertEquals(4, bosque.cantidadAristas());
        for (Arista arista : originales) {
            assertEquals(arista.isActiva(), bosque.seleccionadas().stream().anyMatch(a -> a == arista));
        }
        assertEquals(5, vista.metricas().nodos());
        assertEquals(5, vista.metricas().aristas());
        assertEquals(ids, grafo.getOrdenIds());
        assertEquals(originales, grafo.getTodasLasAristas());
        assertTrue(grafo.getVecinos("P02").isEmpty());
        for (int i = 0; i < matriz.length; i++) assertArrayEquals(matriz[i], grafo.getMatrizAdyacencia()[i]);

        assertEquals(List.of("Paso", "Acción", "Arista", "Costo acumulado", "Detalle"), vista.columnasHistorial());
        assertEquals(bosque.pasos().size(), vista.historial().size());
        assertEquals(bosque.seleccionadas(), bosque.pasos().stream()
                .filter(p -> "SELECCIONADA".equals(p.accion())).map(BosqueVisual.Paso::arista).toList());
        BosqueVisual.Paso fin = bosque.pasos().get(bosque.pasos().size() - 1);
        assertEquals("FIN", fin.accion());
        assertNull(fin.arista());
        assertEquals(bosque.costoTotal(), fin.costoAcumulado());
        assertEquals(List.of(Integer.toString(fin.numero()), "FIN", "—", "42.5", bosque.mensaje()),
                vista.historial().get(vista.historial().size() - 1));
        if (algoritmo == Algoritmo.PRIM) {
            assertSame(grafo.getVecinos("C02").get(0), bosque.seleccionadas().get(0));
            assertEquals("INICIO_COMPONENTE", bosque.pasos().get(0).accion());
        }
    }

    @ParameterizedTest
    @EnumSource(value = Algoritmo.class, names = {"KRUSKAL", "PRIM"})
    void reconoceElBosqueConElNodoAisladoDeLosCsvDeBorde(Algoritmo algoritmo) throws IOException {
        Grafo grafo = cargar("_borde");
        String inicio = algoritmo == Algoritmo.PRIM ? "P01" : null;
        BosqueVisual bosque = adaptador.ejecutar(algoritmo, grafo, inicio, null).bosque();
        assertFalse(bosque.conexo());
        assertEquals(3, bosque.componentes());
        assertEquals(2, bosque.cantidadAristas());
        assertEquals(13.0, bosque.costoTotal());
        assertTrue(bosque.seleccionadas().containsAll(grafo.getTodasLasAristas()));
        assertTrue(bosque.mensaje().contains("bosque"));
        if (algoritmo == Algoritmo.PRIM) {
            assertEquals(3, bosque.pasos().stream().filter(p -> "INICIO_COMPONENTE".equals(p.accion())).count());
        }
    }

    @Test
    void elEjemploConAlternativasDaElMismoMinimoEnDistintoOrden() throws IOException {
        Grafo grafo = new ServicioCarga().cargar(Path.of("ejemplos/nodos_expansion.csv"),
                Path.of("ejemplos/aristas_expansion.csv"));
        ResultadoVisual kruskal = adaptador.ejecutar(Algoritmo.KRUSKAL, grafo, null, null);
        ResultadoVisual prim = adaptador.ejecutar(Algoritmo.PRIM, grafo, "B01", null);
        assertEquals(List.of(1.0, 2.0, 3.0, 4.0), kruskal.bosque().seleccionadas().stream()
                .map(Arista::getCostoDistancia).toList());
        assertEquals(List.of(4.0, 2.0, 3.0, 1.0), prim.bosque().seleccionadas().stream()
                .map(Arista::getCostoDistancia).toList());
        assertEquals(3, kruskal.bosque().pasos().stream()
                .filter(p -> "RECHAZADA_CICLO".equals(p.accion())).count());
        for (ResultadoVisual resultado : List.of(kruskal, prim)) {
            assertTrue(resultado.bosque().conexo());
            assertEquals(10.0, resultado.bosque().costoTotal());
            assertEquals(10.0, resultado.metricas().pesoTotal().doubleValue());
        }
    }

    @ParameterizedTest
    @EnumSource(value = Algoritmo.class, names = {"KRUSKAL", "PRIM"})
    void distingueParalelasOmiteLazosYDescartaCiclosEInactivas(Algoritmo algoritmo) {
        Grafo grafo = new Grafo();
        for (String id : List.of("A", "B", "C")) grafo.agregarNodo(new Nodo(id, id, "centro"));
        Arista cara = new Arista("A", "B", 8, 100, true);
        Arista barata = new Arista("A", "B", 1, 100, true);
        Arista enlace = new Arista("B", "C", 2, 100, true);
        Arista ciclo = new Arista("C", "A", 4, 100, true);
        Arista lazo = new Arista("A", "A", 0, 100, true);
        Arista inactiva = new Arista("A", "C", 0, 100, false);
        for (Arista a : List.of(cara, barata, enlace, ciclo, lazo, inactiva)) assertTrue(grafo.agregarArista(a));
        grafo.reconstruirMatriz();

        String inicio = algoritmo == Algoritmo.PRIM ? "A" : null;
        BosqueVisual bosque = adaptador.ejecutar(algoritmo, grafo, inicio, null).bosque();
        assertEquals(3.0, bosque.costoTotal());
        assertEquals(2, bosque.cantidadAristas());
        assertSame(barata, bosque.seleccionadas().get(0));
        assertSame(enlace, bosque.seleccionadas().get(1));
        assertTrue(bosque.pasos().stream().anyMatch(p -> p.arista() == lazo && "OMITIDA_LAZO".equals(p.accion())));
        assertTrue(bosque.pasos().stream().noneMatch(p -> p.arista() == inactiva));
        if (algoritmo == Algoritmo.KRUSKAL) {
            assertTrue(bosque.pasos().stream().anyMatch(p -> p.arista() == ciclo
                    && "RECHAZADA_CICLO".equals(p.accion()) && p.costoAcumulado() == 3.0));
        }
    }
}
