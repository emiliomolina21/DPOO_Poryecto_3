package modelo;

import java.io.Serializable;

/**
 * Un juego dentro del inventario de PRESTAMO. Apunta a su definicion (JuegoMesa)
 * y maneja las copias, el estado y cuantas veces se ha prestado.
 */
public class JuegoPrestamo implements Serializable {

    private JuegoMesa juego;
    private String estado;          // "NUEVO", "BUENO", "FALTA_PIEZA", "DESAPARECIDO"
    private int copiasTotales;
    private int copiasDisponibles;
    private int vecesPrestado;

    public JuegoPrestamo(JuegoMesa juego, int copias, String estado) {
        this.juego = juego;
        this.copiasTotales = copias;
        this.copiasDisponibles = copias;
        this.estado = estado;
        this.vecesPrestado = 0;
    }

    public boolean estaDisponible() {
        return copiasDisponibles > 0 && !estado.equals("DESAPARECIDO");
    }

    public void registrarPrestamo() {
        if (copiasDisponibles > 0) {
            copiasDisponibles = copiasDisponibles - 1;
            vecesPrestado = vecesPrestado + 1;
        }
    }

    public void registrarDevolucion() {
        if (copiasDisponibles < copiasTotales) {
            copiasDisponibles = copiasDisponibles + 1;
        }
    }

    public void agregarCopias(int n) {
        copiasTotales = copiasTotales + n;
        copiasDisponibles = copiasDisponibles + n;
    }

    /** Restablece el estado exacto al cargar desde el archivo. */
    public void restaurar(int copiasTotales, int copiasDisponibles, int vecesPrestado, String estado) {
        this.copiasTotales = copiasTotales;
        this.copiasDisponibles = copiasDisponibles;
        this.vecesPrestado = vecesPrestado;
        this.estado = estado;
    }

    /** Delega en la definicion del juego. */
    public boolean esAdecuadoParaMesa(Mesa mesa) {
        return juego.esAdecuadoParaMesa(mesa);
    }

    public String getNombre() { return juego.getNombre(); }
    public boolean esDeAccion() { return juego.esDeAccion(); }
    public boolean esDificil() { return juego.isEsDificil(); }

    public JuegoMesa getJuego() { return juego; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public int getCopiasTotales() { return copiasTotales; }
    public int getCopiasDisponibles() { return copiasDisponibles; }
    public int getVecesPrestado() { return vecesPrestado; }

    public String toString() {
        return juego.getNombre() + " - prestamo " + copiasDisponibles + "/" + copiasTotales
                + " (" + estado + ", prestado " + vecesPrestado + " veces)";
    }
}
