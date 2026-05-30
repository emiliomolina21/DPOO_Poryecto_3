package demo;

import logica.DatosIniciales;
import logica.SistemaDulcesNDados;
import modelo.Administrador;
import modelo.Cliente;
import modelo.Empleado;
import modelo.JuegoMesa;
import modelo.JuegoPrestamo;
import modelo.JuegoVenta;
import modelo.Mesa;
import modelo.Platillo;
import modelo.Prestamo;
import modelo.SolicitudCambioTurno;
import modelo.Torneo;
import modelo.Venta;

/**
 * Programa que demuestra que la logica funciona. No es una interfaz de usuario:
 * ejecuta las operaciones principales e imprime PASS o FALLA por cada una. Sirve
 * para probar todo de un solo golpe, sin escribir nada por teclado.
 *
 * No es un entregable obligatorio: las pruebas "de verdad" son las JUnit en
 * src/test. Se puede borrar sin afectar el proyecto.
 *
 * Ejecutar:  java -cp bin demo.DemoDulcesNDados
 */
public class DemoDulcesNDados {

    private static int total = 0;
    private static int ok = 0;

    public static void main(String[] args) {
        titulo("DEMOSTRACION DE LA LOGICA - dulcesNdados");
        SistemaDulcesNDados s = DatosIniciales.crearSistemaDeEjemplo();

        // 1. Autenticacion
        titulo("1. Autenticacion");
        check("Login correcto de admin", s.autenticar("admin", "admin123") != null);
        check("Login incorrecto devuelve null", s.autenticar("admin", "malo") == null);

        // 2. Registro
        titulo("2. Registro");
        check("Cliente se registra (RF5)", s.registrarCliente("Nuevo", "nuevo", "nuevo123") != null);
        check("No se permite login repetido", s.registrarCliente("Otro", "nuevo", "otra123") == null);

        // 3. Prestamos (rama InventarioJuegosPrestamo -> JuegoPrestamo)
        titulo("3. Prestamos");
        Cliente carlos = (Cliente) s.autenticar("carlos", "carlos123");
        Mesa mesa = s.getMesas().get(0);
        s.ocuparMesa(mesa, 4, false, false);
        JuegoPrestamo catanP = s.buscarJuegoPrestamo("Catan");
        Prestamo p = s.prestarJuegoACliente(carlos, mesa, catanP);
        check("Cliente toma Catan en prestamo", p != null);
        s.prestarJuegoACliente(carlos, mesa, s.buscarJuegoPrestamo("Uno"));
        Prestamo tercero = s.prestarJuegoACliente(carlos, mesa, s.buscarJuegoPrestamo("Parques"));
        check("Bloquea mas de 2 juegos por persona", tercero == null);
        check("Devolucion del prestamo", s.devolverPrestamo(p));

        // 4. Reglas de adecuacion
        titulo("4. Reglas de adecuacion");
        Cliente ana = (Cliente) s.autenticar("ana", "ana123");
        Mesa mesa2 = s.getMesas().get(1);
        s.ocuparMesa(mesa2, 2, false, false); // 2 personas: Catan exige 3-4
        check("Bloquea juego no apto por numero de jugadores",
                s.prestarJuegoACliente(ana, mesa2, s.buscarJuegoPrestamo("Catan")) == null);

        // 5. Venta de juegos (rama InventarioJuegosVenta -> JuegoVenta, IVA 19%)
        titulo("5. Venta de juegos");
        Venta v = s.venderJuego(carlos, s.buscarJuegoVenta("Uno"), 2, null, false, 0);
        check("Venta de 2 Uno con IVA 19% (total=" + (int) v.getTotal() + ")",
                Math.abs(v.getTotal() - 50000 * 1.19) < 0.5);
        Administrador admin = (Administrador) s.autenticar("admin", "admin123");
        check("Admin no puede comprar", s.venderJuego(admin, s.buscarJuegoVenta("Uno"), 1, null, false, 0) == null);

        // 6. Venta de cafe (8% + propina) y fidelidad
        titulo("6. Venta de cafe y fidelidad");
        int puntosAntes = ana.getPuntosFidelidad();
        Platillo limonada = buscarPlatillo(s, "Limonada");
        Venta vc = s.venderCafe(ana, limonada, 2, null, -1, null, false, 0);
        double esperado = 14000 + 14000 * 0.08 + 14000 * 0.10;
        check("Cafe con 8% + propina 10% (total=" + (int) vc.getTotal() + ")",
                Math.abs(vc.getTotal() - esperado) < 0.5);
        check("Cliente acumula puntos de fidelidad", ana.getPuntosFidelidad() > puntosAntes);
        Platillo cerveza = buscarPlatillo(s, "Cerveza Artesanal");
        Mesa mesa3 = s.getMesas().get(2);
        s.ocuparMesa(mesa3, 3, false, true); // con menores
        check("No se despacha alcohol a mesa con menores",
                s.venderCafe(ana, cerveza, 1, mesa3, -1, null, false, 0) == null);

        // 7. Turnos
        titulo("7. Turnos");
        Empleado pedro = (Empleado) s.autenticar("pedro", "pedro123");
        SolicitudCambioTurno sol = s.solicitarCambioTurno(pedro, "LUNES", "MARTES");
        check("Empleado solicita cambio de turno", sol != null);
        check("Cambio que rompe el minimo de meseros se rechaza",
                !s.aprobarSolicitud(admin, sol));

        // 8. Menu y sugerencias
        titulo("8. Menu y sugerencias");
        Platillo sug = s.sugerirBebida(pedro, "Te Verde", 4500, false, true);
        check("Empleado sugiere bebida (queda pendiente)", sug != null && !sug.isAprobado());
        s.aprobarPlatillo(admin, sug.getId());
        check("Admin aprueba el platillo", sug.isAprobado());

        // 9. Inventario (mover entre venta y prestamo, reparar, robar)
        titulo("9. Inventario del admin");
        JuegoMesa ajedrez = s.buscarJuego("Ajedrez");
        JuegoVenta ajedrezV = s.buscarJuegoVenta("Ajedrez");
        int stockAntes = ajedrezV.getStock();
        s.repararJuego(admin, ajedrez);
        check("Reparar usa una copia de venta", ajedrezV.getStock() == stockAntes - 1);
        s.marcarRobado(admin, ajedrez);
        check("Marcar robado deja estado DESAPARECIDO",
                s.buscarJuegoPrestamo("Ajedrez").getEstado().equals("DESAPARECIDO"));

        // 10. Torneos (Torneo / TorneoAmistoso / TorneoCompetitivo / InscripcionTorneo)
        titulo("10. Torneos");
        Torneo amistoso = buscarTorneo(s, "Catan");
        check("Existe torneo amistoso de Catan (RF1)", amistoso != null);
        check("Cliente se inscribe con 3 cupos (RF2)", s.inscribirEnTorneo(carlos, amistoso, 3));
        check("No se exceden 3 cupos por usuario", !s.inscribirEnTorneo(carlos, amistoso, 1));
        check("Fanatico usa cupos reservados", amistoso.cuposFanaticoTomados() > 0);
        s.inscribirEnTorneo(ana, amistoso, 2);
        int libresAntes = amistoso.cuposLibres();
        s.desinscribirDeTorneo(ana, amistoso);
        check("Desinscripcion libera los cupos (RF3)", amistoso.cuposLibres() == libresAntes + 2);
        check("Empleado en turno no se inscribe (RF4)", !s.inscribirEnTorneo(pedro, amistoso, 1));
        String premio = s.declararGanador(admin, amistoso, carlos);
        check("Ganador amistoso recibe bono", carlos.tieneBono());
        info(premio);
        check("Consulta de torneos por dia (RF7)", s.consultarTorneos("SABADO", null).size() >= 1);

        // 11. Reportes (HistorialVentas)
        titulo("11. Reportes");
        check("Total de ventas de juegos > 0", s.totalVentas("JUEGOS") > 0);
        check("Total de ventas de cafe > 0", s.totalVentas("CAFE") > 0);
        info("Impuestos juegos: " + (int) s.totalImpuestos("JUEGOS"));
        info("Propinas totales: " + (int) s.totalPropinas());

        // Resumen
        titulo("RESUMEN");
        System.out.println("Pruebas: " + total + " | OK: " + ok + " | Fallidas: " + (total - ok));
        System.out.println(ok == total ? "\n>>> TODO FUNCIONA <<<" : "\n>>> HAY FALLAS <<<");
    }

    private static Platillo buscarPlatillo(SistemaDulcesNDados s, String nombre) {
        for (int i = 0; i < s.getMenu().getPlatillos().size(); i++) {
            if (s.getMenu().getPlatillos().get(i).getNombre().equalsIgnoreCase(nombre)) {
                return s.getMenu().getPlatillos().get(i);
            }
        }
        return null;
    }

    private static Torneo buscarTorneo(SistemaDulcesNDados s, String juego) {
        for (int i = 0; i < s.getTorneos().size(); i++) {
            if (s.getTorneos().get(i).getJuego().getNombre().equalsIgnoreCase(juego)) {
                return s.getTorneos().get(i);
            }
        }
        return null;
    }

    private static void check(String desc, boolean cond) {
        total = total + 1;
        if (cond) { ok = ok + 1; }
        System.out.println("  [" + (cond ? "PASS" : "FALLA") + "] " + desc);
    }

    private static void titulo(String t) {
        System.out.println("\n==============================");
        System.out.println(" " + t);
        System.out.println("==============================");
    }

    private static void info(String t) {
        System.out.println("  " + t);
    }
}
