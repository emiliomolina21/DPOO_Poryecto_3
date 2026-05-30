package modelo;

import java.io.Serializable;

//Platillo del menu. Clase base abstracta
 
//Nota: 'aprobado' y 'sugeridoPor' se agregaron para cumplir 
// el requisito de que un empleado pueda sugerir platillos y el administrador los apruebe.

public abstract class Platillo implements Serializable {

    private int id;
    private String nombre;
    private double precio;
    private boolean aprobado;
    private Empleado sugeridoPor;

    public Platillo(int id, String nombre, double precio) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.aprobado = true;
        this.sugeridoPor = null;
    }

    
    public abstract String getTipo();

    
    public boolean sePuedeDespacharA(Mesa mesa) {
        return true;
    }

    public boolean esCaliente() { return false; }
    public boolean esAlcoholica() { return false; }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public boolean isAprobado() { return aprobado; }
    public void setAprobado(boolean v) { this.aprobado = v; }
    public Empleado getSugeridoPor() { return sugeridoPor; }
    public void setSugeridoPor(Empleado e) { this.sugeridoPor = e; }

    public String toString() {
        return nombre + " ($" + (int) precio + ") [" + getTipo() + "]"
                + (aprobado ? "" : " (pendiente)");
    }
}
