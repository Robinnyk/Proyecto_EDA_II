package persona4;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import model.Grafo;
import org.junit.jupiter.api.Test;
import persona4.servicio.ServicioCarga;

import static org.junit.jupiter.api.Assertions.*;

class ServicioCargaTest {
    private static final Path DATOS = Path.of("..", "OptimizadorLogisticoEDAII", "data");
    private final ServicioCarga servicio = new ServicioCarga();

    @Test
    void cargaArchivosDelEquipoConMatrizYLista() throws IOException {
        Grafo grafo = servicio.cargar(DATOS.resolve("nodos.csv"), DATOS.resolve("aristas.csv"));

        assertEquals(List.of("B01", "C01", "C02", "P01", "P02"), grafo.getOrdenIds());
        assertEquals(5, grafo.getTodasLasAristas().size());
        assertEquals(2, grafo.getVecinos("C01").size());
        assertEquals(1, grafo.getVecinosActivos("C01").size());
        // La arista inactiva C01 → C02 permanece en la lista, pero queda fuera de la matriz.
        assertFalse(grafo.getVecinos("C01").get(1).isActiva());
        assertArrayEquals(new double[]{0, 0, 0, 6, 0}, grafo.getMatrizAdyacencia()[1]);
    }

    @Test
    void cargaCasosDeBordeSinAgregarLasAristasInvalidas() throws IOException {
        Grafo grafo = servicio.cargar(DATOS.resolve("nodos_borde.csv"), DATOS.resolve("aristas_borde.csv"));

        assertEquals(5, grafo.getNodos().size());
        assertEquals(2, grafo.getTodasLasAristas().size());
        assertEquals("C01", grafo.getVecinos("B01").get(0).getDestino());
        assertEquals("P02", grafo.getVecinos("C02").get(0).getDestino());
        assertNotNull(grafo.getNodo("P01"));
        assertTrue(grafo.getVecinos("P01").isEmpty());
        assertTrue(grafo.getTodasLasAristas().stream().noneMatch(a -> a.getDestino().equals("P01")));
    }

    @Test
    void rechazaEncabezadosIntercambiadosAntesDeCargar() {
        Path nodos = DATOS.resolve("nodos.csv");
        Path aristas = DATOS.resolve("aristas.csv");
        var primero = assertThrows(IllegalArgumentException.class, () -> servicio.cargar(aristas, nodos));
        assertTrue(primero.getMessage().contains("«Aristas»"));
        var segundo = assertThrows(IllegalArgumentException.class,
                () -> servicio.cargar(nodos, DATOS.resolve("nodos_borde.csv")));
        assertTrue(segundo.getMessage().contains("«Nodos»"));
    }
}
