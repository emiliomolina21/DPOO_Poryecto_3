package modelo;

import java.util.ArrayList;

// empleado del cafe: puede ser cocinero o mesero

public abstract class Empleado extends Usuario {

    private String codigoDescuento;
    private ArrayList<String> turnos;

    public Empleado(int id, String nombre, String login, String password) {
        super(id, nombre, login, password);
        this.codigoDescuento = "DESC-" + login.toUpperCase();
        this.turnos = new ArrayList<String>();
    }

    
    public abstract String getTipo();

    public boolean esCocinero() { return getTipo().equals("COCINERO"); }
    public boolean esMesero() { return getTipo().equals("MESERO"); }

    public void agregarTurno(String dia) {
        if (!turnos.contains(dia)) {
            turnos.add(dia);
        }
    }

    public void quitarTurno(String dia) {
        turnos.remove(dia);
    }

    public boolean tieneTurnoEnDia(String dia) {
        return turnos.contains(dia);
    }

    public String getCodigoDescuento() { return codigoDescuento; }
    public ArrayList<String> getTurnos() { return turnos; }

    public String getRol() { return getTipo().equals("COCINERO") ? "Cocinero" : "Mesero"; }
}
