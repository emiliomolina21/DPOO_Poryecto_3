package consola;

import java.util.ArrayList;

import logica.DatosIniciales;
import logica.SistemaDulcesNDados;
import modelo.Cliente;
import modelo.JuegoPrestamo;
import modelo.JuegoVenta;
import modelo.Mesa;
import modelo.Pasteleria;
import modelo.Platillo;
import modelo.Prestamo;
import modelo.Torneo;
import modelo.Usuario;
import modelo.Venta;
import persistencia.Persistencia;

// Consola para los CLIENTES. 
public class ConsolaCliente {

    private SistemaDulcesNDados sistema;
    private Cliente cliente;

    public ConsolaCliente(SistemaDulcesNDados sistema) {
        this.sistema = sistema;
    }

    public static void main(String[] args) {
        SistemaDulcesNDados sistema = cargarOInicializar();
        new ConsolaCliente(sistema).ejecutar();
        Persistencia.guardar(sistema);
        System.out.println("\nDatos guardados. Hasta pronto.");
    }

    // Carga el sistema; si no hay archivo, crea uno con datos de ejemplo. 
    public static SistemaDulcesNDados cargarOInicializar() {
        if (Persistencia.existeArchivo()) {
            return Persistencia.cargar();
        }
        SistemaDulcesNDados s = DatosIniciales.crearSistemaDeEjemplo();
        Persistencia.guardar(s);
        return s;
    }

    public void ejecutar() {
        Lectura.titulo("dulcesNdados - CLIENTES");
        if (!ingresar()) {
            return;
        }
        boolean salir = false;
        while (!salir) {
            Lectura.titulo("Menu Cliente - " + cliente.getNombre()
                    + " (puntos: " + cliente.getPuntosFidelidad() + ")");
            ArrayList<String> opciones = new ArrayList<String>();
            opciones.add("Ver catalogo de juegos");
            opciones.add("Tomar mesa y pedir un juego en prestamo");
            opciones.add("Devolver un prestamo");
            opciones.add("Comprar un juego");
            opciones.add("Comprar cafe / pasteleria");
            opciones.add("Consultar torneos");
            opciones.add("Inscribirme a un torneo");
            opciones.add("Desinscribirme de un torneo");
            opciones.add("Ver mis puntos y compras");
            opciones.add("Salir");
            int op = Lectura.elegir("Que desea hacer?", opciones);
            if (op == 0) { verCatalogo(); }
            else if (op == 1) { prestar(); }
            else if (op == 2) { devolver(); }
            else if (op == 3) { comprarJuego(); }
            else if (op == 4) { comprarCafe(); }
            else if (op == 5) { verTorneos(); }
            else if (op == 6) { inscribir(); }
            else if (op == 7) { desinscribir(); }
            else if (op == 8) { verPuntos(); }
            else if (op == 9) { salir = true; }
        }
    }

    private boolean ingresar() {
        if (Lectura.leerSiNo("Es nuevo y desea registrarse?")) {
            String nombre = Lectura.leerTexto("Nombre:");
            String login = Lectura.leerTexto("Login:");
            String pass = Lectura.leerTexto("Password (min 4):");
            cliente = sistema.registrarCliente(nombre, login, pass);
            if (cliente == null) {
                System.out.println("  No se pudo registrar (login repetido o datos invalidos).");
                return false;
            }
            System.out.println("  Registrado. Bienvenido " + cliente.getNombre() + ".");
            return true;
        }
        System.out.println("  Ejemplos: carlos/carlos123, ana/ana123");
        String login = Lectura.leerTexto("Login:");
        String pass = Lectura.leerTexto("Password:");
        Usuario u = sistema.autenticar(login, pass);
        if (!(u instanceof Cliente)) {
            System.out.println("  Acceso solo para clientes o credenciales incorrectas.");
            return false;
        }
        cliente = (Cliente) u;
        System.out.println("  Bienvenido " + cliente.getNombre() + ".");
        return true;
    }

    private void verCatalogo() {
        Lectura.titulo("Catalogo de juegos");
        for (int i = 0; i < sistema.getCatalogo().size(); i++) {
            System.out.println("  " + sistema.getCatalogo().get(i));
            JuegoPrestamo jp = sistema.buscarJuegoPrestamo(sistema.getCatalogo().get(i).getNombre());
            JuegoVenta jv = sistema.buscarJuegoVenta(sistema.getCatalogo().get(i).getNombre());
            if (jp != null) {
                System.out.println("      Prestamo: " + jp.getCopiasDisponibles() + "/"
                        + jp.getCopiasTotales() + " (" + jp.getEstado() + ")");
            }
            if (jv != null) {
                System.out.println("  Venta: $" + (int) jv.getPrecio() + " (stock " + jv.getStock() + ")");
            }
        }
        Lectura.pausa();
    }

