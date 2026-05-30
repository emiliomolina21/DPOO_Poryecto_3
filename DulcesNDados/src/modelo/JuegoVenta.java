package modelo;

import java.io.Serializable;

/**
 * Un juego dentro del inventario de VENTA. Apunta a su definicion (JuegoMesa) y
 * maneja el precio y el stock disponible para vender.
 */
public class JuegoVenta implements Serializable {

    private JuegoMesa juego;
    private double precio;
    private int stock;

    public JuegoVenta(JuegoMesa juego, double precio, int stock) {
        this.juego = juego;
        this.precio = precio;
        this.stock = stock;
    }

    public boolean hayStock(int cantidad) {
        return stock >= cantidad;
    }

    public void vender(int cantidad) {
        if (stock >= cantidad) {
            stock = stock - cantidad;
        }
    }

    public void reabastecer(int n) {
        stock = stock + n;
    }

    public String getNombre() { return juego.getNombre(); }

    public JuegoMesa getJuego() { return juego; }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
    public int getStock() { return stock; }

    public String toString() {
        return juego.getNombre() + " - venta $" + (int) precio + " (stock " + stock + ")";
    }
}
