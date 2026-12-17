package algorithms;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import model.Arista;

/** Registra las decisiones y los costos. Las listas son la salida que recibe la interfaz. */
final class RegistroMST {
    private final List<Arista> elegidas = new ArrayList<>();
    private final List<PasoAlgoritmo> pasos = new ArrayList<>();
    private BigDecimal costo = BigDecimal.ZERO;

    boolean esCandidata(Arista arista) {
        if (!arista.isActiva()) return false;
        if (arista.getOrigen().equals(arista.getDestino())) {
            paso("OMITIDA_LAZO", arista, "Un lazo no conecta nodos distintos.");
            return false;
        }
        return true;
    }

    void paso(String accion, Arista arista, String detalle) {
        pasos.add(new PasoAlgoritmo(pasos.size() + 1, accion, arista, costo.doubleValue(), detalle));
    }

    void elegir(Arista arista, String detalle) {
        elegidas.add(arista);
        costo = costo.add(BigDecimal.valueOf(arista.getCostoDistancia()));
        paso("SELECCIONADA", arista, detalle);
    }

    ResultadoMST terminar(String algoritmo, int componentes) {
        String mensaje;
        if (componentes == 0) {
            mensaje = "El grafo no contiene nodos.";
        } else if (componentes == 1) {
            mensaje = "El árbol de expansión mínima conecta todos los nodos.";
        } else {
            mensaje = "La red está desconectada. El bosque de expansión mínima tiene "
                    + componentes + " componentes.";
        }
        paso(componentes == 0 ? "SIN_NODOS" : "FIN", null, mensaje);
        return new ResultadoMST(algoritmo, elegidas, costo.doubleValue(), componentes <= 1,
                componentes, mensaje, pasos);
    }
}
