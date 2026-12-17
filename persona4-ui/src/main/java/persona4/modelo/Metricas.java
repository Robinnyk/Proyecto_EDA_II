package persona4.modelo;

import java.math.BigDecimal;

/** El peso queda en null si falta la ruta o no se puede determinar su costo. */
public record Metricas(double milisegundos, long memoriaBytes, int nodos, int aristas, BigDecimal pesoTotal) {
    public Metricas(double milisegundos, long memoriaBytes, int nodos, int aristas) {
        this(milisegundos, memoriaBytes, nodos, aristas, null);
    }

    public Metricas conPesoTotal(BigDecimal peso) {
        return new Metricas(milisegundos, memoriaBytes, nodos, aristas, peso);
    }
}
