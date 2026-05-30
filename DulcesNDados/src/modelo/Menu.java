package modelo;

import java.io.Serializable;
import java.util.ArrayList;

//menu del cafe: agrupa los platillos (bebidas y pasteleria) y separa los
// aprobados de las sugerencias pendientes.
public class Menu implements Serializable {

    private ArrayList<Platillo> platillos;

    public Menu() {
        platillos = new ArrayList<Platillo>();
    }

    public void agregarPlatillo(Platillo platillo) {
        platillos.add(platillo);
    }

    public Platillo buscarPlatillo(int id) {
        for (int i = 0; i < platillos.size(); i++) {
            if (platillos.get(i).getId() == id) {
                return platillos.get(i);
            }
        }
        return null;
    }

    public ArrayList<Platillo> getAprobados() {
        ArrayList<Platillo> lista = new ArrayList<Platillo>();
        for (int i = 0; i < platillos.size(); i++) {
            if (platillos.get(i).isAprobado()) {
                lista.add(platillos.get(i));
            }
        }
        return lista;
    }

    public ArrayList<Platillo> getSugerencias() {
        ArrayList<Platillo> lista = new ArrayList<Platillo>();
        for (int i = 0; i < platillos.size(); i++) {
            if (!platillos.get(i).isAprobado()) {
                lista.add(platillos.get(i));
            }
        }
        return lista;
    }

    public ArrayList<Platillo> getPlatillos() { return platillos; }
}
