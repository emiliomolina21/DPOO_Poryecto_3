package consola;

import java.util.Scanner;

import logica.SistemaDulcesNDados;
import modelo.Usuario;
import persistencia.PersistenciaSistema;

public class ConsolaAdministrador {

    private SistemaDulcesNDados sistema;
    private Scanner lector;

    public ConsolaAdministrador() {
        PersistenciaSistema p = new PersistenciaSistema();
        sistema = p.cargarDatos();
        lector = new Scanner(System.in);
    }

    public static void main(String[] args) {
        new ConsolaAdministrador().ejecutar();
    }

    public void ejecutar() {

        System.out.println("LOGIN ADMIN");

        String login = lector.nextLine();
        String pass = lector.nextLine();

        Usuario u = sistema.autenticar(login, pass);

        if (u == null) {
            System.out.println("Error login");
            return;
        }

        int op = -1;

        while (op != 0) {

            System.out.println("1. Crear torneo");
            System.out.println("0. Salir");

            op = Integer.parseInt(lector.nextLine());

            if (op == 1) {

                System.out.println("ID:");
                String id = lector.nextLine();

                System.out.println("Juego:");
                String juego = lector.nextLine();

                System.out.println("Cupos:");
                int cupos = Integer.parseInt(lector.nextLine());

                sistema.crearTorneo(id, juego, cupos, "amistoso");
            }
        }
    }
}