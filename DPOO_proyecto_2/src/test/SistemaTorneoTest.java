package test;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import modelo.Cliente;
import modelo.JuegoMesa;
import modelo.Torneo;
import logica.SistemaDulcesNDados;

public class SistemaTorneoTest {

    private SistemaDulcesNDados sistema;

    @BeforeEach
    public void setUp() {
        sistema = new SistemaDulcesNDados();

        // Crear cliente
        Cliente c1 = new Cliente(1, "Daniel", "daniel", "123");
        sistema.agregarCliente(c1);

        // Crear juego
        JuegoMesa juego = new JuegoMesa("Catan", 2, 4, 10);
        sistema.agregarJuegoPrestamo(juego);

        // Crear torneo
        sistema.crearTorneo("T1", "Catan", 10, "amistoso");
    }

    // 1. Inscripción válida
    @Test
    public void testInscripcionExitosa() {

        sistema.inscribirseTorneo(1, "T1", 2);

        Torneo t = sistema.getTorneos().get(0);

        assertEquals(2, t.getCuposOcupados());
        assertEquals(1, t.getInscripciones().size());
    }

    // 2. No puede inscribir más de 3 participantes
    @Test
    public void testInscripcionMayorA3() {

        sistema.inscribirseTorneo(1, "T1", 4);

        Torneo t = sistema.getTorneos().get(0);

        assertEquals(0, t.getInscripciones().size());
    }

    // 3. No exceder cupos máximos
    @Test
    public void testCuposMaximos() {

        sistema.inscribirseTorneo(1, "T1", 10);
        sistema.inscribirseTorneo(1, "T1", 1); // debería fallar

        Torneo t = sistema.getTorneos().get(0);

        assertEquals(10, t.getCuposOcupados());
    }

    // 4. Inscripción como fanático
    @Test
    public void testCuposFanaticos() {

        Cliente c = sistema.getClientes().get(0);
        JuegoMesa juego = sistema.getInventarioPrestamosJuego().getJuegos().get(0);

        // marcar como favorito
        c.agregarJuegoFavorito(juego);

        sistema.inscribirseTorneo(1, "T1", 2);

        Torneo t = sistema.getTorneos().get(0);

        assertTrue(t.getCuposFanaticosOcupados() > 0);
    }

    // 5. Usuario inexistente
    @Test
    public void testUsuarioNoExiste() {

        sistema.inscribirseTorneo(99, "T1", 2);

        Torneo t = sistema.getTorneos().get(0);

        assertEquals(0, t.getInscripciones().size());
    }

    // 6. Torneo inexistente
    @Test
    public void testTorneoNoExiste() {

        sistema.inscribirseTorneo(1, "T999", 2);

        assertEquals(1, sistema.getTorneos().size()); // no cambia nada
    }

    // 7. Desinscripción completa
    @Test
    public void testDesinscripcion() {

        sistema.inscribirseTorneo(1, "T1", 2);
        sistema.desinscribirseTorneo(1, "T1");

        Torneo t = sistema.getTorneos().get(0);

        assertEquals(0, t.getInscripciones().size());
        assertEquals(0, t.getCuposOcupados());
    }
}