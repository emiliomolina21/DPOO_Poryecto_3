package modelo;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Inventario de los juegos disponibles para VENTA.
 */
public class InventarioJuegosVenta implements Serializable {

    private ArrayList<JuegoVenta> juegos;

    public InventarioJuegosVenta() {
        juegos = new ArrayList<JuegoVenta>();
    }

    public void agregarJuego(JuegoVenta juego) {
        juegos.add(juego);
    }

    public JuegoVenta buscarJuego(String nombre) {
        for (int i = 0; i < juegos.size(); i++) {
            if (juegos.get(i).getNombre().equalsIgnoreCase(nombre)) {
                return juegos.get(i);
            }
        }
        return null;
    }

    public ArrayList<JuegoVenta> getJuegos() {
        return juegos;
    }
}
