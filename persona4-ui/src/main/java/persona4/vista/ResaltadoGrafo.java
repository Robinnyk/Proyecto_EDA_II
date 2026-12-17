package persona4.vista;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.scene.paint.Color;
import model.Arista;
import persona4.modelo.Algoritmo;
import persona4.modelo.BosqueVisual;
import persona4.modelo.ResultadoVisual;

/** Presenta el resultado o una fila de su historial. No consulta vecinos ni ejecuta algoritmos. */
public final class ResaltadoGrafo {
    private static final Color BFS = Color.web("#22C55E");
    private static final Color DFS = Color.web("#F59E0B");
    private final LienzoGrafo lienzo;

    public ResaltadoGrafo(LienzoGrafo lienzo) {
        this.lienzo = lienzo;
    }

    public void resultado(ResultadoVisual r) {
        if (r.bosque() != null) {
            lienzo.resaltarBosque(r.bosque().seleccionadas(), null);
        } else if (r.algoritmo() == Algoritmo.BFS) {
            pintar(r, new HashSet<>(r.ruta()));
        } else {
            pintar(r, new HashSet<>(r.visitas()));
        }
    }

    public void paso(ResultadoVisual r, int indice) {
        if (indice < 0 || indice >= r.historial().size()) return;
        if (r.bosque() != null) {
            List<Arista> elegidas = new ArrayList<>();
            for (BosqueVisual.Paso p : r.bosque().pasos().subList(0, indice + 1)) {
                if ("SELECCIONADA".equals(p.accion())) elegidas.add(p.arista());
            }
            lienzo.resaltarBosque(elegidas, r.bosque().pasos().get(indice).arista());
            return;
        }
        // El historial DFS incluye descubrimientos, finalizaciones y ciclos del mismo nodo.
        Set<String> visibles = new HashSet<>(r.nodosHistorial().subList(0, indice + 1));
        if (r.algoritmo() == Algoritmo.BFS && indice > 0) {
            // Tras cada salida de la cola ya se conocen los hijos registrados para ese padre.
            // El primer evento solo registra el origen, antes de que salga de la cola.
            Set<String> procesados = new HashSet<>(r.nodosHistorial().subList(1, indice + 1));
            r.padres().forEach((hijo, padre) -> {
                if (procesados.contains(padre)) visibles.add(hijo);
            });
        }
        pintar(r, visibles);
        lienzo.marcarActual(r.nodosHistorial().get(indice));
    }

    private void pintar(ResultadoVisual r, Set<String> visibles) {
        // Nunca se unen visitas consecutivas. Solo se dibuja la relación de padre que devolvió el recorrido.
        Map<String, String> padres = new HashMap<>();
        for (String id : visibles) {
            String padre = r.padres().get(id);
            if (padre != null && visibles.contains(padre)) padres.put(id, padre);
        }
        lienzo.resaltar(r.origen(), r.destino(), padres, visibles, r.algoritmo() == Algoritmo.BFS ? BFS : DFS);
    }
}
