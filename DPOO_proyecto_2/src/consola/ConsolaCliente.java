package consola;

import java.util.Scanner;

import logica.SistemaDulcesNDados;
import modelo.Cliente;
import modelo.Usuario;
import persistencia.PersistenciaSistema;

public class ConsolaCliente {

    private SistemaDulcesNDados sistema;
    private Scanner lector;

    public ConsolaCliente() {
        PersistenciaSistema p = new PersistenciaSistema();
        sistema = p.cargarDatos();
        lector = new Scanner(System.in);
    }

    public static void main(String[] args) {
        ConsolaCliente c = new ConsolaCliente();
        c.ejecutar();
    }

    public void ejecutar() {

        System.out.println("=== LOGIN CLIENTE ===");

        System.out.print("Login: ");
        String login = lector.nextLine();

        System.out.print("Password: ");
        String pass = lector.nextLine();

        Usuario u = sistema.autenticar(login, pass);

        if (!(u instanceof Cliente)) {
            System.out.println("No es cliente");
            return;
        }

        Cliente cliente = (Cliente) u;

        int op = -1;

        while (op != 0) {

            System.out.println("\n1. Ver juegos");
            System.out.println("2. Crear mesa");
            System.out.println("3. Pedir juego");
            System.out.println("4. Ver torneos");
            System.out.println("5. Inscribirse torneo");
            System.out.println("6. Desinscribirse torneo");
            System.out.println("0. Salir");

            op = Integer.parseInt(lector.nextLine());

            switch (op) {

                case 1:
                    sistema.mostrarJuegos();
                    break;

                case 2:
                    System.out.println("Cantidad:");
                    int c = Integer.parseInt(lector.nextLine());

                    System.out.println("Jovencitos:");
                    boolean j = Boolean.parseBoolean(lector.nextLine());

                    System.out.println("Menores:");
                    boolean m = Boolean.parseBoolean(lector.nextLine());

                    sistema.crearMesa(c, j, m);
                    break;

                case 3:
                    System.out.println("Id mesa:");
                    int id = Integer.parseInt(lector.nextLine());

                    System.out.println("Juego:");
                    String juego = lector.nextLine();

                    sistema.prestarJuego(cliente.getId(), id, juego);
                    break;

                case 4:
                    sistema.mostrarTorneos();
                    break;

                case 5:
                    System.out.println("ID torneo:");
                    String t = lector.nextLine();

                    System.out.println("Cantidad:");
                    int cant = Integer.parseInt(lector.nextLine());

                    sistema.inscribirseTorneo(cliente.getId(), t, cant);
                    break;

                case 6:
                    System.out.println("ID torneo:");
                    String td = lector.nextLine();

                    sistema.desinscribirseTorneo(cliente.getId(), td);
                    break;
            }
        }
    }
}