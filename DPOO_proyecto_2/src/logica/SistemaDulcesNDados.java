package logica;

import java.util.ArrayList;
import modelo.Cliente;
import modelo.InventarioPrestamosJuego;
import modelo.JuegoMesa;
import modelo.Mesa;
import modelo.Prestamo;
import modelo.Torneo;
import modelo.TorneoAmistoso;
import modelo.TorneoCompetitivo;
import modelo.InscripcionTorneo;
import modelo.Usuario;


public class SistemaDulcesNDados {

    private ArrayList<Cliente> clientes;
    private ArrayList<Mesa> mesas;
    private ArrayList<Prestamo> prestamos;
    private InventarioPrestamosJuego inventarioPrestamosJuego;
    
    private ArrayList<Torneo> torneos = new ArrayList<>();
    
    
    public void crearTorneo(String tipo, String nombreJuego, int cupos, String fecha) {

        JuegoMesa juego = inventarioPrestamosJuego.buscarJuego(nombreJuego);

        if (juego == null) {
            System.out.println("Juego no existe");
            return;
        }

        Torneo t;

        if (tipo.equalsIgnoreCase("amistoso")) {
            t = new TorneoAmistoso("T" + torneos.size(), juego, cupos,
                    java.time.LocalDate.parse(fecha));
        } else {
            t = new TorneoCompetitivo("T" + torneos.size(), juego, cupos,
                    java.time.LocalDate.parse(fecha), 10000);
        }

        torneos.add(t);
        System.out.println("Torneo creado");
    }
    
    
    public void inscribirseTorneo(int idUsuario, String torneoId, int cantidad) {

        Usuario u = buscarCliente(idUsuario);
        Torneo t = null;

        for (Torneo tor : torneos) {
            if (tor.getId().equals(torneoId)) {
                t = tor;
            }
        }

        if (u == null || t == null) {
            System.out.println("Error en usuario o torneo");
            return;
        }

        if (cantidad > 3) {
            System.out.println("Maximo 3 participantes");
            return;
        }

        boolean fanatico = u.getJuegosFavoritos().contains(t.getJuego());

        if (fanatico && t.getCuposFanaticosOcupados() < t.getCuposFanaticos()) {

            t.setCuposFanaticosOcupados(
                t.getCuposFanaticosOcupados() + cantidad
            );

        } else {

            if (t.getCuposOcupados() + cantidad > t.getCuposMaximos()) {
                System.out.println("No hay cupos");
                return;
            }

            t.setCuposOcupados(
                t.getCuposOcupados() + cantidad
            );
        }

        t.getInscripciones().add(new InscripcionTorneo(u, cantidad));
        System.out.println("Inscripcion exitosa");
    }
    
    
    public void desinscribirseTorneo(int idUsuario, String torneoId) {

        Torneo t = null;

        for (Torneo tor : torneos) {
            if (tor.getId().equals(torneoId)) {
                t = tor;
            }
        }

        if (t == null) {
            System.out.println("Torneo no existe");
            return;
        }

      
        final Torneo torneoFinal = t;

        torneoFinal.getInscripciones().removeIf(ins -> {
            if (ins.getUsuario().getId() == idUsuario) {

                boolean fanatico = ins.getUsuario()
                    .getJuegosFavoritos()
                    .contains(torneoFinal.getJuego());

                if (fanatico) {
                    torneoFinal.setCuposFanaticosOcupados(
                        torneoFinal.getCuposFanaticosOcupados() - ins.getCantidad()
                    );
                } else {
                    torneoFinal.setCuposOcupados(
                        torneoFinal.getCuposOcupados() - ins.getCantidad()
                    );
                }

                return true;
            }
            return false;
        });

        System.out.println("Desinscripcion completa");
    }
    
    
    public SistemaDulcesNDados() {
        clientes = new ArrayList<Cliente>();
        mesas = new ArrayList<Mesa>();
        prestamos = new ArrayList<Prestamo>();
        inventarioPrestamosJuego = new InventarioPrestamosJuego();
    }

    public void agregarCliente(Cliente cliente) {
        clientes.add(cliente);
    }

    public void agregarJuegoPrestamo(JuegoMesa juego) {
        inventarioPrestamosJuego.agregarJuego(juego);
    }

    public void mostrarJuegos() {
        inventarioPrestamosJuego.mostrarJuegos();
    }

    public void crearMesa(int cantidad, boolean tieneJovencitos, boolean tieneMenores) {
        int nuevoId = mesas.size() + 1;
        Mesa nuevaMesa = new Mesa(nuevoId, cantidad, tieneJovencitos, tieneMenores);
        mesas.add(nuevaMesa);

        System.out.println("Mesa creada correctamente con id " + nuevoId);
    }

