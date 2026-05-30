package modelo;

import java.io.Serializable;
import java.util.ArrayList;

// Torneo de un juego. Clase base abstracta: en la practica es un TorneoAmistoso o un TorneoCompetitivo. 
public abstract class Torneo implements Serializable {

    public static final int MAX_CUPOS_POR_USUARIO = 3;

    private int id;
    private JuegoMesa juego;
    private String dia;
    private int cuposTotales;
    private int cuposReservadosFanatico;
    private ArrayList<InscripcionTorneo> inscripciones;
    private Usuario ganador;

    public Torneo(int id, JuegoMesa juego, String dia, int cuposTotales) {
        this.id = id;
        this.juego = juego;
        this.dia = dia;
        this.cuposTotales = cuposTotales;
        this.cuposReservadosFanatico = (int) Math.ceil(cuposTotales * 0.20);
        this.inscripciones = new ArrayList<InscripcionTorneo>();
        this.ganador = null;
    }

    // "AMISTOSO" o "COMPETITIVO". */
    public abstract String getTipo();

    // Entrega el premio al ganador y devuelve un mensaje describiendolo. */
    public abstract String otorgarPremio(Usuario ganador);

    public InscripcionTorneo buscarInscripcion(Usuario u) {
        for (int i = 0; i < inscripciones.size(); i++) {
            if (inscripciones.get(i).getUsuario().getId() == u.getId()) {
                return inscripciones.get(i);
            }
        }
        return null;
    }

    public int cuposDeUsuario(Usuario u) {
        InscripcionTorneo ins = buscarInscripcion(u);
        return ins == null ? 0 : ins.getTotalCupos();
    }

    public int cuposFanaticoTomados() {
        int n = 0;
        for (int i = 0; i < inscripciones.size(); i++) {
            n = n + inscripciones.get(i).getCuposFanatico();
        }
        return n;
    }

    public int cuposRegularTomados() {
        int n = 0;
        for (int i = 0; i < inscripciones.size(); i++) {
            n = n + inscripciones.get(i).getCuposRegular();
        }
        return n;
    }

    public int cuposTomados() {
        return cuposFanaticoTomados() + cuposRegularTomados();
    }

    public int cuposLibres() {
        return cuposTotales - cuposTomados();
    }

    public int cuposReservaFanaticoLibres() {
        int libres = cuposReservadosFanatico - cuposFanaticoTomados();
        return libres > 0 ? libres : 0;
    }

    public int cuposRegularesLibres() {
        int regularesTotales = cuposTotales - cuposReservadosFanatico;
        int libres = regularesTotales - cuposRegularTomados();
        return libres > 0 ? libres : 0;
    }

    // Inscribe a un usuario. Devuelve true si se pudo. */
    public boolean inscribir(Usuario u, int n, boolean esFanatico) {
        InscripcionTorneo ins = buscarInscripcion(u);
        int yaTiene = (ins == null) ? 0 : ins.getTotalCupos();
        if (yaTiene + n > MAX_CUPOS_POR_USUARIO) {
            return false;
        }
        if (n > cuposLibres()) {
            return false;
        }
        // Los fanaticos usan primero su reserva; si se acaba, pasan a cupos regulares.
        int desdeFanatico = 0;
        int desdeRegular;
        if (esFanatico) {
            desdeFanatico = Math.min(n, cuposReservaFanaticoLibres());
            desdeRegular = n - desdeFanatico;
        } else {
            desdeRegular = n;
        }
        if (desdeRegular > cuposRegularesLibres()) {
            return false;
        }
        if (ins == null) {
            ins = new InscripcionTorneo(u);
            inscripciones.add(ins);
        }
        ins.agregarFanatico(desdeFanatico);
        ins.agregarRegular(desdeRegular);
        return true;
    }

    // Agrega una inscripcion ya construida (se usa al cargar desde el archivo). 
    public void agregarInscripcion(InscripcionTorneo inscripcion) {
        inscripciones.add(inscripcion);
    }

    public boolean desinscribir(Usuario u) {
        InscripcionTorneo ins = buscarInscripcion(u);
        if (ins == null) {
            return false;
        }
        inscripciones.remove(ins);
        return true;
    }

    public int getId() { return id; }
    public JuegoMesa getJuego() { return juego; }
    public String getDia() { return dia; }
    public int getCuposTotales() { return cuposTotales; }
    public int getCuposReservadosFanatico() { return cuposReservadosFanatico; }
    public ArrayList<InscripcionTorneo> getInscripciones() { return inscripciones; }
    public Usuario getGanador() { return ganador; }
    public void setGanador(Usuario ganador) { this.ganador = ganador; }

    public String toString() {
        return "Torneo #" + id + " [" + getTipo() + "] de " + juego.getNombre()
                + " | dia " + dia + " | cupos " + cuposTomados() + "/" + cuposTotales
                + (ganador != null ? " | ganador: " + ganador.getNombre() : "");
    }
}
