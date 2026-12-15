package algorithms;

import java.util.Collections;
import java.util.List;
import model.Arista;

public class ResultadoMST {
    private final String algoritmo;
    private final List<Arista> aristasSeleccionadas;
    private final double costoTotal;
    private final boolean conexo;
    private final int componentes;
    private final String mensajeEstado;
    private final List<PasoAlgoritmo> pasos;

    public ResultadoMST(
            String algoritmo,
            List<Arista> aristasSeleccionadas,
            double costoTotal,
            boolean conexo,
            int componentes,
            String mensajeEstado,
            List<PasoAlgoritmo> pasos) {
        this.algoritmo = algoritmo;
        this.aristasSeleccionadas = Collections.unmodifiableList(aristasSeleccionadas);
        this.costoTotal = costoTotal;
        this.conexo = conexo;
        this.componentes = componentes;
        this.mensajeEstado = mensajeEstado;
        this.pasos = Collections.unmodifiableList(pasos);
    }

    public String getAlgoritmo() {
        return algoritmo;
    }

    public List<Arista> getAristasSeleccionadas() {
        return aristasSeleccionadas;
    }

    public double getCostoTotal() {
        return costoTotal;
    }

    public boolean isConexo() {
        return conexo;
    }

    public int getComponentes() {
        return componentes;
    }

    public String getMensajeEstado() {
        return mensajeEstado;
    }

    public List<PasoAlgoritmo> getPasos() {
        return pasos;
    }

    public void imprimirResumen() {
        System.out.println("=== " + algoritmo + " ===");
        System.out.println("Estado: " + mensajeEstado);
        System.out.printf("Costo troncal total: %.2f%n", costoTotal);
        System.out.println("Aristas en MST/Bosque (" + aristasSeleccionadas.size() + "):");
        for (Arista a : aristasSeleccionadas) {
            System.out.println(
                    "  - " + a.getOrigen() + " -- " + a.getDestino() + " (costo=" + a.getCostoDistancia() + ")");
        }
        System.out.println("Tabla paso a paso:");
        for (PasoAlgoritmo p : pasos) {
            System.out.println("  " + p);
        }
    }
}