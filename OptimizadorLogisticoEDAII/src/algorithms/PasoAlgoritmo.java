package algorithms;

import model.Arista;

public class PasoAlgoritmo {
    private final int numeroPaso;
    private final String accion;
    private final Arista arista;
    private final double costoAcumulado;
    private final String detalle;

    public PasoAlgoritmo(int numeroPaso, String accion, Arista arista, double costoAcumulado, String detalle) {
        this.numeroPaso = numeroPaso;
        this.accion = accion;
        this.arista = arista;
        this.costoAcumulado = costoAcumulado;
        this.detalle = detalle;
    }

    public int getNumeroPaso() {
        return numeroPaso;
    }

    public String getAccion() {
        return accion;
    }

    public Arista getArista() {
        return arista;
    }

    public double getCostoAcumulado() {
        return costoAcumulado;
    }

    public String getDetalle() {
        return detalle;
    }

    @Override
    public String toString() {
        String infoArista = (arista != null)
                ? arista.getOrigen() + " -- " + arista.getDestino() + " (costo=" + arista.getCostoDistancia() + ")"
                : "-";
        return String.format("Paso %d | %-18s | %-34s | Acum: %.2f | %s",
                numeroPaso, accion, infoArista, costoAcumulado, detalle);
    }
}