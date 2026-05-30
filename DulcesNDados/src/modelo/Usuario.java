package modelo;

import java.io.Serializable;
import java.util.ArrayList;

// Clase base de todos los usuarios del sistema (cliente, empleado y administrador.
public class Usuario implements Serializable {

    private int id;
    private String nombre;
    private String login;
    private String password;
    private ArrayList<JuegoMesa> favoritos;
    // Bono de descuento ganado en torneos amistosos (0 si no tiene). Se usa una vez.
    private double bonoDescuento;

    public Usuario(int id, String nombre, String login, String password) {
        this.id = id;
        this.nombre = nombre;
        this.login = login;
        this.password = password;
        this.favoritos = new ArrayList<JuegoMesa>();
        this.bonoDescuento = 0;
    }

    public boolean autenticar(String login, String password) {
        return this.login.equals(login) && this.password.equals(password);
    }

    public void agregarFavorito(JuegoMesa juego) {
        if (!favoritos.contains(juego)) {
            favoritos.add(juego);
        }
    }

    public boolean esFanaticoDe(JuegoMesa juego) {
        return favoritos.contains(juego);
    }

    // Rol del usuario. Las subclases lo sobreescriben. 
    public String getRol() {
        return "Usuario";
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getLogin() { return login; }
    public String getPassword() { return password; }
    public ArrayList<JuegoMesa> getFavoritos() { return favoritos; }

    public double getBonoDescuento() { return bonoDescuento; }
    public void setBonoDescuento(double bono) { this.bonoDescuento = bono; }
    public boolean tieneBono() { return bonoDescuento > 0; }

    public String toString() {
        return getRol() + " #" + id + " - " + nombre + " (login: " + login + ")";
    }
}
