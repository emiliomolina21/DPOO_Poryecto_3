package modelo;

import java.time.LocalDate;
import java.util.ArrayList;

public abstract class Torneo {

    protected String id;
    protected JuegoMesa juego;
    protected int cuposMaximos;
    protected int cuposOcupados;
    protected int cuposFanaticos;
    protected int cuposFanaticosOcupados;
    protected LocalDate fecha;

    protected ArrayList<InscripcionTorneo> inscripciones;
    
    
    public int getCuposMaximos() {
        return cuposMaximos;
    }

    public int getCuposOcupados() {
        return cuposOcupados;
    }

    public void setCuposOcupados(int cuposOcupados) {
        this.cuposOcupados = cuposOcupados;
    }

    public int getCuposFanaticos() {
        return cuposFanaticos;
    }

    public int getCuposFanaticosOcupados() {
        return cuposFanaticosOcupados;
    }

    public void setCuposFanaticosOcupados(int cuposFanaticosOcupados) {
        this.cuposFanaticosOcupados = cuposFanaticosOcupados;
    }
    public Torneo(String id, JuegoMesa juego, int cuposMaximos, LocalDate fecha) {
        this.id = id;
        this.juego = juego;
        this.cuposMaximos = cuposMaximos;
        this.fecha = fecha;
        this.inscripciones = new ArrayList<>();

        this.cuposOcupados = 0;
        this.cuposFanaticosOcupados = 0;
        this.cuposFanaticos = (int) Math.ceil(cuposMaximos * 0.2);
    }

    public String getId() { return id; }
    public JuegoMesa getJuego() { return juego; }
    public LocalDate getFecha() { return fecha; }
    public ArrayList<InscripcionTorneo> getInscripciones() { return inscripciones; }

    public abstract void otorgarPremio(Usuario ganador);
}
