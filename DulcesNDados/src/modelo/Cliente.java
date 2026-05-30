package modelo;

import java.util.ArrayList;

//Cliente del cafe.
public class Cliente extends Usuario {

    private int puntosFidelidad;
    private ArrayList<Venta> historialCompras;

    public Cliente(int id, String nombre, String login, String password) {
        super(id, nombre, login, password);
        this.puntosFidelidad = 0;
        this.historialCompras = new ArrayList<Venta>();
    }

    public void acumularPuntos(int puntos) {
        this.puntosFidelidad = this.puntosFidelidad + puntos;
    }

    public void redimirPuntos(int puntos) {
        if (puntos <= puntosFidelidad) {
            this.puntosFidelidad = this.puntosFidelidad - puntos;
        }
    }

    public void registrarCompra(Venta venta) {
        historialCompras.add(venta);
    }

    public int getPuntosFidelidad() { return puntosFidelidad; }
    public ArrayList<Venta> getHistorialCompras() { return historialCompras; }

    public String getRol() { return "Cliente"; }
}
