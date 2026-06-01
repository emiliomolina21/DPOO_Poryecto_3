package interfaz;

import java.util.ArrayList;

public class ControladorInterfaz {

    private ArrayList<String> nombresJuegos;
    private ArrayList<Integer> minJugadores;
    private ArrayList<Integer> maxJugadores;
    private ArrayList<Integer> edadesMinimas;
    private ArrayList<Integer> copiasVenta;
    private ArrayList<Integer> copiasPrestamo;

    private double[] ventasCafeCincoDias;
    private double[] ventasJuegosCincoDias;
    private int[] reservasSemana;

    public ControladorInterfaz() {
        nombresJuegos = new ArrayList<String>();
        minJugadores = new ArrayList<Integer>();
        maxJugadores = new ArrayList<Integer>();
        edadesMinimas = new ArrayList<Integer>();
        copiasVenta = new ArrayList<Integer>();
        copiasPrestamo = new ArrayList<Integer>();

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

    public String[] getNombresJuegos() {
        String[] nombres = new String[nombresJuegos.size()];

        for (int i = 0; i < nombresJuegos.size(); i++) {
            nombres[i] = nombresJuegos.get(i);
        }

        return nombres;
    }

    public Object[][] getDatosTablaJuegos() {
        Object[][] datos = new Object[nombresJuegos.size()][6];

        for (int i = 0; i < nombresJuegos.size(); i++) {
            datos[i][0] = i + 1;
            datos[i][1] = nombresJuegos.get(i);
            datos[i][2] = minJugadores.get(i);
            datos[i][3] = maxJugadores.get(i);
            datos[i][4] = edadesMinimas.get(i);
            datos[i][5] = "Disponible";
        }

        return datos;
    }

    public void registrarJuego(String nombre, int min, int max, int edad, int venta, int prestamo) {
        nombresJuegos.add(nombre);
        minJugadores.add(min);
        maxJugadores.add(max);
        edadesMinimas.add(edad);
        copiasVenta.add(venta);
        copiasPrestamo.add(prestamo);
    }

    public int[] getCopiasVentaPrestamo(String nombreJuego) {
        for (int i = 0; i < nombresJuegos.size(); i++) {
            if (nombresJuegos.get(i).equalsIgnoreCase(nombreJuego)) {
                return new int[] { copiasVenta.get(i), copiasPrestamo.get(i) };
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

    public void registrarVentaReporte(int dia, String tipo, double totalPagado) {
        if (dia < 0 || dia >= 5 || totalPagado < 0) {
            return;
        }

        if (tipo.equalsIgnoreCase("CAFE")) {
            ventasCafeCincoDias[dia] = ventasCafeCincoDias[dia] + totalPagado / 1.08;
        } else {
            ventasJuegosCincoDias[dia] = ventasJuegosCincoDias[dia] + totalPagado / 1.19;
        }
    }

    public void registrarReserva(int diaSemana, int cantidad) {
        if (diaSemana < 0 || diaSemana >= 7 || cantidad < 0) {
            return;
        }

        reservasSemana[diaSemana] = reservasSemana[diaSemana] + cantidad;
    }
}