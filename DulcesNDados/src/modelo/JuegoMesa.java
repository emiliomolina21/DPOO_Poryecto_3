package modelo;

import java.io.Serializable;

/**
 * Definicion de un juego de mesa (la "ficha" del juego). No guarda copias ni
 * precios: de eso se encargan JuegoPrestamo (para el prestamo) y JuegoVenta
 * (para la venta), tal como en el diagrama UML.
 */
public class JuegoMesa implements Serializable {

    private int id;
    private String nombre;
    private int anioPublicacion;
    private String empresa;
    private int minJugadores;
    private int maxJugadores;
    private int edadMinima;
    private String categoria;   // "CARTAS", "TABLERO" o "ACCION"
    private boolean esDificil;

    public JuegoMesa(int id, String nombre, int anioPublicacion, String empresa, int minJugadores,
                     int maxJugadores, int edadMinima, String categoria, boolean esDificil) {
        this.id = id;
        this.nombre = nombre;
        this.anioPublicacion = anioPublicacion;
        this.empresa = empresa;
        this.minJugadores = minJugadores;
        this.maxJugadores = maxJugadores;
        this.edadMinima = edadMinima;
        this.categoria = categoria;
        this.esDificil = esDificil;
    }

    /**
     * El juego sirve para la mesa si el numero de personas esta en el rango y la
     * edad minima es compatible con quienes hay en la mesa.
     */
    public boolean esAdecuadoParaMesa(Mesa mesa) {
        if (mesa.getNumeroPersonas() < minJugadores || mesa.getNumeroPersonas() > maxJugadores) {
            return false;
        }
        if (mesa.isTieneMenoresEdad() && edadMinima >= 18) {
            return false;
        }
        if (mesa.isTieneNinos() && edadMinima > 7) {
            return false;
        }
        return true;
    }

    public boolean esDeAccion() {
        return categoria.equals("ACCION");
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public int getAnioPublicacion() { return anioPublicacion; }
    public String getEmpresa() { return empresa; }
    public int getMinJugadores() { return minJugadores; }
    public int getMaxJugadores() { return maxJugadores; }
    public int getEdadMinima() { return edadMinima; }
    public String getCategoria() { return categoria; }
    public boolean isEsDificil() { return esDificil; }

    public String toString() {
        return nombre + " [" + categoria + "] " + minJugadores + "-" + maxJugadores
                + " jugadores, edad " + edadMinima + "+" + (esDificil ? " (dificil)" : "");
    }
}
