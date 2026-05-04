package consola;

import java.util.Scanner;

import logica.SistemaDulcesNDados;
import modelo.Empleado;
import modelo.Usuario;
import persistencia.PersistenciaSistema;

public class ConsolaEmpleado {
	
	
    private SistemaDulcesNDados sistema;
    private Scanner lector;

    public ConsolaEmpleado() {
        PersistenciaSistema p = new PersistenciaSistema();
        sistema = p.cargarDatos();
        lector = new Scanner(System.in);
    }

    public static void main(String[] args) {
        new ConsolaEmpleado().ejecutar();
    }

    public void ejecutar() {

        System.out.println("LOGIN EMPLEADO");

        String login = lector.nextLine();
        String pass = lector.nextLine();

        Usuario u = sistema.autenticar(login, pass);

        if (!(u instanceof Empleado)) {
            System.out.println("No es empleado");
            return;
        }

        System.out.println("Bienvenido empleado");
    }
}