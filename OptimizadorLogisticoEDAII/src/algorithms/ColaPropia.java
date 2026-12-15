package algorithms;

import java.util.NoSuchElementException;

public class ColaPropia<T> {

    private static final class NodoCola<E> {
        final E valor;
        NodoCola<E> siguiente;

        NodoCola(E valor) {
            this.valor = valor;
        }
    }

    private NodoCola<T> frente;
    private NodoCola<T> fin;
    private int tamanio;

    public void encolar(T valor) {
        NodoCola<T> nuevo = new NodoCola<>(valor);
        if (fin == null) {
            frente = nuevo;
            fin = nuevo;
        } else {
            fin.siguiente = nuevo;
            fin = nuevo;
        }
        tamanio++;
    }

    public T desencolar() {
        if (estaVacia()) {
            throw new NoSuchElementException("La cola está vacía");
        }
        T valor = frente.valor;
        frente = frente.siguiente;
        if (frente == null) {
            fin = null;
        }
        tamanio--;
        return valor;
    }

    public boolean estaVacia() {
        return tamanio == 0;
    }

    public int tamanio() {
        return tamanio;
    }

    public String comoTexto() {
        if (estaVacia()) {
            return "[ ]";
        }
        StringBuilder sb = new StringBuilder("[");
        NodoCola<T> actual = frente;
        while (actual != null) {
            sb.append(actual.valor);
            if (actual.siguiente != null) {
                sb.append(", ");
            }
            actual = actual.siguiente;
        }
        return sb.append("]").toString();
    }
}