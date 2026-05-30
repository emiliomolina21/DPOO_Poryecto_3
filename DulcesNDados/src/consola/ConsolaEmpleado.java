package consola;

import java.util.ArrayList;

import logica.SistemaDulcesNDados;
import modelo.Empleado;
import modelo.JuegoPrestamo;
import modelo.JuegoVenta;
import modelo.Prestamo;
import modelo.SolicitudCambioTurno;
import modelo.Torneo;
import modelo.Usuario;
import modelo.Venta;
import persistencia.Persistencia;

// Consola para los EMPLEADOS (cocineros y meseros). 

public class ConsolaEmpleado {

    private SistemaDulcesNDados sistema;
    private Empleado empleado;

    public ConsolaEmpleado(SistemaDulcesNDados sistema) {
        this.sistema = sistema;
    }

    public static void main(String[] args) {
        SistemaDulcesNDados sistema = ConsolaCliente.cargarOInicializar();
        new ConsolaEmpleado(sistema).ejecutar();
        Persistencia.guardar(sistema);
        System.out.println("\nDatos guardados. Hasta pronto.");
    }

    public void ejecutar() {
        Lectura.titulo("dulcesNdados - EMPLEADOS");
        if (!ingresar()) {
            return;
        }
        boolean salir = false;
        while (!salir) {
            Lectura.titulo("Menu " + empleado.getRol() + " - " + empleado.getNombre());
            ArrayList<String> opciones = new ArrayList<String>();
            opciones.add("Ver mis turnos");
            opciones.add("Solicitar cambio de turno");
            opciones.add("Sugerir un platillo al menu");
            opciones.add("Pedir un juego para mi (fuera de turno)");
            opciones.add("Comprar con mi codigo de descuento");
            opciones.add("Consultar torneos");
            opciones.add("Inscribirme a un torneo (RF4)");
            opciones.add("Salir");
            int op = Lectura.elegir("Que desea hacer?", opciones);
            if (op == 0) { verTurnos(); }
            else if (op == 1) { solicitarCambio(); }
            else if (op == 2) { sugerirPlatillo(); }
            else if (op == 3) { pedirJuego(); }
            else if (op == 4) { comprar(); }
            else if (op == 5) { verTorneos(); }
            else if (op == 6) { inscribir(); }
            else if (op == 7) { salir = true; }
        }
    }

    private boolean ingresar() {
        System.out.println("  Ejemplos: laura/laura123 (cocinero), pedro/pedro123 (mesero)");
        String login = Lectura.leerTexto("Login:");
        String pass = Lectura.leerTexto("Password:");
        Usuario u = sistema.autenticar(login, pass);
        if (!(u instanceof Empleado)) {
            System.out.println("  Acceso solo para empleados o credenciales incorrectas.");
            return false;
        }
        empleado = (Empleado) u;
        System.out.println("  Bienvenido " + empleado.getNombre() + " (" + empleado.getRol() + ").");
        System.out.println("  Su codigo de descuento es: " + empleado.getCodigoDescuento());
        return true;
    }

    private void verTurnos() {
        Lectura.titulo("Mis turnos");
        if (empleado.getTurnos().isEmpty()) {
            System.out.println("  No tiene turnos asignados.");
        } else {
            for (int i = 0; i < empleado.getTurnos().size(); i++) {
                System.out.println("  - " + empleado.getTurnos().get(i));
            }
        }
        Lectura.pausa();
    }

    private void solicitarCambio() {
        Lectura.titulo("Solicitar cambio de turno");
        String dia = elegirDiaDeTurno();
        if (dia == null) { Lectura.pausa(); return; }
        String deseado = elegirDia("A que dia quiere cambiarlo?");
        SolicitudCambioTurno s = sistema.solicitarCambioTurno(empleado, dia, deseado);
        System.out.println(s != null ? "  Solicitud #" + s.getId() + " enviada al administrador."
                : "  No se pudo crear la solicitud.");
        Lectura.pausa();
    }

