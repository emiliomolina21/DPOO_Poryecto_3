package main;

import java.util.Scanner;

import consola.ConsolaCliente;
import consola.ConsolaEmpleado;
import consola.ConsolaAdministrador;
 
public class Main { 

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("=== SISTEMA DULCES N DADOS ===");
        System.out.println("1. Cliente"); 
        System.out.println("2. Empleado");
        System.out.println("3. Administrador"); 

        int opcion = Integer.parseInt(sc.nextLine());

        switch (opcion) {

            case 1:
                ConsolaCliente.main(args);
                break;

            case 2:
                ConsolaEmpleado.main(args);
                break;

            case 3:
                ConsolaAdministrador.main(args);
                break;

            default:
                System.out.println("Opcion invalida");
        }
    }
}