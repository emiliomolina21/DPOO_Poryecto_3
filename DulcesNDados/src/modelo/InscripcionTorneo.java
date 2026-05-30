package modelo;

import java.io.Serializable;

//Inscripcion de un usuario a un torneo. Separa los cupos que tomo de la reserva

public class InscripcionTorneo implements Serializable {

    private Usuario usuario;
    private int cuposFanatico;
    private int cuposRegular;

    public InscripcionTorneo(Usuario usuario) {
        this.usuario = usuario;
        this.cuposFanatico = 0;
        this.cuposRegular = 0;
    }

    public int getTotalCupos() {
        return cuposFanatico + cuposRegular;
    }

    public void agregarFanatico(int n) { this.cuposFanatico = this.cuposFanatico + n; }
    public void agregarRegular(int n) { this.cuposRegular = this.cuposRegular + n; }

    public Usuario getUsuario() { return usuario; }
    public int getCuposFanatico() { return cuposFanatico; }
    public int getCuposRegular() { return cuposRegular; }

    public String toString() {
        return usuario.getNombre() + ": " + getTotalCupos() + " cupos";
    }
}
