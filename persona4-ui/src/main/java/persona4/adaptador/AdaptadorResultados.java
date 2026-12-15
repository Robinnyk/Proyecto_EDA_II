package persona4.adaptador;

import model.Grafo;
import persona4.modelo.Algoritmo;
import persona4.modelo.ResultadoVisual;

/** Punto de integración para las implementaciones del equipo y sus resultados reales. */
public interface AdaptadorResultados {
    ResultadoVisual ejecutar(Algoritmo algoritmo, Grafo grafo, String origen, String destino);
}
