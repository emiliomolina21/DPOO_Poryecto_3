package consola;

import java.util.ArrayList;

import logica.SistemaDulcesNDados;
import modelo.Administrador;
import modelo.Cocinero;
import modelo.Empleado;
import modelo.JuegoMesa;
import modelo.JuegoVenta;
import modelo.Mesero;
import modelo.Platillo;
import modelo.SolicitudCambioTurno;
import modelo.Torneo;
import modelo.Usuario;
import persistencia.Persistencia;

// Consola para el ADMINISTRADOR. Reune la gestion de
// empleados, inventario, menu, turnos, torneos y reportes.

public class ConsolaAdministrador {

    private SistemaDulcesNDados sistema;
    private Administrador admin;

    public ConsolaAdministrador(SistemaDulcesNDados sistema) {
        this.sistema = sistema;
    }

    public static void main(String[] args) {
        SistemaDulcesNDados sistema = ConsolaCliente.cargarOInicializar();
        new ConsolaAdministrador(sistema).ejecutar();
        Persistencia.guardar(sistema);
        System.out.println("\nDatos guardados. Hasta pronto.");
    }

    public void ejecutar() {
        Lectura.titulo("dulcesNdados - ADMINISTRADOR");
        if (!ingresar()) {
            return;
        }
        boolean salir = false;
        while (!salir) {
            Lectura.titulo("Menu Administrador");
            ArrayList<String> opciones = new ArrayList<String>();
            opciones.add("Registrar empleado (RF6)");
            opciones.add("Gestionar inventario de juegos");
            opciones.add("Gestionar menu");
            opciones.add("Gestionar turnos y solicitudes");
            opciones.add("Gestionar torneos");
            opciones.add("Ver reportes");
            opciones.add("Salir");
            int op = Lectura.elegir("Que desea hacer?", opciones);
            if (op == 0) { registrarEmpleado(); }
            else if (op == 1) { menuInventario(); }
            else if (op == 2) { menuMenu(); }
            else if (op == 3) { menuTurnos(); }
            else if (op == 4) { menuTorneos(); }
            else if (op == 5) { reportes(); }
            else if (op == 6) { salir = true; }
        }
    }

    private boolean ingresar() {
        System.out.println("  Ejemplo: admin/admin123");
        String login = Lectura.leerTexto("Login:");
        String pass = Lectura.leerTexto("Password:");
        Usuario u = sistema.autenticar(login, pass);
        if (!(u instanceof Administrador)) {
            System.out.println("  Acceso solo para el administrador o credenciales incorrectas.");
            return false;
        }
        admin = (Administrador) u;
        System.out.println("  Bienvenido administrador.");
        return true;
    }

    // Empleados 
    private void registrarEmpleado() {
        Lectura.titulo("Registrar empleado");
        String nombre = Lectura.leerTexto("Nombre:");
        String login = Lectura.leerTexto("Login:");
        String pass = Lectura.leerTexto("Password (min 4):");
        String tipo = Lectura.leerSiNo("Es cocinero? (no = mesero)") ? "COCINERO" : "MESERO";
        Empleado e = sistema.registrarEmpleado(admin, nombre, login, pass, tipo);
        if (e == null) {
            System.out.println("  No se pudo registrar (login repetido o datos invalidos).");
        } else {
            System.out.println("  Empleado #" + e.getId() + " creado. Codigo: " + e.getCodigoDescuento());
            if (e instanceof Mesero && Lectura.leerSiNo("Asignar un juego que conoce?")) {
                ((Mesero) e).aprenderJuego(elegirJuego());
                System.out.println("  Juego asignado.");
            }
            if (e instanceof Cocinero) {
                ((Cocinero) e).setEspecialidad(Lectura.leerTextoOpcional("Especialidad (opcional):"));
            }
        }
        Lectura.pausa();
    }

