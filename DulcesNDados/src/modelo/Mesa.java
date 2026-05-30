package modelo;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Mesa del cafe. Nombres segun el UML: numeroPersonas, tieneNinos y
 * tieneMenoresEdad. Guarda los juegos en uso para la regla de bebida caliente
 * con juegos de accion.
 */
public class Mesa implements Serializable {

    private int id;
    private int numeroPersonas;
    private boolean tieneNinos;
    private boolean tieneMenoresEdad;
    private boolean ocupada;
    private boolean bebidaCalienteActiva;
    private ArrayList<JuegoPrestamo> juegosEnUso;

    public Mesa(int id) {
        this.id = id;
        this.numeroPersonas = 0;
        this.tieneNinos = false;
        this.tieneMenoresEdad = false;
        this.ocupada = false;
        this.bebidaCalienteActiva = false;
        this.juegosEnUso = new ArrayList<JuegoPrestamo>();
    }

    public void ocupar(int numeroPersonas, boolean tieneNinos, boolean tieneMenoresEdad) {
        this.numeroPersonas = numeroPersonas;
        this.tieneNinos = tieneNinos;
        this.tieneMenoresEdad = tieneMenoresEdad;
        this.ocupada = true;
    }

    public void liberar() {
        this.ocupada = false;
        this.bebidaCalienteActiva = false;
        this.juegosEnUso.clear();
    }

    public void agregarJuego(JuegoPrestamo juego) {
        juegosEnUso.add(juego);
    }

    public void quitarJuego(JuegoPrestamo juego) {
        juegosEnUso.remove(juego);
    }

    public boolean tieneJuegoDeAccion() {
        for (int i = 0; i < juegosEnUso.size(); i++) {
            if (juegosEnUso.get(i).esDeAccion()) {
                return true;
            }
        }
        return false;
    }

    public int getId() 
    { return id; }

    public int getNumeroPersonas() 
    { return numeroPersonas; }

    public boolean isTieneNinos() 
    { return tieneNinos; }

    public boolean isTieneMenoresEdad() 
    { return tieneMenoresEdad; }

    public boolean isOcupada() 
    { return ocupada; }
    
    public boolean isBebidaCalienteActiva() 
    { return bebidaCalienteActiva; }
    public void setBebidaCalienteActiva(boolean v) { this.bebidaCalienteActiva = v; }
    public ArrayList<JuegoPrestamo> getJuegosEnUso() { return juegosEnUso; }

    public String toString() {
        return "Mesa #" + id + " - " + numeroPersonas + " personas"
                + (ocupada ? " (ocupada)" : " (libre)")
                + (tieneMenoresEdad ? " [menores]" : "")
                + (tieneNinos ? " [ninos]" : "");
    }
}
