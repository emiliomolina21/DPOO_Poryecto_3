package modelo;


//Bebida del menu. 

public class Bebidas extends Platillo {

    private boolean esAlcoholica;
    private boolean esCaliente;

    public Bebidas(int id, String nombre, double precio, boolean esAlcoholica, boolean esCaliente) {
        super(id, nombre, precio);
        this.esAlcoholica = esAlcoholica;
        this.esCaliente = esCaliente;
    }

    public String getTipo() { return "BEBIDA"; }

    public boolean esCaliente() { return esCaliente; }
    public boolean esAlcoholica() { return esAlcoholica; }

    public boolean sePuedeDespacharA(Mesa mesa) {
        if (mesa == null) {
            return true;
        }
        if (esAlcoholica && mesa.isTieneMenoresEdad()) {
            return false;
        }
        if (esCaliente && mesa.tieneJuegoDeAccion()) {
            return false;
        }
        return true;
    }
}
