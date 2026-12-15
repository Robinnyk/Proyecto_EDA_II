package persona4.modelo;

/** Opciones del selector, incluidas las que esperan una implementación del equipo. */
public enum Algoritmo {
    BFS("BFS"),
    DFS("DFS"),
    KRUSKAL("Kruskal"),
    PRIM("Prim");

    private final String nombre;

    Algoritmo(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