    public void mostrarMesas() {
        if (mesas.size() == 0) {
            System.out.println("No hay mesas registradas");
        } 
        else {
            for (int i = 0; i < mesas.size(); i++) {
                System.out.println(mesas.get(i));
            }
        }
    }

    public Cliente buscarCliente(int idCliente) {
        for (int i = 0; i < clientes.size(); i++) {
            Cliente clienteActual = clientes.get(i);

            if (clienteActual.getId() == idCliente) {
                return clienteActual;
            }
        }
        return null;
    }

    public Mesa buscarMesa(int idMesa) {
        for (int i = 0; i < mesas.size(); i++) {
            Mesa mesaActual = mesas.get(i);

            if (mesaActual.getId() == idMesa) {
                return mesaActual;
            }
        }
        return null;
    }

    public Prestamo buscarPrestamoPorJuego(String nombreJuego) {
        for (int i = 0; i < prestamos.size(); i++) {
            Prestamo prestamoActual = prestamos.get(i);

            if (prestamoActual.getJuego().getNombre().equalsIgnoreCase(nombreJuego)) {
                return prestamoActual;
            }
        }
        return null;
    }

    public int contarPrestamosActivosCliente(int idCliente) {
        int cantidadPrestamos = 0;

        for (int i = 0; i < prestamos.size(); i++) {
            Prestamo prestamoActual = prestamos.get(i);

            if (prestamoActual.getCliente().getId() == idCliente &&
                !prestamoActual.getJuego().estaDisponible()) {
                cantidadPrestamos++;
            }
        }

        return cantidadPrestamos;
    }

    public void prestarJuego(int idCliente, int idMesa, String nombreJuego) {
        Cliente cliente = buscarCliente(idCliente);
        Mesa mesa = buscarMesa(idMesa);
        JuegoMesa juego = inventarioPrestamosJuego.buscarJuego(nombreJuego);

        if (cliente == null) {
            System.out.println("No hay ningun cliente");
            return;
        }

        if (mesa == null) {
            System.out.println("No hay ninguna mesa");
            return;
        }

        if (juego == null) {
            System.out.println("No hay ningun juego");
            return;
        }

        if (!juego.estaDisponible()) {
            System.out.println("No esta el juego disponible en este momento");
            return;
        }

        if (!juego.esAdecuadoParaMesa(mesa)) {
            System.out.println("El juego no se puede usar");
            return;
        }

        if (contarPrestamosActivosCliente(idCliente) >= 2) {
            System.out.println("Ya se le presto el maximo de juegos al cliente");
            return;
        }

        Prestamo nuevoPrestamo = new Prestamo(cliente, mesa, juego);
        prestamos.add(nuevoPrestamo);
        juego.registrarPrestamo();

        System.out.println("Se ha hecho el prestamo correctamente");
    }

    public void devolverJuego(String nombreJuego) {
        Prestamo prestamo = buscarPrestamoPorJuego(nombreJuego);

        if (prestamo == null) {
            System.out.println("No hay un prestamos relacionado con el juego");
            return;
        }

        JuegoMesa juego = prestamo.getJuego();

        if (juego.estaDisponible()) {
            System.out.println("Esta disponible");
            return;
        }

        juego.registrarDevolucion();
        System.out.println("Se ha devuelto correctamente");
    }

    public void mostrarPrestamos() {
        if (prestamos.size() == 0) {
            System.out.println("No hay ningun prestamo registrados");
        } 
        else {
            for (int i = 0; i < prestamos.size(); i++) {
                System.out.println(prestamos.get(i));
            }
        }
    }

    public ArrayList<Cliente> getClientes() {
        return clientes;
    }

    public ArrayList<Mesa> getMesas() {
        return mesas;
    }

    public ArrayList<Prestamo> getPrestamos() {
        return prestamos;
    }

    public InventarioPrestamosJuego getInventarioPrestamosJuego() {
        return inventarioPrestamosJuego;
    }
    
    
    public Usuario autenticar(String login, String password) {

      
        for (Cliente c : clientes) {
            if (c.validarLogin(login, password)) {
                return c;
            }
        }

        // (Cuando hayan empleados)
        // for (Empleado e : empleados) {
        //     if (e.validarLogin(login, password)) {
        //         return e;
        //     }
        // }

        return null;
    }
    public ArrayList<Torneo> getTorneos() {
        return torneos;
    }
    
    public void mostrarTorneos() {

        if (torneos.size() == 0) {
            System.out.println("No hay torneos disponibles");
            return;
        }

        for (int i = 0; i < torneos.size(); i++) {

            Torneo t = torneos.get(i);

            System.out.println(
                "ID: " + t.getId() +
                " | Juego: " + t.getJuego().getNombre() +
                " | Cupos: " + t.getCuposOcupados() + "/" + t.getCuposMaximos()
            );
        }
    }
}