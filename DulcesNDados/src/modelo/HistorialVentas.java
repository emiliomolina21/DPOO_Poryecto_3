package modelo;

import java.io.Serializable;
import java.util.ArrayList;

//Historial de todas las ventas del cafe (juegos y cafe). Guarda la lista y
//calcula los totales para los reportes.

public class HistorialVentas implements Serializable {

    private ArrayList<Venta> ventas;

    public HistorialVentas() {
        ventas = new ArrayList<Venta>();
    }

    public void agregarVenta(Venta venta) {
        ventas.add(venta);
    }

    public double totalPorTipo(String tipo) {
        double total = 0;
        for (int i = 0; i < ventas.size(); i++) {
            if (ventas.get(i).getTipo().equals(tipo)) {
                total = total + ventas.get(i).getTotal();
            }
        }
        return total;
    }

    public double totalImpuestosPorTipo(String tipo) {
        double total = 0;
        for (int i = 0; i < ventas.size(); i++) {
            if (ventas.get(i).getTipo().equals(tipo)) {
                total = total + ventas.get(i).getImpuesto();
            }
        }
        return total;
    }

    public double totalPropinas() {
        double total = 0;
        for (int i = 0; i < ventas.size(); i++) {
            total = total + ventas.get(i).getPropina();
        }
        return total;
    }

    public ArrayList<Venta> getVentas() {
        return ventas;
    }
}
