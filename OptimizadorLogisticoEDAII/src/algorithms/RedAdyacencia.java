package algorithms;

import java.util.List;

public interface RedAdyacencia {
    List<String> obtenerNodos();
    List<String> obtenerVecinosActivos(String idNodo);
}