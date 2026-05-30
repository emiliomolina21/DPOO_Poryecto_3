package logica;

import modelo.Administrador;
import modelo.Cliente;
import modelo.Cocinero;
import modelo.Empleado;
import modelo.JuegoMesa;
import modelo.Mesero;

/**
 * ESTA SECCION USAMOS BASTANTE IA PARA PODER PROBAR LOS DATOS MAS RAPIDO Y SENCILLO
 * 
 * Crea un sistema con datos de ejemplo para poder probar facilmente.
 *
 * Credenciales:
 *   admin / admin123     (Administrador)
 *   laura / laura123     (Cocinero)
 *   pedro / pedro123     (Mesero, conoce Catan)
 *   sofia / sofia123     (Mesero, conoce Ajedrez)
 *   carlos / carlos123   (Cliente, fanatico de Catan)
 *   ana / ana123         (Cliente)
 */
public class DatosIniciales {

    public static SistemaDulcesNDados crearSistemaDeEjemplo() {
        SistemaDulcesNDados sistema = new SistemaDulcesNDados();

        Administrador admin = sistema.crearAdministrador("Administrador General", "admin", "admin123");

        Empleado laura = sistema.registrarEmpleado(admin, "Laura Gomez", "laura", "laura123", "COCINERO");
        ((Cocinero) laura).setEspecialidad("Pasteleria");
        Mesero pedro = (Mesero) sistema.registrarEmpleado(admin, "Pedro Ruiz", "pedro", "pedro123", "MESERO");
        Mesero sofia = (Mesero) sistema.registrarEmpleado(admin, "Sofia Diaz", "sofia", "sofia123", "MESERO");

        Cliente carlos = sistema.registrarCliente("Carlos Perez", "carlos", "carlos123");
        Cliente ana = sistema.registrarCliente("Ana Torres", "ana", "ana123");

        // Definiciones de juegos (catalogo)
        JuegoMesa catan = sistema.crearJuego(admin, "Catan", 1995, "Kosmos", 3, 4, 10, "TABLERO", true);
        JuegoMesa uno = sistema.crearJuego(admin, "Uno", 1971, "Mattel", 2, 10, 6, "CARTAS", false);
        JuegoMesa twister = sistema.crearJuego(admin, "Twister", 1966, "Hasbro", 2, 4, 6, "ACCION", false);
        JuegoMesa ajedrez = sistema.crearJuego(admin, "Ajedrez", 1475, "Clasico", 2, 2, 6, "TABLERO", true);
        JuegoMesa parques = sistema.crearJuego(admin, "Parques", 1907, "Clasico", 2, 4, 5, "TABLERO", false);

        // Inventario de prestamo
        sistema.agregarCopiasPrestamo(admin, catan, 3, "BUENO");
        sistema.agregarCopiasPrestamo(admin, uno, 5, "NUEVO");
        sistema.agregarCopiasPrestamo(admin, twister, 2, "BUENO");
        sistema.agregarCopiasPrestamo(admin, ajedrez, 4, "BUENO");
        sistema.agregarCopiasPrestamo(admin, parques, 2, "NUEVO");

        // Inventario de venta
        sistema.configurarVenta(admin, catan, 180000, 4);
        sistema.configurarVenta(admin, uno, 25000, 10);
        sistema.configurarVenta(admin, ajedrez, 60000, 3);

        // Meseros que conocen juegos dificiles
        pedro.aprenderJuego(catan);
        sofia.aprenderJuego(ajedrez);

        // Mesas
        for (int i = 0; i < 8; i++) {
            sistema.crearMesa(admin);
        }

        // Favoritos
        sistema.marcarFavorito(carlos, catan);
        sistema.marcarFavorito(ana, uno);

        // Menu: bebidas y pasteleria
        sistema.agregarBebida(admin, "Cafe Americano", 5000, false, true);
        sistema.agregarBebida(admin, "Cerveza Artesanal", 12000, true, false);
        sistema.agregarBebida(admin, "Limonada", 7000, false, false);
        sistema.agregarBebida(admin, "Chocolate Caliente", 6000, false, true);
        sistema.agregarPasteleria(admin, "Brownie", 8000, "gluten, mani");
        sistema.agregarPasteleria(admin, "Galletas de Avena", 4000, "gluten");

        // Turnos de la semana (cumpliendo minimo 1 cocinero + 2 meseros)
        String[] dias = {"LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO"};
        for (int i = 0; i < dias.length; i++) {
            sistema.asignarTurno(admin, laura, dias[i]);
            sistema.asignarTurno(admin, pedro, dias[i]);
            sistema.asignarTurno(admin, sofia, dias[i]);
        }

        // Torneos de ejemplo
        sistema.crearTorneoAmistoso(admin, catan, "SABADO", 8, 0.15);
        sistema.crearTorneoCompetitivo(admin, ajedrez, "DOMINGO", 6, 20000, 0.70);

        return sistema;
    }
}
