package modelo;

import java.io.Serializable;


public class Turno implements Serializable {

    private String dia;
    private Empleado empleado;

    public Turno(String dia, Empleado empleado) {
        this.dia = dia;
        this.empleado = empleado;
    }

    public String getDia() { return dia; }
    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado empleado) { this.empleado = empleado; }

    public String toString() {
        return empleado.getNombre() + " (" + empleado.getRol() + ") - " + dia;
    }
}
