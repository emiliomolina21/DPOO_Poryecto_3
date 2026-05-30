package modelo;

import java.util.ArrayList;

//mesero: empleado que atiende las mesas y conoce ciertos juegos
public class Mesero extends Empleado {

    private ArrayList<JuegoMesa> juegosQueConoce;

    public Mesero(int id, String nombre, String login, String password) {
        super(id, nombre, login, password);
        this.juegosQueConoce = new ArrayList<JuegoMesa>();
    }

    public String getTipo() { return "MESERO"; }

    public void aprenderJuego(JuegoMesa juego) {
        if (!juegosQueConoce.contains(juego)) {
            juegosQueConoce.add(juego);
        }
    }

    public boolean conoce(JuegoMesa juego) {
        return juegosQueConoce.contains(juego);
    }

    public ArrayList<JuegoMesa> getJuegosQueConoce() { return juegosQueConoce; }
}
