package interfaz;

import java.util.ArrayList;

import logica.SistemaDulcesNDados;
import modelo.JuegoMesa;

public class ControladorInterfaz {

    private SistemaDulcesNDados sistema;

    private int[] copiasVenta;
    private int[] copiasPrestamo;
    private double[] ventasCafeCincoDias;
    private double[] ventasJuegosCincoDias;
    private int[] reservasSemana;

    public ControladorInterfaz() {
        sistema = new SistemaDulcesNDados();

        copiasVenta = new int[20];
        copiasPrestamo = new int[20];
        ventasCafeCincoDias = new double[5];
        ventasJuegosCincoDias = new double[5];
        reservasSemana = new int[7];

        cargarDatosIniciales();
    }

    private void cargarDatosIniciales() {
        registrarJuego("Catan", 3, 4, 10, 6, 4);
        registrarJuego("UNO", 2, 10, 7, 12, 8);
        registrarJuego("Dixit", 3, 6, 8, 4, 5);

        ventasCafeCincoDias[0] = 80000;
        ventasCafeCincoDias[1] = 120000;
        ventasCafeCincoDias[2] = 100000;
        ventasCafeCincoDias[3] = 160000;
        ventasCafeCincoDias[4] = 140000;

        ventasJuegosCincoDias[0] = 150000;
        ventasJuegosCincoDias[1] = 90000;
        ventasJuegosCincoDias[2] = 210000;
        ventasJuegosCincoDias[3] = 180000;
        ventasJuegosCincoDias[4] = 260000;

        reservasSemana[0] = 8;
        reservasSemana[1] = 12;
        reservasSemana[2] = 10;
        reservasSemana[3] = 15;
        reservasSemana[4] = 22;
        reservasSemana[5] = 18;
        reservasSemana[6] = 20;
    }

    public SistemaDulcesNDados getSistema() {
        return sistema;
    }

    public String[] getNombresJuegos() {
        ArrayList<JuegoMesa> juegos = sistema.getInventarioPrestamosJuego().getJuegos();
        String[] nombres = new String[juegos.size()];

        for (int i = 0; i < juegos.size(); i++) {
            nombres[i] = juegos.get(i).getNombre();
        }

        return nombres;
    }

    public Object[][] getDatosTablaJuegos() {
        ArrayList<JuegoMesa> juegos = sistema.getInventarioPrestamosJuego().getJuegos();
        Object[][] datos = new Object[juegos.size()][6];

        for (int i = 0; i < juegos.size(); i++) {
            JuegoMesa juego = juegos.get(i);

            datos[i][0] = i + 1;
            datos[i][1] = juego.getNombre();
            datos[i][2] = juego.getCantidadMinima();
            datos[i][3] = juego.getCantidadMaxima();
            datos[i][4] = juego.getEdadMinima();
            datos[i][5] = juego.estaDisponible() ? "Disponible" : "Prestado";
        }

        return datos;
    }

    public void registrarJuego(String nombre, int minJugadores, int maxJugadores, int edadMinima,
            int cantidadVenta, int cantidadPrestamo) {

        JuegoMesa juego = new JuegoMesa(nombre, minJugadores, maxJugadores, edadMinima);
        sistema.agregarJuegoPrestamo(juego);

        int posicion = sistema.getInventarioPrestamosJuego().getJuegos().size() - 1;

        if (posicion >= copiasVenta.length) {
            ampliarArreglosCopias();
        }

        copiasVenta[posicion] = cantidadVenta;
        copiasPrestamo[posicion] = cantidadPrestamo;
    }

    public int[] getCopiasVentaPrestamo(String nombreJuego) {
        ArrayList<JuegoMesa> juegos = sistema.getInventarioPrestamosJuego().getJuegos();

        for (int i = 0; i < juegos.size(); i++) {
            if (juegos.get(i).getNombre().equalsIgnoreCase(nombreJuego)) {
                return new int[] { copiasVenta[i], copiasPrestamo[i] };
            }
        }

        return new int[] { 0, 0 };
    }

    public double[] getVentasCafeCincoDias() {
        return ventasCafeCincoDias;
    }

    public double[] getVentasJuegosCincoDias() {
        return ventasJuegosCincoDias;
    }

    public int[] getReservasSemana() {
        return reservasSemana;
    }

    public void registrarVentaReporte(int dia, String tipo, double valorConImpuestos) {
        if (dia < 0 || dia >= 5 || valorConImpuestos < 0) {
            return;
        }

        if (tipo.equalsIgnoreCase("CAFE")) {
            ventasCafeCincoDias[dia] = ventasCafeCincoDias[dia] + valorConImpuestos / 1.08;
        } else {
            ventasJuegosCincoDias[dia] = ventasJuegosCincoDias[dia] + valorConImpuestos / 1.19;
        }
    }

    public void registrarReserva(int diaSemana, int cantidad) {
        if (diaSemana < 0 || diaSemana >= 7 || cantidad < 0) {
            return;
        }

        reservasSemana[diaSemana] = reservasSemana[diaSemana] + cantidad;
    }

    private void ampliarArreglosCopias() {
        int nuevoTamano = copiasVenta.length * 2;

        int[] nuevasCopiasVenta = new int[nuevoTamano];
        int[] nuevasCopiasPrestamo = new int[nuevoTamano];

        for (int i = 0; i < copiasVenta.length; i++) {
            nuevasCopiasVenta[i] = copiasVenta[i];
            nuevasCopiasPrestamo[i] = copiasPrestamo[i];
        }

        copiasVenta = nuevasCopiasVenta;
        copiasPrestamo = nuevasCopiasPrestamo;
    }
}