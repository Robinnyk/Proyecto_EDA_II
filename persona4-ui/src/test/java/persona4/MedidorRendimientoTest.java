package persona4;

import io.CargadorCSV;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import model.Grafo;
import org.junit.jupiter.api.Test;
import persona4.servicio.MedidorRendimiento;

import static org.junit.jupiter.api.Assertions.*;

class MedidorRendimientoTest {
    private final MedidorRendimiento medidor = new MedidorRendimiento();

    @Test
    void mideUnaSolaLlamadaYConservaElResultado() throws IOException {
        Path datos = Path.of("..", "OptimizadorLogisticoEDAII", "data");
        Grafo grafo = new CargadorCSV().cargarGrafo(datos.resolve("nodos.csv").toString(),
                datos.resolve("aristas.csv").toString());
        AtomicInteger llamadas = new AtomicInteger();

        long inicio = System.nanoTime();
        var medicion = medidor.medir(grafo, () -> {
            llamadas.incrementAndGet();
            return grafo.getNodo("B01");
        });
        double totalMs = (System.nanoTime() - inicio) / 1_000_000.0;

        assertEquals(1, llamadas.get());
        assertSame(grafo.getNodo("B01"), medicion.resultado());
        assertEquals(5, medicion.metricas().nodos());
        assertEquals(5, medicion.metricas().aristas(), "Se cuenta también la arista inactiva");
        assertTrue(medicion.metricas().milisegundos() >= 0);
        assertTrue(medicion.metricas().milisegundos() <= totalMs);
        // El signo de la variación de memoria depende del recolector de la JVM.
    }

    @Test
    void propagaElErrorSinProducirUnResultadoFalso() {
        IllegalStateException fallo = new IllegalStateException("Ejecución interrumpida");
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> medidor.medir(new Grafo(), () -> { throw fallo; }));
        assertSame(fallo, error);
    }
}
