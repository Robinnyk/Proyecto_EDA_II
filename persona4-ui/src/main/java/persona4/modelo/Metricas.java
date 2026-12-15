package persona4.modelo;

/** La variación aproximada de memoria de la JVM puede ser negativa por la recolección de basura. */
public record Metricas(double milisegundos, long memoriaBytes, int nodos, int aristas) {
}