    // Inventario 
    private void menuInventario() {
        boolean volver = false;
        while (!volver) {
            Lectura.titulo("Inventario de juegos");
            ArrayList<String> opciones = new ArrayList<String>();
            opciones.add("Ver inventario");
            opciones.add("Crear juego nuevo");
            opciones.add("Agregar copias de prestamo");
            opciones.add("Configurar venta (precio y stock)");
            opciones.add("Reabastecer stock de venta");
            opciones.add("Mover copia de venta a prestamo");
            opciones.add("Reparar un juego");
            opciones.add("Marcar juego como robado/perdido");
            opciones.add("Volver");
            int op = Lectura.elegir("Opcion:", opciones);
            if (op == 0) {
                verInventario();
            } else if (op == 1) {
                crearJuego();
            } else if (op == 2) {
                JuegoMesa j = elegirJuego();
                int n = Lectura.leerEntero("Cuantas copias?", 1, 100);
                String estado = elegirEstado();
                sistema.agregarCopiasPrestamo(admin, j, n, estado);
                System.out.println("  Copias agregadas al inventario de prestamo.");
                Lectura.pausa();
            } else if (op == 3) {
                JuegoMesa j = elegirJuego();
                double precio = Lectura.leerDecimal("Precio de venta:", 0, 100000000);
                int stock = Lectura.leerEntero("Stock inicial:", 0, 1000);
                sistema.configurarVenta(admin, j, precio, stock);
                System.out.println("  Venta configurada.");
                Lectura.pausa();
            } else if (op == 4) {
                JuegoVenta jv = elegirJuegoVenta();
                if (jv != null) {
                    int n = Lectura.leerEntero("Cuantas unidades agregar?", 1, 1000);
                    jv.reabastecer(n);
                    System.out.println("  Stock reabastecido.");
                }
                Lectura.pausa();
            } else if (op == 5) {
                JuegoMesa j = elegirJuego();
                System.out.println(sistema.moverVentaAPrestamo(admin, j)
                        ? "  Copia movida a prestamo." : "  No hay stock de venta.");
                Lectura.pausa();
            } else if (op == 6) {
                JuegoMesa j = elegirJuego();
                System.out.println(sistema.repararJuego(admin, j)
                        ? "  Juego reparado (estado BUENO)." : "  No hay copia de venta para reparar.");
                Lectura.pausa();
            } else if (op == 7) {
                JuegoMesa j = elegirJuego();
                System.out.println(sistema.marcarRobado(admin, j)
                        ? "  Marcado como DESAPARECIDO." : "  Ese juego no esta en el inventario de prestamo.");
                Lectura.pausa();
            } else if (op == 8) {
                volver = true;
            }
        }
    }

    private void verInventario() {
        Lectura.titulo("Catalogo");
        for (int i = 0; i < sistema.getCatalogo().size(); i++) {
            System.out.println("  " + sistema.getCatalogo().get(i));
        }
        Lectura.titulo("Inventario de prestamo");
        for (int i = 0; i < sistema.getInventarioPrestamo().getJuegos().size(); i++) {
            System.out.println("  " + sistema.getInventarioPrestamo().getJuegos().get(i));
        }
        Lectura.titulo("Inventario de venta");
        for (int i = 0; i < sistema.getInventarioVenta().getJuegos().size(); i++) {
            System.out.println("  " + sistema.getInventarioVenta().getJuegos().get(i));
        }
        Lectura.pausa();
    }

    private void crearJuego() {
        String nombre = Lectura.leerTexto("Nombre:");
        int anio = Lectura.leerEntero("Anio:", 1000, 2100);
        String empresa = Lectura.leerTexto("Empresa:");
        int min = Lectura.leerEntero("Min jugadores:", 1, 50);
        int max = Lectura.leerEntero("Max jugadores:", min, 50);
        int edad = Lectura.leerEntero("Edad minima:", 0, 99);
        ArrayList<String> cats = new ArrayList<String>();
        cats.add("CARTAS"); cats.add("TABLERO"); cats.add("ACCION");
        String categoria = cats.get(Lectura.elegir("Categoria:", cats));
        boolean dificil = Lectura.leerSiNo("Es dificil?");
        sistema.crearJuego(admin, nombre, anio, empresa, min, max, edad, categoria, dificil);
        System.out.println("  Juego creado en el catalogo. Use 'Agregar copias' y 'Configurar venta'.");
        Lectura.pausa();
    }