    private void prestar() {
        Lectura.titulo("Prestamo de juego");
        Mesa mesa = elegirMesaLibre();
        if (mesa == null) {
            System.out.println("  No hay mesas libres.");
            Lectura.pausa();
            return;
        }
        int personas = Lectura.leerEntero("Cuantas personas?", 1, 40);
        boolean ninos = Lectura.leerSiNo("Hay ninos pequenos?");
        boolean menores = Lectura.leerSiNo("Hay menores de edad?");
        if (!sistema.ocuparMesa(mesa, personas, ninos, menores)) {
            System.out.println("  No se pudo ocupar la mesa (capacidad llena).");
            Lectura.pausa();
            return;
        }
        JuegoPrestamo juego = elegirJuegoPrestamo();
        if (juego == null) { Lectura.pausa(); return; }
        Prestamo p = sistema.prestarJuegoACliente(cliente, mesa, juego);
        if (p == null) {
            System.out.println("  " + sistema.getUltimoMensaje());
        } else {
            System.out.println("  Prestamo #" + p.getId() + " realizado.");
            if (p.isAdvertenciaDificultad()) {
                System.out.println("  AVISO: ningun mesero disponible conoce este juego dificil.");
            }
        }
        Lectura.pausa();
    }

    private void devolver() {
        Lectura.titulo("Devolver prestamo");
        ArrayList<Prestamo> activos = new ArrayList<Prestamo>();
        for (int i = 0; i < sistema.getPrestamos().size(); i++) {
            Prestamo p = sistema.getPrestamos().get(i);
            if (p.isActivo() && p.getUsuario().getId() == cliente.getId()) {
                activos.add(p);
            }
        }
        if (activos.isEmpty()) {
            System.out.println("  No tiene prestamos activos.");
            Lectura.pausa();
            return;
        }
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = 0; i < activos.size(); i++) {
            labels.add(activos.get(i).getJuego().getNombre());
        }
        int idx = Lectura.elegir("Cual devolver?", labels);
        if (sistema.devolverPrestamo(activos.get(idx))) {
            System.out.println("  Devuelto correctamente.");
        }
        Lectura.pausa();
    }

    private void comprarJuego() {
        Lectura.titulo("Comprar juego");
        ArrayList<JuegoVenta> enVenta = new ArrayList<JuegoVenta>();
        for (int i = 0; i < sistema.getInventarioVenta().getJuegos().size(); i++) {
            if (sistema.getInventarioVenta().getJuegos().get(i).getStock() > 0) {
                enVenta.add(sistema.getInventarioVenta().getJuegos().get(i));
            }
        }
        if (enVenta.isEmpty()) {
            System.out.println("  No hay juegos en venta.");
            Lectura.pausa();
            return;
        }
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = 0; i < enVenta.size(); i++) {
            labels.add(enVenta.get(i).getNombre() + " - $" + (int) enVenta.get(i).getPrecio()
                    + " (stock " + enVenta.get(i).getStock() + ")");
        }
        int idx = Lectura.elegir("Elija un juego:", labels);
        JuegoVenta juego = enVenta.get(idx);
        int cant = Lectura.leerEntero("Cantidad:", 1, juego.getStock());
        boolean bono = cliente.tieneBono() && Lectura.leerSiNo("Usar su bono de descuento?");
        int puntos = 0;
        if (cliente.getPuntosFidelidad() > 0 && Lectura.leerSiNo("Redimir puntos?")) {
            puntos = Lectura.leerEntero("Cuantos puntos?", 0, cliente.getPuntosFidelidad());
        }
        Venta v = sistema.venderJuego(cliente, juego, cant, null, bono, puntos);
        mostrarVenta(v);
        Lectura.pausa();
    }

    private void comprarCafe() {
        Lectura.titulo("Comprar cafe / pasteleria");
        ArrayList<Platillo> aprobados = sistema.getMenu().getAprobados();
        if (aprobados.isEmpty()) {
            System.out.println("  No hay platillos.");
            Lectura.pausa();
            return;
        }
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = 0; i < aprobados.size(); i++) {
            labels.add(aprobados.get(i).getNombre() + " - $" + (int) aprobados.get(i).getPrecio());
        }
        int idx = Lectura.elegir("Elija un platillo:", labels);
        Platillo platillo = aprobados.get(idx);
        if (platillo instanceof Pasteleria) {
            Pasteleria past = (Pasteleria) platillo;
            if (!past.getAlergenos().isEmpty()) {
                System.out.println("  Alergenos: " + past.getAlergenos());
            }
        }
        int cant = Lectura.leerEntero("Cantidad:", 1, 20);
        Mesa mesa = null;
        if (Lectura.leerSiNo("Esta en una mesa?")) {
            mesa = elegirMesaOcupada();
        }
        Venta v = sistema.venderCafe(cliente, platillo, cant, mesa, -1, null, false, 0);
        mostrarVenta(v);
        Lectura.pausa();
    }

    private void verTorneos() {
        Lectura.titulo("Torneos (RF7)");
        for (int i = 0; i < sistema.getTorneos().size(); i++) {
            System.out.println("  " + sistema.getTorneos().get(i));
        }
        Lectura.pausa();
    }

    private void inscribir() {
        Lectura.titulo("Inscripcion a torneo (RF2)");
        Torneo t = elegirTorneo();
        if (t == null) { Lectura.pausa(); return; }
        int n = Lectura.leerEntero("Cuantos cupos (max 3)?", 1, 3);
        if (sistema.inscribirEnTorneo(cliente, t, n)) {
            System.out.println("  Inscrito. Cupos suyos: " + t.cuposDeUsuario(cliente));
        } else {
            System.out.println("  " + sistema.getUltimoMensaje());
        }
        Lectura.pausa();
    }

    private void desinscribir() {
        Lectura.titulo("Desinscripcion (RF3)");
        Torneo t = elegirTorneo();
        if (t == null) { Lectura.pausa(); return; }
        if (sistema.desinscribirDeTorneo(cliente, t)) {
            System.out.println("  Se eliminaron sus cupos.");
        } else {
            System.out.println("  No estaba inscrito.");
        }
        Lectura.pausa();
    }

    private void verPuntos() {
        Lectura.titulo("Mis puntos y compras");
        System.out.println("  Puntos de fidelidad: " + cliente.getPuntosFidelidad());
        System.out.println("  Bono: " + (cliente.tieneBono()
                ? (int) (cliente.getBonoDescuento() * 100) + "%" : "ninguno"));
        System.out.println("  Compras: " + cliente.getHistorialCompras().size());
        for (int i = 0; i < cliente.getHistorialCompras().size(); i++) {
            System.out.println("    - " + cliente.getHistorialCompras().get(i));
        }
        Lectura.pausa();
    }

    // ayudas 
    private Mesa elegirMesaLibre() {
        ArrayList<Mesa> libres = new ArrayList<Mesa>();
        for (int i = 0; i < sistema.getMesas().size(); i++) {
            if (!sistema.getMesas().get(i).isOcupada()) {
                libres.add(sistema.getMesas().get(i));
            }
        }
        if (libres.isEmpty()) { return null; }
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = 0; i < libres.size(); i++) {
            labels.add("Mesa #" + libres.get(i).getId());
        }
        return libres.get(Lectura.elegir("Mesas libres:", labels));
    }

    private Mesa elegirMesaOcupada() {
        ArrayList<Mesa> ocupadas = new ArrayList<Mesa>();
        for (int i = 0; i < sistema.getMesas().size(); i++) {
            if (sistema.getMesas().get(i).isOcupada()) {
                ocupadas.add(sistema.getMesas().get(i));
            }
        }
        if (ocupadas.isEmpty()) { return null; }
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = 0; i < ocupadas.size(); i++) {
            labels.add("Mesa #" + ocupadas.get(i).getId());
        }
        return ocupadas.get(Lectura.elegir("Mesas ocupadas:", labels));
    }

    private JuegoPrestamo elegirJuegoPrestamo() {
        ArrayList<JuegoPrestamo> juegos = sistema.getInventarioPrestamo().getJuegos();
        if (juegos.isEmpty()) {
            System.out.println("  No hay juegos para prestamo.");
            return null;
        }
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = 0; i < juegos.size(); i++) {
            labels.add(juegos.get(i).getNombre() + " (" + juegos.get(i).getCopiasDisponibles() + " disp.)");
        }
        return juegos.get(Lectura.elegir("Juegos:", labels));
    }

    private Torneo elegirTorneo() {
        if (sistema.getTorneos().isEmpty()) {
            System.out.println("  No hay torneos.");
            return null;
        }
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = 0; i < sistema.getTorneos().size(); i++) {
            Torneo t = sistema.getTorneos().get(i);
            labels.add(t.getTipo() + " de " + t.getJuego().getNombre() + " (" + t.getDia()
                    + ", " + t.cuposLibres() + " libres)");
        }
        return sistema.getTorneos().get(Lectura.elegir("Torneos:", labels));
    }

    private void mostrarVenta(Venta v) {
        if (v == null) {
            System.out.println("  " + sistema.getUltimoMensaje());
            return;
        }
        System.out.println("  Venta #" + v.getId() + " realizada.");
        System.out.println("  Subtotal: $" + (int) v.getSubtotal());
        System.out.println("  Descuento: $" + (int) v.getDescuento());
        System.out.println("  Impuesto: $" + (int) v.getImpuesto());
        System.out.println("  Propina: $" + (int) v.getPropina());
        System.out.println("  TOTAL: $" + (int) v.getTotal());
    }
}
