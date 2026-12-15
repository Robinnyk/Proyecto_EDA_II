package persona4;

import java.io.IOException;
import java.nio.file.Path;
import model.Grafo;
import org.junit.jupiter.api.Test;
import persona4.modelo.Algoritmo;
import persona4.modelo.EstadoInterfaz;
import persona4.modelo.ResultadoVisual;
import persona4.servicio.ServicioAlgoritmos;
import persona4.servicio.ServicioCarga;

import static org.junit.jupiter.api.Assertions.*;

class EstadoInterfazTest {
    @Test
    void limpiarConservaElGrafoYRecargarDescartaElResultadoAnterior() throws IOException {
        Path datos = Path.of("..", "OptimizadorLogisticoEDAII", "data");
        ServicioCarga servicio = new ServicioCarga();
        Grafo normal = servicio.cargar(datos.resolve("nodos.csv"), datos.resolve("aristas.csv"));
        EstadoInterfaz estado = new EstadoInterfaz();
        assertNull(estado.grafo());
        assertNull(estado.resultado());

        estado.cargar(normal);
        ResultadoVisual resultado = new ServicioAlgoritmos().ejecutar(Algoritmo.BFS, normal, "B01", "P01");
        estado.mostrar(resultado);
        assertSame(resultado, estado.resultado());
        estado.limpiarResultados();
        assertSame(normal, estado.grafo());
        assertNull(estado.resultado());

        estado.mostrar(resultado);
        Grafo borde = servicio.cargar(datos.resolve("nodos_borde.csv"), datos.resolve("aristas_borde.csv"));
        estado.cargar(borde);
        assertSame(borde, estado.grafo());
        assertNull(estado.resultado());
    }
}
