package modelo;

import java.util.ArrayList;

//producto de pasteleria.
public class Pasteleria extends Platillo {

    private ArrayList<String> alergenos;

    public Pasteleria(int id, String nombre, double precio) {
        super(id, nombre, precio);
        this.alergenos = new ArrayList<String>();
    }

    public String getTipo() { return "PASTELERIA"; }

    public void agregarAlergeno(String alergeno) {
        alergenos.add(alergeno);
    }

    public ArrayList<String> getAlergenos() { return alergenos; }
}