    //  Menu 
    private void menuMenu() {
        boolean volver = false;
        while (!volver) {
            Lectura.titulo("Gestion del menu");
            ArrayList<String> opciones = new ArrayList<String>();
            opciones.add("Ver menu aprobado");
            opciones.add("Agregar bebida");
            opciones.add("Agregar pasteleria");
            opciones.add("Ver y aprobar sugerencias de empleados");
            opciones.add("Volver");
            int op = Lectura.elegir("Opcion:", opciones);
            if (op == 0) {
                ArrayList<Platillo> aprobados = sistema.getMenu().getAprobados();
                for (int i = 0; i < aprobados.size(); i++) {
                    System.out.println("  " + aprobados.get(i));
                }
                Lectura.pausa();
            } else if (op == 1) {
                String nombre = Lectura.leerTexto("Nombre:");
                double precio = Lectura.leerDecimal("Precio:", 0, 1000000);
                boolean alcohol = Lectura.leerSiNo("Es alcoholica?");
                boolean caliente = Lectura.leerSiNo("Es caliente?");
                sistema.agregarBebida(admin, nombre, precio, alcohol, caliente);
                System.out.println("  Bebida agregada.");
                Lectura.pausa();
            } else if (op == 2) {
                String nombre = Lectura.leerTexto("Nombre:");
                double precio = Lectura.leerDecimal("Precio:", 0, 1000000);
                String alergenos = Lectura.leerTextoOpcional("Alergenos (separados por coma, opcional):");
                sistema.agregarPasteleria(admin, nombre, precio, alergenos);
                System.out.println("  Pasteleria agregada.");
                Lectura.pausa();
            } else if (op == 3) {
                ArrayList<Platillo> sugerencias = sistema.getSugerencias();
                if (sugerencias.isEmpty()) {
                    System.out.println("  No hay sugerencias pendientes.");
                    Lectura.pausa();
                } else {
                    ArrayList<String> labels = new ArrayList<String>();
                    for (int i = 0; i < sugerencias.size(); i++) {
                        Platillo p = sugerencias.get(i);
                        labels.add(p.getNombre() + " ($" + (int) p.getPrecio() + ") sugerido por "
                                + (p.getSugeridoPor() != null ? p.getSugeridoPor().getNombre() : "?"));
                    }
                    int idx = Lectura.elegir("Sugerencias:", labels);
                    if (Lectura.leerSiNo("Aprobar este platillo?")) {
                        sistema.aprobarPlatillo(admin, sugerencias.get(idx).getId());
                        System.out.println("  Aprobado.");
                    }
                    Lectura.pausa();
                }
            } else if (op == 4) {
                volver = true;
            }
        }
    }

    // Turnos 
    private void menuTurnos() {
        boolean volver = false;
        while (!volver) {
            Lectura.titulo("Gestion de turnos");
            ArrayList<String> opciones = new ArrayList<String>();
            opciones.add("Asignar turno a un empleado");
            opciones.add("Ver solicitudes pendientes");
            opciones.add("Ver cobertura por dia");
            opciones.add("Volver");
            int op = Lectura.elegir("Opcion:", opciones);
            if (op == 0) {
                Empleado e = elegirEmpleado();
                if (e != null) {
                    String dia = elegirDia();
                    System.out.println(sistema.asignarTurno(admin, e, dia) != null
                            ? "  Turno asignado." : "  Ya tenia ese turno.");
                }
                Lectura.pausa();
            } else if (op == 1) {
                resolverSolicitudes();
            } else if (op == 2) {
                String dia = elegirDia();
                System.out.println("  Cocineros: " + sistema.contarTipoEnDia(dia, "COCINERO", null)
                        + " (min " + SistemaDulcesNDados.MIN_COCINEROS + ")");
                System.out.println("  Meseros: " + sistema.contarTipoEnDia(dia, "MESERO", null)
                        + " (min " + SistemaDulcesNDados.MIN_MESEROS + ")");
                Lectura.pausa();
            } else if (op == 3) {
                volver = true;
            }
        }
    }

