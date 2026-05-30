package test;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

import logica.SistemaDulcesNDados;
import modelo.Administrador;
import modelo.Bebidas;
import modelo.Cliente;
import modelo.Empleado;
import modelo.JuegoMesa;
import modelo.JuegoVenta;
import modelo.Mesa;
import modelo.Venta;

// Pruebas unitarias de las reglas principales del sistema.
public class PruebasUnitarias {

    private SistemaDulcesNDados sistema;
    private Administrador admin;

    @Before
    public void preparar() {
        sistema = new SistemaDulcesNDados();
        admin = sistema.crearAdministrador("Admin", "admin", "admin123");
    }

    @Test
    public void testAutenticacion() {
        sistema.registrarCliente("Carlos", "carlos", "carlos123");
        assertNotNull("login correcto", sistema.autenticar("carlos", "carlos123"));
        assertNull("login incorrecto", sistema.autenticar("carlos", "malo"));
    }

    @Test
    public void testRegistroClienteValidaciones() {
        assertNotNull(sistema.registrarCliente("Ana", "ana", "ana123"));
        assertNull("login repetido", sistema.registrarCliente("Otra", "ana", "otra123"));
        assertNull("password corta", sistema.registrarCliente("Beto", "beto", "12"));
    }

    @Test
    public void testRegistroEmpleadoSoloAdmin() {
        assertNotNull(sistema.registrarEmpleado(admin, "Laura", "laura", "laura123", "COCINERO"));
        assertNull("sin admin no se puede", sistema.registrarEmpleado(null, "X", "x", "x123", "MESERO"));
        assertNull("tipo invalido", sistema.registrarEmpleado(admin, "Y", "y", "y123", "GERENTE"));
    }

    @Test
    public void testLimiteDosJuegos() {
        Cliente c = sistema.registrarCliente("Carlos", "carlos", "carlos123");
        JuegoMesa j1 = sistema.crearJuego(admin, "J1", 2000, "E", 1, 8, 6, "CARTAS", false);
        JuegoMesa j2 = sistema.crearJuego(admin, "J2", 2000, "E", 1, 8, 6, "CARTAS", false);
        JuegoMesa j3 = sistema.crearJuego(admin, "J3", 2000, "E", 1, 8, 6, "CARTAS", false);
        sistema.agregarCopiasPrestamo(admin, j1, 2, "BUENO");
        sistema.agregarCopiasPrestamo(admin, j2, 2, "BUENO");
        sistema.agregarCopiasPrestamo(admin, j3, 2, "BUENO");
        Mesa m = sistema.crearMesa(admin);
        sistema.ocuparMesa(m, 4, false, false);
        assertNotNull(sistema.prestarJuegoACliente(c, m, sistema.buscarJuegoPrestamo("J1")));
        assertNotNull(sistema.prestarJuegoACliente(c, m, sistema.buscarJuegoPrestamo("J2")));
        assertNull("no mas de 2 juegos", sistema.prestarJuegoACliente(c, m, sistema.buscarJuegoPrestamo("J3")));
    }

    @Test
    public void testAdecuacionPorJugadores() {
        Cliente c = sistema.registrarCliente("Carlos", "carlos", "carlos123");
        JuegoMesa catan = sistema.crearJuego(admin, "Catan", 1995, "K", 3, 4, 10, "TABLERO", true);
        sistema.agregarCopiasPrestamo(admin, catan, 2, "BUENO");
        Mesa m = sistema.crearMesa(admin);
        sistema.ocuparMesa(m, 2, false, false); // 2 personas, Catan exige 3-4
        assertNull("no apto por numero de jugadores",
                sistema.prestarJuegoACliente(c, m, sistema.buscarJuegoPrestamo("Catan")));
    }

    @Test
    public void testVentaJuegoConIVA() {
        Cliente c = sistema.registrarCliente("Carlos", "carlos", "carlos123");
        JuegoMesa j = sistema.crearJuego(admin, "Uno", 1971, "M", 2, 10, 6, "CARTAS", false);
        sistema.configurarVenta(admin, j, 25000, 5);
        Venta v = sistema.venderJuego(c, sistema.buscarJuegoVenta("Uno"), 2, null, false, 0);
        assertNotNull(v);
        assertEquals("total con IVA 19%", 50000 * 1.19, v.getTotal(), 0.5);
    }

    @Test
    public void testAdminNoCompra() {
        JuegoMesa j = sistema.crearJuego(admin, "Uno", 1971, "M", 2, 10, 6, "CARTAS", false);
        sistema.configurarVenta(admin, j, 25000, 5);
        assertNull("admin no compra", sistema.venderJuego(admin, sistema.buscarJuegoVenta("Uno"), 1, null, false, 0));
    }

    @Test
    public void testAlcoholAMesaConMenores() {
        Cliente c = sistema.registrarCliente("Carlos", "carlos", "carlos123");
        Bebidas cerveza = sistema.agregarBebida(admin, "Cerveza", 12000, true, false);
        Mesa m = sistema.crearMesa(admin);
        sistema.ocuparMesa(m, 3, false, true); // con menores
        assertNull("no alcohol con menores", sistema.venderCafe(c, cerveza, 1, m, -1, null, false, 0));
    }

    @Test
    public void testFidelidadAcumula() {
        Cliente c = sistema.registrarCliente("Carlos", "carlos", "carlos123");
        Bebidas cafe = sistema.agregarBebida(admin, "Cafe", 5000, false, true);
        int antes = c.getPuntosFidelidad();
        sistema.venderCafe(c, cafe, 4, null, -1, null, false, 0);
        assertTrue("debe acumular puntos", c.getPuntosFidelidad() > antes);
    }

    @Test
    public void testDescuentoEmpleadoVeinte() {
        Empleado e = sistema.registrarEmpleado(admin, "Laura", "laura", "laura123", "MESERO");
        JuegoMesa j = sistema.crearJuego(admin, "Uno", 1971, "M", 2, 10, 6, "CARTAS", false);
        sistema.configurarVenta(admin, j, 10000, 5);
        Venta v = sistema.venderJuego(e, sistema.buscarJuegoVenta("Uno"), 1, e.getCodigoDescuento(), false, 0);
        assertEquals("descuento 20%", 2000.0, v.getDescuento(), 0.5);
    }

    @Test
    public void testRepararYRobado() {
        JuegoMesa j = sistema.crearJuego(admin, "Ajedrez", 1475, "C", 2, 2, 6, "TABLERO", true);
        sistema.agregarCopiasPrestamo(admin, j, 2, "FALTA_PIEZA");
        sistema.configurarVenta(admin, j, 60000, 2);
        JuegoVenta jv = sistema.buscarJuegoVenta("Ajedrez");
        int stock = jv.getStock();
        assertTrue(sistema.repararJuego(admin, j));
        assertEquals("reparar usa una copia de venta", stock - 1, jv.getStock());
        assertEquals("queda en BUENO", "BUENO", sistema.buscarJuegoPrestamo("Ajedrez").getEstado());
        sistema.marcarRobado(admin, j);
        assertEquals("DESAPARECIDO", sistema.buscarJuegoPrestamo("Ajedrez").getEstado());
        assertFalse("no disponible si desaparecido", sistema.buscarJuegoPrestamo("Ajedrez").estaDisponible());
    }
}
