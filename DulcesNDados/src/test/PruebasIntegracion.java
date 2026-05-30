package test;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

import java.io.File;

import logica.DatosIniciales;
import logica.SistemaDulcesNDados;
import modelo.Administrador;
import modelo.Cliente;
import modelo.Empleado;
import modelo.JuegoMesa;
import modelo.SolicitudCambioTurno;
import modelo.Torneo;
import persistencia.Persistencia;

// Pruebas de integracion: usan el sistema con datos de ejemplo y cubren al menos
// un requisito funcional de torneos, turnos y persistencia.
public class PruebasIntegracion {

    private SistemaDulcesNDados sistema;
    private Administrador admin;

    @Before
    public void preparar() {
        sistema = DatosIniciales.crearSistemaDeEjemplo();
        admin = (Administrador) sistema.autenticar("admin", "admin123");
    }

    private Torneo torneoDe(String juego) {
        for (int i = 0; i < sistema.getTorneos().size(); i++) {
            if (sistema.getTorneos().get(i).getJuego().getNombre().equalsIgnoreCase(juego)) {
                return sistema.getTorneos().get(i);
            }
        }
        return null;
    }

    @Test
    public void test_crearTorneo() {
        JuegoMesa uno = sistema.buscarJuego("Uno");
        Torneo t = sistema.crearTorneoAmistoso(admin, uno, "VIERNES", 10, 0.1);
        assertNotNull(" el admin crea torneo", t);
        assertNull("solo el admin crea torneo", sistema.crearTorneoAmistoso(null, uno, "LUNES", 4, 0.1));
    }

    @Test
    public void test_inscribir() {
        Cliente carlos = (Cliente) sistema.autenticar("carlos", "carlos123");
        Torneo t = torneoDe("Catan");
        assertTrue(" inscripcion valida", sistema.inscribirEnTorneo(carlos, t, 2));
        assertEquals(2, t.cuposDeUsuario(carlos));
    }

    @Test
    public void test_maximoTresCupos() {
        Cliente carlos = (Cliente) sistema.autenticar("carlos", "carlos123");
        Torneo t = torneoDe("Catan");
        assertTrue(sistema.inscribirEnTorneo(carlos, t, 3));
        assertFalse("no mas de 3 cupos", sistema.inscribirEnTorneo(carlos, t, 1));
    }

    @Test
    public void test_desinscribir() {
        Cliente ana = (Cliente) sistema.autenticar("ana", "ana123");
        Torneo t = torneoDe("Catan");
        sistema.inscribirEnTorneo(ana, t, 2);
        int libres = t.cuposLibres();
        assertTrue(" desinscripcion", sistema.desinscribirDeTorneo(ana, t));
        assertEquals("se liberan los cupos", libres + 2, t.cuposLibres());
    }

    @Test
    public void test_empleadoEnTurnoNoSeInscribe() {
        Empleado pedro = (Empleado) sistema.autenticar("pedro", "pedro123");
        Torneo t = torneoDe("Catan"); // sabado, pedro tiene turno
        assertFalse(" empleado en turno no se inscribe", sistema.inscribirEnTorneo(pedro, t, 1));
    }

    @Test
    public void test_adminNoParticipa() {
        Torneo t = torneoDe("Catan");
        assertFalse("el admin no participa", sistema.inscribirEnTorneo(admin, t, 1));
    }

    @Test
    public void testReservaFanaticos() {
        Cliente carlos = (Cliente) sistema.autenticar("carlos", "carlos123"); // fanatico de Catan
        Torneo t = torneoDe("Catan");
        assertTrue(sistema.inscribirEnTorneo(carlos, t, 1));
        assertTrue("el fanatico usa el cupo reservado", t.cuposFanaticoTomados() >= 1);
    }

    @Test
    public void testGanadorAmistosoRecibeBono() {
        Cliente carlos = (Cliente) sistema.autenticar("carlos", "carlos123");
        Torneo t = torneoDe("Catan");
        sistema.inscribirEnTorneo(carlos, t, 1);
        sistema.declararGanador(admin, t, carlos);
        assertTrue("el ganador amistoso recibe bono", carlos.tieneBono());
    }

    @Test
    public void testGanadorCompetitivoEmpleadoSinMetalico() {
        Empleado sofia = (Empleado) sistema.autenticar("sofia", "sofia123");
        Torneo t = torneoDe("Ajedrez"); // competitivo, domingo
        sofia.quitarTurno("DOMINGO"); // para que pueda inscribirse
        assertTrue(sistema.inscribirEnTorneo(sofia, t, 1));
        String msg = sistema.declararGanador(admin, t, sofia);
        assertTrue("empleado no recibe metalico", msg.toLowerCase().contains("empleado"));
    }

    @Test
    public void test_consultarPorDiaYTipo() {
        assertTrue(" filtra por dia", sistema.consultarTorneos("SABADO", null).size() >= 1);
        assertTrue(" filtra por tipo", sistema.consultarTorneos(null, "COMPETITIVO").size() >= 1);
        assertEquals("filtro sin coincidencias", 0, sistema.consultarTorneos("LUNES", null).size());
    }

    @Test
    public void testTurnoCambioRompeMinimo() {
        Empleado pedro = (Empleado) sistema.autenticar("pedro", "pedro123");
        SolicitudCambioTurno s = sistema.solicitarCambioTurno(pedro, "LUNES", "MARTES");
        assertNotNull(s);
        assertFalse("no se aprueba si rompe el minimo", sistema.aprobarSolicitud(admin, s));
    }

    @Test
    public void testPersistenciaRoundTrip() throws Exception {
        File tmp = File.createTempFile("dnd", ".dat");
        tmp.deleteOnExit();
        sistema.registrarCliente("Zoe", "zoe", "zoe123");
        int usuariosAntes = sistema.getUsuarios().size();
        assertTrue(Persistencia.guardar(sistema, tmp.getAbsolutePath()));
        SistemaDulcesNDados recargado = Persistencia.cargar(tmp.getAbsolutePath());
        assertEquals("se conservan los usuarios", usuariosAntes, recargado.getUsuarios().size());
        assertNotNull("se conserva el cliente nuevo", recargado.autenticar("zoe", "zoe123"));
    }
}
