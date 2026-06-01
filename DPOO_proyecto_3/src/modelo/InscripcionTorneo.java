package modelo;


public class InscripcionTorneo {

    private Usuario usuario;
    private int cantidad;

    public InscripcionTorneo(Usuario usuario, int cantidad) {
        this.usuario = usuario;
        this.cantidad = cantidad;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public int getCantidad() {
        return cantidad;
    }
}
