package modelo;

// Administrador del cafe.

public class Administrador extends Usuario {

    private int nivelAcceso;

    public Administrador(int id, String nombre, String login, String password) {
        super(id, nombre, login, password);
        this.nivelAcceso = 1;
    }

    public int getNivelAcceso() { return nivelAcceso; }
    public void setNivelAcceso(int nivelAcceso) { this.nivelAcceso = nivelAcceso; }

    public String getRol() { return "Administrador"; }
}
