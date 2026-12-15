package algorithms;

import java.util.ArrayList;
import java.util.List;
import model.Arista;
import model.Grafo;

public class AdaptadorGrafo implements RedAdyacencia {

    private final Grafo grafo;

    public AdaptadorGrafo(Grafo grafo) {
        this.grafo = grafo;
    }

    @Override
    public List<String> obtenerNodos() {
        return grafo.getOrdenIds();
    }

    @Override
    public List<String> obtenerVecinosActivos(String idNodo) {
        List<String> activos = new ArrayList<>();
        List<Arista> vecinos = grafo.getVecinosActivos(idNodo);
        if (vecinos == null) {
            return activos;
        }
        for (Arista arista : vecinos) {
            activos.add(arista.getDestino());
        }
        return activos;
    }
}