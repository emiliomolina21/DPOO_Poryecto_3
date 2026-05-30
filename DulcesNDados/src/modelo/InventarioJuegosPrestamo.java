package modelo;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Inventario de los juegos disponibles para PRESTAMO. Igual que en la version
 * original del proyecto, agrupa la lista y ofrece buscar por nombre.
 */
public class InventarioJuegosPrestamo implements Serializable {

    private ArrayList<JuegoPrestamo> juegos;

    public InventarioJuegosPrestamo() {
        juegos = new ArrayList<JuegoPrestamo>();
    }

    public void agregarJuego(JuegoPrestamo juego) {
        juegos.add(juego);
    }

    public JuegoPrestamo buscarJuego(String nombre) {
        for (int i = 0; i < juegos.size(); i++) {
            if (juegos.get(i).getNombre().equalsIgnoreCase(nombre)) {
                return juegos.get(i);
            }
        }
        return null;
    }

    public ArrayList<JuegoPrestamo> getJuegos() {
        return juegos;
    }
}
