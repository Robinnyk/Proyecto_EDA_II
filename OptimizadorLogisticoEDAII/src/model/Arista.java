package model;

public class Arista {
    private final String origen;
    private final String destino;
    private final double costoDistancia;
    private final double capacidadMax;
    private final boolean activa;

    public Arista(String origen, String destino, double costoDistancia, double capacidadMax, boolean activa) {
        this.origen = origen.trim();
        this.destino = destino.trim();
        this.costoDistancia = costoDistancia;
        this.capacidadMax = capacidadMax;
        this.activa = activa;
    }

    public String getOrigen() {
        return origen;
    }

    public String getDestino() {
        return destino;
    }

    public double getCostoDistancia() {
        return costoDistancia;
    }

    public double getCapacidadMax() {
        return capacidadMax;
    }

    public boolean isActiva() {
        return activa;
    }

    @Override
    public String toString() {
        return origen + " -> " + destino + " [costo=" + costoDistancia + ", cap=" + capacidadMax + ", activa=" + activa + "]";
    }
}