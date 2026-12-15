package model;

import java.util.Objects;

public class Nodo {
    private final String id;
    private final String nombre;
    private final String tipo;

    public Nodo(String id, String nombre, String tipo) {
        this.id = id.trim();
        this.nombre = nombre.trim();
        this.tipo = tipo.trim();
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTipo() {
        return tipo;
    }

    @Override
    public String toString() {
        return id + " (" + nombre + ", " + tipo + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Nodo)) return false;
        Nodo nodo = (Nodo) o;
        return Objects.equals(id, nodo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}