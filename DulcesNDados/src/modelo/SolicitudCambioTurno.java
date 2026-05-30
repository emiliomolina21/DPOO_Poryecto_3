package modelo;

import java.io.Serializable;

/**
 * Solicitud de un empleado para cambiar su turno de un dia a otro. El
 * administrador la aprueba o la rechaza. Campos segun el UML: estado,
 * turnoOriginal y turnoNuevo (los dias).
 */
public class SolicitudCambioTurno implements Serializable {

    private int id;
    private Empleado solicitante;
    private String turnoOriginal;
    private String turnoNuevo;
    private String estado;       // solo tiene tres posibilidades"PENDIENTE", "APROBADA", "RECHAZADA"

    public SolicitudCambioTurno(int id, Empleado solicitante, String turnoOriginal, String turnoNuevo) {
        this.id = id;
        this.solicitante = solicitante;
        this.turnoOriginal = turnoOriginal;
        this.turnoNuevo = turnoNuevo;
        this.estado = "PENDIENTE";
    }

    public int getId() { return id; }
    public Empleado getSolicitante() { return solicitante; }
    public String getTurnoOriginal() { return turnoOriginal; }
    public String getTurnoNuevo() { return turnoNuevo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String toString() {
        return "Solicitud #" + id + " de " + solicitante.getNombre() + " - cambiar "
                + turnoOriginal + " por " + turnoNuevo + " (" + estado + ")";
    }
}