    private void sugerirPlatillo() {
        Lectura.titulo("Sugerir platillo");
        String nombre = Lectura.leerTexto("Nombre:");
        double precio = Lectura.leerDecimal("Precio:", 0, 1000000);
        if (Lectura.leerSiNo("Es bebida? (no = pasteleria)")) {
            boolean alcohol = Lectura.leerSiNo("Es alcoholica?");
            boolean caliente = Lectura.leerSiNo("Es caliente?");
            sistema.sugerirBebida(empleado, nombre, precio, alcohol, caliente);
        } else {
            String alergenos = Lectura.leerTextoOpcional("Alergenos (separados por coma, opcional):");
            sistema.sugerirPasteleria(empleado, nombre, precio, alergenos);
        }
        System.out.println("  Sugerencia enviada. Queda pendiente de aprobacion.");
        Lectura.pausa();
    }

    private void pedirJuego() {
        Lectura.titulo("Pedir juego para mi");
        String dia = elegirDia("Que dia es hoy?");
        JuegoPrestamo juego = elegirJuegoPrestamo();
        if (juego == null) { Lectura.pausa(); return; }
        Prestamo p = sistema.prestarJuegoAEmpleado(empleado, juego, dia);
        System.out.println(p != null ? "  Prestamo #" + p.getId() + " realizado."
                : "  " + sistema.getUltimoMensaje());
        Lectura.pausa();
    }

    private void comprar() {
        Lectura.titulo("Comprar con descuento de empleado");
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
            labels.add(enVenta.get(i).getNombre() + " - $" + (int) enVenta.get(i).getPrecio());
        }
        int idx = Lectura.elegir("Elija un juego:", labels);
        JuegoVenta juego = enVenta.get(idx);
        int cant = Lectura.leerEntero("Cantidad:", 1, juego.getStock());
        Venta v = sistema.venderJuego(empleado, juego, cant, empleado.getCodigoDescuento(), false, 0);
        if (v == null) {
            System.out.println("  " + sistema.getUltimoMensaje());
        } else {
            System.out.println("  Total con su 20% de descuento: $" + (int) v.getTotal());
        }
        Lectura.pausa();
    }

    private void verTorneos() {
        Lectura.titulo("Torneos");
        for (int i = 0; i < sistema.getTorneos().size(); i++) {
            System.out.println("  " + sistema.getTorneos().get(i));
        }
        Lectura.pausa();
    }

    private void inscribir() {
        Lectura.titulo("Inscripcion a torneo (RF4)");
        if (sistema.getTorneos().isEmpty()) {
            System.out.println("  No hay torneos.");
            Lectura.pausa();
            return;
        }
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = 0; i < sistema.getTorneos().size(); i++) {
            Torneo t = sistema.getTorneos().get(i);
            labels.add(t.getTipo() + " de " + t.getJuego().getNombre() + " (" + t.getDia() + ")");
        }
        int idx = Lectura.elegir("Torneos:", labels);
        Torneo t = sistema.getTorneos().get(idx);
        int n = Lectura.leerEntero("Cuantos cupos (max 3)?", 1, 3);
        if (sistema.inscribirEnTorneo(empleado, t, n)) {
            System.out.println("  Inscrito.");
        } else {
            System.out.println("  " + sistema.getUltimoMensaje());
        }
        Lectura.pausa();
    }

    // ayudas 
    private String elegirDiaDeTurno() {
        if (empleado.getTurnos().isEmpty()) {
            System.out.println("  No tiene turnos.");
            return null;
        }
        return empleado.getTurnos().get(Lectura.elegir("Sus turnos:", empleado.getTurnos()));
    }

    private String elegirDia(String titulo) {
        ArrayList<String> dias = new ArrayList<String>();
        dias.add("LUNES"); dias.add("MARTES"); dias.add("MIERCOLES"); dias.add("JUEVES");
        dias.add("VIERNES"); dias.add("SABADO"); dias.add("DOMINGO");
        return dias.get(Lectura.elegir(titulo, dias));
    }

    private JuegoPrestamo elegirJuegoPrestamo() {
        ArrayList<JuegoPrestamo> juegos = sistema.getInventarioPrestamo().getJuegos();
        if (juegos.isEmpty()) {
            System.out.println("  No hay juegos para prestamo.");
            return null;
        }
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = 0; i < juegos.size(); i++) {
            labels.add(juegos.get(i).getNombre());
        }
        return juegos.get(Lectura.elegir("Juegos:", labels));
    }
}
