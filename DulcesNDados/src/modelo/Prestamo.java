package modelo;

import java.io.Serializable;
import java.util.Date;


// Prestamo de UN juego (JuegoPrestamo) a un usuario en una mesa. Igual que en la
// version original, maneja un solo juego; el limite de 2 por persona se controla
// contando los prestamos activos. 
public class Prestamo implements Serializable {

    private int id;
    private Usuario usuario;
    private Mesa mesa;          // puede ser null si un empleado presta fuera de turno
    private JuegoPrestamo juego;
    private Date fechaInicio;
    private Date fechaFin;
    private boolean advertenciaDificultad;
    private boolean activo;

    public Prestamo(int id, Usuario usuario, Mesa mesa, JuegoPrestamo juego) {
        this.id = id;
        this.usuario = usuario;
        this.mesa = mesa;
        this.juego = juego;
        this.fechaInicio = new Date();
        this.fechaFin = null;
        this.advertenciaDificultad = false;
        this.activo = true;
    }

    public void cerrar() {
        this.activo = false;
        this.fechaFin = new Date();
    }

    public int getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Mesa getMesa() { return mesa; }
    public JuegoPrestamo getJuego() { return juego; }
    public Date getFechaInicio() { return fechaInicio; }
    public Date getFechaFin() { return fechaFin; }
    public boolean isActivo() { return activo; }
    public boolean isAdvertenciaDificultad() { return advertenciaDificultad; }
    public void setAdvertenciaDificultad(boolean v) { this.advertenciaDificultad = v; }

    public String toString() {
        return "Prestamo #" + id + " - " + juego.getNombre() + " a " + usuario.getNombre()
                + (mesa != null ? " en mesa #" + mesa.getId() : "")
                + (activo ? " (activo)" : " (devuelto)");
    }
}
