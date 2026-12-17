package persona4.adaptador;

import algorithms.Kruskal;
import algorithms.PasoAlgoritmo;
import algorithms.Prim;
import algorithms.ResultadoMST;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import model.Arista;
import model.Grafo;
import persona4.modelo.Algoritmo;
import persona4.modelo.BosqueVisual;
import persona4.modelo.ResultadoVisual;
import persona4.servicio.MedidorRendimiento;

/** Adapta los resultados de la Persona 3 sin alterar la orientación del grafo almacenado. */
public final class AdaptadorExpansion implements AdaptadorResultados {
    private final MedidorRendimiento medidor = new MedidorRendimiento();

    @Override
    public ResultadoVisual ejecutar(Algoritmo algoritmo, Grafo grafo, String origen, String destino) {
        // Las clases del equipo ya tratan las conexiones activas como no dirigidas.
        MedidorRendimiento.Medicion<ResultadoMST> medicion = switch (algoritmo) {
            case KRUSKAL -> {
                Kruskal kruskal = new Kruskal();
                yield medidor.medir(grafo, () -> kruskal.ejecutar(grafo));
            }
            case PRIM -> {
                Prim prim = new Prim();
                yield medidor.medir(grafo, () -> prim.ejecutarDesde(grafo, origen));
            }
            default -> throw new IllegalArgumentException("Se esperaba Kruskal o Prim.");
        };

        ResultadoMST resultado = medicion.resultado();
        List<BosqueVisual.Paso> pasos = new ArrayList<>();
        List<List<String>> filas = new ArrayList<>();
        for (PasoAlgoritmo paso : resultado.getPasos()) {
            // La reproducción usa los objetos originales. La tabla solo recibe texto.
            pasos.add(new BosqueVisual.Paso(paso.getNumeroPaso(), paso.getAccion(), paso.getArista(),
                    paso.getCostoAcumulado(), paso.getDetalle()));
            filas.add(List.of(Integer.toString(paso.getNumeroPaso()), paso.getAccion(),
                    describir(paso.getArista()), Double.toString(paso.getCostoAcumulado()), paso.getDetalle()));
        }
        BosqueVisual bosque = new BosqueVisual(resultado.getAristasSeleccionadas(), resultado.getCostoTotal(),
                resultado.isConexo(), resultado.getComponentes(), resultado.getMensajeEstado(), pasos);
        return new ResultadoVisual(algoritmo, algoritmo == Algoritmo.PRIM ? origen : null, null,
                List.of(), null, List.of(), Map.of(), Map.of(), Map.of(),
                false, false, List.of(), List.of(),
                List.of("Paso", "Acción", "Arista", "Costo acumulado", "Detalle"),
                filas, medicion.metricas().conPesoTotal(Double.isFinite(bosque.costoTotal())
                        ? BigDecimal.valueOf(bosque.costoTotal()) : null), List.of(), bosque);
    }

    private static String describir(Arista arista) {
        if (arista == null) return "—";
        return arista.getOrigen() + " — " + arista.getDestino() + " (" + arista.getCostoDistancia() + ")";
    }
}
