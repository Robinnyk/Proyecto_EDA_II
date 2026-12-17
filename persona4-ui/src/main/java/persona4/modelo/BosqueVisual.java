package persona4.modelo;

import java.util.List;
import model.Arista;

/** Datos comunes al árbol de una red conexa y al bosque de una red desconectada. */
public record BosqueVisual(List<Arista> seleccionadas, double costoTotal, boolean conexo,
                           int componentes, String mensaje, List<Paso> pasos) {

    public BosqueVisual {
        // Se conservan las aristas originales para distinguir conexiones paralelas en el lienzo.
        seleccionadas = List.copyOf(seleccionadas);
        pasos = List.copyOf(pasos);
    }

    public int cantidadAristas() {
        return seleccionadas.size();
    }

    /** La arista es nula en los pasos que solo informan del estado del algoritmo. */
    public record Paso(int numero, String accion, Arista arista, double costoAcumulado, String detalle) {
    }
}
