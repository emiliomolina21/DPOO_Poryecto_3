package modelo;

import java.io.Serializable;
import java.util.ArrayList;

// Venta de juegos o de cafe.

public class Venta implements Serializable {

    private int id;
    private String tipo;        //puede ser solo "JUEGOS" o "CAFE"
    private Usuario comprador;
    private ArrayList<DetalleVenta> detalles;
    private double descuento;
    private double impuesto;
    private double propina;

    public Venta(int id, String tipo, Usuario comprador) {
        this.id = id;
        this.tipo = tipo;
        this.comprador = comprador;
        this.detalles = new ArrayList<DetalleVenta>();
        this.descuento = 0;
        this.impuesto = 0;
        this.propina = 0;
    }

    public void agregarDetalle(DetalleVenta detalle) {
        detalles.add(detalle);
    }

    public double getSubtotal() {
        double total = 0;
        for (int i = 0; i < detalles.size(); i++) {
            total = total + detalles.get(i).getSubtotal();
        }
        return total;
    }

    public void liquidar(double descuento, double impuesto, double propina) {
        this.descuento = descuento;
        this.impuesto = impuesto;
        this.propina = propina;
    }

    public double getTotal() {
        double base = getSubtotal() - descuento;
        if (base < 0) {
            base = 0;
        }
        return base + impuesto + propina;
    }

    /** Puntos de fidelidad: 1% del total, redondeado hacia abajo. */
    public int calcularPuntosFidelidad() {
        return (int) (getTotal() * 0.01);
    }

    public int getId() { return id; }
    public String getTipo() { return tipo; }
    public Usuario getComprador() { return comprador; }
    public ArrayList<DetalleVenta> getDetalles() { return detalles; }
    public double getDescuento() { return descuento; }
    public double getImpuesto() { return impuesto; }
    public double getPropina() { return propina; }

    public String toString() {
        return "Venta #" + id + " (" + tipo + ") total $" + (int) getTotal();
    }
}
