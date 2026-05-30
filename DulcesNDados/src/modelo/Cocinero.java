package modelo;

// Cocinero: empleado que prepara los platillos.

public class Cocinero extends Empleado {

    private String especialidad;

    public Cocinero(int id, String nombre, String login, String password) {
        super(id, nombre, login, password);
        this.especialidad = "";
    }

    public String getTipo() { return "COCINERO"; }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
}
