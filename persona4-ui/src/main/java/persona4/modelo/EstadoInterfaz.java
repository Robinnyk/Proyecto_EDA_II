package persona4.modelo;

import java.util.Objects;
import model.Grafo;

/** El grafo y el último resultado se actualizan desde el hilo de JavaFX. */
public final class EstadoInterfaz {
    private Grafo grafo;
    private ResultadoVisual resultado;

    public Grafo grafo() {
        return grafo;
    }

    public ResultadoVisual resultado() {
        return resultado;
    }

    public void cargar(Grafo grafo) {
        this.grafo = Objects.requireNonNull(grafo);
        limpiarResultados();
    }

    public void mostrar(ResultadoVisual resultado) {
        if (grafo == null) {
            throw new IllegalStateException("Carga el grafo antes de mostrar resultados.");
        }
        this.resultado = Objects.requireNonNull(resultado);
    }

    public void limpiarResultados() {
        resultado = null;
    }
}
