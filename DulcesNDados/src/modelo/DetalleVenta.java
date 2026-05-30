package modelo;

import java.io.Serializable;

// Una linea de una venta: que se vendio, cuanto y a que precio unitario. 
public class DetalleVenta implements Serializable {

    private String descripcion;
    private int cantidad;
    private double precioUnitario;

    public DetalleVenta(String descripcion, int cantidad, double precioUnitario) {
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public double getSubtotal() {
        return cantidad * precioUnitario;
    }

    public String getDescripcion() { return descripcion; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }

    public String toString() {
        return cantidad + " x " + descripcion + " = $" + (int) getSubtotal();
    }
}
