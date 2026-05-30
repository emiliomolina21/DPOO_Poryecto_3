package consola;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Metodos sencillos para leer y validar lo que el usuario escribe por consola.
 * Se reutilizan en las tres consolas para no repetir codigo.
 */
public class Lectura {

    private static Scanner sc = new Scanner(System.in);

    public static int leerEntero(String mensaje, int min, int max) {
        while (true) {
            System.out.print(mensaje + " ");
            String linea = sc.nextLine().trim();
            try {
                int valor = Integer.parseInt(linea);
                if (valor < min || valor > max) {
                    System.out.println("  Debe estar entre " + min + " y " + max + ".");
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.println("  Escriba un numero valido.");
            }
        }
    }

    public static double leerDecimal(String mensaje, double min, double max) {
        while (true) {
            System.out.print(mensaje + " ");
            String linea = sc.nextLine().trim().replace(",", ".");
            try {
                double valor = Double.parseDouble(linea);
                if (valor < min || valor > max) {
                    System.out.println("  Debe estar entre " + min + " y " + max + ".");
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.println("  Escriba un numero valido.");
            }
        }
    }

    public static String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje + " ");
            String linea = sc.nextLine().trim();
            if (!linea.isEmpty()) {
                return linea;
            }
            System.out.println("  No puede estar vacio.");
        }
    }

    public static String leerTextoOpcional(String mensaje) {
        System.out.print(mensaje + " ");
        return sc.nextLine().trim();
    }

    public static boolean leerSiNo(String mensaje) {
        while (true) {
            System.out.print(mensaje + " (s/n) ");
            String l = sc.nextLine().trim().toLowerCase();
            if (l.equals("s") || l.equals("si")) {
                return true;
            }
            if (l.equals("n") || l.equals("no")) {
                return false;
            }
            System.out.println("  Responda s o n.");
        }
    }

    /** Muestra una lista numerada y devuelve el indice elegido (o -1 si esta vacia). */
    public static int elegir(String titulo, ArrayList<String> opciones) {
        if (opciones.isEmpty()) {
            System.out.println("  (no hay opciones)");
            return -1;
        }
        System.out.println(titulo);
        for (int i = 0; i < opciones.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + opciones.get(i));
        }
        return leerEntero("Opcion:", 1, opciones.size()) - 1;
    }

    public static void pausa() {
        System.out.print("\n(Enter para continuar) ");
        sc.nextLine();
    }

    public static void titulo(String t) {
        System.out.println("\n========================================");
        System.out.println(" " + t);
        System.out.println("========================================");
    }
}