    private void resolverSolicitudes() {
        ArrayList<SolicitudCambioTurno> pendientes = new ArrayList<SolicitudCambioTurno>();
        for (int i = 0; i < sistema.getSolicitudes().size(); i++) {
            if (sistema.getSolicitudes().get(i).getEstado().equals("PENDIENTE")) {
                pendientes.add(sistema.getSolicitudes().get(i));
            }
        }
        if (pendientes.isEmpty()) {
            System.out.println("  No hay solicitudes pendientes.");
            Lectura.pausa();
            return;
        }
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = 0; i < pendientes.size(); i++) {
            labels.add(pendientes.get(i).toString());
        }
        int idx = Lectura.elegir("Solicitudes:", labels);
        SolicitudCambioTurno s = pendientes.get(idx);
        if (Lectura.leerSiNo("Aprobar?")) {
            System.out.println(sistema.aprobarSolicitud(admin, s)
                    ? "  Aprobada." : "  No se pudo aprobar (rompe el minimo de personal).");
        } else {
            sistema.rechazarSolicitud(admin, s);
            System.out.println("  Rechazada.");
        }
        Lectura.pausa();
    }

    // Torneos
    private void menuTorneos() {
        boolean volver = false;
        while (!volver) {
            Lectura.titulo("Gestion de torneos");
            ArrayList<String> opciones = new ArrayList<String>();
            opciones.add("Ver torneos (RF7)");
            opciones.add("Crear torneo (RF1)");
            opciones.add("Declarar ganador");
            opciones.add("Volver");
            int op = Lectura.elegir("Opcion:", opciones);
            if (op == 0) {
                for (int i = 0; i < sistema.getTorneos().size(); i++) {
                    Torneo t = sistema.getTorneos().get(i);
                    System.out.println("  " + t);
                    for (int j = 0; j < t.getInscripciones().size(); j++) {
                        System.out.println("      * " + t.getInscripciones().get(j));
                    }
                }
                Lectura.pausa();
            } else if (op == 1) {
                crearTorneo();
            } else if (op == 2) {
                declararGanador();
            } else if (op == 3) {
                volver = true;
            }
        }
    }

    private void crearTorneo() {
        boolean competitivo = Lectura.leerSiNo("Es competitivo? (no = amistoso)");
        JuegoMesa juego = elegirJuego();
        String dia = elegirDia();
        int cupos = Lectura.leerEntero("Cupos totales:", 1, 100);
        if (competitivo) {
            double tarifa = Lectura.leerDecimal("Tarifa de entrada:", 0, 10000000);
            double premio = Lectura.leerDecimal("Porcentaje del recaudo como premio (0 a 1):", 0, 1);
            Torneo t = sistema.crearTorneoCompetitivo(admin, juego, dia, cupos, tarifa, premio);
            System.out.println(t != null ? "  Torneo competitivo #" + t.getId() + " creado." : "  No se pudo crear.");
        } else {
            double bono = Lectura.leerDecimal("Bono de descuento para el ganador (0 a 1):", 0, 1);
            Torneo t = sistema.crearTorneoAmistoso(admin, juego, dia, cupos, bono);
            System.out.println(t != null ? "  Torneo amistoso #" + t.getId() + " creado." : "  No se pudo crear.");
        }
        Lectura.pausa();
    }

    private void declararGanador() {
        if (sistema.getTorneos().isEmpty()) {
            System.out.println("  No hay torneos.");
            Lectura.pausa();
            return;
        }
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = 0; i < sistema.getTorneos().size(); i++) {
            labels.add(sistema.getTorneos().get(i).toString());
        }
        Torneo t = sistema.getTorneos().get(Lectura.elegir("Torneos:", labels));
        if (t.getInscripciones().isEmpty()) {
            System.out.println("  El torneo no tiene inscritos.");
            Lectura.pausa();
            return;
        }
        ArrayList<String> nombres = new ArrayList<String>();
        for (int i = 0; i < t.getInscripciones().size(); i++) {
            nombres.add(t.getInscripciones().get(i).getUsuario().getNombre());
        }
        int idx = Lectura.elegir("Quien gano?", nombres);
        Usuario ganador = t.getInscripciones().get(idx).getUsuario();
        System.out.println("  " + sistema.declararGanador(admin, t, ganador));
        Lectura.pausa();
    }

    // Reportes
    private void reportes() {
        Lectura.titulo("Reportes");
        System.out.println("  Ventas de juegos: $" + (int) sistema.totalVentas("JUEGOS"));
        System.out.println("  Ventas de cafe:   $" + (int) sistema.totalVentas("CAFE"));
        System.out.println("  IVA recaudado (juegos): $" + (int) sistema.totalImpuestos("JUEGOS"));
        System.out.println("  Impuesto consumo (cafe): $" + (int) sistema.totalImpuestos("CAFE"));
        System.out.println("  Propinas totales: $" + (int) sistema.totalPropinas());
        System.out.println("  Numero de ventas: " + sistema.getHistorial().getVentas().size());
        System.out.println("  Personas en el cafe ahora: " + sistema.personasEnCafe()
                + " / " + sistema.getCapacidadCafe());
        Lectura.pausa();
    }

    // ayudas 
    private JuegoMesa elegirJuego() {
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = 0; i < sistema.getCatalogo().size(); i++) {
            labels.add(sistema.getCatalogo().get(i).getNombre());
        }
        return sistema.getCatalogo().get(Lectura.elegir("Juegos:", labels));
    }

    private JuegoVenta elegirJuegoVenta() {
        ArrayList<JuegoVenta> juegos = sistema.getInventarioVenta().getJuegos();
        if (juegos.isEmpty()) {
            System.out.println("  No hay juegos en venta.");
            return null;
        }
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = 0; i < juegos.size(); i++) {
            labels.add(juegos.get(i).getNombre() + " (stock " + juegos.get(i).getStock() + ")");
        }
        return juegos.get(Lectura.elegir("Juegos en venta:", labels));
    }

    private Empleado elegirEmpleado() {
        ArrayList<Empleado> empleados = new ArrayList<Empleado>();
        for (int i = 0; i < sistema.getUsuarios().size(); i++) {
            if (sistema.getUsuarios().get(i) instanceof Empleado) {
                empleados.add((Empleado) sistema.getUsuarios().get(i));
            }
        }
        if (empleados.isEmpty()) {
            System.out.println("  No hay empleados.");
            return null;
        }
        ArrayList<String> labels = new ArrayList<String>();
        for (int i = 0; i < empleados.size(); i++) {
            labels.add(empleados.get(i).getNombre() + " (" + empleados.get(i).getRol() + ")");
        }
        return empleados.get(Lectura.elegir("Empleados:", labels));
    }

    private String elegirDia() {
        ArrayList<String> dias = new ArrayList<String>();
        dias.add("LUNES"); dias.add("MARTES"); dias.add("MIERCOLES"); dias.add("JUEVES");
        dias.add("VIERNES"); dias.add("SABADO"); dias.add("DOMINGO");
        return dias.get(Lectura.elegir("Dia:", dias));
    }

    private String elegirEstado() {
        ArrayList<String> estados = new ArrayList<String>();
        estados.add("NUEVO"); estados.add("BUENO"); estados.add("FALTA_PIEZA");
        return estados.get(Lectura.elegir("Estado:", estados));
    }
}
